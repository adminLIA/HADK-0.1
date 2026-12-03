/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor;

import ingenias.editor.cell.NAryEdge;
import ingenias.editor.entities.Entity;

import java.util.ArrayList;
import java.util.List;

import org.jgraph.JGraph;
import org.jgraph.graph.CellView;
import org.jgraph.graph.DefaultEdge;
import org.jgraph.graph.DefaultGraphCell;
import org.jgraph.graph.GraphCell;

/**
 * What the active profile hides in the diagrams: the entities and the
 * relationships it does not use in a diagram type, the relationships between
 * elements that its connection rules do not join, the entities that only take
 * part in relationships it hides and the comments of hidden elements only,
 * with what belongs to them
 * (the ports and contents of a hidden entity, the relationships that join it
 * and the lines of a hidden relationship).
 *
 * They are only hidden: they stay in the model, so they are saved with the
 * specification and appear again with a profile that uses them (Full INGENIAS
 * uses all of them). The diagrams do not paint them, the mouse does not find
 * them and they cannot be selected (see ModelJGraph and the graph UIs).
 */
public final class ProfileView {

    private ProfileView() {}

    /** Whether the active profile hides a cell of a diagram. */
    public static boolean isHidden(JGraph graph, Object cell) {
        if (!(graph instanceof ModelJGraph))
            return false;
        if (cell instanceof CellView)
            cell = ((CellView) cell).getCell();
        if (cell == null)
            return false;
        String type = RelationshipDiagnosis.diagramType((ModelJGraph) graph);
        // the ports and contents of a hidden entity are hidden with it
        Object parent = graph.getModel().getParent(cell);
        if (parent != null && isHidden(graph, parent))
            return true;
        if (cell instanceof NAryEdge) {
            Object rel = ((NAryEdge) cell).getUserObject();
            if (rel instanceof Entity && !RelationshipDiagnosis.offered(type, ((Entity) rel).getType()))
                return true;
            // a relationship between elements that the profile does not join with it
            // (connection rules of the profile, as CDUsesCode of a Task only with an AslCodeComponent)
            if (rel instanceof Entity && !RelationshipDiagnosis.edgeAllowed((ModelJGraph) graph, (NAryEdge) cell))
                return true;
            // a relationship with a hidden entity is hidden with it (its lines go from
            // the relationship to the ports of its entities; they may not be joined yet)
            for (Object line : ((NAryEdge) cell).getRepresentation()) {
                Object port = line instanceof DefaultEdge ? ((DefaultEdge) line).getTarget() : null;
                Object end = port == null ? null : graph.getModel().getParent(port);
                if (end != null && end != cell && !(end instanceof NAryEdge) && isHidden(graph, end))
                    return true;
            }
            return false;
        }
        if (cell instanceof DefaultEdge) {
            // a line of a relationship: hidden with the relationship it belongs to
            DefaultEdge edge = (DefaultEdge) cell;
            return isHidden(graph, graph.getModel().getParent(edge.getSource()))
                   || isHidden(graph, graph.getModel().getParent(edge.getTarget()));
        }
        if (cell instanceof DefaultGraphCell && !(cell instanceof org.jgraph.graph.DefaultPort)) {
            Object entity = ((DefaultGraphCell) cell).getUserObject();
            if (!(entity instanceof Entity))
                return false;
            if (!entityShown(type, ((Entity) entity).getType()))
                return true;
            // an entity that only takes part in relationships the profile hides, in
            // every diagram (the Java code of a task in an INGENIASCodeComponent, for
            // the AgentSpeak profile), and a comment of hidden elements only
            return isComment(cell) ? commentOfHiddenOnly(graph, type, cell) : unusedByProfile(graph, type, cell);
        }
        return false;
    }

    // ── entities left without relationships by the profile ────────────────────
    // These checks only look at what the profile hides directly (relationship and
    // entity types, connection rules), so that they do not depend on each other.

    private static boolean isComment(Object cell) {
        return ((DefaultGraphCell) cell).getUserObject() instanceof ingenias.editor.entities.UMLComment;
    }

    private static boolean isAnnotation(NAryEdge rel) {
        return rel.getUserObject() instanceof ingenias.editor.entities.UMLAnnotatedElement;
    }

