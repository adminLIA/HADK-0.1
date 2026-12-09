// Copied by HADK into every JaCaMo project with a harness (agentic
// intelligences governed by its agents), and rewritten every time the code is
// generated: do not edit it.
package harness;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * The description of a commission, an intelligence or a remote MCP server that
 * the generator writes in
 * src/resources/harness/{commissions,capabilities,mcp}/&lt;id&gt;.properties from
 * the model.
 */
final class Config {

    final String id;
    private final Properties p;

    private Config(String id, Properties p) {
        this.id = id;
        this.p = p;
    }

    static Config commission(String id) {
        return load("commissions", id);
    }

    static Config capability(String id) {
        return load("capabilities", id);
    }

    /** A remote MCP server: the environment of another node. */
    static Config mcp(String id) {
        return load("mcp", id);
    }

    private static Config load(String kind, String id) {
        String path = "harness/" + kind + "/" + id + ".properties";
        Properties p = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null)
                throw new IllegalStateException("There is no " + path + " in the resources of the project: generate "
                                                + "the code of the specification again");
            p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path + ": " + e.getMessage(), e);
        }
        return new Config(id, p);
    }

    String get(String key) {
        String v = p.getProperty(key);
        return v == null ? "" : v.trim();
    }

    String get(String key, String def) {
        String v = get(key);
        return v.isEmpty() ? def : v;
    }

    long number(String key, long def) {
        try {
            return (long) Double.parseDouble(get(key));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    double decimal(String key, double def) {
        try {
            return Double.parseDouble(get(key));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    /** A list separated by commas. */
    List<String> list(String key) {
        List<String> result = new ArrayList<>();
        for (String s : get(key).split(","))
            if (!s.isBlank())
                result.add(s.trim());
        return result;
    }
}
