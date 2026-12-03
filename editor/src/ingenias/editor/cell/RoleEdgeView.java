/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.cell;

import java.awt.Point;

import java.util.Map;

import org.jgraph.graph.DefaultEdge;
import org.jgraph.graph.DefaultGraphCell;
import org.jgraph.graph.DefaultPort;
import org.jgraph.graph.EdgeView;
import org.jgraph.graph.GraphConstants;
import org.jgraph.graph.GraphLayoutCache;

import ingenias.editor.entities.NAryEdgeEntity;
import ingenias.editor.entities.RoleEntity;
import ingenias.editor.entities.ViewPreferences;

/**
 * View of the edges of the diagrams: those that join a relationship with its
 * entities show as label the attribute of their role chosen in the diagram
 * (the cardinality, by default; see RoleEntity). JGraph only gives an edge a
 * label position if its label has text when the view is made, and does not
 * paint a label without position: the cardinality of a new relationship is
 * empty, so it was never shown after setting it; and the label of one that
 * had text was put on the line. This view always has a position, near the
 * entity and a little away from the line.
 *
 * Every relationship shows its name, «WFUses», in every view, in its box: the
 * INGENIAS view with its attributes (rendererxml), the views without icon
 * (NOICON, the one of a new relationship, and LABEL) only the name, and the
 * LABEL view its Label after it (see NAryView). The edges end at the border
 * of the box, so no line crosses the name.
 *
 * The edges are drawn with the UML notation of their relationship, chosen by
 * its name (see UmlNotation), in every profile and whatever the arrows saved
 * with them (so also in the specifications made before): composition and
 * aggregation (a diamond on the whole), generalization and realization (a
 * hollow triangle), usage and dependency (a dashed line with an open arrow),
 * or else a directed association (an open arrow on the target).
 */
public class RoleEdgeView extends EdgeView {

    /** Position of the label: along the edge (permille, from the relationship) and away from it. */
    public static final Point LABEL_POSITION = new Point(GraphConstants.PERMILLE * 3 / 4, -10);

    public RoleEdgeView(Object cell) {
        super(cell);
    }

    /** Dashes of the realizations, usages and dependencies. */
    private static final float[] DASHED = {6, 4};

    @Override
    public void update(GraphLayoutCache cache) {
        super.update(cache);
        NAryEdge relationship = relationshipCell();
        if (relationship == null)
            return;
        applyUmlNotation(getAllAttributes(), relationship);
        applyName(getAllAttributes(), relationship);
        // the name and the cardinality are read horizontally, as in the INGENIAS view
        GraphConstants.setLabelAlongEdge(getAllAttributes(), false);
    }

    /** The relationship (its cell) the edge joins to one of its entities, or null. */
    private NAryEdge relationshipCell() {
        if (!(getCell() instanceof DefaultEdge))
            return null;
        DefaultEdge edge = (DefaultEdge) getCell();
        for (Object end : new Object[] {edge.getSource(), edge.getTarget()}) {
            if (end instanceof DefaultPort)
                end = ((DefaultPort) end).getParent();
            if (end instanceof NAryEdge && ((NAryEdge) end).getUserObject() instanceof NAryEdgeEntity)
                return (NAryEdge) end;
        }
        return null;
    }

    /** The name of the role of an edge ("WFUsessourceRole"), or null. */
    private static String roleOf(Object edge) {
        if (edge instanceof DefaultGraphCell && ((DefaultGraphCell) edge).getUserObject() instanceof RoleEntity)
            return ((RoleEntity) ((DefaultGraphCell) edge).getUserObject()).getType();
        return null;
    }

    private void applyUmlNotation(Map attributes, NAryEdge relationship) {
        String role = roleOf(getCell());
        if (role == null || attributes == null)
            return;
        boolean source = UmlNotation.isSource(role);
        UmlNotation.Kind kind = UmlNotation.of((NAryEdgeEntity) relationship.getUserObject());
        attributes.remove(GraphConstants.DASHPATTERN);
        GraphConstants.setEndFill(attributes, false);
        if (kind == null) {
            // directed association: the open arrow on the target
            GraphConstants.setLineEnd(attributes, source ? GraphConstants.ARROW_NONE : GraphConstants.ARROW_SIMPLE);
            GraphConstants.setEndSize(attributes, 10);
            return;
        }
        switch (kind) {
            case COMPOSITION, AGGREGATION -> {
                // the diamond on the whole, filled for a composition
                GraphConstants.setLineEnd(attributes, source ? GraphConstants.ARROW_DIAMOND : GraphConstants.ARROW_NONE);
                GraphConstants.setEndFill(attributes, kind == UmlNotation.Kind.COMPOSITION);
                GraphConstants.setEndSize(attributes, 20);
            }
            case GENERALIZATION, REALIZATION -> {
                // the hollow triangle on the parent or on what is realized; dashed for a realization
                if (kind == UmlNotation.Kind.REALIZATION)
                    GraphConstants.setDashPattern(attributes, DASHED);
                GraphConstants.setLineEnd(attributes, source ? GraphConstants.ARROW_NONE : GraphConstants.ARROW_TECHNICAL);
                GraphConstants.setEndSize(attributes, 12);
            }
            case USAGE, DEPENDENCY -> {
                // dashed, the open arrow on what is used or depended on
                GraphConstants.setDashPattern(attributes, DASHED);
                GraphConstants.setLineEnd(attributes, source ? GraphConstants.ARROW_NONE : GraphConstants.ARROW_SIMPLE);
                GraphConstants.setEndSize(attributes, 12);
            }
        }
    }

    /**
     * A relationship without icon (NOICON or LABEL view) shows its name, and
     * its Label, in its own box (NAryView): the extra label that the LABEL
     * view gave to one of its edges is not drawn, so that it is not repeated.
     */
    private void applyName(Map attributes, NAryEdge relationship) {
        ViewPreferences.ViewType view = ((NAryEdgeEntity) relationship.getUserObject()).getPrefs().getView();
        if (view == ViewPreferences.ViewType.NOICON || view == ViewPreferences.ViewType.LABEL)
            GraphConstants.setExtraLabels(attributes, new Object[0]);
    }

    @Override
    protected void checkDefaultLabelPosition() {
        // the position given to the edge, or else this one (JGraph would put the
        // label of a role that has text on the middle of the line)
        labelPosition = GraphConstants.getLabelPosition(allAttributes);
        if (labelPosition == null) {
            labelPosition = new Point(LABEL_POSITION);
            GraphConstants.setLabelPosition(allAttributes, labelPosition);
        }
    }
}
