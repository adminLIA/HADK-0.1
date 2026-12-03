/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.jacamo;

import ingenias.editor.CodeLanguage;
import ingenias.generator.browser.Browser;
import ingenias.generator.browser.GraphCollection;
import ingenias.generator.browser.GraphEntity;
import ingenias.generator.browser.GraphRelationship;
import ingenias.generator.browser.GraphRole;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The artifacts and libraries of internal actions implemented in Python.
 *
 * An INGENIASComponent with Language Python that realizes (UMLRealizes,
 * Component Diagram) an EnvironmentApplication or an InternalApplication says
 * that its operations are functions of a Python module of src/python: the one
 * given for it in the Files of the component (a FileSpecMapping whose Entity
 * is the application and whose File is the module), or &lt;component&gt;.py.
 *
 * The generator then writes, instead of the Java skeletons, Java classes that
 * are gateways to the module (they call its functions through
 * pygateway.PythonGateway, src/java), and the module once, with a function for
 * each operation. The generator and the synchronizers use these rules.
 */
public final class PythonBindings {

    /** Folder of the Python modules in the project. */
    public static final String PYTHON_DIR = "src/python";
    /** Mark of the Java classes generated as gateways to Python (rewritten every time). */
    public static final String MARKER = "IDK-PYTHON-GATEWAY";
    /** Files of the runtime copied by the generator (not modules of the user). */
    public static final Set<String> RUNTIME_FILES = Set.of("jacamo_gateway.py", "jacamo_api.py");
    /** Function of the module of an artifact called when the artifact is created. */
    public static final String INIT = "init";
    /** Operation of the gateways that calls any function of the module. */
    public static final String PYCALL = "pycall";

    private static final Set<String> KEYWORDS = Set.of("False", "None", "True", "and", "as", "assert", "async",
            "await", "break", "class", "continue", "def", "del", "elif", "else", "except", "finally", "for", "from",
            "global", "if", "import", "in", "is", "lambda", "nonlocal", "not", "or", "pass", "raise", "return",
            "try", "while", "with", "yield");

    /** An application implemented in a Python module. */
    public record Binding(GraphEntity entity, GraphEntity component, String file) {
        public boolean isArtifact() {
            return "EnvironmentApplication".equals(entity.getType());
        }

        /** Path of the module in the project: src/python/&lt;file&gt;. */
        public String path() {
            return PYTHON_DIR + "/" + file;
        }
    }

    /** Something wrong or ignored in the model, for the Logs tab. */
    public record Problem(boolean error, String message, String element) {}

    /** Bindings by the ID of their application, in the order of the model. */
    public final Map<String, Binding> byEntity = new LinkedHashMap<>();
    public final List<Problem> problems = new ArrayList<>();

    private PythonBindings() {}

    public static PythonBindings of(Browser browser) {
        PythonBindings b = new PythonBindings();
        Set<String> seen = new HashSet<>();
        for (GraphEntity c : browser.getAllEntities())
            if ("INGENIASComponent".equals(c.getType()) && seen.add(c.getID()))
                b.add(c);
        return b;
    }

    public Binding get(GraphEntity entity) {
        return byEntity.get(entity.getID());
    }

    /** The Python modules, each with the applications it implements. */
    public Map<String, List<Binding>> byFile() {
        Map<String, List<Binding>> files = new LinkedHashMap<>();
        for (Binding b : byEntity.values())
            files.computeIfAbsent(b.file(), k -> new ArrayList<>()).add(b);
        return files;
    }

    private void add(GraphEntity c) {
        String language = CodeLanguage.normalize(attr(c, "Language"));
        List<GraphEntity> realized = realized(c);
        String what = "INGENIASComponent \"" + c.getID() + "\"";
        if (!CodeLanguage.PYTHON.equals(language)) {
            // a Java component is the implementation of an application for the IAF (a shared model)
            if (!realized.isEmpty() && !CodeLanguage.JAVA.equals(language))
                problems.add(new Problem(false, what + " (" + CodeLanguage.describe(language) + ") is not used by the "
                        + "AgentSpeak generator: in a JaCaMo project an INGENIASComponent only says that an "
                        + "EnvironmentApplication or an InternalApplication it realizes is implemented in Python. Set its "
                        + "Language to Python for that; the Java code of the artifacts and internal actions is written in "
                        + "their classes (src/env, src/agt)", c.getID()));
            return;
        }
        if (realized.isEmpty()) {
            problems.add(new Problem(false, what + " (Python) realizes nothing: join it with UMLRealizes (Component "
                    + "Diagram) to the EnvironmentApplications or InternalApplications implemented in its module", c.getID()));
            return;
        }
        Map<String, String> files = files(c, what);
        for (GraphEntity e : realized) {
            String type = e.getType();
            if (!type.equals("EnvironmentApplication") && !type.equals("InternalApplication")) {
                problems.add(new Problem(false, what + " (Python) realizes " + type + " \"" + e.getID() + "\", but only "
                        + "the operations of artifacts (EnvironmentApplication) and of internal actions "
                        + "(InternalApplication) can be implemented in Python: it is ignored", c.getID()));
                continue;
            }
            String file = files.containsKey(e.getID()) ? files.get(e.getID()) : JaCaMoNames.atom(c.getID()) + ".py";
            if (file == null)
                continue; // invalid file, already reported
            Binding previous = byEntity.get(e.getID());
            if (previous != null) {
                problems.add(new Problem(true, type + " \"" + e.getID() + "\" is realized by two Python components, \""
                        + previous.component().getID() + "\" and \"" + c.getID() + "\": only the module of the first one ("
                        + previous.path() + ") is used. Leave a single UMLRealizes", e.getID()));
                continue;
            }
            for (String op : operations(e))
                if (KEYWORDS.contains(op))
                    problems.add(new Problem(true, "Operation \"" + op + "\" of " + type + " \"" + e.getID() + "\" is a "
                            + "Python keyword, so it cannot be a function of " + PYTHON_DIR + "/" + file + ": rename it",
                            e.getID()));
            byEntity.put(e.getID(), new Binding(e, c, file));
        }
        for (String mapped : files.keySet())
            if (realized.stream().noneMatch(e -> e.getID().equals(mapped)))
                problems.add(new Problem(false, what + " maps \"" + mapped + "\" to a file in Files, but does not realize it "
                        + "(UMLRealizes): the mapping is ignored", c.getID()));
    }

