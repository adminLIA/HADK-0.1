/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.assistant;

import static ingenias.editor.i18n.Translator.tr;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * One AI agent configured by the user. Each one gets its own tab in the editor.
 * Which fields apply depends on the type.
 */
public class AgentConfig {

    public enum Type {
        CLAUDE_CODE("claude-code", "Claude Code (CLI)"),
        CLI("cli", "Command-line agent"),
        ANTHROPIC("anthropic", "Anthropic API"),
        OPENAI("openai", "OpenAI-compatible API");

        public final String id;
        public final String label;

        Type(String id, String label) {
            this.id = id;
            this.label = label;
        }

        static Type of(String id) {
            for (Type t : values())
                if (t.id.equalsIgnoreCase(id))
                    return t;
            return CLI;
        }

        @Override
        public String toString() {
            return tr(label);
        }
    }

    /**
     * What the agent is told the user works with (its system prompt): the
     * active profile of the editor (AUTO), or always the same one.
     */
    public enum Context {
        AUTO("", "Automatic (the active profile)"),
        INGENIAS("ingenias", "INGENIAS (all the elements)"),
        IAF("iaf", "IAF (Java/JADE)"),
        AGENTSPEAK("agentspeak", "AgentSpeak (Jason/JaCaMo)");

        public final String id;
        public final String label;

        Context(String id, String label) {
            this.id = id;
            this.label = label;
        }

        static Context of(String id) {
            for (Context c : values())
                if (c.id.equalsIgnoreCase(id == null ? "" : id.trim()))
                    return c;
            return AUTO;
        }

        /** The context of AUTO: that of the active profile. */
        public Context resolve() {
            if (this != AUTO)
                return this;
            if (ingenias.editor.ProfileManager.isActive(ingenias.editor.ProfileManager.PROFILE_AGENTSPEAK))
                return AGENTSPEAK;
            if (ingenias.editor.ProfileManager.isActive(ingenias.editor.ProfileManager.PROFILE_IAF))
                return IAF;
            return INGENIAS;
        }

        @Override
        public String toString() {
            return tr(label);
        }
    }

    public static final String DEFAULT_ANTHROPIC_URL = "https://api.anthropic.com/v1/messages";
    public static final String DEFAULT_OPENAI_URL    = "https://api.openai.com/v1/chat/completions";

    public String  id = UUID.randomUUID().toString();
    public String  name = "";
    public Type    type = Type.CLAUDE_CODE;
    /** CLI types: program to run (claude-code: empty = search for the claude binary). */
    public String  command = "";
    /** CLI types: extra arguments; for "cli", {prompt} is replaced by the prompt (otherwise it goes to stdin). */
    public String  args = "";
    /** CLI types: working directory; empty = folder of the project of the open specification. */
    public String  workingDir = "";
    public String  model = "";
    /** claude-code: low, medium, high, xhigh or max; empty = account default. */
    public String  effort = "";
    /** claude-code: tools the agent may use ("" none, "default" all, or names such as Read,Grep). */
    public String  tools = "";
    /** claude-code: only load the MCP servers of the editor (none), which makes it start faster. */
    public boolean strictMcp = true;
    /** API types: endpoint URL; empty = the provider's default. */
    public String  url = "";
    /** API types: key written in the file. Prefer apiKeyEnv. */
    public String  apiKey = "";
    /** API types: environment variable that holds the key. */
    public String  apiKeyEnv = "";
    public int     maxTokens = 8192;
    /** Extra instructions added to the INGENIAS system prompt. */
    public String  instructions = "";
    /** Send the open specification (XML) as context. */
    public boolean includeSpec = true;
    /** What the user works with, for the system prompt. */
    public Context context = Context.AUTO;
    /** Keep the conversation, and the history of the project, in its folder history/ (see ProjectHistory). */
    public boolean keepHistory = true;
    /** With keepHistory, also a git repository in the project with a commit for each event. */
    public boolean gitHistory = false;

    public static AgentConfig defaultClaudeCode() {
        AgentConfig a = new AgentConfig();
        a.name = "Claude";
        a.type = Type.CLAUDE_CODE;
        a.model = "sonnet";
        a.effort = "low";
        a.tools = "Read,Glob,Grep";
        return a;
    }

    public AgentConfig copy() {
        return fromMap(toMap());
    }

    /** The API key: from the environment variable if set, otherwise the one in the file. */
    public String resolveApiKey() {
        if (apiKeyEnv != null && !apiKeyEnv.isBlank()) {
            String v = System.getenv(apiKeyEnv.trim());
            if (v != null && !v.isBlank())
                return v.trim();
        }
        return apiKey == null ? "" : apiKey.trim();
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("name", name);
        m.put("type", type.id);
        m.put("command", command);
        m.put("args", args);
        m.put("workingDir", workingDir);
        m.put("model", model);
        m.put("effort", effort);
        m.put("tools", tools);
        m.put("strictMcp", strictMcp);
        m.put("url", url);
        m.put("apiKey", apiKey);
        m.put("apiKeyEnv", apiKeyEnv);
        m.put("maxTokens", (long) maxTokens);
        m.put("instructions", instructions);
        m.put("includeSpec", includeSpec);
        m.put("context", context.id);
        m.put("keepHistory", keepHistory);
        m.put("gitHistory", gitHistory);
        return m;
    }

    public static AgentConfig fromMap(Map<?, ?> m) {
        AgentConfig a = new AgentConfig();
        a.id           = str(m, "id", a.id);
        a.name         = str(m, "name", "");
        a.type         = Type.of(str(m, "type", Type.CLI.id));
        a.command      = str(m, "command", "");
        a.args         = str(m, "args", "");
        a.workingDir   = str(m, "workingDir", "");
        a.model        = str(m, "model", "");
        a.effort       = str(m, "effort", "");
        a.tools        = str(m, "tools", "");
        a.strictMcp    = bool(m, "strictMcp", true);
        a.url          = str(m, "url", "");
        a.apiKey       = str(m, "apiKey", "");
        a.apiKeyEnv    = str(m, "apiKeyEnv", "");
        a.maxTokens    = m.get("maxTokens") instanceof Number ? ((Number) m.get("maxTokens")).intValue() : 8192;
        a.instructions = str(m, "instructions", "");
        a.includeSpec  = bool(m, "includeSpec", true);
        a.context      = Context.of(str(m, "context", ""));
        a.keepHistory  = bool(m, "keepHistory", true);
        a.gitHistory   = bool(m, "gitHistory", false);
        if (a.name.isBlank())
            a.name = a.type.label;
        return a;
    }

    private static String str(Map<?, ?> m, String key, String def) {
        Object v = m.get(key);
        return v == null ? def : v.toString();
    }

    private static boolean bool(Map<?, ?> m, String key, boolean def) {
        Object v = m.get(key);
        return v instanceof Boolean ? (Boolean) v : def;
    }

    @Override
    public String toString() {
        return name + "  [" + type + (context == Context.AUTO ? "" : " · " + context) + "]";
    }
}
