/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor;

import ingenias.editor.cell.NAryEdge;
import ingenias.editor.entities.Agent;
import ingenias.editor.entities.Application;
import ingenias.editor.entities.ApplicationEventSlots;
import ingenias.editor.entities.Entity;
import ingenias.editor.entities.Method;
import ingenias.editor.entities.MethodParameter;
import ingenias.editor.entities.NAryEdgeEntity;
import ingenias.editor.entities.Slot;
import ingenias.editor.models.EnvironmentModelModelJGraph;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import org.jgraph.graph.DefaultEdge;
import org.jgraph.graph.DefaultGraphCell;

/**
 * Converts a specification made with the previous version of the AgentSpeak
 * profile, where an ApplicationEventSlots was also the operation of an
 * artifact or a library of internal actions, when it is loaded (or the
 * profile is chosen) with the AgentSpeak profile:
 *
 *  - an ApplicationEventSlots joined to an application with EProvidesOperation
 *    becomes a Method of the application (its Slots, the Parameters);
 *  - an AExecutes from an agent to it becomes that Method checked in the
 *    Operations of the relationship of the agent with the application
 *    (EPerceives*), created in the Environment Model if there was none;
 *  - those relationships (and the WFProduces of the tasks to the operation)
 *    and the ApplicationEventSlots of the operation are removed;
 *  - the Event of an EPerceives* (an ApplicationEventSlots) becomes one of its
 *    Events, which can be several;
 *  - the other ApplicationEventSlots (perceptions and signals) are taken out of
 *    the Environment Models: they belong to the Agent, Tasks and Goals and
 *    Component diagrams, and the EPerceivesPolling/Notification name them in
 *    their Event.
 *
 * What is done is written in the Logs pane; the specification is marked as
 * changed so that it is saved in the current form.
 */
public final class AgentSpeakMigration {

    private static final String[] PERCEIVES = {"EPerceives", "EPerceivesNotification", "EPerceivesPolling"};

    private final IDEState ids;
    private final List<String> done = new ArrayList<>();
    /** The relationships of the specification, with the diagrams they are in. */
    private final Map<NAryEdgeEntity, List<ModelJGraph>> relationships = new IdentityHashMap<>();

    private AgentSpeakMigration(IDEState ids) {
        this.ids = ids;
    }

    /** Converts the specification if it has elements of the previous version of the profile. */
    public static void migrate(IDEState ids) {
        if (ids == null || ids.gm == null || ids.om == null)
            return;
        try {
            new AgentSpeakMigration(ids).run();
        } catch (RuntimeException e) {
            // a conversion that fails leaves the specification as it was loaded
            e.printStackTrace();
            if (Log.isInstantiated())
                Log.getInstance().logERROR("The specification could not be converted to the current AgentSpeak "
                                           + "profile (operations as Methods): " + e);
        }
    }

