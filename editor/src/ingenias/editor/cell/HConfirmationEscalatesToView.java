package ingenias.editor.cell;

import java.awt.*;
import javax.swing.*;
import java.util.Map;
import org.jgraph.graph.*;
import org.jgraph.*;
import java.awt.geom.Point2D;

public class HConfirmationEscalatesToView extends NAryView {

    static HConfirmationEscalatesToRenderer renderer1 = new HConfirmationEscalatesToRenderer();

    public HConfirmationEscalatesToView(Object cell) { super(cell); }

    static public Dimension getSize() { return new Dimension(80, 40); }

    public CellViewRenderer getRenderer() { return renderer1; }

    public java.awt.Component getRendererComponent(JGraph jg, boolean b1,
            boolean b2, boolean b3) {
        // without icon (NOICON, LABEL): the name of the relationship
        java.awt.Component name = nameComponent();
        if (name != null)
            return name;
        try {
            ingenias.editor.entities.HConfirmationEscalatesTo ent =
                (ingenias.editor.entities.HConfirmationEscalatesTo)
                ((DefaultGraphCell) this.getCell()).getUserObject();
            this.renderer1.setEntity(ent);
            JPanel uop = (JPanel) this.renderer1.getRendererComponent(null, null, false, false, false);
            if (ent.getPrefs().getView() == ingenias.editor.entities.ViewPreferences.ViewType.LABEL) {
                NAryEdge naryedge = (NAryEdge) this.getCell();
                DefaultEdge[] edge = naryedge.getRepresentation();
                AttributeMap am = edge[0].getAttributes();
                GraphConstants.setLabelAlongEdge(am, true);
                GraphConstants.setExtraLabels(am, new Object[] {ent.getLabel()});
                GraphConstants.setExtraLabelPositions(am,
                    new Point2D[] {new Point2D.Double(GraphConstants.PERMILLE * 7 / 8, -20)});
                edge[0].setAttributes(am);
            }
            return (Component) uop;
        } catch (Exception e) {
            e.printStackTrace();
            ingenias.editor.Log.getInstance().log("WARNING!!!" + e.getMessage());
        }
        return super.getRendererComponent(jg, b1, b2, b3);
    }
}
