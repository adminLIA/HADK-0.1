/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor;

import java.awt.Graphics;
import java.awt.geom.Rectangle2D;

import org.jgraph.graph.CellView;
import org.jgraph.plaf.basic.BasicGraphUI;

/** Graph UI of the diagrams: it does not paint what the active profile hides (see ProfileView). */
public class ProfileAwareGraphUI extends BasicGraphUI {

    private static final long serialVersionUID = 1L;

    @Override
    public void paintCell(Graphics g, CellView view, Rectangle2D bounds, boolean preview) {
        if (ProfileView.isHidden(graph, view))
            return;
        super.paintCell(g, view, bounds, preview);
    }
}
