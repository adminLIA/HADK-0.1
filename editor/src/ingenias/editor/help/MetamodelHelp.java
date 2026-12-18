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

package ingenias.editor.help;

import ingenias.editor.ProfileManager;
import ingenias.editor.cell.NAryEdge;
import ingenias.editor.filters.DiagramFilter;
import ingenias.editor.filters.FilterManager;
import ingenias.editor.i18n.Language;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JComponent;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * The descriptions of the diagrams and modelling elements, in Spanish and in
 * English, read from help/metamodel-help.xml. To what that file says it
 * adds what the editor knows by itself: what a relationship connects, the
 * diagrams where an element appears and the profiles that use it.
 */
public final class MetamodelHelp {

    public static final String ES = "es";
    public static final String EN = "en";

    public enum Kind { DIAGRAM, ENTITY, RELATIONSHIP }

    public static final class Entry {
        public final String name;
        public final Kind kind;
        final String es;
        final String en;

        Entry(String name, Kind kind, String es, String en) {
            this.name = name;
            this.kind = kind;
            this.es = es;
            this.en = en;
        }

        public String text(String lang) {
            return ES.equals(lang) ? es : en;
        }

        /** How the element is reflected in the code, for each profile that generates it. */
        public final List<Example> examples = new ArrayList<>();
    }

    /** An example of the code generated from an element: profile, file, explanation and code. */
    public static final class Example {
        public final String profile;
        public final String file;
        final String es;
        final String en;
        public final String source;

        Example(String profile, String file, String es, String en, String source) {
            this.profile = profile;
            this.file = file;
            this.es = es;
            this.en = en;
            this.source = source;
        }

        public String text(String lang) {
            return ES.equals(lang) ? es : en;
        }
    }

    private static final String RESOURCE = "help/metamodel-help.xml";
    private static final String[] PROFILE_FILES = {"configs/default.xml", "configs/iafFilter.xml",
                                                   "configs/agentspeakFilter.xml"};
    private static final Pattern WORD = Pattern.compile("\\b[A-Z][A-Za-z_]+\\b");

    private static Map<String, Entry> entries;
    private static List<DiagramFilter> profiles;
    private static final Map<String, Set<String>> DIAGRAM_ENTITIES = new LinkedHashMap<>();
    private static final Map<String, Set<String>> DIAGRAM_RELATIONSHIPS = new LinkedHashMap<>();

    private MetamodelHelp() {
    }

    // ── data ────────────────────────────────────────────────────────────────

    public static synchronized Map<String, Entry> entries() {
        if (entries == null) {
            entries = new LinkedHashMap<>();
            try (InputStream in = open(RESOURCE)) {
                if (in == null) {
                    System.err.println("Help: " + RESOURCE + " not found");
                } else {
                    Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(in);
                    read(doc, "diagram", Kind.DIAGRAM);
                    read(doc, "entity", Kind.ENTITY);
                    read(doc, "relationship", Kind.RELATIONSHIP);
                }
            } catch (Exception e) {
                System.err.println("Help: cannot read " + RESOURCE + ": " + e);
            }
            for (Entry d : entries(Kind.DIAGRAM)) {
                DIAGRAM_ENTITIES.put(d.name, allowed(d.name, "getAllowedEntities"));
                DIAGRAM_RELATIONSHIPS.put(d.name, allowed(d.name, "getAllowedRelationships"));
            }
        }
        return entries;
    }

    public static Entry get(String name) {
        return name == null ? null : entries().get(name);
    }

    /** Whether an entity or relationship is in the palette of some diagram. */
    public static boolean inPalette(String name) {
        entries();
        for (Set<String> s : DIAGRAM_ENTITIES.values())
            if (s.contains(name))
                return true;
        for (Set<String> s : DIAGRAM_RELATIONSHIPS.values())
            if (s.contains(name))
                return true;
        return false;
    }

