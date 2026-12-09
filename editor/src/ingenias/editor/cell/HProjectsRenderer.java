package ingenias.editor.cell;

import org.jgraph.JGraph;
import org.jgraph.graph.*;
import javax.swing.*;
import java.awt.*;
import ingenias.editor.entities.*;

public class HProjectsRenderer extends VertexRenderer implements CellViewRenderer {

    private static ViewPreferences.ViewType current = ViewPreferences.ViewType.INGENIAS;

    static {
        try {
            RenderComponentManager.loadRenderFile("HProjects",
                ViewPreferences.ViewType.NOICON,
                "/ingenias/editor/rendererxml/HProjectsNOICONPanel.xml");
            RenderComponentManager.loadRenderFile("HProjects",
                ViewPreferences.ViewType.INGENIAS,
                "/ingenias/editor/rendererxml/HProjectsINGENIASPanel.xml");
            RenderComponentManager.loadRenderFile("HProjects",
                ViewPreferences.ViewType.LABEL,
                "/ingenias/editor/rendererxml/HProjectsLABELPanel.xml");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public HProjectsRenderer() {}

    public Dimension getSize() {
        return RenderComponentManager.getSize("HProjects", current);
    }

    public boolean supportsAttribute(Object key) { return true; }

    public static void setEntity(HProjects ent) {
        java.util.Map currentMap = (java.util.Map)
            RenderComponentManager.retrieveIDs("HProjects", ent.getPrefs().getView());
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
        return RenderComponentManager.retrievePanel("HProjects", this.current);
    }

    public static JPanel setCurrent(ViewPreferences.ViewType c) {
        current = ViewPreferences.ViewType.INGENIAS;
        return (JPanel) RenderComponentManager.retrievePanel("HProjects", c);
    }
}
