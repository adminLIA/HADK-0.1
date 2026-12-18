/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic

    This file is part of INGENIAS IDE, a support tool for the INGENIAS
    methodology, availabe at http://grasia.fdi.ucm.es/ingenias or
    http://ingenias.sourceforge.net

    INGENIAS IDE is free software; you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation; either version 2 of the License, or
    (at your option) any later version.

    INGENIAS IDE is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with INGENIAS IDE; if not, write to the Free Software
    Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
*/

package ingenias.editor.i18n;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Translates the English texts of the tool into Spanish with the dictionary
 * i18n/es.txt (editor/i18n/es.txt in the sources). Each line of the
 * dictionary has an English text and its Spanish one, separated by a tab. In
 * the English text {} (or %s, %d) stands for any part (a name, a number...);
 * in the Spanish one {1}, {2}... are those parts, in the order of the English
 * text. A text that is not in the dictionary is left as it is.
 *
 * <pre>
 * Insert {}                         Insertar {1}
 * Refining {} "{}" into {}          Refinando {1} «{2}» en {3}
 * </pre>
 *
 * The lines after "# [fragments]" are pieces of messages that the code puts in
 * their parts ("adds", "removes"): they are translated only there, never as a
 * text by themselves. editor/i18n/check_i18n.py checks that every text of the
 * sources is in it.
 */
public final class Translator {

    private static final String RESOURCE = "i18n/es.txt";
    private static final Pattern HOLE = Pattern.compile("\\{\\}|%(?:\\d+\\$)?[sd]");
    private static final Pattern PART = Pattern.compile("\\{(\\d+)\\}");
    private static final Pattern SUFFIX = Pattern.compile("(\\s*(?::|\\.\\.\\.|\u2026|\\.)\\s*)$");

    private static final class Template {
        final Pattern pattern;
        final String spanish;
        final String longest;   // the longest literal part: a quick test before the pattern

        Template(Pattern pattern, String spanish, String longest) {
            this.pattern = pattern;
            this.spanish = spanish;
            this.longest = longest;
        }
    }

    private static Map<String, String> exact;
    private static Map<String, String> lower;
    private static Map<String, String> fragments;
    private static List<Template> templates;

    private Translator() {
    }

    /** The text in the language chosen: the Spanish one if Spanish is chosen and it is in the dictionary. */
    public static String tr(String text) {
        if (text == null || !Language.spanish())
            return text;
        String t = spanish(text);
        return t != null ? t : text;
    }

    /** The Spanish text of an English one, or null if the dictionary does not have it. */
    public static synchronized String spanish(String text) {
        if (text == null || text.isEmpty())
            return null;
        load();
        String r = whole(text);
        if (r != null)
            return r;
        // the surrounding spaces, an HTML wrapper or a final colon or ellipsis are kept
        int a = 0, b = text.length();
        while (a < b && Character.isWhitespace(text.charAt(a)))
            a++;
        while (b > a && Character.isWhitespace(text.charAt(b - 1)))
            b--;
        String core = text.substring(a, b);
        String pre = text.substring(0, a), post = text.substring(b);
        if (core.regionMatches(true, 0, "<html>", 0, 6) && core.regionMatches(true, core.length() - 7, "</html>", 0, 7)
            && core.length() > 13) {
            r = spanish(core.substring(6, core.length() - 7));
            return r == null ? null : pre + core.substring(0, 6) + r + core.substring(core.length() - 7) + post;
        }
        if (!core.equals(text)) {
            r = whole(core);
            if (r != null)
                return pre + r + post;
        }
        Matcher end = Pattern.compile("(\\s*(?::|\\.\\.\\.|…|\\.)\\s*)$").matcher(core);
        if (end.find() && end.start() > 0) {
            r = whole(core.substring(0, end.start()));
            if (r != null)
                return pre + r + end.group(1) + post;
        }
        return null;
    }