    public static List<Entry> entries(Kind kind) {
        List<Entry> l = new ArrayList<>();
        for (Entry e : entries().values())
            if (e.kind == kind)
                l.add(e);
        if (kind != Kind.DIAGRAM)
            l.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
        return l;
    }

    private static void read(Document doc, String tag, Kind kind) {
        NodeList l = doc.getElementsByTagName(tag);
        for (int i = 0; i < l.getLength(); i++) {
            Element e = (Element) l.item(i);
            Entry entry = new Entry(e.getAttribute("name"), kind, text(e, ES), text(e, EN));
            for (org.w3c.dom.Node n = e.getFirstChild(); n != null; n = n.getNextSibling())
                if (n instanceof Element && "example".equals(n.getNodeName())) {
                    Element x = (Element) n;
                    NodeList src = x.getElementsByTagName("source");
                    entry.examples.add(new Example(x.getAttribute("profile"), x.getAttribute("file"), text(x, ES),
                                                   text(x, EN), src.getLength() == 0 ? "" : code(src.item(0).getTextContent())));
                }
            entries.put(e.getAttribute("name"), entry);
        }
    }

    /** Code as it is written: without its first and last empty lines, with its indentation. */
    private static String code(String t) {
        String[] lines = t.split("\n", -1);
        int a = 0, b = lines.length;
        while (a < b && lines[a].isBlank())
            a++;
        while (b > a && lines[b - 1].isBlank())
            b--;
        return String.join("\n", java.util.Arrays.copyOfRange(lines, a, b));
    }

    /** Paragraphs separated by a blank line; a line break inside a paragraph is a space. */
    private static String text(Element e, String tag) {
        org.w3c.dom.Node child = null;
        for (org.w3c.dom.Node n = e.getFirstChild(); n != null && child == null; n = n.getNextSibling())
            if (n instanceof Element && tag.equals(n.getNodeName()))
                child = n;
        if (child == null)
            return "";
        StringBuilder sb = new StringBuilder();
        boolean newParagraph = false;
        for (String line : child.getTextContent().split("\n")) {
            String t = line.trim();
            if (t.isEmpty()) {
                newParagraph = sb.length() > 0;
                continue;
            }
            if (sb.length() > 0)
                sb.append(newParagraph ? "\n\n" : " ");
            sb.append(t);
            newParagraph = false;
        }
        return sb.toString();
    }

    private static InputStream open(String path) throws Exception {
        InputStream in = MetamodelHelp.class.getClassLoader().getResourceAsStream(path);
        if (in == null && new File(path).exists())
            in = new FileInputStream(path);
        return in;
    }

    @SuppressWarnings("unchecked")
    private static Set<String> allowed(String diagram, String method) {
        try {
            Method m = Class.forName("ingenias.editor.models." + diagram + "ModelJGraph").getMethod(method);
            return new TreeSet<>((Collection<String>) m.invoke(null));
        } catch (Exception e) {
            return new TreeSet<>();
        }
    }

    private static synchronized List<DiagramFilter> profiles() {
        if (profiles == null) {
            profiles = new ArrayList<>();
            for (String p : PROFILE_FILES) {
                try (InputStream in = open(p)) {
                    if (in != null)
                        profiles.add(FilterManager.obtainDiagramFilter(in));
                } catch (Exception e) {
                    System.err.println("Help: cannot read the profile " + p + ": " + e);
                }
            }
        }
        return profiles;
    }

    // ── language ────────────────────────────────────────────────────────────

    /** The language of the help: that of the tool (ingenias.editor.i18n.Language), English by default. */
    public static String language() {
        return Language.get();
    }

    /** Chooses the language of the tool, and so of the help. */
    public static void setLanguage(String lang) {
        Language.set(lang);
    }

    /** The buttons and menu entries whose tooltip describes an element, and keep it in the chosen language. */
    private static final Map<JComponent, Object[]> DESCRIBED = new WeakHashMap<>();

    static {
        Language.addListener(() -> {
            for (Map.Entry<JComponent, Object[]> d : new ArrayList<>(DESCRIBED.entrySet()))
                d.getKey().setToolTipText(tooltip((String) d.getValue()[0], (Boolean) d.getValue()[1]));
        });
    }

