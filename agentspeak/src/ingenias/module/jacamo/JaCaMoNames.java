/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.jacamo;

import ingenias.generator.browser.Browser;
import ingenias.generator.browser.GraphEntity;

import java.io.File;

/**
 * How the elements of the AgentSpeak profile are named in a JaCaMo project.
 * The generator and the synchronizers use the same rules, so that the code
 * written from the model is found again when the model is updated from it.
 *
 * Project layout (JaCaMo standard):
 *   &lt;project&gt;/&lt;name&gt;.jcm               JaCaMo application
 *   &lt;project&gt;/src/agt/&lt;agent&gt;.asl        AgentSpeak code of each agent
 *   &lt;project&gt;/src/agt/&lt;package&gt;/&lt;op&gt;.java  internal actions (InternalApplication)
 *   &lt;project&gt;/src/env/tools/&lt;Class&gt;.java   CArtAgO artifacts (EnvironmentApplication)
 */
public final class JaCaMoNames {

    /** Package of the artifact classes. */
    public static final String ARTIFACTS_PACKAGE = "tools";

    private JaCaMoNames() {}

    /** Characters that cannot be in a name replaced by _. */
    public static String safe(String id) {
        if (id == null || id.isBlank())
            return "unknown";
        return id.trim().replaceAll("[^A-Za-z0-9_]", "_");
    }

