/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.assistant;

import static ingenias.editor.i18n.Translator.tr;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A conversation with one agent. send() streams the reply text to a consumer
 * as it arrives and can be stopped with cancel() from another thread.
 */
public abstract class AgentSession {

    protected final AgentConfig cfg;
    protected final Supplier<File> specFile;
    /** Previous turns: {"user"|"assistant", text}. */
    protected final List<String[]> history = new ArrayList<>();

    /** File of the conversation in history/conversaciones (see ProjectHistory); a new one after reset. */
    private String conversation;

    private volatile boolean cancelled;
    private volatile Process process;
    private volatile InputStream stream;

    protected AgentSession(AgentConfig cfg, Supplier<File> specFile) {
        this.cfg = cfg;
        this.specFile = specFile;
    }

    public static AgentSession create(AgentConfig cfg, Supplier<File> specFile) {
        switch (cfg.type) {
            case CLAUDE_CODE: return new ClaudeCode(cfg, specFile);
            case ANTHROPIC:   return new Anthropic(cfg, specFile);
            case OPENAI:      return new OpenAI(cfg, specFile);
            default:          return new Cli(cfg, specFile);
        }
    }

    /** Sends a message and returns the whole reply; the text also goes to out piece by piece. */
    public final String send(String message, Consumer<String> out) throws IOException {
        cancelled = false;
        if (conversation == null)
            conversation = cfg.name.replaceAll("[^\\p{L}\\p{N}_-]+", "_") + "-" + ProjectHistory.stamp() + ".md";
        try {
            String reply = doSend(message, out);
            history.add(new String[] {"user", message});
            history.add(new String[] {"assistant", reply});
            ProjectHistory.message(specFile.get(), cfg, conversation, message, reply, "ok", null, details());
            return reply;
        } catch (IOException e) {
            ProjectHistory.message(specFile.get(), cfg, conversation, message, null,
                                   cancelled ? "stopped" : "error", cancelled ? null : e.getMessage(), details());
            if (cancelled)
                throw new IOException("stopped by the user");
            throw e;
        } finally {
            process = null;
            stream = null;
        }
    }

    /** Stops the reply in progress. */
    public void cancel() {
        cancelled = true;
        Process p = process;
        if (p != null)
            p.destroyForcibly();
        InputStream s = stream;
        if (s != null) {
            try { s.close(); } catch (IOException ignored) {}
        }
    }

    /** Forgets the conversation. */
    public void reset() {
        history.clear();
        conversation = null;
    }

    /** What else the history keeps of the last message (see ProjectHistory.message). */
    protected Map<String, Object> details() {
        return null;
    }

    /** Short description for the status line of the tab. */
    public abstract String describe();

    protected abstract String doSend(String message, Consumer<String> out) throws IOException;

    protected boolean isCancelled() {
        return cancelled;
    }

    // ── helpers for command-line agents ──────────────────────────────────────