    /** The tooltip of c describes the element type in the chosen language, and follows its changes. */
    public static void describe(JComponent c, String type, boolean rightClick) {
        if (get(type) == null)
            return;
        c.setToolTipText(tooltip(type, rightClick));
        DESCRIBED.put(c, new Object[] {type, rightClick});
    }

    /**
     * A button, filled with the corporate blue of the IDK (IDKTheme.BLUE), that
     * opens the help of a type of element or diagram: "Help: Agent" ("Ayuda:
     * Agent"). Null if the help does not describe the type.
     */
    public static javax.swing.JButton helpButton(final String type) {
        if (type == null || get(type) == null)
            return null;
        final javax.swing.JButton b = new javax.swing.JButton(menuLabel(type));
        describe(b, type, false);
        String blue = String.format("#%06X", ingenias.editor.IDKTheme.BLUE.getRGB() & 0xFFFFFF);
        b.putClientProperty("FlatLaf.style", "background: " + blue + "; foreground: #FFFFFF; borderColor: " + blue
                            + "; hoverBackground: darken(" + blue + ",6%); pressedBackground: darken(" + blue + ",12%); "
                            + "focusedBackground: " + blue + "; hoverBorderColor: " + blue + "; focusedBorderColor: " + blue
                            + "; font: bold");
        if (!ingenias.editor.IDKTheme.isModern()) {
            b.setBackground(ingenias.editor.IDKTheme.BLUE);
            b.setForeground(java.awt.Color.WHITE);
            b.setOpaque(true);
        }
        b.setFocusable(false);
        b.addActionListener(e -> HelpBrowser.open(b, type));
        return b;
    }

    /** The type of the help of an element or of the properties of a diagram (AgentModelDataEntity: AgentModel). */
    public static String typeOf(ingenias.editor.entities.Entity e) {
        String t = e.getType();
        if (t != null && t.endsWith("DataEntity"))
            t = t.substring(0, t.length() - "DataEntity".length());
        return t;
    }

    /** The label of the menu entries that open the help of an element: "Help: Agent" ("Ayuda: Agent"). */
    public static String menuLabel(String type) {
        return "Help: " + type;
    }

    // ── short texts ─────────────────────────────────────────────────────────

    /** The first sentence of the description. */
    public static String summary(String name, String lang) {
        Entry e = get(name);
        if (e == null)
            return null;
        String t = e.text(lang);
        int p = t.indexOf("\n\n");
        if (p > 0)
            t = t.substring(0, p);
        // whole sentences, at least 80 characters ("Diagrama de agente (...). Describe...")
        Matcher m = Pattern.compile("\\.(\\s|$)").matcher(t);
        while (m.find())
            if (m.start() >= 80) {
                t = t.substring(0, m.start() + 1);
                break;
            }
        return t.length() > 240 ? t.substring(0, 237) + "..." : t;
    }

    /** A tooltip for a palette button (rightClick) or a menu entry: the name and the summary. */
    public static String tooltip(String name, boolean rightClick) {
        String s = summary(name, language());
        if (s == null)
            return name;
        return "<html><b>" + esc(name) + "</b><br><div style='width:320px'>" + esc(s) + "</div>"
               + (rightClick ? "<i>" + esc(label("rightHelp", language())) + "</i>" : "") + "</html>";
    }

    /** The name of a diagram in a language: "Diagrama de agente", "Agent diagram". */
    public static String title(String diagram, String lang) {
        Entry e = get(diagram);
        if (e == null || e.kind != Kind.DIAGRAM)
            return diagram;
        String t = e.text(lang);
        int end = t.length();
        for (String stop : new String[] {" (", ".", ":"}) {
            int i = t.indexOf(stop);
            if (i > 0 && i < end)
                end = i;
        }
        return t.substring(0, end);
    }

