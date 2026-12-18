/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.assistant;

import static ingenias.editor.i18n.Translator.tr;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPOutputStream;

import javax.swing.SwingUtilities;

/**
 * The history of a project, in the folder history/ next to spec/:
 * <pre>
 *   history/journal.jsonl                       one event per line, only appended
 *   history/conversaciones/&lt;agent&gt;-&lt;date&gt;.md   each conversation with an agent
 *   history/spec/specification-&lt;date&gt;-&lt;sha&gt;.xml.gz   the specification each time it is saved
 * </pre>
 * Each event has the date, the user, its type, the specification it refers to
 * with the hash of its content (sha: what the agent read, what was generated or
 * synchronized), its data and the hash of the previous line (prev), so a line
 * changed or removed afterwards is detected (see main). The events of a
 * specification not saved yet wait in memory until it is saved.
 * It is kept while some agent has "Guardar la conversación y el historial"
 * (AgentConfig.keepHistory) on; the conversations only for those agents.
 * With "Versionar además el proyecto con git" (AgentConfig.gitHistory) the
 * project is also a git repository with a commit of the whole project after
 * each event (history/ included), instead of the copies in history/spec; a
 * project inside another repository is not versioned (it is not ours).
 */
public final class ProjectHistory {

    public static final String FOLDER = "history";
    private static final String JOURNAL = "journal.jsonl";
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    /** Events recorded while the specification had not been saved. */
    private static final List<Map<String, Object>> pending = new ArrayList<>();

    private ProjectHistory() {}

    /** Whether the history is kept: some agent has it on. */
    public static boolean enabled() {
        try {
            for (AgentConfig a : AgentStore.peekAgents())
                if (a.keepHistory)
                    return true;
        } catch (RuntimeException e) {
            // no configuration (the generators from the command line)
        }
        return false;
    }

    /** Whether the project is also versioned with git: some agent has it on. */
    public static boolean gitEnabled() {
        try {
            for (AgentConfig a : AgentStore.peekAgents())
                if (a.keepHistory && a.gitHistory)
                    return true;
        } catch (RuntimeException e) {
            // no configuration
        }
        return false;
    }

    /** The history folder of a specification, or null if it has not been saved. */
    public static File folder(File spec) {
        if (spec == null || !spec.exists())
            return null;
        File project = PromptContext.projectDir(spec);
        return project == null ? null : new File(project, FOLDER);
    }

    /** Date for file names: 20261116-153012. */
    static String stamp() {
        return LocalDateTime.now().format(STAMP);
    }

    // ── events ───────────────────────────────────────────────────────────────

    /** A message to an agent and its reply (null if it failed); status is ok, stopped or error. */
    static void message(File spec, AgentConfig cfg, String conversation, String message, String reply,
                        String status, String error, Map<String, Object> details) {
        if (!cfg.keepHistory)
            return;
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("agent", cfg.name);
        data.put("engine", cfg.type.id);
        data.put("model", cfg.model);
        if (cfg.type == AgentConfig.Type.CLAUDE_CODE) {
            data.put("effort", cfg.effort);
            data.put("tools", cfg.tools);
        }
        if (cfg.type == AgentConfig.Type.CLI)
            data.put("command", (cfg.command + " " + cfg.args).trim());
        if (cfg.type == AgentConfig.Type.ANTHROPIC || cfg.type == AgentConfig.Type.OPENAI)
            data.put("url", cfg.url);
        data.put("context", cfg.context.resolve().id.isEmpty() ? "ingenias" : cfg.context.resolve().id);
        data.put("includeSpec", cfg.includeSpec);
        data.put("conversation", conversation);
        data.put("status", status);
        if (error != null)
            data.put("error", error);
        if (details != null)
            data.putAll(details);
        data.put("message", message);
        data.put("reply", reply);
        record(spec, "message", data);
    }

