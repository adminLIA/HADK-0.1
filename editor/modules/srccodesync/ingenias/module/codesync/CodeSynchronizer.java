/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later

    Based on the CodeUploader, AppLinker and ReflectionDemo modules of
    Jorge Gomez Sanz.
*/

package ingenias.module.codesync;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.swing.SwingUtilities;

import ingenias.editor.IDEState;
import ingenias.editor.assistant.ProjectHistory;
import ingenias.editor.Log;
import ingenias.editor.ObjectManager;
import ingenias.editor.ProjectMenuCreator;
import ingenias.editor.ProjectProperty;
import ingenias.editor.events.DiagramCreationAction;
import ingenias.editor.TypedVector;
import ingenias.editor.entities.Application;
import ingenias.editor.entities.Entity;
import ingenias.editor.entities.FrameFact;
import ingenias.editor.entities.INGENIASCodeComponent;
import ingenias.editor.entities.Method;
import ingenias.editor.entities.MethodParameter;
import ingenias.editor.entities.Slot;
import ingenias.editor.extension.BasicToolImp;
import ingenias.editor.persistence.PersistenceManager;
import ingenias.generator.browser.Browser;
import ingenias.generator.browser.Graph;
import ingenias.generator.browser.GraphEntityFactory;
import ingenias.generator.browser.GraphFactory;
import ingenias.module.codesync.Change.Kind;
import ingenias.module.codesync.JavaSource.FieldInfo;
import ingenias.module.codesync.JavaSource.MethodInfo;
import ingenias.module.codesync.JavaSource.Param;

/**
 * Keeps the model up to date with changes made directly on the code of an
 * IAF project (the code is taken as the reference):
 * <ul>
 * <li>Task code: every //#start_node ... //#end_node block of gensrc/ goes back
 *     to the Code of its INGENIASCodeComponent (as CodeUploader did, for all
 *     the blocks of each file).</li>
 * <li>Applications: the public methods of &lt;App&gt;AppImp.java (permsrc/) become
 *     the Methods of the application, with result and parameters (as AppLinker
 *     did, also updating changed methods), and the abstract methods of
 *     &lt;App&gt;App.java are rewritten to match them, since IAF only generates that
 *     file once.</li>
 * <li>Facts: the fields of the classes of gensrc/ingenias/jade/mental become the
 *     Slots of each FrameFact.</li>
 * <li>Applications and facts that only exist in the code are created in the
 *     diagrams "Applications from code" and "Facts from code" (as ReflectionDemo
 *     shows).</li>
 * </ul>
 * In the editor the changes are listed first and only the selected ones are
 * applied. What is in the model but no longer in the code is reported, and
 * removed only if the removeMissing property is "yes".
 */
public class CodeSynchronizer extends BasicToolImp implements ingenias.editor.extension.ProfileAware {
    // ── visible in the Modules menu only with these profiles ──
    public String getRequiredProfile() {
        return ingenias.editor.ProfileManager.PROFILE_IAF;
    }

    public String[] getRequiredProfiles() {
        return new String[] {ingenias.editor.ProfileManager.PROFILE_IAF,
                             ingenias.editor.ProfileManager.PROFILE_INGENIAS};
    }


    private static final String IAF = "Ingenias Agent Framework generator:";
    /** Methods of the IAF Application classes, not application methods. */
    private static final Set<String> BASE_METHODS =
            Set.of("registerOwner", "getOwner", "registerMultipleOwners", "getMultipleOwners");
    /** "//#start_node:&lt;component id&gt; &lt;--- DO NOT REMOVE THIS"; ids may contain spaces. */
    private static final Pattern START = Pattern.compile("//#start_node:(.*?)\\s*(?:<---[^\\n]*)?\\n");

    public static final String APPS_DIAGRAM  = "Applications from code";
    public static final String FACTS_DIAGRAM = "Facts from code";

    private File gensrc;
    private File permsrc;
    private ObjectManager om;

    public CodeSynchronizer(Browser browser) {
        super(browser);
    }

    public CodeSynchronizer(String file) throws Exception {
        super(file);
    }

    @Override
    public String getName() {
        return "Code synchronizer";
    }

    @Override
    public String getDescription() {
        return "Updates the model from the code of the IAF project: task code, application methods "
               + "(and their abstract classes) and fact slots; creates the applications and facts "
               + "that only exist in the code";
    }

    @Override
    protected Vector<ProjectProperty> defaultProperties() {
        Vector<ProjectProperty> result = new Vector<ProjectProperty>();
        result.add(new ProjectProperty(this.getName(), "removeMissing",
                "Remove from the model what is no longer in the code", "no",
                "yes: methods and slots that are no longer in the code are removed from the model; "
                + "no: they are only reported"));
        return result;
    }