    static String label(String key, String lang) {
        boolean es = ES.equals(lang);
        switch (key) {
            case "diagram": return es ? "Diagrama" : "Diagram";
            case "entity": return es ? "Entidad" : "Entity";
            case "relationship": return es ? "Relación" : "Relationship";
            case "connects": return es ? "Qué conecta" : "What it connects";
            case "source": return es ? "Origen" : "Source";
            case "target": return es ? "Destino" : "Target";
            case "appears": return es ? "Aparece en los diagramas" : "It appears in the diagrams";
            case "profiles": return es ? "Perfiles que lo usan" : "Profiles that use it";
            case "noProfile": return es ? "ningún perfil" : "no profile";
            case "notActive": return es ? "El perfil activo, %s, no lo usa." : "The active profile, %s, does not use it.";
            case "entities": return es ? "Entidades" : "Entities";
            case "relationships": return es ? "Relaciones" : "Relationships";
            case "notInProfile": return es ? "Del metamodelo, pero el perfil activo (%s) no las usa"
                                           : "In the metamodel, but the active profile (%s) does not use them";
            case "missing": return es ? "No hay descripción de %s en la ayuda." : "There is no description of %s in the help.";
            case "notInPalette": return es
                ? "No está en la paleta de ningún diagrama: es un tipo abstracto (las relaciones que lo admiten "
                  + "admiten sus especializaciones), un elemento que se crea dentro de otro, en su diálogo de "
                  + "edición, o un elemento de ejecución."
                : "It is not in the palette of any diagram: it is an abstract type (the relationships that accept "
                  + "it accept its specializations), an element created inside another one, in its edition "
                  + "dialog, or a run-time element.";
            case "rightHelp": return es ? "Clic derecho: ayuda" : "Right click: help";
            case "toCode": return es ? "Del diseño al código" : "From the design to the code";
            case "help": return es ? "Ayuda" : "Help";
            case "window": return es ? "Ayuda del metamodelo" : "Metamodel help";
            case "search": return es ? "Buscar" : "Search";
            case "back": return es ? "Atr\u00e1s" : "Back";
            case "language": return es ? "Idioma:" : "Language:";
            case "languageTip": return es ? "El idioma de la ayuda, tambi\u00e9n de los tooltips y los men\u00fas"
                                          : "The language of the help, also of the tooltips and the menus";
            case "folders": return es ? "Diagramas|Entidades|Relaciones|Otros elementos"
                                      : "Diagrams|Entities|Relationships|Other elements";
            default: return key;
        }
    }

    // ── the page of an element ──────────────────────────────────────────────

    /** The HTML page of an element or diagram in a language. */
    public static String html(String name, String lang) {
        Entry e = get(name);
        StringBuilder sb = new StringBuilder("<html><body>");
        if (e == null) {
            sb.append("<h2>").append(esc(name)).append("</h2><p>")
              .append(esc(String.format(label("missing", lang), name))).append("</p></body></html>");
            return sb.toString();
        }
        String kind = label(e.kind.name().toLowerCase(Locale.ROOT), lang);
        sb.append("<h2>").append(esc(e.kind == Kind.DIAGRAM ? title(name, lang) : name)).append("</h2>");
        sb.append("<p class='kind'>").append(kind).append(" &middot; ").append(esc(name)).append("</p>");
        for (String p : e.text(lang).split("\n\n"))
            sb.append("<p>").append(link(esc(p), name)).append("</p>");
        switch (e.kind) {
            case RELATIONSHIP -> {
                ends(sb, name, lang);
                appears(sb, name, lang);
            }
            case ENTITY -> appears(sb, name, lang);
            case DIAGRAM -> contents(sb, name, lang);
        }
        examples(sb, e, lang);
        return sb.append("</body></html>").toString();
    }