    /**
     * AgentSpeak atom of an element (agents, beliefs, goals, plans, artifacts,
     * operations): AgentSpeak reads a name that starts with an uppercase letter
     * or _ as a variable, so the first letter is lowered.
     */
    public static String atom(String id) {
        String s = safe(id);
        if (Character.isDigit(s.charAt(0)) || s.charAt(0) == '_')
            s = "e" + s;
        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    /** Java class name of an element: its name with the first letter in uppercase. */
    public static String className(String id) {
        String s = safe(id);
        if (Character.isDigit(s.charAt(0)))
            s = "C" + s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    /** Java identifier for a parameter or a field. */
    public static String javaName(String id) {
        String s = atom(id);
        return javax.lang.model.SourceVersion.isKeyword(s) ? s + "_" : s;
    }

    /** Fully qualified class of the artifact of an EnvironmentApplication. */
    public static String artifactClass(GraphEntity app) {
        return ARTIFACTS_PACKAGE + "." + className(app.getID());
    }

    /** Package of the internal actions of an InternalApplication (its name in lowercase). */
    public static String internalPackage(GraphEntity lib) {
        return internalPackage(lib.getID());
    }

    public static String internalPackage(String libId) {
        return atom(libId).toLowerCase();
    }

    /** .asl file of an agent: its atom (the .jcm reads a name in uppercase as a variable). */
    public static String aslFile(String agentId) {
        return atom(agentId) + ".asl";
    }

    /**
     * .asl file of an agent: the one its AslCodeComponent (CDUsesCode) names in
     * aslFile ("greeter" or "greeter.asl" → greeter.asl), or its atom otherwise.
     * The generator writes it and the CodeUploader reads it.
     */
    public static String aslFile(GraphEntity agent) {
        String named = namedAslFile(agent);
        return named != null ? named : aslFile(agent.getID());
    }

    /** Whether an entity is an event (GeneralEvent, ApplicationEvent, ApplicationEventSlots...). */
    public static boolean isEvent(GraphEntity e) {
        return e != null && (e.getType().equals("GeneralEvent") || e.getType().equals("ApplicationEvent")
                             || e.getType().equals("ApplicationEventSlots") || e.getType().equals("CommunicationEvent"));
    }

    /**
     * The GTSatisfies from a plan or task to a goal (Goal or StateGoal) of the
     * agent: those it is the source of.
     */
    public static java.util.List<ingenias.generator.browser.GraphRelationship> satisfies(GraphEntity element) {
        java.util.List<ingenias.generator.browser.GraphRelationship> result = new java.util.ArrayList<>();
        try {
            for (Object o : element.getAllRelationships()) {
                if (!(o instanceof ingenias.generator.browser.GraphRelationship))
                    continue;
                ingenias.generator.browser.GraphRelationship rel = (ingenias.generator.browser.GraphRelationship) o;
                if ("GTSatisfies".equals(rel.getType()) && end(rel, element, "source") && goalOf(rel) != null
                        && result.stream().noneMatch(r -> r.getID().equals(rel.getID())))
                    result.add(rel);
            }
        } catch (Exception ex) {
            // without relationships
        }
        return result;
    }

    /** The goal (Goal or StateGoal) a GTSatisfies is the satisfaction of, or null. */
    public static GraphEntity goalOf(ingenias.generator.browser.GraphRelationship sat) {
        for (ingenias.generator.browser.GraphRole role : sat.getRoles()) {
            try {
                GraphEntity g = role.getPlayer();
                if (g != null && role.getName().endsWith("target")
                        && ("Goal".equals(g.getType()) || "StateGoal".equals(g.getType())))
                    return g;
            } catch (Exception ex) {
                // a role without player
            }
        }
        return null;
    }

    /** Whether an element plays an end ("source" or "target") of a relationship. */
    private static boolean end(ingenias.generator.browser.GraphRelationship rel, GraphEntity element, String end) {
        for (ingenias.generator.browser.GraphRole role : rel.getRoles()) {
            try {
                if (role.getName().endsWith(end) && role.getPlayer() != null
                        && role.getPlayer().getID().equals(element.getID()))
                    return true;
            } catch (Exception ex) {
                // a role without player
            }
        }
        return false;
    }

    /** The beliefs (FrameFacts) in the SatisfactionBeliefs of a GTSatisfies, without repetitions. */
    public static java.util.List<GraphEntity> satisfactionBeliefs(ingenias.generator.browser.GraphRelationship sat) {
        java.util.List<GraphEntity> beliefs = new java.util.ArrayList<>();
        try {
            ingenias.generator.browser.GraphCollection c = sat.getAttributeByName("SatisfactionBeliefs").getCollectionValue();
            for (int i = 0; i < c.size(); i++) {
                GraphEntity b = c.getElementAt(i);
                if (b != null && "FrameFact".equals(b.getType())
                        && beliefs.stream().noneMatch(x -> x.getID().equals(b.getID())))
                    beliefs.add(b);
            }
        } catch (Exception ex) {
            // without SatisfactionBeliefs
        }
        return beliefs;
    }

    /** A belief as a condition: count(3) with the values of its slots, count(_) for a slot without value. */
    public static String beliefPattern(GraphEntity belief) {
        java.util.List<String> args = new java.util.ArrayList<>();
        try {
            ingenias.generator.browser.GraphCollection slots = belief.getAttributeByName("Slots").getCollectionValue();
            for (int i = 0; i < slots.size(); i++) {
                String value = null;
                try { value = slots.getElementAt(i).getAttributeByName("Value").getSimpleValue(); } catch (Exception ex) { }
                args.add(value == null || value.isBlank() ? "_" : value.trim());
            }
        } catch (Exception ex) {
            // a belief without slots
        }
        return atom(belief.getID()) + (args.isEmpty() ? "" : "(" + String.join(", ", args) + ")");
    }

    /**
     * A belief a rule adds (WFProduces): count(3) with the values of its
     * slots, and a variable named after the slot (count(N)) for a slot
     * without value, which the trigger or the code of the rule binds.
     */
    public static String beliefTerm(GraphEntity belief) {
        java.util.List<String> vars = slotVariables(belief);
        java.util.List<String> args = new java.util.ArrayList<>();
        try {
            ingenias.generator.browser.GraphCollection slots = belief.getAttributeByName("Slots").getCollectionValue();
            for (int i = 0; i < slots.size(); i++) {
                String value = null;
                try { value = slots.getElementAt(i).getAttributeByName("Value").getSimpleValue(); } catch (Exception ex) { }
                args.add(value == null || value.isBlank() ? vars.get(i) : value.trim());
            }
        } catch (Exception ex) {
            // a belief without slots
        }
        return atom(belief.getID()) + (args.isEmpty() ? "" : "(" + String.join(", ", args) + ")");
    }

    /**
     * The condition of a task for a goal it satisfies, the context of its rule
     * for that goal: the beliefs in the SatisfactionBeliefs of its GTSatisfies
     * to the goal, all of them (ready &amp; count(3)), or true. Only a Task has a
     * condition: a Plan satisfies its goals without one.
     */
    public static String context(GraphEntity element, String goal) {
        if (!"Task".equals(element.getType()))
            return AslCode.TRUE;
        java.util.List<String> terms = new java.util.ArrayList<>();
        for (ingenias.generator.browser.GraphRelationship sat : satisfies(element)) {
            if (!atom(goalOf(sat).getID()).equals(goal))
                continue;
            for (GraphEntity b : satisfactionBeliefs(sat))
                if (!terms.contains(beliefPattern(b)))
                    terms.add(beliefPattern(b));
        }
        return terms.isEmpty() ? AslCode.TRUE : String.join(" & ", terms);
    }

    /**
     * The contexts of the rules of a plan or task for its triggers: the
     * condition of the task for each goal (see context), true for a signal or
     * perception (+tick(N)).
     */
    public static java.util.List<String> contexts(GraphEntity element, java.util.List<String> triggers) {
        java.util.List<String> result = new java.util.ArrayList<>();
        for (String trigger : triggers)
            result.add(trigger.startsWith("+") || trigger.startsWith("-") ? AslCode.TRUE : context(element, trigger));
        return result;
    }

    /**
     * The triggering event of the signal an event stands for: +tick, or
     * +tick(N, Who) with a variable for each of its slots (the arguments the
     * artifact gives to signal("tick", ...)).
     */
    public static String signalEvent(GraphEntity event) {
        java.util.List<String> vars = slotVariables(event);
        return "+" + atom(event.getID()) + (vars.isEmpty() ? "" : "(" + String.join(", ", vars) + ")");
    }

    /**
     * The head of the rule of a belief defined by code (a FrameFact with a code
     * component, see AslCode.beliefRule): expensive(Price), with a variable for
     * each of its slots.
     */
    public static String ruleHead(GraphEntity fact) {
        java.util.List<String> vars = slotVariables(fact);
        return atom(fact.getID()) + (vars.isEmpty() ? "" : "(" + String.join(", ", vars) + ")");
    }

    /**
     * A variable for each slot of an event or a belief (FrameFact), named after
     * it (n → N), or V1, V2... for a slot without name.
     */
    public static java.util.List<String> slotVariables(GraphEntity event) {
        java.util.List<String> vars = new java.util.ArrayList<>();
        try {
            ingenias.generator.browser.GraphCollection slots = event.getAttributeByName("Slots").getCollectionValue();
            for (int i = 0; i < slots.size(); i++) {
                GraphEntity slot = slots.getElementAt(i);
                String name = "";
                try { name = slot.getAttributeByName("Name").getSimpleValue(); } catch (Exception ex) { }
                String var = safe(name == null || name.isBlank() ? "V" + (i + 1) : name);
                var = Character.toUpperCase(var.charAt(0)) + var.substring(1);
                if (Character.isDigit(var.charAt(0)) || vars.contains(var))
                    var = "V" + (i + 1);
                vars.add(var);
            }
        } catch (Exception ex) {
            // an event without slots
        }
        return vars;
    }

    /**
     * The observable property of an artifact that an event of an
     * EPerceivesPolling stands for: the one whose name begins the id of the
     * event (count for count_changed: the ids of the model are unique), or else
     * the only one the artifact has; null if none.
     */
    public static GraphEntity perceivedProperty(GraphEntity event, GraphEntity artifact) {
        return perceivedProperty(event, artifact, false);
    }

    /**
     * As perceivedProperty(event, artifact); strict: only the property whose name
     * begins the id of the event (the events of an EPerceives, which can also be
     * signals).
     */
    public static GraphEntity perceivedProperty(GraphEntity event, GraphEntity artifact, boolean strict) {
        java.util.List<GraphEntity> props = new java.util.ArrayList<>();
        for (Object o : artifact.getAllRelationships()) {
            if (!(o instanceof ingenias.generator.browser.GraphRelationship)
                    || !"EHasObservableProperty".equals(((ingenias.generator.browser.GraphRelationship) o).getType()))
                continue;
            for (ingenias.generator.browser.GraphRole r : ((ingenias.generator.browser.GraphRelationship) o).getRoles()) {
                try {
                    GraphEntity p = r.getPlayer();
                    if (p != null && !p.getID().equals(artifact.getID())
                            && props.stream().noneMatch(x -> x.getID().equals(p.getID())))
                        props.add(p);
                } catch (Exception ex) {
                    // a role without player
                }
            }
        }
        String id = atom(event.getID());
        GraphEntity best = null;
        for (GraphEntity f : props) {
            String name = atom(f.getID());
            if (id.startsWith(name) && (best == null || name.length() > atom(best.getID()).length()))
                best = f;
        }
        return best != null || strict ? best : props.size() == 1 ? props.get(0) : null;
    }

    /**
     * The events of a relationship of an agent with an application (EPerceives*):
     * its Events (ApplicationEventSlots, several) and, from the previous version
     * of the profile, its Event.
     */
    public static java.util.List<GraphEntity> events(ingenias.generator.browser.GraphRelationship rel) {
        java.util.List<GraphEntity> result = new java.util.ArrayList<>();
        try {
            ingenias.generator.browser.GraphCollection events = rel.getAttributeByName("Events").getCollectionValue();
            for (int i = 0; i < events.size(); i++)
                result.add(events.getElementAt(i));
        } catch (Exception ex) {
            // without Events
        }
        try {
            GraphEntity e = rel.getAttributeByName("Event").getEntityValue();
            if (isEvent(e) && result.stream().noneMatch(x -> x.getID().equals(e.getID())))
                result.add(e);
        } catch (Exception ex) {
            // without Event
        }
        return result;
    }

    /**
     * The observable property an event of a relationship of an agent with an
     * artifact stands for: an event of an EPerceivesPolling (see
     * perceivedProperty) or of an EPerceives whose id begins with the name of
     * the property; null for a signal (EPerceivesNotification, or another
     * event of an EPerceives).
     */
    public static GraphEntity perceptionIn(ingenias.generator.browser.GraphRelationship rel, GraphEntity event,
                                           GraphEntity artifact) {
        if ("EPerceivesPolling".equals(rel.getType()))
            return perceivedProperty(event, artifact, false);
        if ("EPerceives".equals(rel.getType()))
            return perceivedProperty(event, artifact, true);
        return null;
    }

    /**
     * The observable property an event stands for when it is a perception of
     * an agent (see perceptionIn), or null (a signal).
     */
    public static GraphEntity perceptionOf(GraphEntity event, ingenias.generator.browser.Browser browser) {
        try {
            for (GraphEntity agent : browser.getAllEntities()) {
                if (!"Agent".equals(agent.getType()))
                    continue;
                for (Object o : agent.getAllRelationships()) {
                    if (!(o instanceof ingenias.generator.browser.GraphRelationship))
                        continue;
                    ingenias.generator.browser.GraphRelationship rel = (ingenias.generator.browser.GraphRelationship) o;
                    if (!"EPerceivesPolling".equals(rel.getType()) && !"EPerceives".equals(rel.getType()))
                        continue;
                    if (events(rel).stream().noneMatch(x -> x.getID().equals(event.getID())))
                        continue;
                    for (ingenias.generator.browser.GraphRole r : rel.getRoles()) {
                        GraphEntity artifact = null;
                        try { artifact = r.getPlayer(); } catch (Exception ex) { }
                        if (artifact == null || !r.getName().endsWith("target"))
                            continue;
                        GraphEntity prop = perceptionIn(rel, event, artifact);
                        if (prop != null)
                            return prop;
                    }
                }
            }
        } catch (Exception ex) {
            // no perceptions
        }
        return null;
    }

    /**
     * The triggering event of the rules an event triggers: for the perception
     * of an observable property (see perceptionIn) +count(Value),
     * with the name and values of the property; for a signal +tick(N), its
     * slots being the arguments.
     */
    public static String triggerEvent(GraphEntity event, ingenias.generator.browser.Browser browser) {
        GraphEntity prop = perceptionOf(event, browser);
        return signalEvent(prop != null ? prop : event);
    }

    /** The .asl file named in aslFile by an AslCodeComponent of an element (CDUsesCode), or null. */
    public static String namedAslFile(GraphEntity element) {
        for (Object o : element.getAllRelationships()) {
            if (!(o instanceof ingenias.generator.browser.GraphRelationship)
                    || !"CDUsesCode".equals(((ingenias.generator.browser.GraphRelationship) o).getType()))
                continue;
            for (ingenias.generator.browser.GraphRole role : ((ingenias.generator.browser.GraphRelationship) o).getRoles()) {
                try {
                    GraphEntity c = role.getPlayer();
                    if (c == null || !"AslCodeComponent".equals(c.getType()))
                        continue;
                    String name = c.getAttributeByName("aslFile").getSimpleValue();
                    if (name == null || name.isBlank())
                        continue;
                    // only the name of the file, without path, with the .asl extension
                    name = name.trim().replace('\\', '/');
                    name = name.substring(name.lastIndexOf('/') + 1);
                    if (name.toLowerCase().endsWith(".asl"))
                        name = name.substring(0, name.length() - 4);
                    return safe(name) + ".asl";
                } catch (Exception ex) {
                    // a component without aslFile
                }
            }
        }
        return null;
    }

    /**
     * Folder of the JaCaMo project: the configured one (absolute, or relative
     * to the folder of the specification) or, if empty, the folder that
     * contains the specification (the parent of spec/ when it is in a folder
     * with that name). Null when the specification has not been saved yet.
     */
    public static File projectFolder(Browser browser, String configured) {
        File spec = browser.getProjectFilePath();
        if (spec == null && browser.getState() != null)
            spec = browser.getState().getCurrentFile();
        File specDir = spec == null ? null : spec.getAbsoluteFile().getParentFile();
        if (configured != null && !configured.isBlank()) {
            File f = new File(configured.trim());
            if (f.isAbsolute() || specDir == null)
                return f.getAbsoluteFile();
            return new File(specDir, configured.trim()).getAbsoluteFile();
        }
        if (specDir == null)
            return null;
        return specDir.getName().equals("spec") && specDir.getParentFile() != null ? specDir.getParentFile() : specDir;
    }

    /** Name of the JaCaMo application: the configured one or the name of the project folder. */
    public static String projectName(File project, String configured) {
        if (configured != null && !configured.isBlank())
            return atom(configured);
        return atom(project.getName());
    }
}