    private static String whole(String text) {
        String r = exact.get(text);
        if (r != null)
            return r;
        // A LABEL IN CAPITALS
        if (text.equals(text.toUpperCase(Locale.ROOT)) && !text.equals(text.toLowerCase(Locale.ROOT))) {
            r = lower.get(text.toLowerCase(Locale.ROOT));
            if (r != null)
                return r.toUpperCase(new Locale("es"));
        }
        // "Edit…", "Project folder:": the text without its final colon or ellipsis, before any template
        Matcher end = SUFFIX.matcher(text);
        if (end.find() && end.start() > 0) {
            r = exact.get(text.substring(0, end.start()));
            if (r != null)
                return r + end.group(1);
        }
        for (Template t : templates) {
            if (!text.contains(t.longest))
                continue;
            Matcher m = t.pattern.matcher(text);
            if (m.matches())
                return fill(t.spanish, m);
        }
        return null;
    }

    private static String fill(String spanish, Matcher m) {
        StringBuilder sb = new StringBuilder();
        Matcher p = PART.matcher(spanish);
        int last = 0;
        while (p.find()) {
            sb.append(spanish, last, p.start());
            int k = Integer.parseInt(p.group(1));
            String part = k <= m.groupCount() ? m.group(k) : "";
            // a part that is a sentence (an error message...) or a fragment is translated too; a name is not
            String core = part.trim();
            String t = fragments.get(core);
            if (t != null) {
                int at = part.indexOf(core);
                t = part.substring(0, at) + t + part.substring(at + core.length());
            } else if (core.indexOf(' ') > 0) {
                t = spanish(part);
            }
            sb.append(t != null ? t : part);
            last = p.end();
        }
        return sb.append(spanish.substring(last)).toString();
    }

    private static void load() {
        if (exact != null)
            return;
        exact = new HashMap<>();
        lower = new HashMap<>();
        fragments = new HashMap<>();
        templates = new ArrayList<>();
        try (InputStream in = open()) {
            if (in == null) {
                System.err.println("Translator: " + RESOURCE + " not found, the tool is shown in English");
                return;
            }
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            boolean fragment = false;
            while ((line = r.readLine()) != null) {
                if (line.startsWith("# [fragments]"))
                    fragment = true;
                if (line.isEmpty() || line.startsWith("#"))
                    continue;
                int tab = line.indexOf('\t');
                if (tab <= 0 || tab == line.length() - 1)
                    continue;
                String en = unescape(line.substring(0, tab));
                String es = unescape(line.substring(tab + 1));
                if (fragment) {
                    fragments.put(en, es);
                } else if (!HOLE.matcher(en).find()) {
                    exact.put(en, es);
                    lower.putIfAbsent(en.toLowerCase(Locale.ROOT), es);
                } else {
                    templates.add(template(en, es));
                }
            }
            // the most specific templates first: those with longer literal parts
            templates.sort((x, y) -> literalLength(y) - literalLength(x));
        } catch (Exception e) {
            System.err.println("Translator: cannot read " + RESOURCE + ": " + e);
        }
    }

    private static int literalLength(Template t) {
        return HOLE.matcher(t.pattern.pattern()).replaceAll("").length();
    }

    private static Template template(String en, String es) {
        StringBuilder re = new StringBuilder();
        Matcher h = HOLE.matcher(en);
        int last = 0, holes = 0;
        String longest = "";
        while (h.find()) {
            String lit = en.substring(last, h.start());
            if (lit.length() > longest.length())
                longest = lit;
            re.append(Pattern.quote(lit)).append("(.+?)");
            last = h.end();
            holes++;
        }
        String lit = en.substring(last);
        if (lit.length() > longest.length())
            longest = lit;
        re.append(Pattern.quote(lit));
        String regex = re.toString();
        if (lit.isEmpty() && holes > 0) // the last part takes the rest of the text
            regex = regex.substring(0, regex.length() - "(.+?)\\Q\\E".length()) + "(.+)";
        return new Template(Pattern.compile(regex.replace("\\Q\\E", ""), Pattern.DOTALL), es, longest);
    }

    private static String unescape(String s) {
        return s.replace("\\n", "\n").replace("\\t", "\t");
    }

    private static InputStream open() throws Exception {
        InputStream in = Translator.class.getClassLoader().getResourceAsStream(RESOURCE);
        if (in != null)
            return in;
        for (String f : new String[] {"i18n/es.txt", "editor/i18n/es.txt", "../editor/i18n/es.txt"})
            if (new File(f).isFile())
                return new FileInputStream(f);
        return null;
    }

    /** For a check: the number of texts and templates read. */
    public static synchronized String summary() {
        load();
        return exact.size() + " texts and " + templates.size() + " templates";
    }
}