    @Override
    public void run() {
        try {
            List<Change> changes = analyse();
            if (changes.isEmpty()) {
                Log.getInstance().log("Code synchronizer: the model is up to date with the code");
                return;
            }
            if (editorResources != null) {
                boolean[] ok = new boolean[1];
                SwingUtilities.invokeAndWait(() ->
                        ok[0] = ChangesDialog.confirm(editorResources.getMainFrame(), changes));
                if (!ok[0]) {
                    Log.getInstance().log("Code synchronizer: cancelled, nothing was changed");
                    record(changes, false, null);
                    return;
                }
                String[] report = new String[1];
                SwingUtilities.invokeAndWait(() -> Log.getInstance().log(report[0] = apply(changes)));
                record(changes, true, report[0]);
            } else {
                String report = apply(changes);
                Log.getInstance().log(report);
                record(changes, true, report);
            }
        } catch (Exception e) {
            Log.getInstance().logERROR("Code synchronizer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** The changes proposed, applied or not, in the history of the project. */
    private void record(List<Change> changes, boolean accepted, String report) throws IOException {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Change c : changes)
            list.add(ProjectHistory.change(c.kind.label, c.description, c.selected));
        ProjectHistory.sync(browser.getProjectFilePath(), getName(), new File(property(IAF + "jadeproject")),
                            list, accepted, report);
    }

    // ── analysis ─────────────────────────────────────────────────────────────

    /** Compares code and model; returns the changes needed (nothing is changed yet). */
    public List<Change> analyse() throws IOException {
        File project = new File(property(IAF + "jadeproject"));
        gensrc = new File(project, property(IAF + "jadeout"));
        permsrc = new File(project, property(IAF + "jadeperm"));
        if (!gensrc.isDirectory())
            throw new IOException("the generated code folder " + gensrc + " does not exist; generate the code first");
        om = browser.getState().om;
        List<Change> changes = new ArrayList<>();
        analyseTaskCode(changes);
        analyseApplications(changes);
        analyseFacts(changes);
        analyseTaskInputsOutputs(changes);
        return changes;
    }

    private String property(String key) throws IOException {
        Object pp = getProperties().get(key);
        if (!(pp instanceof ProjectProperty) || ((ProjectProperty) pp).value == null)
            throw new IOException("the project property " + key + " is not set");
        return ((ProjectProperty) pp).value;
    }

    /** Task code: the //#start_node blocks of gensrc/ against INGENIASCodeComponent.Code. */
    private void analyseTaskCode(List<Change> changes) throws IOException {
        Map<String, INGENIASCodeComponent> components = new HashMap<>();
        for (INGENIASCodeComponent c : entities(INGENIASCodeComponent.class)) {
            components.put(c.getId(), c);
            components.put(Types.javaName(c.getId()), c);
        }
        // component id -> {code, file}; the most recently modified file wins
        Map<String, String[]> blocks = new LinkedHashMap<>();
        Map<String, Long> blockTime = new HashMap<>();
        for (File f : javaFiles(gensrc)) {
            String text = Files.readString(f.toPath(), StandardCharsets.UTF_8).replace("\r\n", "\n");
            Matcher m = START.matcher(text);
            while (m.find()) {
                String id = m.group(1);
                if (id.isEmpty())
                    continue; // a task without code component
                int end = text.indexOf("//#end_node", m.end());
                if (end < 0) {
                    changes.add(Change.warning("Task code " + id + " in " + rel(f) + " has no //#end_node mark"));
                    continue;
                }
                int endLine = text.lastIndexOf('\n', end - 1) + 1;
                String code = text.substring(m.end(), Math.max(m.end(), endLine - 1));
                String[] previous = blocks.get(id);
                if (previous != null && !normalizeCode(previous[0]).equals(normalizeCode(code)))
                    changes.add(Change.warning("Task code " + id + " differs in " + rel(f) + " and "
                            + previous[1] + "; the most recently modified file is used"));
                if (previous == null || f.lastModified() > blockTime.get(id)) {
                    blocks.put(id, new String[] {code, rel(f)});
                    blockTime.put(id, f.lastModified());
                }
            }
        }
        for (Map.Entry<String, String[]> b : blocks.entrySet()) {
            INGENIASCodeComponent c = components.get(b.getKey());
            String code = b.getValue()[0];
            if (c == null) {
                changes.add(Change.warning("Task code " + b.getKey() + " of " + b.getValue()[1]
                        + " has no INGENIASCodeComponent in the model"));
            } else if (!normalizeCode(c.getCode()).equals(normalizeCode(code))) {
                changes.add(new Change(Kind.MODEL, "Code of " + c.getId() + " from " + b.getValue()[1] + " ("
                        + lines(code) + " lines, the model has " + lines(c.getCode()) + ")",
                        () -> c.setCode(code)));
            }
        }
    }

    /** Applications: &lt;App&gt;AppImp.java against the Methods of the model and &lt;App&gt;App.java. */
    private void analyseApplications(List<Change> changes) {
        File dir = new File(permsrc, "ingenias/jade/components");
        Map<String, Application> apps = new LinkedHashMap<>();
        for (Application a : entities(Application.class))
            apps.put(Types.javaName(a.getId()), a);

        for (Map.Entry<String, Application> e : apps.entrySet()) {
            File imp = new File(dir, e.getKey() + "AppImp.java");
            if (!imp.exists())
                continue; // not generated yet
            JavaSource src = parse(imp, changes);
            if (src == null)
                continue;
            List<MethodInfo> code = applicationMethods(src);
            analyseMethods(e.getValue(), code, rel(imp), changes);
            analyseAbstractClass(e.getValue(), new File(dir, e.getKey() + "App.java"), code, src, changes);
        }

        File[] imps = dir.listFiles((d, n) -> n.endsWith("AppImp.java"));
        if (imps == null)
            return;
        java.util.Arrays.sort(imps);
        for (File imp : imps) {
            String name = imp.getName().substring(0, imp.getName().length() - "AppImp.java".length());
            if (apps.containsKey(name))
                continue;
            JavaSource src = parse(imp, changes);
            if (src == null)
                continue;
            List<MethodInfo> code = applicationMethods(src);
            if (takenBy(name, changes, "Application"))
                continue;
            changes.add(new Change(Kind.NEW_ENTITY, "Application " + name + " (" + rel(imp) + ", " + code.size()
                    + " methods) is not in the model: create it in the diagram \"" + APPS_DIAGRAM + "\"",
                    () -> createApplication(name, code)));
        }
    }

    private List<MethodInfo> applicationMethods(JavaSource src) {
        return src.methods.stream()
                .filter(m -> m.isPublic() && !m.isStatic() && !m.constructor() && !m.overrides()
                             && !BASE_METHODS.contains(m.name()))
                .collect(Collectors.toList());
    }

    private void analyseMethods(Application app, List<MethodInfo> code, String file, List<Change> changes) {
        List<Method> model = elements(app.getMethodsElements());
        Set<Method> matched = new HashSet<>();
        List<MethodInfo> pending = new ArrayList<>();
        // same name and parameter types
        for (MethodInfo cm : code) {
            Method m = model.stream().filter(x -> !matched.contains(x) && signature(x).equals(cm.signature()))
                                     .findFirst().orElse(null);
            if (m == null) {
                pending.add(cm);
                continue;
            }
            matched.add(m);
            if (!Types.same(m.getResult(), cm.result()) || !sameParamNames(m, cm))
                changes.add(new Change(Kind.MODEL, "Method " + app.getId() + "." + describe(m) + " -> "
                        + describe(cm) + " (" + file + ")", () -> updateMethod(m, cm)));
        }
        // same name only: its parameters or result changed
        for (MethodInfo cm : pending) {
            List<Method> sameName = model.stream()
                    .filter(x -> !matched.contains(x) && cm.name().equals(x.getName())).collect(Collectors.toList());
            if (sameName.size() == 1) {
                Method m = sameName.get(0);
                matched.add(m);
                changes.add(new Change(Kind.MODEL, "Method " + app.getId() + "." + describe(m) + " -> "
                        + describe(cm) + " (" + file + ")", () -> updateMethod(m, cm)));
            } else {
                changes.add(new Change(Kind.MODEL, "New method " + app.getId() + "." + describe(cm) + " (" + file + ")",
                        () -> app.addMethods(newMethod(app.getId(), cm))));
            }
        }
        for (Method m : model) {
            if (matched.contains(m))
                continue;
            if (removeMissing())
                changes.add(new Change(Kind.REMOVAL, "Remove method " + app.getId() + "." + describe(m)
                        + ": it is not in " + file, () -> removeMethod(app, m)));
            else
                changes.add(Change.warning("Method " + app.getId() + "." + describe(m) + " is in the model but not in "
                        + file + " (set removeMissing to yes to remove it)"));
        }
    }

    /** &lt;App&gt;App.java must declare as abstract the methods of &lt;App&gt;AppImp.java. */
    private void analyseAbstractClass(Application app, File file, List<MethodInfo> code, JavaSource imp,
                                      List<Change> changes) {
        if (!file.exists())
            return;
        JavaSource abs = parse(file, changes);
        if (abs == null)
            return;
        // the IAF generates <App>Init.java for a shared (singleton) or individual application
        String expected = isSingleton(app) ? "MultipleOwnersApplication" : "Application";
        String current = abs.superclass.replaceAll(".*\\.", "");
        if ((current.equals("Application") || current.equals("MultipleOwnersApplication")) && !current.equals(expected))
            changes.add(new Change(Kind.CODE, "Superclass of " + rel(file) + ": " + current + " -> " + expected
                    + " (the model makes " + app.getId() + (expected.equals("Application") ? " an individual" : " a shared")
                    + " application, see its INGENIASComponent)",
                    () -> replaceSuperclass(abs.file, abs.className, current, expected)));
        List<MethodInfo> declared = abs.methods.stream().filter(MethodInfo::isAbstract).collect(Collectors.toList());
        Set<String> want = code.stream().map(m -> Types.normalize(m.result()) + " " + m.signature()).collect(Collectors.toSet());
        Set<String> have = declared.stream().map(m -> Types.normalize(m.result()) + " " + m.signature()).collect(Collectors.toSet());
        if (want.equals(have))
            return;
        Set<String> added = new HashSet<>(want);
        added.removeAll(have);
        Set<String> removed = new HashSet<>(have);
        removed.removeAll(want);
        changes.add(new Change(Kind.CODE, "Abstract methods of " + rel(file) + " to match " + imp.file.getName()
                + (added.isEmpty() ? "" : "; adds " + String.join(", ", sorted(added)))
                + (removed.isEmpty() ? "" : "; removes " + String.join(", ", sorted(removed))),
                () -> rewriteAbstractMethods(abs, declared, code, imp.imports)));
    }

    /** Facts: fields of gensrc/ingenias/jade/mental/&lt;Fact&gt;.java against the Slots of each FrameFact. */
    private void analyseFacts(List<Change> changes) {
        File dir = new File(gensrc, "ingenias/jade/mental");
        Map<String, FrameFact> facts = new LinkedHashMap<>();
        for (FrameFact f : entities(FrameFact.class))
            if (!f.getId().equalsIgnoreCase("agent_data") && !f.getId().equalsIgnoreCase("agent data"))
                facts.put(Types.javaName(f.getId()), f);

        for (Map.Entry<String, FrameFact> e : facts.entrySet()) {
            File file = new File(dir, e.getKey() + ".java");
            if (!file.exists())
                continue;
            JavaSource src = parse(file, changes);
            if (src != null)
                analyseSlots(e.getValue(), fields(src), rel(file), changes);
        }

        File[] files = dir.listFiles((d, n) -> n.endsWith(".java"));
        if (files == null)
            return;
        java.util.Arrays.sort(files);
        for (File file : files) {
            String name = file.getName().substring(0, file.getName().length() - 5);
            if (facts.containsKey(name) || name.equalsIgnoreCase("agent_data"))
                continue;
            JavaSource src = parse(file, changes);
            if (src == null || !src.superclass.endsWith("RuntimeFact"))
                continue; // events and other mental entities are not facts
            List<FieldInfo> fields = fields(src);
            if (takenBy(name, changes, "Fact"))
                continue;
            changes.add(new Change(Kind.NEW_ENTITY, "Fact " + name + " (" + rel(file) + ", " + fields.size()
                    + " slots) is not in the model: create it in the diagram \"" + FACTS_DIAGRAM + "\"",
                    () -> createFact(name, fields)));
        }
    }

    /** True (with a warning) if another kind of entity of the model already uses the name. */
    private boolean takenBy(String name, List<Change> changes, String what) {
        for (Object o : om.findUserObject(name)) {
            changes.add(Change.warning(what + " " + name + " is only in the code, but the model already has a "
                    + o.getClass().getSimpleName() + " " + name + ": not created"));
            return true;
        }
        return false;
    }

    private List<FieldInfo> fields(JavaSource src) {
        return src.fields.stream().filter(f -> !f.isStatic()).collect(Collectors.toList());
    }

    private void analyseSlots(FrameFact fact, List<FieldInfo> fields, String file, List<Change> changes) {
        List<Slot> slots = elements(fact.getSlotsElements());
        Set<Slot> matched = new HashSet<>();
        for (FieldInfo f : fields) {
            Slot s = slots.stream().filter(x -> f.name().equals(x.getName())).findFirst().orElse(null);
            if (s == null) {
                changes.add(new Change(Kind.MODEL, "New slot " + fact.getId() + "." + f.name() + " : " + f.type()
                        + " (" + file + ")", () -> fact.addSlots(newSlot(fact.getId(), f))));
            } else {
                matched.add(s);
                if (!Types.same(s.getType(), f.type()))
                    changes.add(new Change(Kind.MODEL, "Slot " + fact.getId() + "." + f.name() + " : " + s.getType()
                            + " -> " + f.type() + " (" + file + ")", () -> s.setType(f.type())));
            }
        }
        for (Slot s : slots) {
            if (matched.contains(s))
                continue;
            if (removeMissing())
                changes.add(new Change(Kind.REMOVAL, "Remove slot " + fact.getId() + "." + s.getName()
                        + ": it is not in " + file, () -> removeSlot(fact, s)));
            else
                changes.add(Change.warning("Slot " + fact.getId() + "." + s.getName() + " is in the model but not in "
                        + file + " (set removeMissing to yes to remove it)"));
        }
    }

    /** this.getFirstInputOfType("X") (one) or this.getAllInputsOfType("X") (several). */
    private static final Pattern INPUT = Pattern.compile("get(FirstInput|AllInputs)OfType\\(\"([^\"]+)\"\\)");
    /** outputs&lt;alternative&gt;.getEntityByType("X"). */
    private static final Pattern OUTPUT = Pattern.compile("outputs(\\w+)\\.getEntityByType\\(\"([^\"]+)\"\\)");

    /**
     * Task inputs and outputs: what the task classes of gensrc/ read
     * (getFirstInputOfType, getAllInputsOfType) and produce in their default
     * output must be connected to the task with WFConsumes / WFProduces.
     */
    private void analyseTaskInputsOutputs(List<Change> changes) throws IOException {
        File dir = new File(gensrc, "ingenias/jade/components");
        for (ingenias.editor.entities.Task task : entities(ingenias.editor.entities.Task.class)) {
            File file = new File(dir, Types.javaName(task.getId()) + "Task.java");
            if (!file.exists())
                continue;
            String text = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            Set<String> linked = linkedEntities(task.getId());
            Map<String, Boolean> inputs = new LinkedHashMap<>(); // name -> several (getAllInputsOfType)
            Matcher m = INPUT.matcher(text);
            while (m.find()) {
                inputs.merge(m.group(2), m.group(1).equals("AllInputs"), Boolean::logicalOr);
            }
            for (Map.Entry<String, Boolean> in : inputs.entrySet())
                if (!linked.contains(in.getKey()) && !isInteraction(in.getKey()))
                    changes.add(relationshipChange(task, "WFConsumes", in.getKey(), in.getValue(), rel(file)));
            Set<String> outputs = new java.util.LinkedHashSet<>();
            m = OUTPUT.matcher(text);
            while (m.find()) {
                if (m.group(1).equals("default"))
                    outputs.add(m.group(2));
                else if (!linked.contains(m.group(2)))
                    changes.add(Change.warning("Task " + task.getId() + " produces " + m.group(2) + " in the output "
                            + m.group(1) + " (" + rel(file) + "); output alternatives must be modelled by hand"));
            }
            for (String out : outputs)
                if (!linked.contains(out) && !isInteraction(out))
                    changes.add(relationshipChange(task, "WFProduces", out, false, rel(file)));
        }
    }

    private Change relationshipChange(ingenias.editor.entities.Task task, String relType, String target,
                                      boolean several, String file) {
        String what = relType.equals("WFConsumes") ? " consumes " : " produces ";
        return new Change(Kind.DIAGRAM, "Task " + task.getId() + what + target + " (" + relType
                + (several ? ", cardinality 1..*" : "") + ", " + file + ")",
                () -> connect(task.getId(), relType, target, several));
    }

    /** Java names of the entities connected to a task by any relationship. */
    private Set<String> linkedEntities(String taskId) {
        Set<String> result = new HashSet<>();
        ingenias.generator.browser.GraphEntity ge = browser.findEntity(taskId);
        if (ge == null)
            return result;
        for (Object o : ge.getAllRelationships()) {
            for (ingenias.generator.browser.GraphRole role : ((ingenias.generator.browser.GraphRelationship) o).getRoles()) {
                try {
                    String id = role.getPlayer().getID();
                    if (!id.equals(taskId))
                        result.add(Types.javaName(id));
                } catch (Exception e) {
                    // a role without player
                }
            }
        }
        return result;
    }

    private boolean isInteraction(String javaName) {
        for (Object o : om.getAllObjects())
            if (o instanceof ingenias.editor.entities.Interaction
                    && Types.javaName(((Entity) o).getId()).equals(javaName))
                return true;
        return false;
    }

    /** Whether the IAF generates the application as shared (singleton), as IAFGenerator.isSingleton does. */
    private boolean isSingleton(Application app) {
        for (ingenias.editor.entities.INGENIASComponent c : entities(ingenias.editor.entities.INGENIASComponent.class)) {
            for (Object f : this.<Object>elements(c.getFilesElements())) {
                if (f instanceof ingenias.editor.entities.FileSpecPatternMapping) {
                    ingenias.editor.entities.FileSpecPatternMapping fm = (ingenias.editor.entities.FileSpecPatternMapping) f;
                    if (fm.getEntity() != null && fm.getEntity().getId().equals(app.getId()))
                        return "Singleton".equals(fm.getPattern());
                }
            }
        }
        return true; // without a component the IAF uses the singleton pattern
    }

    // ── applying ─────────────────────────────────────────────────────────────

    /** Applies the selected changes and returns the report. */
    public String apply(List<Change> changes) {
        StringBuilder report = new StringBuilder("Code synchronizer\n");
        int done = 0, failed = 0, skipped = 0, warnings = 0;
        for (Change c : changes) {
            if (c.isWarning()) {
                report.append("  warning  ").append(c.description).append('\n');
                warnings++;
            } else if (!c.selected) {
                report.append("  skipped  ").append(c.description).append('\n');
                skipped++;
            } else {
                try {
                    c.action.run();
                    report.append("  done     ").append(c.description).append('\n');
                    done++;
                } catch (Exception e) {
                    report.append("  FAILED   ").append(c.description).append(": ").append(e).append('\n');
                    failed++;
                }
            }
        }
        report.append(done).append(" applied, ").append(skipped).append(" skipped, ").append(failed)
              .append(" failed, ").append(warnings).append(" warnings");
        if (done > 0) {
            IDEState.setChanged(true);
            if (editorResources != null)
                editorResources.setChanged(); // marks the specification as modified
            for (Graph g : browser.getGraphs())
                g.getGraph().repaint();
            report.append(". Save the specification to keep the model changes;")
                  .append(" regenerate the code with the IAF to update gensrc/.");
        }
        return report.toString();
    }

    private void updateMethod(Method m, MethodInfo cm) {
        m.setResult(cm.result());
        List<MethodParameter> old = elements(m.getParameterElements());
        TypedVector params = new TypedVector(MethodParameter.class);
        for (int i = 0; i < cm.params().size(); i++) {
            Param p = cm.params().get(i);
            MethodParameter mp = i < old.size() ? old.get(i) : (MethodParameter) create("MethodParameter",
                    m.getId() + "_" + p.name());
            mp.setName(p.name());
            mp.setType(p.type());
            params.add(mp);
        }
        for (int i = cm.params().size(); i < old.size(); i++)
            om.removeEntity(old.get(i));
        m.setParameter(params);
    }

    private Method newMethod(String appId, MethodInfo cm) {
        Method m = (Method) create("Method", appId + "_" + cm.name());
        m.setName(cm.name());
        updateMethod(m, cm);
        return m;
    }

    private void removeMethod(Application app, Method m) {
        for (MethodParameter p : this.<MethodParameter>elements(m.getParameterElements()))
            om.removeEntity(p);
        app.removeMethodsElement(m.getId());
        om.removeEntity(m);
    }

    private Slot newSlot(String factId, FieldInfo f) {
        Slot s = (Slot) create("Slot", factId + "_" + f.name());
        s.setName(f.name());
        s.setType(f.type());
        return s;
    }

    private void removeSlot(FrameFact fact, Slot s) {
        fact.removeSlotsElement(s.getId());
        om.removeEntity(s);
    }

    private void createApplication(String name, List<MethodInfo> methods) throws Exception {
        Application app = (Application) createInDiagram("Application", name, APPS_DIAGRAM,
                "EnvironmentModel", "AgentModel", "ComponentDiagram");
        for (MethodInfo cm : methods)
            app.addMethods(newMethod(app.getId(), cm));
    }

    private void createFact(String name, List<FieldInfo> fields) throws Exception {
        FrameFact fact = (FrameFact) createInDiagram("FrameFact", name, FACTS_DIAGRAM,
                "TasksAndGoalsModel", "AgentModel", "InteractionModel");
        for (FieldInfo f : fields)
            fact.addSlots(newSlot(fact.getId(), f));
    }

    /** Places a new entity in the named diagram, creating the diagram if needed. */
    private Entity createInDiagram(String type, String id, String diagram, String... diagramTypes) throws Exception {
        Graph g = null;
        for (Graph x : browser.getGraphs())
            if (x.getName().equals(diagram))
                g = x;
        if (g == null) {
            String dt = null;
            for (String candidate : diagramTypes)
                if (dt == null && GraphFactory.getSupportedEntities(candidate).contains(type))
                    dt = candidate;
            if (dt == null)
                throw new Exception("no diagram type admits " + type);
            g = newDiagram(dt, diagram);
        }
        // same id as the class, so the IAF generates the same class again
        GraphEntityFactory.createDefaultGraphFactory(browser).createEntity(type, id, g);
        for (Object o : om.findUserObject(id))
            if (o.getClass().getSimpleName().equals(type))
                return (Entity) o;
        throw new Exception("could not create " + type + " " + id);
    }

    /**
     * Creates a diagram at the top of the project. In the editor it is created
     * like the Project menu does, so that it has its menus and editing actions.
     */
    private Graph newDiagram(String type, String name) throws Exception {
        if (editorResources != null) {
            IDEState ids = browser.getState();
            ProjectMenuCreator pmc = new ProjectMenuCreator(ids, editorResources.getMainFrame(), editorResources);
            for (DiagramCreationAction a : pmc.getDiagramCreation()) {
                if (a.getActionName().equals("Add " + type)) {
                    a.execute(name, new Object[] {"Project"}, ids);
                    for (Graph x : browser.getGraphs())
                        if (x.getName().equals(name))
                            return x;
                }
            }
        }
        return GraphFactory.createDefaultGraphFactory(browser).createCompleteGraph(type, name);
    }

    /** Creates an entity that is not shown in any diagram (methods, parameters, slots). */
    private Entity create(String type, String id) {
        Entity e;
        try {
            e = GraphEntityFactory.createDefaultGraphFactory(browser).createEntityWithoutDiagram(type, freeId(id));
        } catch (Exception ex) {
            throw new IllegalStateException("could not create " + type + ": " + ex, ex);
        }
        if (e == null)
            throw new IllegalStateException("could not create " + type);
        return e;
    }

    /**
     * Connects a task with an entity in a diagram where the task is and the
     * relationship is allowed, adding the entity to that diagram if needed.
     */
    private void connect(String taskId, String relType, String targetName, boolean several) throws Exception {
        String targetId = null;
        for (Object o : om.getAllObjects())
            if (o instanceof Entity && Types.javaName(((Entity) o).getId()).equals(targetName)
                    && !(o instanceof Method) && !(o instanceof MethodParameter) && !(o instanceof Slot))
                targetId = ((Entity) o).getId();
        if (targetId == null)
            throw new Exception(targetName + " is not in the model");
        Graph chosen = null;
        boolean hasTarget = false;
        for (Graph g : browser.getGraphs()) {
            if (!contains(g, taskId) || !GraphFactory.getSupportedRelationships(g.getType()).contains(relType))
                continue;
            boolean t = contains(g, targetId);
            if (chosen == null || (t && !hasTarget)) {
                chosen = g;
                hasTarget = t;
            }
        }
        if (chosen == null)
            throw new Exception("no diagram with task " + taskId + " admits " + relType);
        if (!hasTarget)
            GraphEntityFactory.createDefaultGraphFactory(browser).reuseEntity(targetId, chosen);
        java.util.Vector<java.util.Hashtable<String, String>> assignments =
                ingenias.generator.browser.GraphRelationshipFactory.getPossibleRoleAssignment(relType,
                        new String[] {taskId, targetId}, chosen, browser);
        java.util.Hashtable<String, String> assignment = null;
        for (java.util.Hashtable<String, String> a : assignments)
            if (targetId.equals(a.get(relType + "target")))
                assignment = a;
        if (assignment == null)
            throw new Exception(relType + " cannot connect " + taskId + " with " + targetId);
        ingenias.generator.browser.GraphRelationship r = ingenias.generator.browser.GraphRelationshipFactory
                .createDefaultGraphFactory(browser).createRelationship(relType, chosen, assignment);
        if (several && r instanceof ingenias.generator.browser.GraphRelationshipImp) {
            ingenias.editor.entities.NAryEdgeEntity edge = ((ingenias.generator.browser.GraphRelationshipImp) r).getNAryEdge();
            for (String cell : edge.getIds())
                if (edge.getRole(cell).endsWith("target")) {
                    Object role = edge.getRoleEntity(cell);
                    role.getClass().getMethod("setCardinality", String.class).invoke(role, "1..*");
                }
        }
    }

    private static boolean contains(Graph g, String entityId) {
        try {
            for (ingenias.generator.browser.GraphEntity e : g.getEntities())
                if (e.getID().equals(entityId))
                    return true;
        } catch (Exception e) {
            // empty diagram
        }
        return false;
    }

    private static void replaceSuperclass(File file, String className, String from, String to) throws IOException {
        String text = Files.readString(file.toPath(), StandardCharsets.UTF_8);
        String updated = text.replaceFirst("(class\\s+" + Pattern.quote(className) + "\\s+extends\\s+)"
                                           + Pattern.quote(from) + "\\b", "$1" + to);
        if (updated.equals(text))
            throw new IOException("declaration of " + className + " not found");
        Files.writeString(file.toPath(), updated, StandardCharsets.UTF_8);
    }

    private String freeId(String base) {
        String b = Types.javaName(base);
        String id = b;
        for (int n = 1; !om.findUserObject(id).isEmpty(); n++)
            id = b + "_" + n;
        return id;
    }

    /** Replaces the abstract methods of an application class with those of its implementation. */
    private void rewriteAbstractMethods(JavaSource abs, List<MethodInfo> declared, List<MethodInfo> code,
                                        List<String> impImports) throws IOException {
        StringBuilder text = new StringBuilder(abs.text);
        StringBuilder decls = new StringBuilder();
        for (MethodInfo m : code) {
            decls.append(" public abstract ").append(m.result()).append(' ').append(m.name()).append('(');
            for (int i = 0; i < m.params().size(); i++)
                decls.append(i > 0 ? ", " : "").append(m.params().get(i).type()).append(' ').append(m.params().get(i).name());
            decls.append(");\n\n");
        }
        // the new declarations go before the closing brace, after everything that is removed
        text.insert((int) abs.classEnd, decls);
        List<MethodInfo> byPosition = new ArrayList<>(declared);
        byPosition.sort((a, b) -> Long.compare(b.start(), a.start()));
        for (MethodInfo m : byPosition) {
            int start = (int) m.start();
            int end = (int) m.end();
            int lineStart = text.lastIndexOf("\n", start - 1) + 1;
            if (text.substring(lineStart, start).isBlank())
                start = lineStart;
            int lineEnd = text.indexOf("\n", end);
            if (lineEnd >= 0 && text.substring(end, lineEnd).isBlank())
                end = lineEnd + 1;
            text.delete(start, end);
        }
        addImports(text, abs, impImports);
        Files.writeString(abs.file.toPath(), text.toString(), StandardCharsets.UTF_8);
    }

    /** Adds the imports of the implementation that the abstract class lacks. */
    private void addImports(StringBuilder text, JavaSource abs, List<String> impImports) {
        StringBuilder missing = new StringBuilder();
        for (String imp : impImports)
            if (!abs.imports.contains(imp))
                missing.append("import ").append(imp).append(";\n");
        if (missing.length() == 0)
            return;
        Matcher m = Pattern.compile("(?m)^(import|package)\\s[^;]*;[ \\t]*\\n").matcher(text);
        int at = 0;
        while (m.find())
            at = m.end();
        text.insert(at, missing);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private boolean removeMissing() {
        ProjectProperty pp = getProperty("removeMissing");
        return pp != null && "yes".equalsIgnoreCase(pp.value == null ? "" : pp.value.trim());
    }

    private <T> List<T> entities(Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Object o : om.getAllObjects())
            if (type.isInstance(o))
                result.add(type.cast(o));
        return result;
    }

    @SuppressWarnings("unchecked")
    private <T> List<T> elements(Enumeration<?> e) {
        List<T> result = new ArrayList<>();
        while (e.hasMoreElements())
            result.add((T) e.nextElement());
        return result;
    }

    private JavaSource parse(File f, List<Change> changes) {
        try {
            return JavaSource.parse(f);
        } catch (IOException e) {
            changes.add(Change.warning("Cannot read " + rel(f) + ": " + e.getMessage()));
            return null;
        }
    }

    private static List<File> javaFiles(File dir) throws IOException {
        try (var paths = Files.walk(dir.toPath())) {
            return paths.filter(p -> p.toString().endsWith(".java")).map(java.nio.file.Path::toFile)
                        .sorted().collect(Collectors.toList());
        }
    }

    private String rel(File f) {
        File project = gensrc.getParentFile();
        String p = f.getAbsolutePath();
        String base = project.getAbsolutePath() + File.separator;
        return p.startsWith(base) ? p.substring(base.length()) : p;
    }

    private static String signature(Method m) {
        StringBuilder sb = new StringBuilder(m.getName() == null ? "" : m.getName()).append('(');
        int i = 0;
        for (Enumeration<?> e = m.getParameterElements(); e.hasMoreElements(); i++)
            sb.append(i > 0 ? "," : "").append(Types.normalize(((MethodParameter) e.nextElement()).getType()));
        return sb.append(')').toString();
    }

    private static boolean sameParamNames(Method m, MethodInfo cm) {
        int i = 0;
        for (Enumeration<?> e = m.getParameterElements(); e.hasMoreElements(); i++)
            if (!cm.params().get(i).name().equals(((MethodParameter) e.nextElement()).getName()))
                return false;
        return true;
    }

    private static String describe(Method m) {
        StringBuilder sb = new StringBuilder();
        sb.append(m.getResult() == null || m.getResult().isBlank() ? "void" : m.getResult()).append(' ')
          .append(m.getName()).append('(');
        int i = 0;
        for (Enumeration<?> e = m.getParameterElements(); e.hasMoreElements(); i++) {
            MethodParameter p = (MethodParameter) e.nextElement();
            sb.append(i > 0 ? ", " : "").append(p.getType()).append(' ').append(p.getName());
        }
        return sb.append(')').toString();
    }

    private static String describe(MethodInfo m) {
        return m.result() + " " + m.name() + "("
               + m.params().stream().map(p -> p.type() + " " + p.name()).collect(Collectors.joining(", ")) + ")";
    }

    private static String normalizeCode(String code) {
        return code == null ? "" : code.replace("\r\n", "\n").stripTrailing();
    }

    private static int lines(String code) {
        String c = normalizeCode(code);
        return c.isEmpty() ? 0 : c.split("\n", -1).length;
    }

    private static List<String> sorted(Set<String> s) {
        List<String> l = new ArrayList<>(s);
        Collections.sort(l);
        return l;
    }

    /**
     * Command line: CodeSynchronizer &lt;specification.xml&gt; [--save]. Without --save it
     * only lists the changes; with it, applies all of them and saves the specification.
     * Run it from the editor folder (the project paths of the model are relative to it).
     */
    public static void main(String[] args) throws Exception {
        Log.initInstance(new PrintWriter(System.out, true));
        CodeSynchronizer sync = new CodeSynchronizer(args[0]);
        List<Change> changes = sync.analyse();
        if (args.length > 1 && args[1].equals("--save")) {
            System.out.println(sync.apply(changes));
            new PersistenceManager().save(new File(args[0]), sync.browser.getState());
        } else {
            for (Change c : changes)
                System.out.println("  " + c.kind.label + ": " + c.description);
            System.out.println(changes.size() + " differences (use --save to apply them)");
        }
        System.exit(0);
    }
}