    private void run() {
        collectRelationships();
        // ── the Event of the perceptions: one of their Events (several now) ───
        for (NAryEdgeEntity rel : relationships.keySet()) {
            if (!isPerceives(rel))
                continue;
            try {
                Object event = rel.getClass().getMethod("getEvent").invoke(rel);
                if (!(event instanceof ApplicationEventSlots))
                    continue;
                if ((Integer) rel.getClass().getMethod("containsEvents", ApplicationEventSlots.class).invoke(rel, event) < 0)
                    rel.getClass().getMethod("addEvents", ApplicationEventSlots.class).invoke(rel, event);
                rel.getClass().getMethod("setEvent", ingenias.editor.entities.GeneralEvent.class).invoke(rel, (Object) null);
                done.add("the Event " + ((Entity) event).getId() + " of " + rel.getType() + " " + rel.getId()
                         + " is now one of its Events");
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
        // ── operations: ApplicationEventSlots joined with EProvidesOperation ───
        Map<Entity, Map<Application, Method>> operations = new IdentityHashMap<>();
        for (NAryEdgeEntity rel : relationships.keySet()) {
            if (!"EProvidesOperation".equals(rel.getType()))
                continue;
            Entity provider = end(rel, "source"), op = end(rel, "target");
            if (provider instanceof Application && op instanceof ApplicationEventSlots)
                operations.computeIfAbsent(op, k -> new LinkedHashMap<>())
                          .computeIfAbsent((Application) provider, p -> method(p, (ApplicationEventSlots) op));
        }
        // ── their uses: AExecutes of an agent ──────────────────────────────────
        for (NAryEdgeEntity rel : new ArrayList<>(relationships.keySet())) {
            if (!"AExecutes".equals(rel.getType()))
                continue;
            Entity user = end(rel, "source"), op = end(rel, "target");
            if (!operations.containsKey(op))
                continue;
            if (!(user instanceof Agent)) {
                done.add(user.getType() + " " + user.getId() + " used operation " + op.getId()
                         + " (AExecutes): check it in the Operations of the EPerceives of the agents that need it");
                continue;
            }
            for (Map.Entry<Application, Method> o : operations.get(op).entrySet())
                use((Agent) user, o.getKey(), o.getValue());
        }
        // ── removed: the relationships of the operations and the operations ────
        for (Map.Entry<NAryEdgeEntity, List<ModelJGraph>> r : relationships.entrySet()) {
            NAryEdgeEntity rel = r.getKey();
            boolean ofOperation = false;
            for (Entity e : ends(rel))
                ofOperation |= operations.containsKey(e);
            if (!ofOperation)
                continue;
            if (!"EProvidesOperation".equals(rel.getType()) && !"AExecutes".equals(rel.getType()))
                done.add(rel.getType() + " " + rel.getId() + " with the operation " + endsText(rel)
                         + " is removed: an operation is not an element of the diagrams (it is a Method of its application)");
            removeFromDiagrams(rel);
            RelationshipManager.removeRelationship(rel);
        }
        for (Map.Entry<Entity, Map<Application, Method>> o : operations.entrySet()) {
            ApplicationEventSlots op = (ApplicationEventSlots) o.getKey();
            List<String> owners = new ArrayList<>();
            for (Application a : o.getValue().keySet())
                owners.add(a.getId());
            done.add("operation " + op.getId() + " (ApplicationEventSlots) is now a Method of "
                     + String.join(", ", owners));
            for (Object s : list(op.getSlotsElements()))
                if (s instanceof Slot)
                    ids.om.removeEntity((Slot) s);
            removeFromDiagrams(op);
            ids.om.removeEntity(op);
        }
        // ── the triggers (perceptions and signals) leave the Environment Models ─
        for (ModelJGraph graph : ids.gm.getUOModels()) {
            if (!(graph instanceof EnvironmentModelModelJGraph))
                continue;
            List<Object> cells = new ArrayList<>();
            for (int i = 0; i < graph.getModel().getRootCount(); i++) {
                Object cell = graph.getModel().getRootAt(i);
                if (cell instanceof DefaultGraphCell && !(cell instanceof DefaultEdge) && !(cell instanceof NAryEdge)
                        && ((DefaultGraphCell) cell).getUserObject() instanceof ApplicationEventSlots)
                    cells.add(cell);
            }
            if (cells.isEmpty())
                continue;
            List<String> names = new ArrayList<>();
            for (Object c : cells)
                names.add(((Entity) ((DefaultGraphCell) c).getUserObject()).getId());
            for (Object c : cells) {
                for (Object rel : relationshipsOf(graph, c))
                    graph.getModel().remove(new Object[] {rel});
                graph.getModel().remove(new Object[] {c});
            }
            done.add("ApplicationEventSlots " + String.join(", ", names) + " taken out of the Environment Model "
                     + graph.getID() + " (they are triggers of rules: Agent, Tasks and Goals and Component diagrams; "
                     + "an EPerceivesPolling or EPerceivesNotification names them in its Events)");
        }
        if (done.isEmpty())
            return;
        ids.setChanged(true);
        if (Log.isInstantiated())
            Log.getInstance().logSYS("Specification converted to the current AgentSpeak profile (save it to keep it): "
                                     + String.join("; ", done));
    }

    // ── operations ──────────────────────────────────────────────────────────

    /** A Method of the application for an operation: its name, description and slots as parameters. */
    private Method method(Application provider, ApplicationEventSlots op) {
        Method m = ids.om.createMethod(freeId(provider.getId() + "_" + op.getId()));
        m.setName(op.getId());
        if (op.getDescription() != null)
            m.setDescription(op.getDescription());
        for (Object o : list(op.getSlotsElements())) {
            if (!(o instanceof Slot))
                continue;
            Slot s = (Slot) o;
            String name = s.getName() == null || s.getName().isBlank() ? s.getId() : s.getName();
            MethodParameter p = ids.om.createMethodParameter(freeId(m.getId() + "_" + name));
            p.setName(name);
            p.setType(s.getType());
            m.addParameter(p);
        }
        provider.addMethods(m);
        return m;
    }

    /**
     * The agent uses the operation: the Method is checked in the Operations of
     * its EPerceives* with the application, created if it had none.
     */
    private void use(Agent agent, Application provider, Method m) {
        NAryEdgeEntity rel = perceives(agent, provider);
        if (rel == null)
            rel = createPerceives(agent, provider);
        if (rel == null) {
            done.add("agent " + agent.getId() + " used operation " + m.getName() + " of " + provider.getId()
                     + ", but no Environment Model has " + provider.getId() + ": relate them (EPerceives) and check the "
                     + "operation in its Operations");
            return;
        }
        try {
            java.lang.reflect.Method contains = rel.getClass().getMethod("containsOperations", Method.class);
            if ((Integer) contains.invoke(rel, m) < 0)
                rel.getClass().getMethod("addOperations", Method.class).invoke(rel, m);
            done.add("agent " + agent.getId() + " uses operation " + m.getName() + " of " + provider.getId()
                     + " (Operations of " + rel.getType() + " " + rel.getId() + ")");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The EPerceives* of the agent with the application, or null. */
    private NAryEdgeEntity perceives(Agent agent, Application provider) {
        for (NAryEdgeEntity rel : relationships.keySet())
            if (isPerceives(rel) && end(rel, "source") == agent && end(rel, "target") == provider)
                return rel;
        return null;
    }

    private static boolean isPerceives(NAryEdgeEntity rel) {
        for (String t : PERCEIVES)
            if (t.equals(rel.getType()))
                return true;
        return false;
    }

    /** An EPerceives from the agent to the application, in an Environment Model that has the application. */
    private NAryEdgeEntity createPerceives(Agent agent, Application provider) {
        for (ModelJGraph graph : ids.gm.getUOModels()) {
            if (!(graph instanceof EnvironmentModelModelJGraph) || ids.gm.getCell(graph, provider).isEmpty())
                continue;
            try {
                ingenias.generator.browser.BrowserImp browser = new ingenias.generator.browser.BrowserImp(ids);
                ingenias.generator.browser.Graph g = browser.getGraph(graph.getID());
                if (ids.gm.getCell(graph, agent).isEmpty())
                    new ingenias.generator.browser.GraphEntityFactory(ids).reuseEntity(agent.getId(), g);
                Hashtable<String, String> assignment = new Hashtable<>();
                assignment.put("EPerceivessource", agent.getId());
                assignment.put("EPerceivestarget", provider.getId());
                new ingenias.generator.browser.GraphRelationshipFactory(ids).createRelationship("EPerceives", g, assignment);
            } catch (Exception e) {
                e.printStackTrace();
                continue;
            }
            collectRelationships();
            NAryEdgeEntity rel = perceives(agent, provider);
            if (rel != null) {
                done.add("EPerceives " + rel.getId() + " from " + agent.getId() + " to " + provider.getId()
                         + " created in " + graph.getID());
                return rel;
            }
        }
        return null;
    }

    // ── model helpers ───────────────────────────────────────────────────────

    /**
     * Removes the cells of an entity or relationship from every diagram: first
     * the relationships of an entity, one by one, then the cell itself (so that
     * the model removes their lines without asking the diagram open in the editor).
     */
    private void removeFromDiagrams(Entity entity) {
        for (ModelJGraph graph : ids.gm.getUOModels())
            for (DefaultGraphCell cell : new ArrayList<>(ids.gm.getCell(graph, entity))) {
                if (!(cell instanceof NAryEdge))
                    for (Object rel : relationshipsOf(graph, cell))
                        graph.getModel().remove(new Object[] {rel});
                graph.getModel().remove(new Object[] {cell});
            }
    }

    /** The relationships (NAryEdge cells) joined to a vertex of a diagram. */
    private static List<Object> relationshipsOf(ModelJGraph graph, Object vertex) {
        List<Object> result = new ArrayList<>();
        if (graph.getModel() instanceof Model)
            for (NAryEdge e : ((Model) graph.getModel()).getConnectedNAryEdges((org.jgraph.graph.GraphCell) vertex))
                if (!result.contains(e))
                    result.add(e);
        return result;
    }

    private void collectRelationships() {
        relationships.clear();
        for (ModelJGraph graph : ids.gm.getUOModels())
            for (int i = 0; i < graph.getModel().getRootCount(); i++) {
                Object cell = graph.getModel().getRootAt(i);
                if (cell instanceof NAryEdge && ((NAryEdge) cell).getUserObject() instanceof NAryEdgeEntity)
                    relationships.computeIfAbsent((NAryEdgeEntity) ((NAryEdge) cell).getUserObject(),
                                                  k -> new ArrayList<>()).add(graph);
            }
    }

    /** The entity at an end ("source" or "target") of a relationship, or null. */
    private static Entity end(NAryEdgeEntity rel, String end) {
        for (String id : rel.getIds()) {
            try {
                String role = rel.getRole(id);
                if (role != null && role.endsWith(end))
                    return rel.getEntity(id);
            } catch (ingenias.exception.NotFound e) {
                // a role without player
            }
        }
        return null;
    }

    private static List<Entity> ends(NAryEdgeEntity rel) {
        List<Entity> result = new ArrayList<>();
        for (String id : rel.getIds()) {
            try {
                Entity e = rel.getEntity(id);
                if (e != null)
                    result.add(e);
            } catch (ingenias.exception.NotFound ex) {
                // a role without player
            }
        }
        return result;
    }

    private static String endsText(NAryEdgeEntity rel) {
        List<String> names = new ArrayList<>();
        for (Entity e : ends(rel))
            names.add(e.getId());
        return String.join(" - ", names);
    }

    private String freeId(String base) {
        String id = base;
        for (int i = 2; !ids.om.findUserObject(id).isEmpty(); i++)
            id = base + "_" + i;
        return id;
    }

    private static List<Object> list(Enumeration<?> e) {
        List<Object> result = new ArrayList<>();
        while (e.hasMoreElements())
            result.add(e.nextElement());
        return result;
    }
}