    protected Process start(List<String> command) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(workingDir());
        pb.redirectErrorStream(true); // stderr in the same stream, avoids blocking on a full pipe
        Process p = pb.start();
        process = p;
        if (cancelled)
            p.destroyForcibly();
        return p;
    }

    protected File workingDir() {
        if (cfg.workingDir != null && !cfg.workingDir.isBlank())
            return new File(cfg.workingDir.trim());
        File project = PromptContext.projectDir(specFile.get());
        return project != null && project.isDirectory() ? project : new File(".").getAbsoluteFile();
    }

    protected static void writeStdin(Process p, String text) throws IOException {
        try (OutputStream in = p.getOutputStream()) {
            if (text != null)
                in.write(text.getBytes(StandardCharsets.UTF_8));
        }
    }

    protected static int waitFor(Process p) throws IOException {
        try {
            return p.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrumpido");
        }
    }

    /** Splits an argument line on spaces, keeping "quoted text" and 'quoted text' together. */
    static List<String> splitArgs(String line) {
        List<String> result = new ArrayList<>();
        if (line == null)
            return result;
        StringBuilder cur = new StringBuilder();
        char quote = 0;
        boolean inArg = false;
        for (char c : line.toCharArray()) {
            if (quote != 0) {
                if (c == quote) quote = 0; else cur.append(c);
            } else if (c == '"' || c == '\'') {
                quote = c;
                inArg = true;
            } else if (Character.isWhitespace(c)) {
                if (inArg) { result.add(cur.toString()); cur.setLength(0); inArg = false; }
            } else {
                cur.append(c);
                inArg = true;
            }
        }
        if (inArg)
            result.add(cur.toString());
        return result;
    }

    /** The whole conversation as plain text, for agents that do not keep it themselves. */
    protected String transcript(String message) {
        StringBuilder sb = new StringBuilder();
        sb.append(PromptContext.systemPrompt(cfg)).append("\n");
        if (cfg.includeSpec)
            sb.append(PromptContext.specText(specFile.get())).append("\n");
        if (!history.isEmpty()) {
            sb.append("=== HISTORIAL DE CONVERSACIÓN ===\n");
            for (String[] m : history)
                sb.append("user".equals(m[0]) ? "Usuario" : "Asistente").append(": ").append(m[1]).append("\n\n");
            sb.append("=== FIN DEL HISTORIAL ===\n\n");
        }
        sb.append(message);
        return sb.toString();
    }

    // ── helpers for HTTP agents ──────────────────────────────────────────────

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15)).build();

    /** Posts a JSON body and calls onData with the payload of each "data:" line of the event stream. */
    protected void postStream(String url, Map<String, String> headers, Object body,
                              DataHandler onData) throws IOException {
        HttpRequest.Builder rb = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(Json.writeCompact(body), StandardCharsets.UTF_8));
        for (Map.Entry<String, String> h : headers.entrySet())
            rb.header(h.getKey(), h.getValue());
        HttpResponse<InputStream> resp;
        try {
            resp = HTTP.send(rb.build(), HttpResponse.BodyHandlers.ofInputStream());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrumpido");
        }
        stream = resp.body();
        if (cancelled)
            stream.close();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(resp.body(), StandardCharsets.UTF_8))) {
            if (resp.statusCode() != 200) {
                StringBuilder err = new StringBuilder();
                for (String line; (line = r.readLine()) != null; )
                    err.append(line).append('\n');
                String msg = Json.getString(safeParse(err.toString()), "error", "message");
                throw new IOException("HTTP " + resp.statusCode() + ": " + (msg != null ? msg : err.toString().trim()));
            }
            for (String line; (line = r.readLine()) != null; ) {
                if (!line.startsWith("data:"))
                    continue;
                String data = line.substring(5).trim();
                if (data.equals("[DONE]"))
                    break;
                if (!data.isEmpty() && !onData.handle(safeParse(data)))
                    break;
            }
        }
    }

    protected interface DataHandler {
        /** Returns false to stop reading. */
        boolean handle(Object event) throws IOException;
    }

    protected static Object safeParse(String json) {
        try {
            return Json.parse(json);
        } catch (RuntimeException e) {
            return null;
        }
    }

    protected static Map<String, Object> msg(String role, Object content) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("role", role);
        m.put("content", content);
        return m;
    }

    protected static String or(String value, String def) {
        return value == null || value.isBlank() ? def : value.trim();
    }

    // ── Claude Code CLI ──────────────────────────────────────────────────────

    /**
     * Claude Code in print mode with streamed JSON output. The conversation is kept
     * by Claude Code (--session-id, then --resume), so each message only sends the
     * new text, plus the specification when it has changed.
     */
    static class ClaudeCode extends AgentSession {

        private static String foundBinary;
        private String sessionId;
        private String sentSpec;
        /** The tools used in the last reply: {name, input}. */
        private final List<Object> toolUses = new ArrayList<>();
        /** Used instead when claude is not installed but ANTHROPIC_API_KEY is set (as the old Claude panel did). */
        private Anthropic fallback;

        ClaudeCode(AgentConfig cfg, Supplier<File> specFile) {
            super(cfg, specFile);
        }

        @Override
        public String describe() {
            if (binary() == null && fallback() != null)
                return tr("Claude Code not found: the Anthropic API is used (ANTHROPIC_API_KEY)") + " · "
                       + or(fallback.cfg.model, Anthropic.DEFAULT_MODEL);
            return "Claude Code" + (cfg.model.isBlank() ? "" : " · " + cfg.model)
                   + (cfg.effort.isBlank() ? "" : " · " + tr("effort") + " " + cfg.effort)
                   + (binary() == null ? " · " + tr("NOT FOUND (give the command in Configure)") : "");
        }

        @Override
        public void reset() {
            super.reset();
            sessionId = null;
            sentSpec = null;
            if (fallback != null)
                fallback.reset();
        }

        @Override
        public void cancel() {
            super.cancel();
            if (fallback != null)
                fallback.cancel();
        }

        @Override
        protected Map<String, Object> details() {
            Map<String, Object> m = new LinkedHashMap<>();
            if (binary() == null && fallback != null) {
                m.put("engine", AgentConfig.Type.ANTHROPIC.id);
                m.put("model", or(fallback.cfg.model, Anthropic.DEFAULT_MODEL));
                return m;
            }
            // the whole conversation, with the tool results, is kept by Claude Code in this session
            m.put("sessionId", sessionId);
            m.put("toolUses", new ArrayList<Object>(toolUses));
            return m;
        }

        @Override
        protected String doSend(String message, Consumer<String> out) throws IOException {
            toolUses.clear();
            if (binary() == null && fallback() != null)
                return fallback.send(message, out);
            try {
                return run(message, out);
            } catch (ResumeFailed e) {
                // the saved session is gone: start a new one
                sessionId = null;
                sentSpec = null;
                toolUses.clear();
                return run(message, out);
            }
        }

        private String run(String message, Consumer<String> out) throws IOException {
            String bin = binary();
            if (bin == null)
                throw new IOException("the claude program is not found; install Claude Code or give its path in Configure");
            boolean resume = sessionId != null;
            if (!resume)
                sessionId = UUID.randomUUID().toString();

            List<String> cmd = new ArrayList<>(List.of(bin, "-p", "--output-format", "stream-json",
                    "--include-partial-messages", "--verbose"));
            cmd.add(resume ? "--resume" : "--session-id");
            cmd.add(sessionId);
            if (!cfg.model.isBlank())  { cmd.add("--model");  cmd.add(cfg.model.trim()); }
            if (!cfg.effort.isBlank()) { cmd.add("--effort"); cmd.add(cfg.effort.trim()); }
            cmd.add("--tools");
            cmd.add(cfg.tools.trim());
            if (cfg.strictMcp)
                cmd.add("--strict-mcp-config");
            cmd.add("--append-system-prompt");
            cmd.add(PromptContext.systemPrompt(cfg));
            cmd.addAll(splitArgs(cfg.args));

            String prompt = message;
            String spec = PromptContext.specFingerprint(specFile.get());
            if (cfg.includeSpec && !spec.equals(sentSpec))
                prompt = PromptContext.specText(specFile.get()) + "\n" + message;

            Process p = start(cmd);
            writeStdin(p, prompt);

            StringBuilder reply = new StringBuilder();
            StringBuilder other = new StringBuilder();
            String result = null;
            boolean error = false;
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                for (String line; (line = r.readLine()) != null; ) {
                    Object ev = line.startsWith("{") ? safeParse(line) : null;
                    if (ev == null) {
                        other.append(line).append('\n');
                        continue;
                    }
                    String type = Json.getString(ev, "type");
                    if ("stream_event".equals(type)) {
                        String evType = Json.getString(ev, "event", "type");
                        if ("content_block_delta".equals(evType)
                                && "text_delta".equals(Json.getString(ev, "event", "delta", "type"))) {
                            String text = Json.getString(ev, "event", "delta", "text");
                            if (text != null) { reply.append(text); out.accept(text); }
                        } else if ("content_block_start".equals(evType)
                                && "tool_use".equals(Json.getString(ev, "event", "content_block", "type"))) {
                            String tool = "\n[" + Json.getString(ev, "event", "content_block", "name") + "]\n";
                            reply.append(tool);
                            out.accept(tool);
                        }
                    } else if ("assistant".equals(type)) {
                        // the complete message: the tools used, with their input
                        Object content = Json.get(ev, "message", "content");
                        if (content instanceof List)
                            for (Object block : (List<?>) content)
                                if ("tool_use".equals(Json.getString(block, "type"))) {
                                    Map<String, Object> use = new LinkedHashMap<>();
                                    use.put("name", Json.getString(block, "name"));
                                    use.put("input", Json.get(block, "input"));
                                    toolUses.add(use);
                                }
                    } else if ("result".equals(type)) {
                        result = Json.getString(ev, "result");
                        error = Boolean.TRUE.equals(Json.get(ev, "is_error"));
                    }
                }
            }
            int code = waitFor(p);
            if (isCancelled())
                throw new IOException("detenido");
            if (code != 0 || error) {
                String detail = (result != null ? result : other.toString()).trim();
                if (resume && reply.length() == 0 && detail.toLowerCase().contains("conversation"))
                    throw new ResumeFailed();
                if (!resume)
                    sessionId = null;
                throw new IOException("Claude Code ended with code " + code + (detail.isEmpty() ? "" : ": " + detail));
            }
            sentSpec = spec;
            return reply.length() > 0 ? reply.toString() : (result != null ? result : "");
        }

        /** The Anthropic API session that replaces Claude Code when it is missing, or null. */
        private Anthropic fallback() {
            if (fallback == null) {
                String key = System.getenv("ANTHROPIC_API_KEY");
                if (key == null || key.isBlank())
                    return null;
                AgentConfig api = cfg.copy();
                api.type = AgentConfig.Type.ANTHROPIC;
                api.apiKey = "";
                api.apiKeyEnv = "ANTHROPIC_API_KEY";
                api.url = "";
                // Claude Code aliases (sonnet, opus...) are not API model names
                api.model = cfg.model.startsWith("claude-") ? cfg.model : "";
                api.keepHistory = false; // recorded by this session
                fallback = new Anthropic(api, specFile);
            }
            return fallback;
        }

        private String binary() {
            if (!cfg.command.isBlank())
                return cfg.command.trim();
            synchronized (ClaudeCode.class) {
                if (foundBinary == null)
                    foundBinary = ClaudeBinary.find();
                return foundBinary;
            }
        }

        private static class ResumeFailed extends IOException {
            private static final long serialVersionUID = 1L;
        }
    }

    // ── any command-line agent ───────────────────────────────────────────────

    /**
     * Runs a program for every message. The prompt (context, history and message)
     * replaces {prompt} in the arguments or, if there is none, goes to its stdin.
     * Its output is shown as it is printed.
     */
    static class Cli extends AgentSession {

        Cli(AgentConfig cfg, Supplier<File> specFile) {
            super(cfg, specFile);
        }

        @Override
        public String describe() {
            return "Orden: " + (cfg.command.isBlank() ? "(sin definir)" : cfg.command) + " " + cfg.args;
        }

        @Override
        protected String doSend(String message, Consumer<String> out) throws IOException {
            if (cfg.command.isBlank())
                throw new IOException("give in Configure the program that is run");
            String prompt = transcript(message);
            List<String> cmd = new ArrayList<>();
            cmd.add(cfg.command.trim());
            boolean inArgs = false;
            for (String a : splitArgs(cfg.args)) {
                if (a.contains("{prompt}")) {
                    a = a.replace("{prompt}", prompt);
                    inArgs = true;
                }
                cmd.add(a);
            }
            Process p = start(cmd);
            writeStdin(p, inArgs ? null : prompt);
            StringBuilder reply = new StringBuilder();
            try (Reader r = new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8)) {
                char[] buf = new char[512];
                for (int n; (n = r.read(buf)) > 0; ) {
                    String text = new String(buf, 0, n);
                    reply.append(text);
                    out.accept(text);
                }
            }
            int code = waitFor(p);
            if (isCancelled())
                throw new IOException("detenido");
            if (code != 0)
                throw new IOException(cfg.command + " ended with code " + code);
            return reply.toString().trim();
        }
    }

    // ── Anthropic Messages API ───────────────────────────────────────────────

    static class Anthropic extends AgentSession {

        static final String DEFAULT_MODEL = "claude-sonnet-5";

        Anthropic(AgentConfig cfg, Supplier<File> specFile) {
            super(cfg, specFile);
        }

        @Override
        public String describe() {
            return tr("Anthropic API") + " · " + or(cfg.model, DEFAULT_MODEL)
                   + (cfg.resolveApiKey().isEmpty() ? " · " + tr("NO API KEY") : "");
        }

        @Override
        protected String doSend(String message, Consumer<String> out) throws IOException {
            String key = cfg.resolveApiKey();
            if (key.isEmpty())
                throw new IOException("the API key is missing (give the key or its environment variable in Configure)");
            String system = PromptContext.systemPrompt(cfg)
                            + (cfg.includeSpec ? "\n" + PromptContext.specText(specFile.get()) : "");
            Map<String, Object> sys = new LinkedHashMap<>();
            sys.put("type", "text");
            sys.put("text", system);
            sys.put("cache_control", Map.of("type", "ephemeral"));
            List<Object> messages = new ArrayList<>();
            for (String[] m : history)
                messages.add(msg(m[0], m[1]));
            messages.add(msg("user", message));
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", or(cfg.model, DEFAULT_MODEL));
            body.put("max_tokens", (long) cfg.maxTokens);
            body.put("stream", Boolean.TRUE);
            body.put("system", List.of(sys));
            body.put("messages", messages);

            Map<String, String> headers = new LinkedHashMap<>();
            headers.put("x-api-key", key);
            headers.put("anthropic-version", "2023-06-01");
            StringBuilder reply = new StringBuilder();
            postStream(or(cfg.url, AgentConfig.DEFAULT_ANTHROPIC_URL), headers, body, ev -> {
                String type = Json.getString(ev, "type");
                if ("content_block_delta".equals(type) && "text_delta".equals(Json.getString(ev, "delta", "type"))) {
                    String text = Json.getString(ev, "delta", "text");
                    if (text != null) { reply.append(text); out.accept(text); }
                } else if ("error".equals(type)) {
                    throw new IOException(String.valueOf(Json.getString(ev, "error", "message")));
                }
                return !"message_stop".equals(type);
            });
            return reply.toString();
        }
    }

    // ── OpenAI-compatible chat completions (OpenAI, Ollama, LM Studio...) ───

    static class OpenAI extends AgentSession {

        OpenAI(AgentConfig cfg, Supplier<File> specFile) {
            super(cfg, specFile);
        }

        @Override
        public String describe() {
            return tr("OpenAI-compatible API") + " · " + or(cfg.model, tr("(no model)")) + " · "
                   + or(cfg.url, AgentConfig.DEFAULT_OPENAI_URL);
        }

        @Override
        protected String doSend(String message, Consumer<String> out) throws IOException {
            if (cfg.model.isBlank())
                throw new IOException("give the model in Configure");
            String system = PromptContext.systemPrompt(cfg)
                            + (cfg.includeSpec ? "\n" + PromptContext.specText(specFile.get()) : "");
            List<Object> messages = new ArrayList<>();
            messages.add(msg("system", system));
            for (String[] m : history)
                messages.add(msg(m[0], m[1]));
            messages.add(msg("user", message));
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", cfg.model.trim());
            body.put("stream", Boolean.TRUE);
            body.put("messages", messages);

            Map<String, String> headers = new LinkedHashMap<>();
            String key = cfg.resolveApiKey();
            if (!key.isEmpty())
                headers.put("Authorization", "Bearer " + key); // local servers (Ollama...) need none
            StringBuilder reply = new StringBuilder();
            postStream(or(cfg.url, AgentConfig.DEFAULT_OPENAI_URL), headers, body, ev -> {
                if (Json.get(ev, "error") != null)
                    throw new IOException(String.valueOf(Json.getString(ev, "error", "message")));
                String text = Json.getString(ev, "choices", 0, "delta", "content");
                if (text != null) { reply.append(text); out.accept(text); }
                return true;
            });
            return reply.toString();
        }
    }
}