    /**
     * How the element is reflected in the code: an example for each profile that
     * generates it, those of the active profile first.
     */
    private static void examples(StringBuilder sb, Entry e, String lang) {
        if (e.examples.isEmpty())
            return;
        List<Example> xs = new ArrayList<>(e.examples);
        String active = ProfileManager.getActiveProfile();
        xs.sort((a, b) -> (active != null && active.contains(b.profile) ? 1 : 0)
                          - (active != null && active.contains(a.profile) ? 1 : 0));
        sb.append("<h3>").append(label("toCode", lang)).append("</h3>");
        for (Example x : xs) {
            sb.append("<p class='ex'><b>").append(esc(profileName(x.profile, lang))).append("</b>");
            if (!x.file.isEmpty())
                sb.append(" &middot; <code>").append(esc(x.file)).append("</code>");
            sb.append("<br>").append(link(esc(x.text(lang)), e.name)).append("</p>");
            if (!x.source.isEmpty())
                sb.append("<table class='code' width='100%' cellpadding='6' cellspacing='0' bgcolor='#F3F5F9'><tr><td><pre>")
                  .append(esc(x.source)).append("</pre></td></tr></table>");
        }
    }

    private static String profileName(String p, String lang) {
        switch (p) {
            case "AgentSpeak": return "AgentSpeak (Jason/JaCaMo)";
            case "IAF": return "IAF (Java/JADE)";
            case "HTML": return ES.equals(lang) ? "Documentación HTML" : "HTML documentation";
            default: return p;
        }
    }

    /** The roles of a relationship and the entities that can play them. */
    private static void ends(StringBuilder sb, String rel, String lang) {
        NAryEdge edge;
        try {
            Class<?> c = Class.forName("ingenias.editor.cell." + rel + "Edge");
            Constructor<?> k = c.getConstructors()[0];
            edge = (NAryEdge) k.newInstance(new Object[] {null});
        } catch (Throwable t) {
            return;
        }
        List<String> roles = new ArrayList<>(edge.getRoles());
        long targets = roles.stream().filter(r -> r.endsWith("target")).count();
        roles.sort((a, b) -> rank(a, rel, targets) != rank(b, rel, targets)
                             ? rank(a, rel, targets) - rank(b, rel, targets) : a.compareTo(b));
        sb.append("<h3>").append(label("connects", lang)).append("</h3><table>");
        for (String role : roles) {
            int r = rank(role, rel, targets);
            String rl = r == 0 ? label("source", lang) : r == 1 ? label("target", lang)
                        : role.endsWith("target") ? role.substring(0, role.length() - 6) + " ("
                          + label("target", lang).toLowerCase(Locale.ROOT) + ")" : role;
            List<String> classes = new ArrayList<>();
            for (Object o : edge.getClasses(role)) {
                String cn = o.toString();
                classes.add(cn.substring(cn.lastIndexOf('.') + 1));
            }
            classes.sort(String::compareTo);
            StringBuilder cs = new StringBuilder();
            for (String cn : new TreeSet<>(classes))
                cs.append(cs.length() > 0 ? ", " : "").append(ref(cn));
            sb.append("<tr><td><b>").append(esc(rl)).append("</b></td><td>").append(cs)
              .append(" <span class='kind'>(").append(arity(edge, role)).append(")</span></td></tr>");
        }
        sb.append("</table>");
    }

    /** 0 the source, 1 the target (the only one, or the one named after the relationship), 2 the others. */
    private static int rank(String role, String rel, long targets) {
        if (role.endsWith("source"))
            return 0;
        if (role.endsWith("target") && (targets == 1 || role.equals(rel + "target")))
            return 1;
        return 2;
    }

    private static String arity(NAryEdge edge, String role) {
        Integer min = edge.getArity(role, true), max = edge.getArity(role, false);
        String mx = max == null || max == Integer.MAX_VALUE ? "*" : max.toString();
        String mn = min == null ? "0" : min.toString();
        return mn.equals(mx) ? mn : mn + ".." + mx;
    }