    /** A change proposed by a synchronizer, for sync(). */
    public static Map<String, Object> change(String kind, String description, boolean selected) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("kind", kind);
        m.put("description", description);
        m.put("selected", selected);
        return m;
    }

    /**
     * The changes a synchronizer proposed (applied or not, see change) and
     * whether the user applied them (accepted) or cancelled; result is the
     * report of what was applied.
     */
    public static void sync(File spec, String module, File project, List<Map<String, Object>> changes,
                            boolean accepted, String result) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("module", module);
        if (project != null)
            data.put("project", project.getAbsolutePath());
        data.put("accepted", accepted);
        data.put("changes", new ArrayList<Object>(changes));
        if (result != null)
            data.put("result", result);
        record(spec, accepted ? "sync" : "sync-cancelled", data);
    }

    /** A code generation, with what it logged ({level, message}: ERROR, WARNING or SYS). */
    public static void generation(File spec, String module, boolean failed, List<String[]> logged) {
        if (!enabled())
            return;
        List<Object> errors = new ArrayList<>(), warnings = new ArrayList<>(), files = new ArrayList<>();
        for (String[] l : logged) {
            if ("ERROR".equals(l[0]))
                errors.add(l[1]);
            else if ("WARNING".equals(l[0]))
                warnings.add(l[1]);
            else if (l[1].startsWith("writing to "))
                files.add(l[1].substring("writing to ".length()).trim());
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("module", module);
        data.put("failed", failed);
        data.put("errors", errors);
        data.put("warnings", warnings);
        data.put("files", files);
        record(spec, "generation", data);
    }

    /**
     * The specification has been saved: the events waiting for it are written,
     * it is copied (compressed, once per content) and the save is recorded.
     */
    public static synchronized void saved(File spec) {
        if (!enabled())
            return;
        File dir = folder(spec);
        if (dir == null)
            return;
        try {
            String sha = sha(spec);
            for (Map<String, Object> e : pending) {
                e.put("spec", relative(spec));
                e.put("sha", null); // the specification was not saved then
                append(dir, e);
            }
            pending.clear();
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("bytes", spec.length());
            if (gitEnabled() && ownRepository(dir.getParentFile())) {
                // the commit of this event keeps the specification
                data.put("copy", "git");
                append(dir, event(spec, "save", data));
                return;
            }
            File copies = new File(dir, "spec");
            copies.mkdirs();
            String copy = null;
            File[] same = copies.listFiles((d, n) -> n.endsWith("-" + sha + ".xml.gz"));
            if (same != null && same.length > 0) {
                copy = same[0].getName();
            } else {
                File f = new File(copies, "specification-" + stamp() + "-" + sha + ".xml.gz");
                try (OutputStream out = new GZIPOutputStream(Files.newOutputStream(f.toPath()))) {
                    Files.copy(spec.toPath(), out);
                }
                copy = f.getName();
            }
            data.put("copy", "spec/" + copy);
            append(dir, event(spec, "save", data));
        } catch (IOException e) {
            System.err.println("History of " + spec + ": " + e.getMessage());
        }
    }

    /** Records an event; with the specification not saved, it waits for the next save. */
    static synchronized void record(File spec, String type, Map<String, Object> data) {
        if (!enabled())
            return;
        Map<String, Object> e = event(spec, type, data);
        File dir = folder(spec);
        if (dir == null) {
            pending.add(e);
            return;
        }
        try {
            append(dir, e);
        } catch (IOException ex) {
            System.err.println("History of " + spec + ": " + ex.getMessage());
        }
    }

    private static Map<String, Object> event(File spec, String type, Map<String, Object> data) {
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("time", OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).toString());
        e.put("user", System.getProperty("user.name", ""));
        e.put("type", type);
        e.put("spec", spec != null && spec.exists() ? relative(spec) : null);
        String sha = null;
        try {
            sha = spec != null && spec.exists() ? sha(spec) : null;
        } catch (IOException ignored) {}
        e.put("sha", sha);
        e.put("data", data);
        return e;
    }

    /** Appends an event to the journal (and a message to its conversation). */
    private static void append(File dir, Map<String, Object> e) throws IOException {
        dir.mkdirs();
        File journal = new File(dir, JOURNAL);
        Map<String, Object> line = new LinkedHashMap<>(e);
        line.put("prev", lastLineHash(journal));
        Files.writeString(journal.toPath(), Json.writeCompact(line) + "\n", StandardCharsets.UTF_8,
                          StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        if ("message".equals(e.get("type")))
            appendConversation(dir, e);
        if (gitEnabled())
            commit(dir.getParentFile(), e);
    }

    /** The conversation in Markdown: history/conversaciones/&lt;file&gt;. */
    private static void appendConversation(File dir, Map<String, Object> e) throws IOException {
        Map<?, ?> d = (Map<?, ?>) e.get("data");
        File f = new File(new File(dir, "conversaciones"), String.valueOf(d.get("conversation")));
        f.getParentFile().mkdirs();
        StringBuilder sb = new StringBuilder();
        if (!f.exists()) {
            // in the language of the tool when the conversation starts
            sb.append("# ").append(tr("Conversation with")).append(" ").append(d.get("agent")).append("\n\n")
              .append("- ").append(tr("Engine")).append(": ").append(d.get("engine"))
              .append(String.valueOf(d.get("model")).isBlank() ? "" : " · " + tr("model") + " " + d.get("model")).append('\n')
              .append("- ").append(tr("User")).append(": ").append(e.get("user")).append('\n');
            if (d.get("sessionId") != null)
                sb.append("- ").append(tr("Claude Code session")).append(": ").append(d.get("sessionId")).append('\n');
            sb.append('\n');
        }
        sb.append("## ").append(tr("User")).append(" · ").append(e.get("time"))
          .append(e.get("sha") == null ? "" : " · " + tr("specification") + " " + e.get("sha")).append("\n\n")
          .append(d.get("message")).append("\n\n")
          .append("## ").append(d.get("agent")).append(" · ").append(d.get("status")).append("\n\n");
        if (d.get("reply") != null)
            sb.append(d.get("reply")).append("\n\n");
        if (d.get("error") != null)
            sb.append("> ").append(d.get("error")).append("\n\n");
        Object tools = d.get("toolUses");
        if (tools instanceof List && !((List<?>) tools).isEmpty()) {
            sb.append("Herramientas usadas:\n\n");
            for (Object t : (List<?>) tools)
                sb.append("- `").append(Json.getString(t, "name")).append("` ")
                  .append(Json.writeCompact(Json.get(t, "input"))).append('\n');
            sb.append('\n');
        }
        Files.writeString(f.toPath(), sb.toString(), StandardCharsets.UTF_8,
                          StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /** The path of the specification in its project (spec/x.xml). */
    private static String relative(File spec) {
        File project = PromptContext.projectDir(spec);
        String p = spec.getAbsolutePath();
        if (project != null && p.startsWith(project.getAbsolutePath() + File.separator))
            p = p.substring(project.getAbsolutePath().length() + 1);
        return p.replace('\\', '/');
    }

    // ── git ──────────────────────────────────────────────────────────────────

    /** Runs the git commands one after another, out of the event thread. */
    private static final ExecutorService GIT = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ProjectHistory-git");
        t.setDaemon(true);
        return t;
    });
    private static Boolean gitFound;
    /** Projects already warned about (once per session). */
    private static final Set<File> warned = new HashSet<>();

    private static final String GITIGNORE = "# written by the IADK (history of the project): what is built or run\n"
            + "build/\n.gradle/\nbin/\ntmp/\noutput/\n*.class\n*.jar\n*.log\n.DS_Store\n";

    /**
     * Commits the whole project after an event: in the event thread it does
     * not wait; elsewhere (generators from the command line) it waits, so
     * that the commit is made before the program ends.
     */
    private static void commit(File project, Map<String, Object> e) {
        String message = commitMessage(e);
        Future<?> f = GIT.submit(() -> gitCommit(project, message));
        if (!SwingUtilities.isEventDispatchThread()) {
            try {
                f.get(2, TimeUnit.MINUTES);
            } catch (Exception ex) {
                System.err.println("History of " + project + ": git " + ex);
            }
        }
    }

    private static void gitCommit(File project, String message) {
        if (!ownRepository(project)) {
            warn(project, gitAvailable()
                    ? "The project " + project + " is inside another git repository, so it is not versioned "
                      + "by its history (Also version the project with git); history/ keeps copies of the specification"
                    : "git is not installed (or not in the PATH), so the project " + project + " is not versioned "
                      + "(Also version the project with git); history/ keeps copies of the specification");
            return;
        }
        if (!new File(project, ".git").exists()) {
            if (git(project, "init", "-q") == null) {
                warn(project, "git init failed in " + project + ", so the project is not versioned");
                return;
            }
            File ignore = new File(project, ".gitignore");
            try {
                if (!ignore.exists())
                    Files.writeString(ignore.toPath(), GITIGNORE, StandardCharsets.UTF_8);
            } catch (IOException ex) {
                System.err.println("History of " + project + ": " + ex.getMessage());
            }
        }
        git(project, "add", "-A");
        List<String> cmd = new ArrayList<>();
        String email = git(project, "config", "user.email");
        if (email == null || email.isBlank()) {
            // git refuses to commit without an identity
            String user = System.getProperty("user.name", "iadk");
            cmd.addAll(List.of("-c", "user.name=" + user, "-c", "user.email=" + user + "@iadk.local"));
        }
        cmd.addAll(List.of("commit", "-q", "-m", message));
        git(project, cmd.toArray(new String[0])); // fails only with nothing to commit
    }

    /** First line: what happened; then the time, the user and the specification. */
    private static String commitMessage(Map<String, Object> e) {
        Map<?, ?> d = (Map<?, ?>) e.get("data");
        String what;
        switch (String.valueOf(e.get("type"))) {
            case "message":
                String m = String.valueOf(d.get("message")).replaceAll("\\s+", " ").trim();
                what = "message to " + d.get("agent") + " (" + d.get("status") + "): "
                       + (m.length() > 60 ? m.substring(0, 60) + "…" : m);
                break;
            case "generation":
                what = "generation with " + d.get("module") + ": " + ((List<?>) d.get("errors")).size() + " error(s), "
                       + ((List<?>) d.get("warnings")).size() + " warning(s)";
                break;
            case "sync":
            case "sync-cancelled":
                long applied = ((List<?>) d.get("changes")).stream()
                        .filter(c -> Boolean.TRUE.equals(Json.get(c, "selected"))).count();
                what = d.get("module") + (Boolean.TRUE.equals(d.get("accepted"))
                        ? ": " + applied + " change(s) applied" : ": cancelled");
                break;
            default:
                what = "save of " + e.get("spec");
        }
        return "IADK " + what + "\n\nTime: " + e.get("time") + "\nUser: " + e.get("user")
               + "\nSpecification: " + e.get("spec") + (e.get("sha") == null ? "" : " (sha " + e.get("sha") + ")")
               + "\nEvent: " + e.get("type") + " in history/journal.jsonl\n";
    }

    /** Whether the project is, or can become, a repository of its own. */
    private static boolean ownRepository(File project) {
        if (new File(project, ".git").exists())
            return true;
        return gitAvailable() && git(project, "rev-parse", "--show-toplevel") == null;
    }

    /**
     * Not synchronized on the class: record() keeps that lock while it waits
     * for the commit, which calls this method.
     */
    private static boolean gitAvailable() {
        synchronized (warned) {
            if (gitFound == null)
                gitFound = git(new File("."), "--version") != null;
            return gitFound;
        }
    }

    /** Runs git in a folder; its output, or null if it failed. */
    private static String git(File dir, String... args) {
        List<String> cmd = new ArrayList<>();
        cmd.add("git");
        cmd.addAll(List.of(args));
        try {
            Process p = new ProcessBuilder(cmd).directory(dir).redirectErrorStream(true).start();
            p.getOutputStream().close();
            String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!p.waitFor(2, TimeUnit.MINUTES)) {
                p.destroyForcibly();
                return null;
            }
            return p.exitValue() == 0 ? out.trim() : null;
        } catch (IOException e) {
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    private static void warn(File project, String message) {
        synchronized (warned) {
            if (!warned.add(project))
                return;
        }
        if (ingenias.editor.Log.isInstantiated())
            ingenias.editor.Log.getInstance().logWARNING(message);
        else
            System.err.println(message);
    }

    // ── hashes ───────────────────────────────────────────────────────────────

    /** The first 16 hexadecimal digits of the SHA-256 of a file. */
    static String sha(File f) throws IOException {
        return hex(digest(Files.readAllBytes(f.toPath()))).substring(0, 16);
    }

    private static String lastLineHash(File journal) throws IOException {
        if (!journal.exists())
            return "";
        String text = Files.readString(journal.toPath(), StandardCharsets.UTF_8);
        String[] lines = text.split("\n");
        for (int k = lines.length - 1; k >= 0; k--)
            if (!lines[k].isBlank())
                return hex(digest(lines[k].getBytes(StandardCharsets.UTF_8)));
        return "";
    }

    private static byte[] digest(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(data);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String hex(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b)
            sb.append(String.format("%02x", x));
        return sb.toString();
    }

    /**
     * Checks the chain of a journal: java -cp lib/ingeniaseditor.jar
     * ingenias.editor.assistant.ProjectHistory &lt;project&gt;/history/journal.jsonl
     */
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("Usage: java ingenias.editor.assistant.ProjectHistory <history/journal.jsonl>");
            System.exit(2);
        }
        List<String> lines = Files.readAllLines(new File(args[0]).toPath(), StandardCharsets.UTF_8);
        String prev = "";
        int n = 0, broken = 0;
        for (String l : lines) {
            if (l.isBlank())
                continue;
            n++;
            Object e;
            try {
                e = Json.parse(l);
            } catch (RuntimeException ex) {
                System.out.println("line " + n + ": not JSON (" + ex.getMessage() + ")");
                broken++;
                prev = hex(digest(l.getBytes(StandardCharsets.UTF_8)));
                continue;
            }
            if (!prev.equals(Json.getString(e, "prev"))) {
                System.out.println("line " + n + " (" + Json.getString(e, "time") + ", " + Json.getString(e, "type")
                                   + "): the line before it was changed or removed");
                broken++;
            }
            prev = hex(digest(l.getBytes(StandardCharsets.UTF_8)));
        }
        System.out.println(n + " events, " + (broken == 0 ? "the chain is complete" : broken + " break(s)"));
        System.exit(broken == 0 ? 0 : 1);
    }
}