    /**
     * Whether an entity takes part in relationships (comments apart) and the
     * profile hides all of them, by their type, by its connection rules or
     * because their other entities are of types it does not show.
     */
    private static boolean onlyInHiddenRelationships(JGraph graph, String type, Object vertex) {
        boolean any = false;
        for (NAryEdge rel : relationshipsOf(graph, vertex)) {
            if (isAnnotation(rel))
                continue;
            any = true;
            if (!directlyHidden(graph, type, rel) && !hasHiddenEnd(graph, type, rel, vertex))
                return false;
        }
        return any;
    }

    /**
     * Whether the profile hides all the relationships of an entity in this
     * diagram and the entity has no relationship it shows in any other diagram
     * of the specification: then it has no role in the profile. An entity with
     * relationships the profile shows elsewhere (a Task with its goal, for
     * instance) stays, so that it can be related here as the profile expects.
     */
    private static boolean unusedByProfile(JGraph graph, String type, Object vertex) {
        if (!onlyInHiddenRelationships(graph, type, vertex))
            return false;
        Object entity = ((DefaultGraphCell) vertex).getUserObject();
        IDEState ids = graph.getModel() instanceof Model ? ((Model) graph.getModel()).getIDEState() : null;
        if (ids == null || ids.gm == null)
            return true;
        for (ModelJGraph other : ids.gm.getUOModels()) {
            if (other == graph)
                continue;
            String otherType = RelationshipDiagnosis.diagramType(other);
            if (!entityShown(otherType, ((Entity) entity).getType()))
                continue;
            for (int i = 0; i < other.getModel().getRootCount(); i++) {
                Object cell = other.getModel().getRootAt(i);
                if (cell instanceof DefaultGraphCell && !(cell instanceof NAryEdge)
                        && ((DefaultGraphCell) cell).getUserObject() == entity
                        && hasShownRelationship(other, otherType, cell))
                    return false;
            }
        }
        return true;
    }

    /** Whether an entity takes part in a relationship (comments apart) that the profile shows. */
    private static boolean hasShownRelationship(JGraph graph, String type, Object vertex) {
        for (NAryEdge rel : relationshipsOf(graph, vertex))
            if (!isAnnotation(rel) && !directlyHidden(graph, type, rel) && !hasHiddenEnd(graph, type, rel, vertex))
                return true;
        return false;
    }

    /** Whether a comment annotates elements and all of them are hidden. */
    private static boolean commentOfHiddenOnly(JGraph graph, String type, Object comment) {
        boolean any = false;
        for (NAryEdge rel : relationshipsOf(graph, comment)) {
            if (!isAnnotation(rel))
                continue;
            for (Object end : ends(graph, rel)) {
                if (end == comment || !(end instanceof DefaultGraphCell))
                    continue;
                any = true;
                Object e = ((DefaultGraphCell) end).getUserObject();
                boolean hidden = !(e instanceof Entity) || !entityShown(type, ((Entity) e).getType())
                                 || (!isComment(end) && unusedByProfile(graph, type, end));
                if (!hidden)
                    return false;
            }
        }
        return any;
    }

    /** Whether the profile hides a relationship by its type or by its connection rules. */
    private static boolean directlyHidden(JGraph graph, String type, NAryEdge rel) {
        Object r = rel.getUserObject();
        return r instanceof Entity && (!RelationshipDiagnosis.offered(type, ((Entity) r).getType())
                                       || !RelationshipDiagnosis.edgeAllowed((ModelJGraph) graph, rel));
    }

    /** Whether a relationship joins, besides an entity, one of a type the profile does not show. */
    private static boolean hasHiddenEnd(JGraph graph, String type, NAryEdge rel, Object vertex) {
        for (Object end : ends(graph, rel))
            if (end != vertex && end instanceof DefaultGraphCell
                    && ((DefaultGraphCell) end).getUserObject() instanceof Entity
                    && !entityShown(type, ((Entity) ((DefaultGraphCell) end).getUserObject()).getType()))
                return true;
        return false;
    }

