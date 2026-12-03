/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.jacamo;

import ingenias.editor.CodeLanguage;
import ingenias.editor.GUIResources;
import ingenias.editor.IDEState;
import ingenias.editor.ObjectManager;
import ingenias.editor.entities.Application;
import ingenias.editor.entities.Entity;
import ingenias.editor.entities.FileSpecMapping;
import ingenias.editor.entities.FrameFact;
import ingenias.editor.entities.INGENIASCodeComponent;
import ingenias.editor.entities.INGENIASComponent;
import ingenias.editor.entities.INGENIASObject;
import ingenias.editor.entities.Method;
import ingenias.editor.entities.MethodParameter;
import ingenias.editor.entities.Slot;
import ingenias.generator.browser.Browser;
import ingenias.generator.browser.Graph;
import ingenias.generator.browser.GraphEntity;
import ingenias.generator.browser.GraphEntityFactory;
import ingenias.generator.browser.GraphFactory;
import ingenias.generator.browser.GraphRelationship;
import ingenias.generator.browser.GraphRelationshipFactory;
import ingenias.generator.browser.GraphRole;
import ingenias.module.jacamo.Change.Kind;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Vector;
import java.util.stream.Collectors;

/**
 * Updates the model of the AgentSpeak profile from the code of its JaCaMo
 * project, as the IAF modules do for IAF projects:
 *
 *  - Plans (as CodeUploader): the rules between the marks of each .asl become
 *    the code of the code component (CDUsesCode) of their plan, task or agent;
 *    a component is created when the element had none. Of a rule as the
 *    generator writes it only the body is uploaded (its trigger and context
 *    come from the model); the block of a plan is in the .asl of each agent
 *    responsible for it, and the one changed is uploaded.
 *  - New rules of a plan (written in its block or in that of one of its
 *    tasks, with another label or without one): a new Task of the plan
 *    (WFContainsTask) in a Tasks and Goals diagram of the plan, with the
 *    goal it satisfies (GTSatisfies, the context as its SatisfactionBeliefs)
 *    or the event it consumes (WFConsumes), and a code component with its
 *    body (see analyseNewRule).
 *  - Environment (as AppLinker): the @OPERATION methods and defineObsProperty
 *    of the artifacts (src/env/tools) become the operations (Methods of the
 *    application, with their Parameters) and observable properties
 *    (FrameFact, EHasObservableProperty) of their EnvironmentApplication; the
 *    internal actions (src/agt/&lt;package&gt;) become the operations of their
 *    InternalApplication. Missing applications are created.
 *  - Python (see PythonBindings): the functions of the module of an artifact
 *    or library implemented in Python become its operations (their parameters
 *    the input parameters) and the properties it updates (jacamo_api.update) the
 *    observable properties of the artifact; the Java gateways generated for
 *    them are not read. A module of src/python that implements nothing yet is
 *    given to the application with its name, or to a new EnvironmentApplication.
 *
 * Nothing is changed until apply() runs the changes the user selected.
 */
public class JaCaMoSync {

    public enum Scope { CODE, ENVIRONMENT, ALL }

    public static final String CODE_DIAGRAM = "AgentSpeak code";
    public static final String ENV_DIAGRAM = "Environment from code";
    public static final String PYTHON_DIAGRAM = "Python code";
    public static final String TASKS_DIAGRAM = "Tasks from code";

    private final Browser browser;
    private final File project;
    private final ObjectManager om;
    /** The editor, if it runs inside it: new diagrams get its menus. */
    private final GUIResources resources;

    public JaCaMoSync(Browser browser, File project, GUIResources resources) {
        this.browser = browser;
        this.project = project;
        this.om = browser.getState().om;
        this.resources = resources;
    }

    /** Compares code and model; returns the changes needed (nothing is changed yet). */
    public List<Change> analyse(Scope scope) throws IOException {
        if (!new File(project, "src").isDirectory())
            throw new IOException("the JaCaMo project " + project + " has no src folder: generate the code first "
                                  + "(Modules > Code Generator > Jason/JaCaMo AgentSpeak generator)");
        List<Change> changes = new ArrayList<>();
        plannedIds.clear();
        if (scope != Scope.ENVIRONMENT)
            analyseRules(changes);
        if (scope != Scope.CODE) {
            // a part of the environment that cannot be read does not hide the other changes (the rules)
            analysePart(changes, "the artifacts (src/env)", () -> analyseArtifacts(changes));
            analysePart(changes, "the internal actions (src/agt)", () -> analyseInternalActions(changes));
            analysePart(changes, "the Python modules (" + PythonBindings.PYTHON_DIR + ")", () -> analysePython(changes));
        }
        return changes;
    }

    /** Analyses a part of the code; if it fails, a warning says so and the other changes are kept. */
    private void analysePart(List<Change> changes, String part, Change.Action analysis) {
        try {
            analysis.run();
        } catch (Exception e) {
            e.printStackTrace();
            changes.add(Change.warning("Cannot analyse " + part + ": " + e
                                       + ". The model is not updated from them; the other changes are listed"));
        }
    }

    // ── plans, tasks and agents (.asl) ──────────────────────────────────────

    private void analyseRules(List<Change> changes) throws IOException {
        // the blocks of each plan, task or agent, in the .asl of every agent that has it
        Map<String, Map<String, String>> blocks = new java.util.LinkedHashMap<>();
        for (GraphEntity agent : entities("Agent")) {
            File asl = new File(project, "src/agt/" + JaCaMoNames.aslFile(agent));
            if (!asl.isFile()) {
                changes.add(Change.warning("Agent " + q(agent.getID()) + " has no " + rel(asl)
                                           + ": generate the code first"));
                continue;
            }
            String text = Files.readString(asl.toPath(), StandardCharsets.UTF_8);
            for (Map.Entry<String, String> block : AslCode.blocks(text).entrySet())
                blocks.computeIfAbsent(block.getKey(), k -> new java.util.LinkedHashMap<>())
                      .putIfAbsent(rel(asl), block.getValue());
            for (String rule : AslCode.rulesOutsideBlocks(text))
                changes.add(Change.warning(rel(asl) + ": the rule " + q(abbrev(rule)) + " is outside the "
                        + "//#start_node and //#end_node marks, so it is lost when the code is generated again. "
                        + "Move it into the block of the agent (//#start_node:" + agent.getID() + ")"));
        }
        // the .asl files generated before for agents that are no longer in the model (removed or
        // renamed): the rules written in them can still be uploaded
        Set<String> read = new HashSet<>();
        for (GraphEntity agent : entities("Agent"))
            read.add(JaCaMoNames.aslFile(agent));
        File[] others = new File(project, "src/agt").listFiles((d, n) -> n.endsWith(".asl") && !read.contains(n));
        for (File asl : others == null ? new File[0] : others) {
            String text = Files.readString(asl.toPath(), StandardCharsets.UTF_8);
            if (!text.contains("generated by the IDK from the AgentSpeak"))
                continue;
            for (Map.Entry<String, String> block : AslCode.blocks(text).entrySet())
                blocks.computeIfAbsent(block.getKey(), k -> new java.util.LinkedHashMap<>())
                      .putIfAbsent(rel(asl), block.getValue());
        }
        for (Map.Entry<String, Map<String, String>> block : blocks.entrySet())
            analyseBlock(block.getKey(), block.getValue(), changes);
    }

