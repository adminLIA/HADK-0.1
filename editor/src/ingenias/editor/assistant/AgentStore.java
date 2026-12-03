/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.assistant;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The agents of the current user in this installation, stored in
 * editor/config/users/&lt;user&gt;/agents.json. The first time, the file is created
 * from the installation defaults (editor/config/agents-default.json, which the
 * person who deploys the IDK can edit) or, without them, with one Claude Code
 * agent. It is only readable by its owner, since it may hold API keys.
 */
public final class AgentStore {

    private static final List<Runnable> listeners = new ArrayList<>();
    private static List<AgentConfig> agents;

    private AgentStore() {}

    /** Agents that every new user of this installation starts with. */
    public static File defaultsFile() {
        return new File("config", "agents-default.json").getAbsoluteFile();
    }

    /** editor/config/users/&lt;user&gt;/agents.json (the editor runs from the editor folder). */
    public static File file() {
        String user = System.getProperty("user.name", "user").replaceAll("[^A-Za-z0-9._-]", "_");
        return new File("config" + File.separator + "users" + File.separator + user, "agents.json")
               .getAbsoluteFile();
    }

    public static synchronized List<AgentConfig> getAgents() {
        if (agents == null)
            agents = load();
        List<AgentConfig> copy = new ArrayList<>();
        for (AgentConfig a : agents)
            copy.add(a.copy());
        return copy;
    }

    public static synchronized AgentConfig find(String id) {
        for (AgentConfig a : getAgents())
            if (a.id.equals(id))
                return a;
        return null;
    }

    /** Replaces the agents, saves them and notifies the listeners (the agent tabs). */
    public static void setAgents(List<AgentConfig> newAgents) throws IOException {
        synchronized (AgentStore.class) {
            List<AgentConfig> copy = new ArrayList<>();
            for (AgentConfig a : newAgents)
                copy.add(a.copy());
            save(copy);
            agents = copy;
        }
        for (Runnable l : new ArrayList<>(listeners))
            l.run();
    }

    public static synchronized void addListener(Runnable listener) {
        listeners.add(listener);
    }

    /**
     * The agents of the installation defaults (with new ids): those a new user
     * starts with, and that a user can add later from the agent manager.
     */
    public static List<AgentConfig> defaults() {
        List<AgentConfig> result = new ArrayList<>();
        if (defaultsFile().exists())
            result.addAll(read(defaultsFile()));
        if (result.isEmpty())
            result.add(AgentConfig.defaultClaudeCode());
        for (AgentConfig a : result)
            a.id = java.util.UUID.randomUUID().toString();
        return result;
    }

    /**
     * The agents of the user without creating anything: those of their file,
     * else the defaults of the installation, else none (a generator run from
     * the command line in a project folder, where there is no configuration).
     */
    public static synchronized List<AgentConfig> peekAgents() {
        if (agents != null)
            return getAgents();
        if (file().exists())
            return read(file());
        return defaultsFile().exists() ? defaults() : new ArrayList<>();
    }

    private static List<AgentConfig> load() {
        File f = file();
        List<AgentConfig> result = new ArrayList<>();
        if (!f.exists()) {
            result.addAll(defaults());
            try {
                save(result);
            } catch (IOException e) {
                ingenias.editor.Log.getInstance().logWARNING("Could not create " + f + ": " + e.getMessage());
            }
            return result;
        }
        result.addAll(read(f));
        return result;
    }

    private static List<AgentConfig> read(File f) {
        List<AgentConfig> result = new ArrayList<>();
        try {
            Object root = Json.parse(Files.readString(f.toPath(), StandardCharsets.UTF_8));
            Object list = Json.get(root, "agents");
            if (list instanceof List)
                for (Object o : (List<?>) list)
                    if (o instanceof Map)
                        result.add(AgentConfig.fromMap((Map<?, ?>) o));
        } catch (Exception e) {
            ingenias.editor.Log.getInstance().logERROR("Could not read the agents of " + f + ": " + e.getMessage());
        }
        return result;
    }

    private static void save(List<AgentConfig> list) throws IOException {
        File f = file();
        File dir = f.getParentFile();
        if (!dir.exists() && !dir.mkdirs())
            throw new IOException("cannot create " + dir);
        ownerOnly(dir, "rwx------");
        List<Object> items = new ArrayList<>();
        for (AgentConfig a : list)
            items.add(a.toMap());
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("agents", items);
        Files.writeString(f.toPath(), Json.write(root) + "\n", StandardCharsets.UTF_8);
        ownerOnly(f, "rw-------");
    }

    private static void ownerOnly(File f, String perms) {
        try {
            Files.setPosixFilePermissions(f.toPath(), PosixFilePermissions.fromString(perms));
        } catch (UnsupportedOperationException | IOException e) {
            // not a POSIX file system (Windows): the folder permissions apply
        }
    }
}
