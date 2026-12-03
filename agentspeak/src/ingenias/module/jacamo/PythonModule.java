/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.jacamo;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What the generator and the synchronizers need from a Python module of a
 * JaCaMo project: its top-level functions (name and parameters) and the
 * observable properties it updates with jacamo_api.update("name", ...).
 */
public class PythonModule {

    /** A top-level function: def name(params). */
    public record Function(String name, List<JavaClassInfo.Param> params) {}

    private static final Pattern DEF = Pattern.compile("^(?:async\\s+)?def\\s+([A-Za-z_]\\w*)\\s*\\(", Pattern.MULTILINE);
    private static final Pattern UPDATE = Pattern.compile("\\bupdate\\s*\\(\\s*[\"']([^\"']+)[\"']\\s*((?:,[^)]*)?)\\)");

    public final File file;
    public final List<Function> functions = new ArrayList<>();
    public final List<JavaClassInfo.ObsProperty> properties = new ArrayList<>();

    private PythonModule(File file) {
        this.file = file;
    }

    public static PythonModule parse(File file) throws IOException {
        return parse(file, Files.readString(file.toPath(), StandardCharsets.UTF_8));
    }

    static PythonModule parse(File file, String text) {
        PythonModule m = new PythonModule(file);
        Matcher d = DEF.matcher(text);
        while (d.find()) {
            String params = parenthesised(text, d.end());
            List<JavaClassInfo.Param> ps = new ArrayList<>();
            for (String p : splitTopLevel(params)) {
                String s = p.trim();
                if (s.isEmpty() || s.startsWith("*") || s.equals("/"))
                    continue; // *args, **kwargs, keyword-only and positional-only marks
                String name = s.replaceAll("[:=].*$", "").trim();
                String type = s.contains(":") ? s.substring(s.indexOf(':') + 1).replaceAll("=.*$", "").trim() : "";
                ps.add(new JavaClassInfo.Param(type, name));
            }
            m.functions.add(new Function(d.group(1), ps));
        }
        Matcher u = UPDATE.matcher(text);
        while (u.find()) {
            String name = u.group(1);
            List<String> values = new ArrayList<>();
            String rest = u.group(2).trim();
            if (rest.startsWith(","))
                for (String v : splitTopLevel(rest.substring(1)))
                    if (!v.isBlank())
                        values.add(v.trim());
            if (m.properties.stream().noneMatch(p -> p.name().equals(name)))
                m.properties.add(new JavaClassInfo.ObsProperty(name, values));
        }
        return m;
    }

    public Function function(String name) {
        for (Function f : functions)
            if (f.name().equals(name))
                return f;
        return null;
    }

    /** The text between the parenthesis that starts at pos and its closing one. */
    private static String parenthesised(String text, int pos) {
        int depth = 1;
        int i = pos;
        while (i < text.length() && depth > 0) {
            char c = text.charAt(i);
            if (c == '(' || c == '[' || c == '{') depth++;
            if (c == ')' || c == ']' || c == '}') depth--;
            i++;
        }
        return text.substring(pos, Math.max(pos, i - 1));
    }

    /** Splits by the commas that are not inside brackets. */
    private static List<String> splitTopLevel(String s) {
        List<String> parts = new ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(' || c == '[' || c == '{') depth++;
            else if (c == ')' || c == ']' || c == '}') depth--;
            else if (c == ',' && depth == 0) {
                parts.add(s.substring(start, i));
                start = i + 1;
            }
        }
        parts.add(s.substring(start));
        return parts;
    }
}