    /**
     * The block of a plan, task or agent in the .asl files that have it (the
     * code of a plan is in those of all the agents responsible for it): the
     * one changed is uploaded; if it is changed in several files in different
     * ways, nothing is uploaded and a warning says so.
     */
    private void analyseBlock(String id, Map<String, String> versions, List<Change> changes) {
        GraphEntity element = browser.findEntity(id);
        if (element == null && versions.values().stream().allMatch(String::isBlank))
            return;
        if (element == null) {
            changes.add(Change.warning(String.join(", ", versions.keySet()) + ": the block " + q(id) + " belongs to "
                                       + "no element of the model (renamed or removed?); its rules are not uploaded"));
            return;
        }
        // the new rules of a plan, written in its block or in that of one of its tasks, become new tasks
        GraphEntity plan = ownerPlan(element);
        if (plan != null) {
            Map<String, String> own = new java.util.LinkedHashMap<>();
            List<NewRule> added = new ArrayList<>();
            for (Map.Entry<String, String> v : versions.entrySet())
                own.put(v.getKey(), ownRules(element, plan, v.getValue(), v.getKey(), added, changes));
            versions = own;
            for (NewRule n : added)
                analyseNewRule(n, changes);
        }
        Map<String, String> changed = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, String> v : versions.entrySet())
            if (isChanged(element, v.getValue()) && changed.values().stream().noneMatch(r -> AslCode.same(r, v.getValue())))
                changed.put(v.getKey(), v.getValue());
        if (changed.size() > 1) {
            changes.add(Change.warning("The rules of " + element.getType() + " " + q(id) + " are changed in a "
                    + "different way in " + String.join(" and ", changed.keySet()) + ", so they are not uploaded. "
                    + "Leave the change in one of them (the code of a plan or task goes into the .asl of every agent "
                    + "responsible for it) and synchronize again"));
            return;
        }
        if (!changed.isEmpty())
            analyseBlock(element, changed.values().iterator().next(), changed.keySet().iterator().next(), changes);
    }

    // ── new rules of a plan: new tasks ───────────────────────────────────────

    /** A rule written in the block of a plan or task of a plan that is of no element of the model yet. */
    private record NewRule(AslCode.Rule rule, GraphEntity element, GraphEntity plan, String file) {}

    /** The plan whose rules are in the block of an element: itself, or the plan that contains a task; or null. */
    private GraphEntity ownerPlan(GraphEntity element) {
        if (element.getType().equals("Plan"))
            return element;
        return element.getType().equals("Task") ? container(element) : null;
    }

    /**
     * The rules of the block of a plan or task (of a plan) that are its own,
     * as the text of the block: those with its label, or, without label, the
     * same as one of its rules or with the trigger and context of one of its
     * rules without label (its body changed). The others are added to the new
     * rules of the plan, unless they are already the rules of one of its tasks
     * (the .asl is not generated again yet) or of another element (a warning).
     * Without other rules the text is the same; with only other rules, its own
     * are those the model generates (unchanged).
     */
    private String ownRules(GraphEntity element, GraphEntity plan, String text, String file, List<NewRule> added,
                            List<Change> changes) {
        List<AslCode.Rule> rules = AslCode.splitRules(text);
        List<AslCode.Rule> generated = generatedRules(element);
        Set<String> labels = new HashSet<>();
        for (AslCode.Rule g : generated)
            if (g.label() != null)
                labels.add(g.label());
        List<AslCode.Rule> own = new ArrayList<>();
        Set<Integer> used = new HashSet<>();
        boolean others = false;
        for (AslCode.Rule r : rules) {
            if (!r.isPlan() || (r.label() != null && labels.contains(r.label())) || matches(r, generated, used)) {
                own.add(r);
                continue;
            }
            others = true;
            GraphEntity labelled = r.label() == null ? null : partLabelled(plan, element, r.label());
            if (labelled != null) {
                if (generatedRules(labelled).stream().noneMatch(g -> AslCode.sameRule(g, r)))
                    changes.add(Change.warning(file + ": the rule @" + r.label() + " in the block of " + element.getType()
                            + " " + q(element.getID()) + " is a rule of " + labelled.getType() + " " + q(labelled.getID())
                            + " (its label), so it is not uploaded. Move it into the block of " + q(labelled.getID())
                            + " (//#start_node:" + labelled.getID() + "), or give it another label to make it a new task"));
                continue;
            }
            // already a task of the plan (uploaded before the code is generated again), or in another .asl
            boolean known = false;
            for (GraphEntity part : parts(plan))
                known = known || generatedRules(part).stream().anyMatch(g -> AslCode.sameRule(g, r));
            known = known || added.stream().anyMatch(n -> n.plan().getID().equals(plan.getID())
                                                          && AslCode.sameRule(n.rule(), r));
            if (!known)
                added.add(new NewRule(r, element, plan, file));
        }
        if (!others)
            return text;
        if (own.isEmpty())
            return generatedText(element);
        return own.stream().map(AslCode.Rule::text).collect(Collectors.joining("\n\n"));
    }

    /**
     * Whether a rule without label is one of the rules of an element (not yet
     * matched): the same one, or one without label with the same trigger and
     * context (its body changed).
     */
    private static boolean matches(AslCode.Rule r, List<AslCode.Rule> generated, Set<Integer> used) {
        if (r.label() != null)
            return false;
        for (int pass = 0; pass < 2; pass++)
            for (int i = 0; i < generated.size(); i++) {
                AslCode.Rule g = generated.get(i);
                if (used.contains(i))
                    continue;
                boolean match = pass == 0 ? AslCode.sameRule(g, r)
                    : g.label() == null && g.isPlan()
                      && g.trigger().replaceAll("\\s+", "").equals(r.trigger().replaceAll("\\s+", ""))
                      && g.context().replaceAll("\\s+", "").equals(r.context().replaceAll("\\s+", ""));
                if (match) {
                    used.add(i);
                    return true;
                }
            }
        return false;
    }

    /** The plan and the tasks and plans it contains (WFContainsTask). */
    private List<GraphEntity> parts(GraphEntity plan) {
        List<GraphEntity> result = new ArrayList<>();
        result.add(plan);
        for (GraphEntity e : related(plan, "WFContainsTask"))
            if ((e.getType().equals("Task") || e.getType().equals("Plan")) && plan.getID().equals(idOf(container(e))))
                result.add(e);
        return result;
    }

    /** The part of a plan (but the element) whose rules have a label: named after it or labelled so. */
    private GraphEntity partLabelled(GraphEntity plan, GraphEntity element, String label) {
        for (GraphEntity part : parts(plan)) {
            if (part.getID().equals(element.getID()))
                continue;
            if (JaCaMoNames.atom(part.getID()).equals(label)
                    || generatedRules(part).stream().anyMatch(g -> label.equals(g.label())))
                return part;
        }
        return null;
    }

    /** The rules the generator writes for a plan or task with the model as it is. */
    private List<AslCode.Rule> generatedRules(GraphEntity element) {
        return AslCode.splitRules(generatedText(element));
    }

    private String generatedText(GraphEntity element) {
        INGENIASCodeComponent component = codeComponent(element);
        String current = component == null ? "" : nullToEmpty(component.getCode());
        List<String> triggers = triggers(element);
        return AslCode.rules(triggers, JaCaMoNames.contexts(element, triggers), JaCaMoNames.atom(element.getID()),
                             current, "");
    }

    /**
     * A new rule of a plan: a new Task the plan contains (WFContainsTask), in
     * a Tasks and Goals diagram of the plan, with a code component with its
     * body. Its trigger and context become the model: a goal (+!g), the goal it
     * satisfies (GTSatisfies; a new Goal if there is none with that name) and
     * its context, beliefs of the model, the condition (SatisfactionBeliefs);
     * a perception or signal (+tick(N)), the event it consumes (WFConsumes).
     * A rule they cannot give (another context, trigger or variables) is
     * kept whole as the code of the task.
     */
    private void analyseNewRule(NewRule n, List<Change> changes) {
        AslCode.Rule r = n.rule();
        GraphEntity plan = n.plan();
        String taskId = plannedId(r.label() != null ? r.label()
                                  : JaCaMoNames.atom(plan.getID()) + "_" + AslCode.triggerName(r.trigger()));
        String t = r.trigger().replaceAll("\\s+", "");
        List<String> terms = AslCode.contextTerms(r.context());
        GraphEntity goal = null, event = null;
        String newGoal = null, whole = null;
        List<GraphEntity> beliefs = new ArrayList<>();
        if (t.matches("\\+![a-z][A-Za-z0-9_]*(\\(.*\\))?")) {
            String name = AslCode.triggerName(t);
            if (t.contains("("))
                whole = "its goal has arguments (" + r.trigger().strip() + "), which the rule written for a Goal does not";
            goal = goalNamed(name);
            boolean inherited = goal == null && name.equals(JaCaMoNames.atom(plan.getID()))
                                && satisfiedGoals(plan).isEmpty();
            if (goal == null && !inherited) {
                if (om.findUserObject(name).isEmpty())
                    newGoal = name;
                else
                    whole = "the goal " + name + " is not a Goal of the model, and " + q(name) + " is another element";
            }
            for (String term : terms) {
                GraphEntity b = beliefWithPattern(term);
                if (b == null || inherited) {
                    whole = inherited ? "a task without goal has no condition"
                            : "its context " + r.context() + " is not made of beliefs of the model as a condition writes "
                              + "them (FrameFacts with the values of their slots, _ for a slot without value)";
                    break;
                }
                beliefs.add(b);
            }
        } else if (t.startsWith("+") && !t.startsWith("+!") && !t.startsWith("+?")) {
            for (GraphEntity e : allEvents())
                if (AslCode.triggerName(JaCaMoNames.triggerEvent(e, browser)).equals(AslCode.triggerName(t)))
                    event = e;
            if (event == null)
                whole = "no event of the model stands for " + r.trigger();
            else if (!AslCode.same(JaCaMoNames.triggerEvent(event, browser).replaceAll("\\s+", ""), t))
                whole = "the event " + q(event.getID()) + " triggers " + JaCaMoNames.triggerEvent(event, browser)
                        + ", with other variables";
            else if (!terms.isEmpty())
                whole = "the rule of a perception or signal has no condition in the model";
        } else {
            whole = "its trigger " + r.trigger() + " is not a goal (+!g), perception or signal";
        }
        if (whole != null)
            beliefs.clear();
        String code = whole != null ? r.text() : r.body();
        String diagram = tasksDiagramName(plan);
        StringBuilder what = new StringBuilder("New rule " + headline(r) + " in the block of " + n.element().getType()
                + " " + q(n.element().getID()) + " (" + n.file() + "): create the Task " + q(taskId) + " of plan "
                + q(plan.getID()) + " (WFContainsTask, diagram " + q(diagram) + ")");
        if (goal != null)
            what.append(" that satisfies the goal ").append(q(goal.getID())).append(" (GTSatisfies");
        else if (newGoal != null)
            what.append(" that satisfies the new Goal ").append(q(newGoal)).append(" (GTSatisfies");
        if (!beliefs.isEmpty())
            what.append(", with the condition ").append(String.join(" & ", terms)).append(" as SatisfactionBeliefs");
        if (goal != null || newGoal != null)
            what.append(")");
        if (event != null)
            what.append(" triggered by the event ").append(q(event.getID())).append(" (WFConsumes)");
        what.append(", and the code component ").append(q(taskId + "_code")).append(" with ")
            .append(whole == null ? "its body" : "the whole rule, as " + whole);
        String goalName = newGoal;
        GraphEntity goalOf = goal, eventOf = event;
        changes.add(new Change(Kind.NEW_ENTITY, what.toString(),
                               () -> createTask(plan, taskId, goalOf, goalName, eventOf, beliefs, code)));
        // a rule with the trigger and the condition of another one: only one of them runs
        String condition = String.join("&", terms).replaceAll("\\s+", "");
        for (GraphEntity part : parts(plan))
            for (AslCode.Rule g : generatedRules(part))
                if (g.isPlan() && g.trigger().replaceAll("\\s+", "").equals(t)
                        && String.join("&", AslCode.contextTerms(g.context())).replaceAll("\\s+", "").equals(condition)) {
                    changes.add(Change.warning("The new task " + q(taskId) + " and " + part.getType() + " "
                            + q(part.getID()) + " have a rule for " + AslCode.event(r.trigger()) + " with "
                            + (terms.isEmpty() ? "no condition" : "the same condition, " + r.context().strip())
                            + ": Jason runs only the first one (the tasks of a plan go before its own code; those "
                            + "with a condition first). Give them different conditions or join them"));
                    return;
                }
    }

    /** A rule in a line: @label +!goal : context. */
    private static String headline(AslCode.Rule r) {
        String h = (r.label() == null ? "" : "@" + r.label() + " ") + r.trigger()
                   + (AslCode.TRUE.equals(r.context()) ? "" : " : " + r.context());
        return abbrev(h.replaceAll("\\s+", " "));
    }

    /** An id for a new element not used in the model nor by the changes analysed before. */
    private String plannedId(String base) {
        String b = JaCaMoNames.safe(base);
        String id = b;
        for (int n = 1; !om.findUserObject(id).isEmpty() || plannedIds.contains(id); n++)
            id = b + "_" + n;
        plannedIds.add(id);
        return id;
    }

    private final Set<String> plannedIds = new HashSet<>();

    private GraphEntity goalNamed(String atom) {
        for (String type : new String[] {"Goal", "StateGoal"})
            for (GraphEntity g : entities(type))
                if (JaCaMoNames.atom(g.getID()).equals(atom))
                    return g;
        return null;
    }

    /** The belief (FrameFact) whose pattern (count(_), ready) is a term of a context. */
    private GraphEntity beliefWithPattern(String term) {
        String t = term.replaceAll("\\s+", "");
        for (GraphEntity f : entities("FrameFact"))
            if (JaCaMoNames.beliefPattern(f).replaceAll("\\s+", "").equals(t))
                return f;
        return null;
    }

    private List<GraphEntity> allEvents() {
        List<GraphEntity> result = new ArrayList<>();
        for (String type : new String[] {"ApplicationEventSlots", "ApplicationEvent", "GeneralEvent", "CommunicationEvent"})
            result.addAll(entities(type));
        return result;
    }

    /** The name of the diagram where the tasks of a plan are created: a Tasks and Goals diagram where it is. */
    private String tasksDiagramName(GraphEntity plan) {
        for (Graph g : browser.getGraphs())
            if (g.getType().equals("TasksAndGoalsModel") && contains(g, plan.getID()))
                return g.getName();
        return TASKS_DIAGRAM;
    }

    private void createTask(GraphEntity plan, String taskId, GraphEntity goal, String newGoal, GraphEntity event,
                            List<GraphEntity> beliefs, String code) throws Exception {
        Graph g = diagram(tasksDiagramName(plan), "TasksAndGoalsModel");
        if (!contains(g, plan.getID())) {
            ef().reuseEntity(plan.getID(), g);
            placeNear(g, cellOf(g, plan.getID()), 60, 60, List.of());
        }
        String id = freeId(taskId);
        ef().createEntity("Task", id, g);
        fit(g, id);
        // where its links with the plan and with the goal or event already in the diagram can be read
        List<String> partners = new ArrayList<>(List.of(plan.getID()));
        if (goal != null && contains(g, goal.getID()))
            partners.add(goal.getID());
        if (event != null && contains(g, event.getID()))
            partners.add(event.getID());
        place(g, id, plan.getID(), Side.BELOW, partners.toArray(new String[0]));
        connect(g, "WFContainsTask", plan.getID(), id);
        String goalId = goal != null ? goal.getID() : null;
        if (newGoal != null) {
            GraphEntity created = goalNamed(newGoal);   // by the rule of another new task
            goalId = created != null ? created.getID() : freeId(newGoal);
            if (created == null) {
                ef().createEntity("Goal", goalId, g);
                fit(g, goalId);
                place(g, goalId, id, Side.RIGHT);
            }
        }
        if (goalId != null) {
            if (!contains(g, goalId)) {
                ef().reuseEntity(goalId, g);
                place(g, goalId, id, Side.RIGHT);
            }
            GraphRelationship sat = connect(g, "GTSatisfies", id, goalId);
            if (sat instanceof ingenias.generator.browser.GraphRelationshipImp
                    && ((ingenias.generator.browser.GraphRelationshipImp) sat).getNAryEdge()
                       instanceof ingenias.editor.entities.GTSatisfies) {
                ingenias.editor.entities.GTSatisfies rel = (ingenias.editor.entities.GTSatisfies)
                        ((ingenias.generator.browser.GraphRelationshipImp) sat).getNAryEdge();
                for (GraphEntity b : beliefs)
                    rel.addSatisfactionBeliefs((FrameFact) entity(b.getID()));
            }
        }
        if (event != null) {
            if (!contains(g, event.getID())) {
                ef().reuseEntity(event.getID(), g);
                place(g, event.getID(), id, Side.LEFT);
            }
            connect(g, "WFConsumes", id, event.getID());
        }
        createCodeComponent(browser.findEntity(id), code);
    }

    private static String idOf(GraphEntity e) {
        return e == null ? null : e.getID();
    }

    /** Whether the rules of a block are not those the model generates. */
    private boolean isChanged(GraphEntity element, String rules) {
        String id = element.getID();
        INGENIASCodeComponent component = codeComponent(element);
        String current = component == null ? "" : nullToEmpty(component.getCode());
        if (element.getType().equals("Agent"))
            return !AslCode.same(rules, current) && !(rules.isBlank() && current.isBlank());
        // a belief defined by a rule: head :- code
        if (element.getType().equals("FrameFact"))
            return !AslCode.same(rules, AslCode.beliefRule(JaCaMoNames.ruleHead(element), current))
                   && !AslCode.same(rules, current) && !(rules.isBlank() && current.isBlank());
        List<String> triggers = triggers(element);
        String generated = AslCode.rules(triggers, JaCaMoNames.contexts(element, triggers), JaCaMoNames.atom(id),
                                         current, "");
        // as the previous version of the generator wrote it (trigger named after the plan or task, no label)
        String previous = AslCode.rules(trigger(element), current, "");
        if (AslCode.same(rules, generated) || AslCode.same(rules, current) || AslCode.same(rules, previous))
            return false;
        if (rules.isBlank() && current.isBlank())
            return false;
        // the rule written for an element without code is not code of the user
        return !(component == null && rules.contains(".print(\"TODO: "));
    }

    private void analyseBlock(GraphEntity element, String rules, String file, List<Change> changes) {
        String id = element.getID();
        INGENIASCodeComponent component = codeComponent(element);
        // a rule as the generator writes it whose body is changed: only the body is uploaded,
        // so that its trigger and its context (the condition of the task) still come from the model
        if (element.getType().equals("FrameFact")) {
            // a rule as the generator writes it: only its body is uploaded, its head comes from the model
            String body = AslCode.beliefBody(rules, JaCaMoNames.ruleHead(element));
            if (body != null && (component == null || !AslCode.isBeliefRules(nullToEmpty(component.getCode()))))
                rules = body;
        } else if (!element.getType().equals("Agent")) {
            List<String> triggers = triggers(element);
            String body = AslCode.body(rules, triggers, JaCaMoNames.contexts(element, triggers),
                                       JaCaMoNames.atom(id));
            if (body != null && (component == null || !AslCode.isCompleteRules(nullToEmpty(component.getCode()))))
                rules = body;
        }
        final String code = rules;
        String what = element.getType() + " " + q(id);
        if (component != null) {
            changes.add(new Change(Kind.CODE, "Code of " + what + ": update its code component "
                                   + q(component.getId()) + " with the rules of " + file + " (" + lines(code) + " lines)",
                                   () -> setRules(component, code)));
        } else {
            changes.add(new Change(Kind.NEW_ENTITY, "Code of " + what + ": create the code component "
                                   + q(id + "_code") + " with the rules of " + file + " and join it with CDUsesCode "
                                   + "(diagram " + q(CODE_DIAGRAM) + ")",
                                   () -> createCodeComponent(element, code)));
        }
    }

    /**
     * The triggers of the rules of a plan or task, as the generator writes
     * them: the signals it consumes (WFConsumes); else the goals it satisfies
     * (GTSatisfies); both with the arrival of the messages it receives
     * (UIColaborates, see JaCaMoMessages); for one without them that a plan
     * contains (WFContainsTask), those of that plan; else that plan or itself.
     */
    private List<String> triggers(GraphEntity element) {
        // the rules of a trigger itself (its code component): the perception or signal it stands for
        if (JaCaMoNames.isEvent(element))
            return List.of(JaCaMoNames.triggerEvent(element, browser));
        // the messages it receives (UIExecutes of their UIColaborates) trigger it too
        List<String> messages = JaCaMoMessages.receptionTriggers(element);
        // the perceptions and signals (events) it consumes (WFConsumes) trigger it first
        List<String> signals = new ArrayList<>();
        for (GraphEntity e : related(element, "WFConsumes"))
            if (JaCaMoNames.isEvent(e) && !signals.contains(JaCaMoNames.triggerEvent(e, browser)))
                signals.add(JaCaMoNames.triggerEvent(e, browser));
        if (!signals.isEmpty())
            return JaCaMoMessages.merge(signals, messages);
        // a task triggered by messages satisfies its goals by reacting to them (as the generator)
        if (!messages.isEmpty())
            return messages;
        List<String> goals = satisfiedGoals(element);
        GraphEntity plan = container(element);
        if (goals.isEmpty() && plan != null)
            goals = satisfiedGoals(plan);
        if (goals.isEmpty())
            goals = List.of(trigger(element));
        return goals;
    }

    private List<String> satisfiedGoals(GraphEntity element) {
        List<String> goals = new ArrayList<>();
        for (GraphEntity g : related(element, "GTSatisfies"))
            if ((g.getType().equals("Goal") || g.getType().equals("StateGoal"))
                    && !goals.contains(JaCaMoNames.atom(g.getID())))
                goals.add(JaCaMoNames.atom(g.getID()));
        return goals;
    }

    /** The goal named after the plan or task (the trigger without GTSatisfies). */
    private String trigger(GraphEntity element) {
        GraphEntity plan = container(element);
        return JaCaMoNames.atom((plan != null ? plan : element).getID());
    }

    /** The plan that contains a task or plan (the source of a WFContainsTask whose target it is), or null. */
    private GraphEntity container(GraphEntity element) {
        for (Object o : element.getAllRelationships()) {
            if (!(o instanceof GraphRelationship) || !"WFContainsTask".equals(((GraphRelationship) o).getType()))
                continue;
            GraphEntity source = null;
            boolean target = false;
            for (GraphRole role : ((GraphRelationship) o).getRoles()) {
                try {
                    GraphEntity player = role.getPlayer();
                    if (player == null)
                        continue;
                    if (player.getID().equals(element.getID()))
                        target = target || role.getName().endsWith("target");
                    else if (player.getType().equals("Plan") && role.getName().endsWith("source"))
                        source = player;
                } catch (Exception ex) {
                    // role without player
                }
            }
            if (target && source != null)
                return source;
        }
        return null;
    }

    /**
     * The code component that gives the rules of an element to the .asl file:
     * one in AgentSpeak (or without Language), as the generator chooses it. A
     * component in another language never receives AgentSpeak rules.
     */
    private INGENIASCodeComponent codeComponent(GraphEntity element) {
        for (GraphEntity c : related(element, "CDUsesCode")) {
            Entity e = entity(c.getID());
            if (!(e instanceof INGENIASCodeComponent))
                continue;
            String language = CodeLanguage.of(e.getClass().getSimpleName(), ((INGENIASCodeComponent) e).getLanguage());
            if (language.isEmpty() || language.equals(CodeLanguage.AGENTSPEAK))
                return (INGENIASCodeComponent) e;
        }
        return null;
    }

    /** Gives the rules to a code component, which is then AgentSpeak code. */
    private static void setRules(INGENIASCodeComponent component, String rules) {
        component.setCode(rules);
        component.setLanguage(CodeLanguage.AGENTSPEAK);
    }

    private void createCodeComponent(GraphEntity element, String rules) throws Exception {
        Graph g = diagram(CODE_DIAGRAM, "ComponentDiagram");
        String id = freeId(element.getID() + "_code");
        ef().createEntity("AslCodeComponent", id, g);
        setRules((INGENIASCodeComponent) entity(id), rules);
        fit(g, id);
        if (!contains(g, element.getID())) {
            // a new row under what the diagram has
            ef().reuseEntity(element.getID(), g);
            placeNear(g, cellOf(g, element.getID()), 60, bottom(g, element.getID(), id) + 70, List.of());
        }
        place(g, id, element.getID(), Side.RIGHT);
        connect(g, "CDUsesCode", element.getID(), id);
    }

    // ── artifacts (src/env/tools) ───────────────────────────────────────────

    private void analyseArtifacts(List<Change> changes) throws IOException {
        File env = new File(project, "src/env");
        for (File f : javaFiles(env)) {
            if (isGateway(f))
                continue; // generated from the model: its code is the Python module
            JavaClassInfo cls = parse(f, changes);
            if (cls == null || !cls.isArtifact())
                continue;
            GraphEntity app = null;
            for (GraphEntity a : entities("EnvironmentApplication"))
                if (JaCaMoNames.artifactClass(a).equals(cls.qualifiedName()))
                    app = a;
            if (app == null) {
                if (!cls.packageName.equals(JaCaMoNames.ARTIFACTS_PACKAGE)) {
                    changes.add(Change.warning(rel(f) + ": artifact " + cls.qualifiedName() + " is not in the package "
                            + JaCaMoNames.ARTIFACTS_PACKAGE + ", where the generator writes the artifacts of the "
                            + "EnvironmentApplications, so it is not added to the model"));
                    continue;
                }
                changes.add(new Change(Kind.NEW_ENTITY, "Artifact " + cls.qualifiedName() + " (" + rel(f) + "): create the "
                        + "EnvironmentApplication " + q(cls.className) + " with " + cls.operations.size() + " operations and "
                        + cls.properties.size() + " observable properties (diagram " + q(ENV_DIAGRAM) + ")",
                        () -> createArtifact(cls)));
                continue;
            }
            analyseOperations(app, cls.operations, rel(f), changes, true);
            analyseProperties(app, cls, rel(f), changes);
        }
    }

    private void analyseOperations(GraphEntity provider, List<JavaClassInfo.Operation> code, String file,
                                   List<Change> changes, boolean withParams) {
        List<Method> modelOps = methods(provider);
        for (JavaClassInfo.Operation op : code) {
            Method existing = null;
            for (Method m : modelOps)
                if (opName(m).equals(op.name()))
                    existing = m;
            String what = provider.getType() + " " + q(provider.getID());
            if (existing == null) {
                changes.add(new Change(Kind.NEW_ENTITY, "Operation " + op.name() + signature(op) + " of " + what + " ("
                        + file + "): add the Method " + q(op.name()) + " to the application",
                        () -> createOperation(provider, op, withParams)));
            } else if (withParams && !sameParameters(existing, op.params())) {
                Method method = existing;
                changes.add(new Change(Kind.MODEL, "Operation " + op.name() + " of " + what + ": its parameters become "
                        + "those of the code " + signature(op) + " (" + file + ")",
                        () -> setParameters(method, op.params())));
            }
        }
        for (Method m : modelOps)
            if (code.stream().noneMatch(op -> op.name().equals(opName(m))))
                changes.add(Change.warning("Operation " + q(opName(m)) + " of " + provider.getType() + " "
                        + q(provider.getID()) + " is in the model (Methods) but not in " + file + "; remove it from the "
                        + "model if it is no longer used"));
    }

    private void analyseProperties(GraphEntity app, JavaClassInfo cls, String file, List<Change> changes) {
        List<GraphEntity> modelProps = related(app, "EHasObservableProperty");
        for (JavaClassInfo.ObsProperty p : cls.properties) {
            boolean found = modelProps.stream().anyMatch(m -> JaCaMoNames.atom(m.getID()).equals(p.name()));
            if (!found)
                changes.add(new Change(Kind.NEW_ENTITY, "Observable property " + p.name() + " of EnvironmentApplication "
                        + q(app.getID()) + " (" + file + "): create the FrameFact " + q(p.name()) + " with "
                        + p.values().size() + " slots and join it with EHasObservableProperty",
                        () -> createProperty(app.getID(), p)));
        }
        for (GraphEntity m : modelProps)
            if (cls.properties.stream().noneMatch(p -> p.name().equals(JaCaMoNames.atom(m.getID()))))
                changes.add(Change.warning("Observable property " + q(m.getID()) + " of EnvironmentApplication "
                        + q(app.getID()) + " is in the model but " + file + " does not define it (defineObsProperty)"));
    }

    // ── internal actions (src/agt/<package>) ────────────────────────────────

    private void analyseInternalActions(List<Change> changes) throws IOException {
        Map<String, List<JavaClassInfo>> byPackage = new java.util.TreeMap<>();
        for (File f : javaFiles(new File(project, "src/agt"))) {
            if (isGateway(f))
                continue; // generated from the model: its code is the Python module
            JavaClassInfo cls = parse(f, changes);
            if (cls != null && cls.isInternalAction())
                byPackage.computeIfAbsent(cls.packageName, k -> new ArrayList<>()).add(cls);
        }
        for (Map.Entry<String, List<JavaClassInfo>> pkg : byPackage.entrySet()) {
            List<JavaClassInfo.Operation> ops = new ArrayList<>();
            for (JavaClassInfo c : pkg.getValue())
                ops.add(new JavaClassInfo.Operation(c.className, List.of()));
            GraphEntity lib = null;
            for (GraphEntity l : entities("InternalApplication"))
                if (JaCaMoNames.internalPackage(l).equals(pkg.getKey()))
                    lib = l;
            String folder = "src/agt/" + pkg.getKey().replace('.', '/');
            if (lib == null) {
                changes.add(new Change(Kind.NEW_ENTITY, "Internal actions of the package " + pkg.getKey() + " (" + folder
                        + "): create the InternalApplication " + q(pkg.getKey()) + " with the operations "
                        + ops.stream().map(JavaClassInfo.Operation::name).collect(Collectors.joining(", "))
                        + " (diagram " + q(ENV_DIAGRAM) + ")", () -> createLibrary(pkg.getKey(), ops)));
                continue;
            }
            // the parameters of an internal action are not declared in its code: the slots of the model stay
            analyseOperations(lib, ops, folder, changes, false);
        }
    }

    // ── Python modules (src/python) ─────────────────────────────────────────

    private void analysePython(List<Change> changes) throws IOException {
        PythonBindings python = PythonBindings.of(browser);
        for (PythonBindings.Binding b : python.byEntity.values()) {
            File module = new File(project, b.path());
            if (!module.isFile()) {
                changes.add(Change.warning(b.entity().getType() + " " + q(b.entity().getID()) + " is implemented in "
                        + b.path() + ", which does not exist: generate the code first"));
                continue;
            }
            PythonModule m = parsePython(module);
            analysePythonOperations(b, m, changes);
            if (b.isArtifact())
                for (JavaClassInfo.ObsProperty p : m.properties)
                    if (related(b.entity(), "EHasObservableProperty").stream()
                            .noneMatch(f -> JaCaMoNames.atom(f.getID()).equals(p.name())))
                        changes.add(new Change(Kind.NEW_ENTITY, "Observable property " + p.name() + " of "
                                + "EnvironmentApplication " + q(b.entity().getID()) + " (jacamo_api.update in " + b.path()
                                + "): create the FrameFact " + q(p.name()) + " with " + p.values().size()
                                + " slots and join it with EHasObservableProperty",
                                () -> createProperty(b.entity().getID(), withoutValues(p))));
        }
        // modules that implement nothing yet
        Set<String> bound = new HashSet<>();
        for (PythonBindings.Binding b : python.byEntity.values())
            bound.add(b.file());
        File dir = new File(project, PythonBindings.PYTHON_DIR);
        for (File f : pythonFiles(dir)) {
            String file = dir.toPath().relativize(f.toPath()).toString().replace('\\', '/');
            if (bound.contains(file) || PythonBindings.RUNTIME_FILES.contains(file) || f.getName().startsWith("_"))
                continue;
            PythonModule m = parsePython(f);
            String stem = f.getName().substring(0, f.getName().length() - 3);
            GraphEntity app = null;
            for (String type : new String[] {"EnvironmentApplication", "InternalApplication"})
                for (GraphEntity e : entities(type))
                    if (JaCaMoNames.atom(e.getID()).equalsIgnoreCase(JaCaMoNames.atom(stem)) && python.get(e) == null)
                        app = e;
            List<JavaClassInfo.Operation> ops = operations(m, true);
            String names = ops.stream().map(JavaClassInfo.Operation::name).collect(Collectors.joining(", "));
            if (app != null) {
                GraphEntity target = app;
                changes.add(new Change(Kind.NEW_ENTITY, "Python module " + rel(f) + ": implement " + app.getType() + " "
                        + q(app.getID()) + " with it, creating the INGENIASComponent " + q(stem + "_py") + " (Language "
                        + "Python) that realizes it (diagram " + q(PYTHON_DIAGRAM) + "); its functions are its operations",
                        () -> createPythonComponent(target.getID(), file)));
            } else {
                String id = JaCaMoNames.className(stem);
                changes.add(new Change(Kind.NEW_ENTITY, "Python module " + rel(f) + ": create the EnvironmentApplication "
                        + q(id) + " (an artifact implemented in Python) with the operations " + (names.isEmpty() ? "(none)" : names)
                        + " and " + m.properties.size() + " observable properties, and the INGENIASComponent "
                        + q(stem + "_py") + " (Python) that realizes it (diagrams " + q(ENV_DIAGRAM) + " and "
                        + q(PYTHON_DIAGRAM) + ")", () -> createPythonArtifact(id, file, m)));
            }
        }
    }

    /** A Python module; an error names the file (one that is not UTF-8 cannot be read). */
    private PythonModule parsePython(File f) throws IOException {
        try {
            return PythonModule.parse(f);
        } catch (java.nio.charset.CharacterCodingException e) {
            throw new IOException(rel(f) + " is not UTF-8 text (save it in UTF-8)", e);
        } catch (IOException e) {
            throw new IOException(rel(f) + ": " + e.getMessage(), e);
        }
    }

    /** The functions of a module that are operations (not init, pycall or private ones). */
    private static List<JavaClassInfo.Operation> operations(PythonModule m, boolean artifact) {
        List<JavaClassInfo.Operation> ops = new ArrayList<>();
        for (PythonModule.Function f : m.functions)
            if (!f.name().startsWith("_") && !f.name().equals(PythonBindings.PYCALL)
                    && !(artifact && f.name().equals(PythonBindings.INIT)))
                ops.add(new JavaClassInfo.Operation(f.name(), f.params()));
        return ops;
    }

    /** As analyseOperations, comparing only the input slots (the outputs are what the function returns). */
    private void analysePythonOperations(PythonBindings.Binding b, PythonModule m, List<Change> changes) {
        GraphEntity provider = b.entity();
        List<Method> modelOps = methods(provider);
        List<JavaClassInfo.Operation> code = operations(m, b.isArtifact());
        String what = provider.getType() + " " + q(provider.getID());
        for (JavaClassInfo.Operation op : code) {
            Method existing = null;
            for (Method mo : modelOps)
                if (opName(mo).equals(op.name()))
                    existing = mo;
            if (existing == null) {
                changes.add(new Change(Kind.NEW_ENTITY, "Function " + op.name() + signature(op) + " of " + b.path()
                        + ": add the operation (Method) " + q(op.name()) + " to " + what,
                        () -> createOperation(provider, op, true)));
            } else {
                Method method = existing;
                if (!sameInputs(method, op.params()))
                    changes.add(new Change(Kind.MODEL, "Operation " + op.name() + " of " + what + ": its input "
                            + "parameters become those of the function " + op.name() + signature(op) + " (" + b.path()
                            + "); its output parameters and Result stay", () -> setInputParameters(method, op.params())));
            }
        }
        for (Method mo : modelOps) {
            String name = opName(mo);
            if (!name.equals(PythonBindings.PYCALL) && code.stream().noneMatch(op -> op.name().equals(name)))
                changes.add(Change.warning("Operation " + q(name) + " of " + what + " is in the model but "
                        + b.path() + " has no function " + name + ": write it, or remove the operation from the model"));
        }
    }

    private void createPythonArtifact(String id, String file, PythonModule m) throws Exception {
        Graph g = diagram(ENV_DIAGRAM, "EnvironmentModel");
        String appId = freeId(id);
        ef().createEntity("EnvironmentApplication", appId, g);
        GraphEntity app = browser.findEntity(appId);
        for (JavaClassInfo.Operation op : operations(m, true))
            createOperation(app, op, true);
        for (JavaClassInfo.ObsProperty p : m.properties)
            createProperty(appId, withoutValues(p));
        createPythonComponent(appId, file);
    }

    /** An INGENIASComponent in Python that realizes an application, with its module in Files. */
    private void createPythonComponent(String appId, String file) throws Exception {
        Graph g = diagram(PYTHON_DIAGRAM, "ComponentDiagram");
        String stem = new File(file).getName().replaceAll("\\.py$", "");
        String id = freeId(stem + "_py");
        ef().createEntity("INGENIASComponent", id, g);
        INGENIASComponent component = (INGENIASComponent) entity(id);
        component.setLanguage(CodeLanguage.PYTHON);
        FileSpecMapping mapping = (FileSpecMapping) ef().createEntityWithoutDiagram("FileSpecMapping", freeId(id + "_file"));
        mapping.setEntity((INGENIASObject) entity(appId));
        mapping.setFile(file);
        component.addFiles(mapping);
        fit(g, id);
        if (!contains(g, appId))
            ef().reuseEntity(appId, g);
        connect(g, "UMLRealizes", id, appId);
    }

    /** The values given to update() in Python are expressions, not initial values: slots without value. */
    private static JavaClassInfo.ObsProperty withoutValues(JavaClassInfo.ObsProperty p) {
        return new JavaClassInfo.ObsProperty(p.name(), java.util.Collections.nCopies(p.values().size(), ""));
    }

    private boolean sameInputs(Method op, List<JavaClassInfo.Param> params) {
        List<MethodParameter> inputs = new ArrayList<>();
        for (MethodParameter p : this.<MethodParameter>elements(op.getParameterElements()))
            if (!PythonBindings.isOutput(p.getType()))
                inputs.add(p);
        if (inputs.size() != params.size())
            return false;
        for (int i = 0; i < inputs.size(); i++)
            if (!JaCaMoNames.javaName(nullToEmpty(inputs.get(i).getName())).equals(JaCaMoNames.javaName(params.get(i).name())))
                return false;
        return true;
    }

    /** The input parameters from those of the function, then the output parameters the operation had. */
    private void setInputParameters(Method op, List<JavaClassInfo.Param> params) {
        List<MethodParameter> outputs = new ArrayList<>();
        for (MethodParameter p : this.<MethodParameter>elements(op.getParameterElements())) {
            op.removeParameterElement(p.getId());
            if (PythonBindings.isOutput(p.getType()))
                outputs.add(p);
            else
                om.removeEntity(p);
        }
        for (JavaClassInfo.Param p : params)
            op.addParameter(newParameter(op.getId() + "_" + p.name(), p.name(), p.type()));
        for (MethodParameter p : outputs)
            op.addParameter(p);
    }

    private static boolean isGateway(File javaFile) {
        try {
            return Files.readString(javaFile.toPath(), StandardCharsets.UTF_8).contains(PythonBindings.MARKER);
        } catch (IOException e) {
            return false;
        }
    }

    private static List<File> pythonFiles(File dir) throws IOException {
        if (!dir.isDirectory())
            return List.of();
        try (var paths = Files.walk(dir.toPath())) {
            return paths.filter(p -> p.toString().endsWith(".py") && !p.toString().contains("__pycache__"))
                        .map(java.nio.file.Path::toFile).sorted().collect(Collectors.toList());
        }
    }

    // ── applying ─────────────────────────────────────────────────────────────

    /** Applies the selected changes and returns the report. */
    public String apply(List<Change> changes, String module, GUIResources resources) {
        StringBuilder report = new StringBuilder(module).append('\n');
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
                    e.printStackTrace();
                    report.append("  FAILED   ").append(c.description).append(": ").append(e.getMessage()).append('\n');
                    failed++;
                }
            }
        }
        report.append(done).append(" applied, ").append(skipped).append(" skipped, ").append(failed)
              .append(" failed, ").append(warnings).append(" warnings");
        if (done > 0) {
            IDEState.setChanged(true);
            if (resources != null)
                resources.setChanged();
            for (Graph g : browser.getGraphs())
                g.getGraph().repaint();
            report.append(". Save the specification to keep the model changes and generate the code again.");
        }
        return report.toString();
    }

    private void createArtifact(JavaClassInfo cls) throws Exception {
        Graph g = diagram(ENV_DIAGRAM, "EnvironmentModel");
        String id = freeId(cls.className);
        ef().createEntity("EnvironmentApplication", id, g);
        GraphEntity app = browser.findEntity(id);
        for (JavaClassInfo.Operation op : cls.operations)
            createOperation(app, op, true);
        for (JavaClassInfo.ObsProperty p : cls.properties)
            createProperty(id, p);
    }

    private void createLibrary(String pkg, List<JavaClassInfo.Operation> ops) throws Exception {
        Graph g = diagram(ENV_DIAGRAM, "EnvironmentModel");
        String id = freeId(pkg);
        ef().createEntity("InternalApplication", id, g);
        GraphEntity lib = browser.findEntity(id);
        for (JavaClassInfo.Operation op : ops)
            createOperation(lib, op, false);
    }

    /** An operation of an application: a Method in its Methods, with the parameters of the code. */
    private void createOperation(GraphEntity provider, JavaClassInfo.Operation op, boolean withParams) throws Exception {
        Method m = (Method) ef().createEntityWithoutDiagram("Method", freeId(provider.getID() + "_" + op.name()));
        m.setName(op.name());
        if (withParams)
            setParameters(m, op.params());
        ((Application) entity(provider.getID())).addMethods(m);
    }

    /** The operations (Methods) of an application. */
    private List<Method> methods(GraphEntity provider) {
        Entity app = entity(provider.getID());
        return app instanceof Application ? elements(((Application) app).getMethodsElements()) : new ArrayList<>();
    }

    /** The name of an operation: the Name of its Method, or its id. */
    static String opName(Method m) {
        return JaCaMoNames.atom(m.getName() == null || m.getName().isBlank() ? m.getId() : m.getName());
    }

    private void createProperty(String appId, JavaClassInfo.ObsProperty p) throws Exception {
        Graph g = diagramWith(appId, "EnvironmentModel");
        String id = freeId(p.name());
        ef().createEntity("FrameFact", id, g);
        FrameFact fact = (FrameFact) entity(id);
        for (int i = 0; i < p.values().size(); i++) {
            Slot s = newSlot(id + "_v" + (i + 1), p.values().size() == 1 ? "value" : "value" + (i + 1), "",
                             p.values().get(i).replace("\"", ""));
            fact.addSlots(s);
        }
        fit(g, id);
        connect(g, "EHasObservableProperty", appId, id);
    }

    private void setParameters(Method op, List<JavaClassInfo.Param> params) {
        for (MethodParameter p : this.<MethodParameter>elements(op.getParameterElements())) {
            op.removeParameterElement(p.getId());
            om.removeEntity(p);
        }
        for (JavaClassInfo.Param p : params)
            op.addParameter(newParameter(op.getId() + "_" + p.name(), p.name(), p.type()));
    }

    private boolean sameParameters(Method op, List<JavaClassInfo.Param> params) {
        List<MethodParameter> ps = elements(op.getParameterElements());
        // the Result of the Method is the last parameter of the operation: OpFeedbackParam<T> result
        String res = nullToEmpty(op.getResult()).trim();
        if (!res.isEmpty() && !res.equals("void") && !params.isEmpty()) {
            JavaClassInfo.Param last = params.get(params.size() - 1);
            if (last.type().startsWith("OpFeedbackParam") && last.name().equals("result"))
                params = params.subList(0, params.size() - 1);
        }
        if (ps.size() != params.size())
            return false;
        for (int i = 0; i < ps.size(); i++)
            if (!JaCaMoNames.javaName(nullToEmpty(ps.get(i).getName())).equals(params.get(i).name()))
                return false;
        return true;
    }

    private MethodParameter newParameter(String id, String name, String type) {
        MethodParameter p = (MethodParameter) ef().createEntityWithoutDiagram("MethodParameter", freeId(id));
        p.setName(name);
        p.setType(type);
        return p;
    }

    private Slot newSlot(String id, String name, String type, String value) {
        Slot s = (Slot) ef().createEntityWithoutDiagram("Slot", freeId(id));
        s.setName(name);
        s.setType(type);
        s.setValue(value);
        return s;
    }

    // ── model helpers ────────────────────────────────────────────────────────

    private GraphEntityFactory ef() {
        return new GraphEntityFactory(browser.getState());
    }

    /** The diagram with that name, created (at the top of the project) if needed. */
    private Graph diagram(String name, String type) throws Exception {
        for (Graph g : browser.getGraphs())
            if (g.getName().equals(name))
                return g;
        if (resources != null) {
            // as the Project menu creates it, so that it has its menus and editing actions
            IDEState ids = browser.getState();
            ingenias.editor.ProjectMenuCreator pmc =
                new ingenias.editor.ProjectMenuCreator(ids, resources.getMainFrame(), resources);
            for (ingenias.editor.events.DiagramCreationAction a : pmc.getDiagramCreation())
                if (a.getActionName().equals("Add " + type)) {
                    a.execute(name, new Object[] {"Project"}, ids);
                    for (Graph g : browser.getGraphs())
                        if (g.getName().equals(name))
                            return g;
                }
        }
        return new GraphFactory(browser.getState()).createCompleteGraph(type, name);
    }

    /** A diagram of a type where an entity is, or the diagram for new elements. */
    private Graph diagramWith(String entityId, String type) throws Exception {
        for (Graph g : browser.getGraphs())
            if (g.getType().equals(type) && contains(g, entityId))
                return g;
        Graph g = diagram(ENV_DIAGRAM, type);
        if (!contains(g, entityId))
            ef().reuseEntity(entityId, g);
        return g;
    }

    private GraphRelationship connect(Graph g, String relType, String sourceId, String targetId) throws Exception {
        Vector<Hashtable<String, String>> assignments = GraphRelationshipFactory.getPossibleRoleAssignment(
                relType, new String[] {sourceId, targetId}, g, browser);
        for (Hashtable<String, String> a : assignments)
            if (sourceId.equals(a.get(relType + "source")))
                return new GraphRelationshipFactory(browser.getState()).createRelationship(relType, g, a);
        throw new Exception(relType + " cannot join " + sourceId + " with " + targetId + " in " + g.getName());
    }

    private enum Side { BELOW, RIGHT, LEFT }

    /**
     * Moves the cell of a new entity next to that of another one (below it,
     * at its right or at its left), to the nearest place where it and the
     * links it is going to have with some partners (their names in the middle)
     * can be read: see placeNear.
     */
    private static void place(Graph g, String entityId, String nearId, Side side, String... partners) {
        org.jgraph.graph.DefaultGraphCell cell = cellOf(g, entityId), near = cellOf(g, nearId);
        java.awt.geom.Rectangle2D b = cell == null ? null : org.jgraph.graph.GraphConstants.getBounds(cell.getAttributes());
        java.awt.geom.Rectangle2D n = near == null ? null : org.jgraph.graph.GraphConstants.getBounds(near.getAttributes());
        if (b == null || n == null)
            return;
        // room for the name of the relationship between them («WFContainsTask», «GTSatisfies»)
        double w = b.getWidth(), h = b.getHeight();
        double px = side == Side.BELOW ? n.getX() : side == Side.RIGHT ? n.getMaxX() + 170 : n.getX() - 170 - w;
        double py = side == Side.BELOW ? n.getMaxY() + 110 : n.getY();
        List<java.awt.geom.Rectangle2D> ends = new ArrayList<>();
        for (String id : partners.length == 0 ? new String[] {nearId} : partners) {
            org.jgraph.graph.DefaultGraphCell c = cellOf(g, id);
            java.awt.geom.Rectangle2D r = c == null ? null : org.jgraph.graph.GraphConstants.getBounds(c.getAttributes());
            if (r != null)
                ends.add(r);
        }
        placeNear(g, cell, px, py, ends);
    }

    /** The width and height of the name of a relationship without icon in the middle of its link. */
    private static final double NAME_W = 150, NAME_H = 26;

    /**
     * Moves a cell to a place near a point where it overlaps no entity, name
     * of a relationship or link of the diagram, and its links with the cells
     * at those bounds (the ends) cross no entity nor name, nor have their name
     * on another one or on a link; among them, the nearest one whose links
     * cross the fewest links.
     */
    private static void placeNear(Graph g, org.jgraph.graph.DefaultGraphCell cell, double px, double py,
                                  List<java.awt.geom.Rectangle2D> ends) {
        org.jgraph.graph.GraphModel gm = g.getGraph().getModel();
        java.awt.geom.Rectangle2D b = org.jgraph.graph.GraphConstants.getBounds(cell.getAttributes());
        if (b == null)
            return;
        List<java.awt.geom.Rectangle2D> entities = new ArrayList<>(), names = new ArrayList<>();
        List<java.awt.geom.Line2D> links = new ArrayList<>();
        for (int k = 0; k < gm.getRootCount(); k++) {
            Object root = gm.getRootAt(k);
            if (root == cell || !(root instanceof org.jgraph.graph.DefaultGraphCell))
                continue;
            if (root instanceof org.jgraph.graph.DefaultEdge) {
                java.awt.geom.Rectangle2D s = boundsOf(((org.jgraph.graph.DefaultEdge) root).getSource());
                java.awt.geom.Rectangle2D t = boundsOf(((org.jgraph.graph.DefaultEdge) root).getTarget());
                if (s != null && t != null)
                    links.add(new java.awt.geom.Line2D.Double(s.getCenterX(), s.getCenterY(), t.getCenterX(), t.getCenterY()));
                continue;
            }
            java.awt.geom.Rectangle2D r = org.jgraph.graph.GraphConstants.getBounds(
                    ((org.jgraph.graph.DefaultGraphCell) root).getAttributes());
            if (r == null)
                continue;
            if (root instanceof ingenias.editor.cell.NAryEdge)
                // a relationship without icon is drawn as its name, wider than the point it is in the model
                names.add(r.getWidth() >= NAME_W ? r : new java.awt.geom.Rectangle2D.Double(
                        r.getCenterX() - NAME_W / 2, r.getCenterY() - NAME_H / 2, NAME_W, NAME_H));
            else
                // with its name above
                entities.add(new java.awt.geom.Rectangle2D.Double(r.getX(), r.getY() - 16, r.getWidth(), r.getHeight() + 16));
        }
        List<java.awt.geom.Rectangle2D> boxes = new ArrayList<>(entities);
        boxes.addAll(names);
        double w = b.getWidth(), h = b.getHeight();
        java.awt.geom.Point2D best = null;
        double bestScore = Double.MAX_VALUE;
        for (int i = -40; i <= 40; i++)
            for (int j = -40; j <= 40; j++) {
                double x = px + i * 20, y = py + j * 20, d = Math.hypot(x - px, y - py);
                if (x < 20 || y < 30 || d >= bestScore)
                    continue;
                java.awt.geom.Rectangle2D r = new java.awt.geom.Rectangle2D.Double(x - 30, y - 46, w + 60, h + 76);
                if (boxes.stream().anyMatch(r::intersects) || links.stream().anyMatch(r::intersectsLine))
                    continue;
                double score = d;
                boolean readable = true;
                for (java.awt.geom.Rectangle2D e : ends) {
                    java.awt.geom.Line2D link = new java.awt.geom.Line2D.Double(x + w / 2, y + h / 2,
                                                                                e.getCenterX(), e.getCenterY());
                    java.awt.geom.Rectangle2D name = new java.awt.geom.Rectangle2D.Double(
                            (link.getX1() + link.getX2() - NAME_W) / 2, (link.getY1() + link.getY2() - NAME_H) / 2,
                            NAME_W, NAME_H);
                    readable = readable && boxes.stream().noneMatch(name::intersects)
                               && links.stream().noneMatch(name::intersectsLine)
                               && names.stream().noneMatch(n -> n.intersectsLine(link))
                               && entities.stream().noneMatch(n -> !n.contains(e.getCenterX(), e.getCenterY())
                                                                   && n.intersectsLine(link));
                    score += 150 * links.stream().filter(l -> l.intersectsLine(link)
                            && !e.contains(l.getP1()) && !e.contains(l.getP2())).count();
                }
                if (readable && score < bestScore) {
                    best = new java.awt.geom.Point2D.Double(x, y);
                    bestScore = score;
                }
            }
        if (best == null)
            return;
        Map attributes = cell.getAttributes();
        org.jgraph.graph.GraphConstants.setBounds(attributes,
                new java.awt.geom.Rectangle2D.Double(best.getX(), best.getY(), w, h));
        Map<Object, Object> nested = new Hashtable<>();
        nested.put(cell, attributes);
        gm.edit(nested, null, null, null);
    }

    /** The bottom of the cells of a diagram but those of some entities (0 if it has none). */
    private static double bottom(Graph g, String... except) {
        org.jgraph.graph.GraphModel gm = g.getGraph().getModel();
        double bottom = 0;
        for (int k = 0; k < gm.getRootCount(); k++) {
            Object root = gm.getRootAt(k);
            if (!(root instanceof org.jgraph.graph.DefaultGraphCell) || root instanceof org.jgraph.graph.DefaultEdge)
                continue;
            Object user = ((org.jgraph.graph.DefaultGraphCell) root).getUserObject();
            if (user instanceof Entity && List.of(except).contains(((Entity) user).getId()))
                continue;
            java.awt.geom.Rectangle2D r = org.jgraph.graph.GraphConstants.getBounds(
                    ((org.jgraph.graph.DefaultGraphCell) root).getAttributes());
            if (r != null)
                bottom = Math.max(bottom, r.getMaxY());
        }
        return bottom;
    }

    /** The bounds of the cell an end of a link (its port) belongs to, or null. */
    private static java.awt.geom.Rectangle2D boundsOf(Object port) {
        if (!(port instanceof org.jgraph.graph.DefaultPort)
                || !(((org.jgraph.graph.DefaultPort) port).getParent() instanceof org.jgraph.graph.DefaultGraphCell))
            return null;
        return org.jgraph.graph.GraphConstants.getBounds(
                ((org.jgraph.graph.DefaultGraphCell) ((org.jgraph.graph.DefaultPort) port).getParent()).getAttributes());
    }

    /** The cell of an entity in a diagram, or null. */
    private static org.jgraph.graph.DefaultGraphCell cellOf(Graph g, String entityId) {
        org.jgraph.graph.GraphModel gm = g.getGraph().getModel();
        for (int k = 0; k < gm.getRootCount(); k++)
            if (gm.getRootAt(k) instanceof org.jgraph.graph.DefaultGraphCell) {
                org.jgraph.graph.DefaultGraphCell cell = (org.jgraph.graph.DefaultGraphCell) gm.getRootAt(k);
                if (cell.getUserObject() instanceof Entity && ((Entity) cell.getUserObject()).getId().equals(entityId))
                    return cell;
            }
        return null;
    }

    /**
     * Gives the cell of an entity the size its content needs (as the Resize
     * action of the editor), once its attributes are set.
     */
    private static void fit(Graph g, String entityId) {
        org.jgraph.graph.GraphModel gm = g.getGraph().getModel();
        for (int k = 0; k < gm.getRootCount(); k++) {
            if (!(gm.getRootAt(k) instanceof org.jgraph.graph.DefaultGraphCell))
                continue;
            org.jgraph.graph.DefaultGraphCell cell = (org.jgraph.graph.DefaultGraphCell) gm.getRootAt(k);
            if (!(cell.getUserObject() instanceof Entity) || !((Entity) cell.getUserObject()).getId().equals(entityId))
                continue;
            Entity ent = (Entity) cell.getUserObject();
            try {
                java.awt.Dimension dim = ingenias.editor.cell.RenderComponentManager.getSize(ent, ent.getType(),
                                                                                            ent.getPrefs().getView());
                if (dim == null)
                    return;
                Map attributes = cell.getAttributes();
                java.awt.geom.Rectangle2D loc = org.jgraph.graph.GraphConstants.getBounds(attributes);
                if (loc == null)
                    return;
                loc.setRect(loc.getX(), loc.getY(), Math.max(loc.getWidth(), dim.getWidth()),
                            Math.max(loc.getHeight(), dim.getHeight()));
                org.jgraph.graph.GraphConstants.setBounds(attributes, loc);
                Map<Object, Object> nested = new Hashtable<>();
                nested.put(cell, attributes);
                gm.edit(nested, null, null, null);
            } catch (RuntimeException e) {
                // keeps the size it was created with
            }
            return;
        }
    }

    private static boolean contains(Graph g, String entityId) {
        try {
            for (GraphEntity e : g.getEntities())
                if (e.getID().equals(entityId))
                    return true;
        } catch (Exception e) {
            // empty diagram
        }
        return false;
    }

    private List<GraphEntity> entities(String type) {
        List<GraphEntity> result = new ArrayList<>();
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (GraphEntity e : browser.getAllEntities())
            if (e.getType().equals(type) && ids.add(e.getID()))
                result.add(e);
        return result;
    }

    /** The entities joined to one with relationships of a type, in all the diagrams. */
    private List<GraphEntity> related(GraphEntity e, String relType) {
        List<GraphEntity> result = new ArrayList<>();
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (Object o : e.getAllRelationships()) {
            if (!(o instanceof GraphRelationship) || !relType.equals(((GraphRelationship) o).getType()))
                continue;
            for (GraphRole role : ((GraphRelationship) o).getRoles()) {
                try {
                    GraphEntity other = role.getPlayer();
                    if (other != null && !other.getID().equals(e.getID()) && ids.add(other.getID()))
                        result.add(other);
                } catch (Exception ex) {
                    // role without player
                }
            }
        }
        return result;
    }

    private Entity entity(String id) {
        for (Object o : om.findUserObject(id))
            if (o instanceof Entity && ((Entity) o).getId().equals(id))
                return (Entity) o;
        return null;
    }

    private String freeId(String base) {
        String b = JaCaMoNames.safe(base);
        String id = b;
        for (int n = 1; !om.findUserObject(id).isEmpty(); n++)
            id = b + "_" + n;
        return id;
    }

    @SuppressWarnings("unchecked")
    private <T> List<T> elements(Enumeration<?> e) {
        List<T> result = new ArrayList<>();
        while (e.hasMoreElements())
            result.add((T) e.nextElement());
        return result;
    }

    // ── files and text ───────────────────────────────────────────────────────

    private JavaClassInfo parse(File f, List<Change> changes) {
        try {
            return JavaClassInfo.parse(f);
        } catch (IOException e) {
            changes.add(Change.warning("Cannot read " + rel(f) + ": " + e.getMessage()));
            return null;
        }
    }

    private static List<File> javaFiles(File dir) throws IOException {
        if (!dir.isDirectory())
            return List.of();
        try (var paths = Files.walk(dir.toPath())) {
            return paths.filter(p -> p.toString().endsWith(".java")).map(java.nio.file.Path::toFile)
                        .sorted().collect(Collectors.toList());
        }
    }

    private String rel(File f) {
        String p = f.getAbsolutePath();
        String base = project.getAbsolutePath() + File.separator;
        return p.startsWith(base) ? p.substring(base.length()) : p;
    }

    private static String signature(JavaClassInfo.Operation op) {
        return "(" + op.params().stream().map(p -> (p.type().isBlank() ? "" : p.type() + " ") + p.name())
                                .collect(Collectors.joining(", ")) + ")";
    }

    private static String q(String s) {
        return "\"" + s + "\"";
    }

    private static String abbrev(String s) {
        return s.length() > 60 ? s.substring(0, 57) + "..." : s;
    }

    private static int lines(String s) {
        return s.isEmpty() ? 0 : s.split("\n").length;
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