    /** Entity ID → module file (relative to src/python), from the Files of the component; null if invalid. */
    private Map<String, String> files(GraphEntity c, String what) {
        Map<String, String> files = new LinkedHashMap<>();
        GraphCollection gc;
        try {
            gc = c.getAttributeByName("Files").getCollectionValue();
        } catch (Exception e) {
            return files;
        }
        for (int i = 0; i < gc.size(); i++) {
            try {
                GraphEntity mapping = gc.getElementAt(i);
                String entity = mapping.getAttributeByName("Entity").getEntityValue().getID();
                String file = attr(mapping, "File");
                if (file.isBlank() && mapping.getType().equals("FileSpecPatternMapping"))
                    file = attr(mapping, "Pattern");
                files.put(entity, normalizeFile(file, entity, c, what));
            } catch (Exception e) {
                problems.add(new Problem(false, what + " has an entry in Files without Entity: it is ignored. Choose the "
                        + "application of each entry in its Entity attribute", c.getID()));
            }
        }
        return files;
    }

    /** "counter", "src/python/counter.py", "lib\\a.py" → "counter.py", "counter.py", "lib/a.py". */
    private String normalizeFile(String file, String entity, GraphEntity c, String what) {
        String f = file == null ? "" : file.trim().replace('\\', '/');
        if (f.isEmpty())
            return JaCaMoNames.atom(c.getID()) + ".py";
        if (f.startsWith("./"))
            f = f.substring(2);
        if (f.startsWith(PYTHON_DIR + "/"))
            f = f.substring(PYTHON_DIR.length() + 1);
        if (!f.toLowerCase(Locale.ROOT).endsWith(".py"))
            f = f + ".py";
        boolean outside = f.startsWith("/") || f.matches("^[A-Za-z]:.*") || ("/" + f + "/").contains("/../");
        if (outside || RUNTIME_FILES.contains(f)) {
            problems.add(new Problem(true, what + " maps \"" + entity + "\" to the file \"" + file + "\", but its module "
                    + "must be a file of " + PYTHON_DIR + " (a path relative to it, e.g. counter.py)"
                    + (outside ? "" : " other than the runtime files " + RUNTIME_FILES) + ": \"" + entity
                    + "\" is not implemented in Python", c.getID()));
            return null;
        }
        return f;
    }

    /** A name valid in Python: a keyword gets a _ (class → class_). */
    public static String pythonName(String name) {
        return KEYWORDS.contains(name) ? name + "_" : name;
    }

    /** Whether a slot of an operation is an output parameter: its Type is out (out int...) or OpFeedbackParam. */
    public static boolean isOutput(String slotType) {
        String t = slotType == null ? "" : slotType.trim().toLowerCase(Locale.ROOT);
        return t.equals("out") || t.startsWith("out ") || t.startsWith("opfeedbackparam");
    }

    private static List<GraphEntity> realized(GraphEntity c) {
        List<GraphEntity> result = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (Object o : c.getAllRelationships()) {
            if (!(o instanceof GraphRelationship) || !"UMLRealizes".equals(((GraphRelationship) o).getType()))
                continue;
            for (GraphRole role : ((GraphRelationship) o).getRoles()) {
                try {
                    GraphEntity other = role.getPlayer();
                    if (other != null && !other.getID().equals(c.getID()) && role.getName().endsWith("target")
                            && ids.add(other.getID()))
                        result.add(other);
                } catch (Exception e) {
                    // role without player
                }
            }
        }
        return result;
    }

    /**
     * The names of the operations of an application: its Methods (Name, or id)
     * and, from the previous version of the profile, the ApplicationEventSlots
     * joined to it with EProvidesOperation.
     */
    private static List<String> operations(GraphEntity provider) {
        List<String> result = new ArrayList<>();
        try {
            ingenias.generator.browser.GraphCollection methods = provider.getAttributeByName("Methods").getCollectionValue();
            for (int i = 0; i < methods.size(); i++) {
                GraphEntity m = methods.getElementAt(i);
                String name = attr(m, "Name");
                result.add(JaCaMoNames.atom(name.isBlank() ? m.getID() : name));
            }
        } catch (Exception e) {
            // without Methods
        }
        for (Object o : provider.getAllRelationships()) {
            if (!(o instanceof GraphRelationship) || !"EProvidesOperation".equals(((GraphRelationship) o).getType()))
                continue;
            for (GraphRole role : ((GraphRelationship) o).getRoles()) {
                try {
                    GraphEntity other = role.getPlayer();
                    if (other != null && !other.getID().equals(provider.getID()))
                        result.add(JaCaMoNames.atom(other.getID()));
                } catch (Exception e) {
                    // role without player
                }
            }
        }
        return result;
    }

    private static String attr(GraphEntity e, String name) {
        try {
            String v = e.getAttributeByName(name).getSimpleValue();
            return v == null ? "" : v;
        } catch (Exception ex) {
            return "";
        }
    }
}