    /** The relationships an entity of a diagram takes part in (through the lines of its ports). */
    private static List<NAryEdge> relationshipsOf(JGraph graph, Object vertex) {
        org.jgraph.graph.GraphModel model = graph.getModel();
        List<NAryEdge> result = new ArrayList<>();
        for (int i = 0; i < model.getChildCount(vertex); i++) {
            Object port = model.getChild(vertex, i);
            if (!model.isPort(port))
                continue;
            for (java.util.Iterator<?> it = model.edges(port); it.hasNext();) {
                Object line = it.next();
                for (Object end : new Object[] {model.getSource(line), model.getTarget(line)}) {
                    Object owner = end == null ? null : model.getParent(end);
                    if (owner instanceof NAryEdge && !result.contains(owner))
                        result.add((NAryEdge) owner);
                }
            }
        }
        return result;
    }

    /** The entities a relationship joins (the cells at the end of its lines). */
    private static List<Object> ends(JGraph graph, NAryEdge rel) {
        List<Object> result = new ArrayList<>();
        for (Object line : rel.getRepresentation()) {
            Object port = line instanceof DefaultEdge ? ((DefaultEdge) line).getTarget() : null;
            Object end = port == null ? null : graph.getModel().getParent(port);
            if (end != null && end != rel)
                result.add(end);
        }
        return result;
    }

    /**
     * Whether the active profile shows an entity type in a diagram type. The
     * Full INGENIAS profile shows every entity of the metamodel.
     */
    private static boolean entityShown(String diagramType, String entityType) {
        ingenias.editor.filters.DiagramFilter filter = ProfileManager.getActiveFilter();
        if (filter == null || ProfileManager.isActive(ProfileManager.PROFILE_INGENIAS)
                || !filter.isValidDiagram(diagramType))
            return true;
        return filter.isValidEntity(diagramType, entityType);
    }

    /** The cells of an array that the active profile does not hide. */
    public static Object[] visible(JGraph graph, Object[] cells) {
        if (cells == null)
            return null;
        List<Object> result = new ArrayList<>();
        for (Object c : cells)
            if (!isHidden(graph, c))
                result.add(c);
        return result.size() == cells.length ? cells : result.toArray();
    }

    /** The views of an array that the active profile does not hide. */
    public static CellView[] visibleViews(JGraph graph, CellView[] views) {
        if (views == null)
            return null;
        List<CellView> result = new ArrayList<>();
        for (CellView v : views)
            if (!isHidden(graph, v))
                result.add(v);
        return result.size() == views.length ? views : result.toArray(new CellView[0]);
    }

    /**
     * Applies the active profile to all the diagrams of the specification:
     * deselects and repaints what it hides and says in the Logs tab what it is.
     */
    public static void refresh(IDEState ids) {
        if (ids == null || ids.gm == null)
            return;
        // a specification of the previous version of the profile (operations as ApplicationEventSlots)
        if (ProfileManager.isActive(ProfileManager.PROFILE_AGENTSPEAK))
            AgentSpeakMigration.migrate(ids);
        List<String> hidden = new ArrayList<>();
        for (ModelJGraph graph : ids.gm.getUOModels()) {
            // hidden entities and relationships of the diagram: the only one of a type is
            // named (a relationship, with its entities), the others are counted
            java.util.Map<String, List<DefaultGraphCell>> byType = new java.util.TreeMap<>();
            for (int i = 0; i < graph.getModel().getRootCount(); i++) {
                Object cell = graph.getModel().getRootAt(i);
                if (cell instanceof DefaultGraphCell && !(cell instanceof DefaultEdge)
                        && ((DefaultGraphCell) cell).getUserObject() instanceof Entity && isHidden(graph, cell))
                    byType.computeIfAbsent(((Entity) ((DefaultGraphCell) cell).getUserObject()).getType(),
                                           k -> new ArrayList<>()).add((DefaultGraphCell) cell);
            }
            List<String> inDiagram = new ArrayList<>();
            for (java.util.Map.Entry<String, List<DefaultGraphCell>> t : byType.entrySet())
                inDiagram.add(t.getValue().size() == 1 ? describe(t.getValue().get(0))
                                                       : t.getValue().size() + " " + t.getKey());
            Object[] selected = graph.getSelectionCells();
            Object[] kept = visible(graph, selected);
            if (kept != selected)
                graph.setSelectionCells(kept);
            // the graph paints from an offscreen image of its cells: it is cleared so
            // that they are painted again, without what the profile hides now
            graph.refresh();
            if (!inDiagram.isEmpty())
                hidden.add("diagram " + link(graph.getID()) + ": " + String.join(", ", inDiagram));
        }
        if (!hidden.isEmpty() && Log.isInstantiated())
            Log.getInstance().logSYS("The " + ProfileManager.getActiveProfile() + " profile hides "
                                     + "the entities and relationships it does not use in each diagram, the "
                                     + "relationships between elements it does not join with them, the "
                                     + "entities that only take part in hidden relationships (with their comments), "
                                     + "and the relationships of the hidden entities (they are kept in the "
                                     + "specification and are shown again with the "
                                     + ProfileManager.PROFILE_INGENIAS + " profile): "
                                     + String.join("; ", hidden));
    }

