
/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic

    This file is part of INGENIAS IDE, a support tool for the INGENIAS
    methodology, availabe at http://grasia.fdi.ucm.es/ingenias or
    http://ingenias.sourceforge.net

    INGENIAS IDE is free software; you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation; either version 2 of the License, or
    (at your option) any later version.

    INGENIAS IDE is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with INGENIAS IDE; if not, write to the Free Software
    Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA

*/

package ingenias.editor.cell;

import org.jgraph.JGraph;
import org.jgraph.graph.*;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import ingenias.editor.entities.*;
import ingenias.editor.entities.Entity;

public class AslCodeComponentRenderer extends VertexRenderer implements CellViewRenderer, Serializable {

    private static ViewPreferences.ViewType current = ViewPreferences.ViewType.INGENIAS;

    static {
        try {
            RenderComponentManager.loadRenderFile("AslCodeComponent",
                    ViewPreferences.ViewType.UML,
                    "/ingenias/editor/rendererxml/AslCodeComponentUMLPanel.xml");

            RenderComponentManager.loadRenderFile("AslCodeComponent",
                    ViewPreferences.ViewType.INGENIAS,
                    "/ingenias/editor/rendererxml/AslCodeComponentINGENIASPanel.xml");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public AslCodeComponentRenderer() {
    }

    public Dimension getSize() {
        return RenderComponentManager.getSize("AslCodeComponent", current);
    }

    public boolean supportsAttribute(Object key) {
        return true;
    }

    public static void setEntity(AslCodeComponent ent) {
        Map currentMap = (Map) RenderComponentManager.retrieveIDs("AslCodeComponent", ent.getPrefs().getView());

        if (ent != null
                && currentMap.get("_attributes_") != null
                && currentMap.get("_attributes_") instanceof ingenias.editor.rendererxml.AttributesPanel) {
            ((ingenias.editor.rendererxml.AttributesPanel) currentMap.get("_attributes_")).setEntity(ent);
        }

        setLabel(currentMap, "aslFile",  ent != null ? ent.getAslFile()  : null);
        setLabel(currentMap, "Language", ent != null ? ent.getLanguage() : null);
        setLabel(currentMap, "Id",       ent != null ? ent.getId()       : null);
    }

    private static void setLabel(Map map, String key, Object value) {
        if (map.get(key) == null) return;
        String text = (value != null) ? value.toString() : "";
        if (map.get(key) instanceof JLabel)
            ((JLabel) map.get(key)).setText(text);
        else if (map.get(key) instanceof javax.swing.text.JTextComponent)
            ((javax.swing.text.JTextComponent) map.get(key)).setText(text);
    }

    public Component getRendererComponent(JGraph graph,
                                          CellView view, boolean sel,
                                          boolean focus, boolean preview) {
        return RenderComponentManager.retrievePanel("AslCodeComponent",
                ((Entity) ((DefaultGraphCell) view.getCell()).getUserObject()).getPrefs().getView());
    }

    public static JPanel setCurrent(ViewPreferences.ViewType c) {
        current = ViewPreferences.ViewType.INGENIAS;
        return (JPanel) RenderComponentManager.retrievePanel("AslCodeComponent", current);
    }
}