    /** The diagrams where an element appears and the profiles that use it. */
    private static void appears(StringBuilder sb, String name, String lang) {
        Map<String, Set<String>> source = get(name).kind == Kind.ENTITY ? DIAGRAM_ENTITIES : DIAGRAM_RELATIONSHIPS;
        StringBuilder ds = new StringBuilder();
        for (Map.Entry<String, Set<String>> d : source.entrySet())
            if (d.getValue().contains(name))
                ds.append(ds.length() > 0 ? ", " : "").append("<a href='help:").append(d.getKey()).append("'>")
                  .append(esc(title(d.getKey(), lang))).append("</a>");
        if (ds.length() == 0) {
            sb.append("<p class='kind'><i>").append(label("notInPalette", lang)).append("</i></p>");
            return;
        }
        sb.append("<h3>").append(label("appears", lang)).append("</h3><p>").append(ds).append("</p>");
        boolean entity = get(name).kind == Kind.ENTITY;
        StringBuilder ps = new StringBuilder();
        for (DiagramFilter f : profiles())
            if (uses(f, name, entity))
                ps.append(ps.length() > 0 ? ", " : "").append(esc(f.getName()));
        sb.append("<h3>").append(label("profiles", lang)).append("</h3><p>")
          .append(ps.length() > 0 ? ps : label("noProfile", lang));
        DiagramFilter active = ProfileManager.getActiveFilter();
        if (active != null && !uses(active, name, entity))
            sb.append("<br><i>").append(esc(String.format(label("notActive", lang), active.getName()))).append("</i>");
        sb.append("</p>");
    }

    private static boolean uses(DiagramFilter f, String name, boolean entity) {
        for (String d : DIAGRAM_ENTITIES.keySet())
            if (entity ? f.isValidEntity(d, name) : f.isValidRelationship(d, name))
                return true;
        return false;
    }

    /** The entities and relationships of a diagram, the ones of the active profile first. */
    private static void contents(StringBuilder sb, String diagram, String lang) {
        DiagramFilter active = ProfileManager.getActiveFilter();
        list(sb, label("entities", lang), DIAGRAM_ENTITIES.get(diagram), active, diagram, true, lang);
        list(sb, label("relationships", lang), DIAGRAM_RELATIONSHIPS.get(diagram), active, diagram, false, lang);
        StringBuilder ps = new StringBuilder();
        for (DiagramFilter f : profiles())
            if (f.isValidDiagram(diagram))
                ps.append(ps.length() > 0 ? ", " : "").append(esc(f.getName()));
        sb.append("<h3>").append(label("profiles", lang)).append("</h3><p>")
          .append(ps.length() > 0 ? ps : label("noProfile", lang)).append("</p>");
    }

    private static void list(StringBuilder sb, String title, Set<String> names, DiagramFilter active,
                             String diagram, boolean entities, String lang) {
        if (names == null || names.isEmpty())
            return;
        StringBuilder in = new StringBuilder(), out = new StringBuilder();
        for (String n : names) {
            boolean used = active == null
                           || (entities ? active.isValidEntity(diagram, n) : active.isValidRelationship(diagram, n));
            StringBuilder b = used ? in : out;
            b.append(b.length() > 0 ? ", " : "").append(ref(n));
        }
        sb.append("<h3>").append(title).append("</h3><p>").append(in).append("</p>");
        if (out.length() > 0)
            sb.append("<p class='kind'>").append(esc(String.format(label("notInProfile", lang), active.getName())))
              .append(": ").append(out).append("</p>");
    }

    private static String ref(String name) {
        return get(name) != null ? "<a href='help:" + name + "'>" + name + "</a>" : esc(name);
    }

    /** Links the names of other elements in a paragraph. */
    private static String link(String p, String self) {
        Matcher m = WORD.matcher(p);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String w = m.group();
            m.appendReplacement(sb, Matcher.quoteReplacement(!w.equals(self) && get(w) != null ? ref(w) : w));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** A plain-text page, for the logs or a check: the description in both languages. */
    public static String plain(String name) {
        Entry e = get(name);
        return e == null ? name : name + "\n[es] " + e.es + "\n[en] " + e.en;
    }
}