    // ── context menu of the diagrams ──────────────────────────────────────

    /** Whether the active profile uses an entity type in a diagram type (as its palette shows). */
    public static boolean entityOffered(String diagramType, String entityType) {
        ingenias.editor.filters.DiagramFilter filter = ProfileManager.getActiveFilter();
        if (filter == null || !filter.isValidDiagram(diagramType))
            return true;
        return filter.isValidEntity(diagramType, entityType);
    }

    /** The "Insert X" actions of a diagram whose entity the active profile uses there. */
    public static java.util.Vector<javax.swing.AbstractAction> insertActions(ModelJGraph graph,
            java.util.Vector<javax.swing.AbstractAction> actions) {
        String type = RelationshipDiagnosis.diagramType(graph);
        java.util.Vector<javax.swing.AbstractAction> result = new java.util.Vector<>();
        for (javax.swing.AbstractAction a : actions) {
            Object name = a.getValue(javax.swing.Action.NAME);
            if (!(name instanceof String) || !((String) name).startsWith("Insert ")
                    || entityOffered(type, ((String) name).substring("Insert ".length()).trim()))
                result.add(a);
        }
        return result;
    }

    /**
     * The refinements of an entity (its subtypes, named as their type) that the
     * active profile uses in every diagram where the entity appears, since the
     * refinement changes it in all of them.
     */
    public static java.util.Vector<javax.swing.AbstractAction> refinements(IDEState ids, Entity entity,
            java.util.Vector<javax.swing.AbstractAction> actions) {
        List<String> diagramTypes = new ArrayList<>();
        if (ids != null && ids.gm != null)
            for (ModelJGraph g : ids.gm.getUOModels())
                for (int i = 0; i < g.getModel().getRootCount(); i++) {
                    Object cell = g.getModel().getRootAt(i);
                    if (cell instanceof DefaultGraphCell && ((DefaultGraphCell) cell).getUserObject() == entity) {
                        diagramTypes.add(RelationshipDiagnosis.diagramType(g));
                        break;
                    }
                }
        java.util.Vector<javax.swing.AbstractAction> result = new java.util.Vector<>();
        for (javax.swing.AbstractAction a : actions) {
            String subtype = String.valueOf(a.getValue(javax.swing.Action.NAME));
            boolean ok = true;
            for (String d : diagramTypes)
                ok = ok && entityOffered(d, subtype);
            if (ok)
                result.add(a);
        }
        return result;
    }

    /** "AObserves (Worker, oldBelief)" for a relationship, "Resource printer" for an entity. */
    private static String describe(DefaultGraphCell cell) {
        if (!(cell instanceof NAryEdge))
            return ((Entity) cell.getUserObject()).getType() + " " + ((Entity) cell.getUserObject()).getId();
        NAryEdge edge = (NAryEdge) cell;
        List<String> ends = new ArrayList<>();
        for (GraphCell c : edge.getObjects())
            if (c instanceof DefaultGraphCell && ((DefaultGraphCell) c).getUserObject() instanceof Entity)
                ends.add(((Entity) ((DefaultGraphCell) c).getUserObject()).getId());
        return ((Entity) edge.getUserObject()).getType() + " (" + String.join(", ", ends) + ")";
    }

    private static String link(String diagram) {
        return "<a href=\"http://app/" + diagram + "\">" + diagram + "</a>";
    }
}
