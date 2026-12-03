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

package ingenias.editor.rendererxml;

import javax.swing.Icon;
import javax.swing.ImageIcon;

import ingenias.editor.EntityIcons;

/**
 * The figure of an element in a diagram (tag ##figure of the renderers): a
 * label whose image is scaled to fit a square of EntityIcons.FIGURE_SIZE, so
 * that every element is drawn with the same size whatever the size of its
 * image file.
 */
public class FigureLabel extends HTMLLabel {

    @Override
    public void setIcon(Icon icon) {
        super.setIcon(icon instanceof ImageIcon ? EntityIcons.forFigure((ImageIcon) icon) : icon);
    }
}
