// Copied by HADK into every JaCaMo project with a harness, and rewritten every
// time the code is generated: do not edit it.
package harness;

import jason.asSyntax.Term;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An engine without a language model, for classes and tests: it follows the
 * script of the commission, src/resources/harness/emulator/&lt;commission&gt;.txt
 * (generated once, yours to change):
 *
 *   tool &lt;operation&gt; &lt;argument&gt;, &lt;argument&gt;    calls a tool, through the gate
 *   outcome &lt;field&gt;=&lt;value&gt;; &lt;field&gt;=&lt;value&gt;  the outcome it gives
 *   fail &lt;reason&gt;                               the commission fails
 *
 * A value $last is the result of the last tool it called.
 *
 * Without a script, it gives an outcome whose fields are "emulated".
 */
final class EmulatorEngine implements Engine {

    @Override
    public String name() {
        return "emulator";
    }

    @Override
    public Term run(Work w) throws Exception {
        List<String> script = script(w.commission.id);
        Map<String, Object> outcome = new LinkedHashMap<>();
        String last = "";
        for (String[] f : w.fields())
            outcome.put(f[0], "emulated");
        for (String line : script) {
            String l = line.trim();
            if (l.isEmpty() || l.startsWith("#"))
                continue;
            String[] p = l.split("\\s+", 2);
            String rest = p.length > 1 ? p[1].trim() : "";
            switch (p[0]) {
                case "tool" -> {
                    String[] t = rest.split("\\s+", 2);
                    List<Object> args = new ArrayList<>();
                    if (t.length > 1)
                        for (String a : t[1].split(","))
                            args.add(a.trim().equals("$last") ? last : value(a.trim()));
                    last = w.gate.tool(w, t[0], args);
                }
                case "outcome" -> {
                    for (String kv : rest.split(";")) {
                        String[] e = kv.split("=", 2);
                        if (e.length == 2)
                            outcome.put(e[0].trim(), e[1].trim().equals("$last") ? last : unquote(e[1].trim()));
                    }
                }
                case "fail" -> throw new IllegalStateException(rest.isEmpty() ? "the emulator failed" : rest);
                default -> w.gate.log("emulator of " + w.commission.id + ": line not understood: " + l);
            }
        }
        return Outcomes.outcome(w, outcome);
    }

    private static List<String> script(String commission) throws Exception {
        List<String> lines = new ArrayList<>();
        InputStream in = EmulatorEngine.class.getClassLoader()
                         .getResourceAsStream("harness/emulator/" + commission + ".txt");
        if (in == null)
            return lines;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String l;
            while ((l = r.readLine()) != null)
                lines.add(l);
        }
        return lines;
    }

    private static Object value(String s) {
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return unquote(s);
        }
    }

    private static String unquote(String s) {
        return s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"") ? s.substring(1, s.length() - 1) : s;
    }
}
