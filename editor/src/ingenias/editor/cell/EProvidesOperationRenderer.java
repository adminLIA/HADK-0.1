package ingenias.editor.cell;

import org.jgraph.JGraph;
import org.jgraph.graph.*;
import javax.swing.*;
import java.awt.*;
import ingenias.editor.entities.*;

public class EProvidesOperationRenderer extends VertexRenderer implements CellViewRenderer {

    private static ViewPreferences.ViewType current = ViewPreferences.ViewType.INGENIAS;

    static {
        try {
            RenderComponentManager.loadRenderFile("EProvidesOperation",
                ViewPreferences.ViewType.NOICON,
                "/ingenias/editor/rendererxml/EProvidesOperationNOICONPanel.xml");
            RenderComponentManager.loadRenderFile("EProvidesOperation",
                ViewPreferences.ViewType.INGENIAS,
                "/ingenias/editor/rendererxml/EProvidesOperationINGENIASPanel.xml");
            RenderComponentManager.loadRenderFile("EProvidesOperation",
                ViewPreferences.ViewType.LABEL,
                "/ingenias/editor/rendererxml/EProvidesOperationLABELPanel.xml");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public EProvidesOperationRenderer() {}

    public Dimension getSize() {
        return RenderComponentManager.getSize("EProvidesOperation", current);
    }

    public boolean supportsAttribute(Object key) { return true; }

    public static void setEntity(EProvidesOperation ent) {
        java.util.Map currentMap = (java.util.Map)
            RenderComponentManager.retrieveIDs("EProvidesOperation", ent.getPrefs().getView());
        if (currentMap.get("Label") != null) {
            if (ent != null && ent.getLabel() != null) {
                if (currentMap.get("Label") instanceof JLabel)
                    ((JLabel) currentMap.get("Label")).setText(ent.getLabel().toString());
                else if (currentMap.get("Label") instanceof javax.swing.text.JTextComponent)
                    ((javax.swing.text.JTextComponent) currentMap.get("Label")).setText(ent.getLabel().toString());
            } else {
                if (currentMap.get("Label") instanceof JLabel)
                    ((JLabel) currentMap.get("Label")).setText("");
                else if (!(currentMap.get("Label") instanceof ingenias.editor.rendererxml.CollectionPanel))
                    ((javax.swing.text.JTextComponent) currentMap.get("Label")).setText("");
            }
        }
    }

    public Component getRendererComponent(JGraph graph, CellView view,
            boolean sel, boolean focus, boolean preview) {
        return RenderComponentManager.retrievePanel("EProvidesOperation", this.current);
    }

    public static JPanel setCurrent(ViewPreferences.ViewType c) {
        current = ViewPreferences.ViewType.INGENIAS;
        return (JPanel) RenderComponentManager.retrievePanel("EProvidesOperation", c);
    }
}
