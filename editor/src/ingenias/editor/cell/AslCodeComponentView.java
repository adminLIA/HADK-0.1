
/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic

    Modifications over JGRAPH original code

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

import java.awt.*;
import javax.swing.*;
import java.util.Map;
import org.jgraph.graph.*;
import org.jgraph.*;
import ingenias.editor.entities.*;

public class AslCodeComponentView extends VertexView {

    public static AslCodeComponentRenderer renderer = new AslCodeComponentRenderer();

    public AslCodeComponentView(Object cell) {
        super(cell);
    }

    public CellViewRenderer getRenderer() {
        return renderer;
    }

    public java.awt.Component getRendererComponent(JGraph jg, boolean b1, boolean b2, boolean b3) {
        try {
            AslCodeComponent ent = (AslCodeComponent)
                    ((DefaultGraphCell) this.getCell()).getUserObject();
            renderer.setEntity(ent);
            JPanel uop = (JPanel) renderer.getRendererComponent(null, this, false, false, false);
            return uop;
        } catch (Exception e) {
            e.printStackTrace();
            ingenias.editor.Log.getInstance().log("WARNING!!!" + e.getMessage());
        }
        return super.getRendererComponent(jg, b1, b2, b3);
    }

    static public Dimension getSize() {
        return renderer.getSize();
    }

    static public Dimension getSize(AslCodeComponent ent) {
        renderer.setEntity(ent);
        return renderer.getSize();
    }
}
