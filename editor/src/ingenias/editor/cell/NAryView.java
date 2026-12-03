/*
    Copyright (C) 2002  Ruben Fuentes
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

import java.awt.*;
import javax.swing.*;
import java.awt.Graphics;
import java.util.Map;
import java.util.Hashtable;
import org.jgraph.graph.*;
import org.jgraph.*;
import org.jgraph.event.*;

public class NAryView
    extends VertexView
    implements java.io.Serializable {

// static JTextArea jta = new JTextArea();
    public static NAryViewRenderer renderer = new NAryViewRenderer();

    /*  protected class WrapTextArea extends JTextArea{
        WrapTextArea(){
          super();
          setWrapStyleWord(true);
        }
      }*/
    //private boolean calling = false;
    // Constructor for Superclass
    public NAryView(Object cell) {
        super(cell);
        // cm.putMapping(cell,this);

        // Create Attribute map.

        //this.setAttributes( new java.util.HashMap());//
        // this.setAttributes(this.createAttributes());

    }

    public java.awt.Component getRendererComponent(JGraph jg, boolean b1,
            boolean b2, boolean b3) {
        JTextArea jta = renderer.renderer;
        org.jgraph.graph.AttributeMap m = this.getAllAttributes();
        //jta.setLocation(GraphConstants.getBounds(m).getLocation());

        //jta.setFont(GraphConstants.getFont(this.getAllAttributes()));
        String text = ((DefaultGraphCell)(this.getCell())).getUserObject().
                      toString();
        if (text.equals("null") || text.length() == 0) {
            Class objectClass = ((DefaultGraphCell)(this.getCell())).getUserObject().
                                getClass();
            text = "<<" +
                   objectClass.getName().substring(objectClass.getName().lastIndexOf(".") +
                                                   1) + ">>";
        }
        jta.setText(text);

        jta.validate();

        int length = jta.getFontMetrics(GraphConstants.getFont(this.
                                        getAllAttributes())).stringWidth(text) + 10;
        int height = jta.getFontMetrics(GraphConstants.getFont(this.
                                        getAllAttributes())).getHeight();
        jta.setSize(length, height + 5);

        GraphConstants.setSize(m, new Dimension(length, height + 5));
        GraphConstants.setMoveable(m, true);
        Rectangle rec = GraphConstants.getBounds(m).getBounds();
        rec.setSize(new Dimension(length, height + 5));
        GraphConstants.setBounds(m, rec);
        ((DefaultGraphCell)this.getCell()).setAttributes(m);

        jta.setBounds(rec);
        jta.setMargin(new Insets(3, 3, 3, 3));
        jta.setWrapStyleWord(true);
        jta.setLineWrap(true);
        return jta;
    }

    public CellViewRenderer getRenderer() {
        return renderer;
    }

    @Override
    public void update(GraphLayoutCache cache) {
        super.update(cache);
        fitContent();
    }

    /** The name of a relationship without icon. */
    private static final JLabel NAME = new JLabel();

    /**
     * The component of a relationship without icon (NOICON, the view of a new
     * relationship, or LABEL): its name, «WFUses», and in the LABEL view its
     * Label after it, without border, as the box of the INGENIAS view. The
     * edges end at its border, so no line crosses it, and the editor keeps it
     * in the middle of the line between the entities (LocationChange). Null in
     * the INGENIAS view, whose box comes from its renderer (rendererxml).
     */
    protected java.awt.Component nameComponent() {
        Object user = ((DefaultGraphCell) getCell()).getUserObject();
        if (!(user instanceof ingenias.editor.entities.NAryEdgeEntity))
            return null;
        ingenias.editor.entities.NAryEdgeEntity rel = (ingenias.editor.entities.NAryEdgeEntity) user;
        ingenias.editor.entities.ViewPreferences.ViewType view = rel.getPrefs().getView();
        if (view != ingenias.editor.entities.ViewPreferences.ViewType.NOICON
                && view != ingenias.editor.entities.ViewPreferences.ViewType.LABEL)
            return null;
        String text = UmlNotation.label(rel.getType());
        if (view == ingenias.editor.entities.ViewPreferences.ViewType.LABEL
                && rel.getLabel() != null && !rel.getLabel().isBlank())
            text += " " + rel.getLabel().trim();
        NAME.setText(text);
        java.awt.Font font = GraphConstants.getFont(getAllAttributes());
        NAME.setFont(font == null ? GraphConstants.DEFAULTFONT : font);
        NAME.setHorizontalAlignment(SwingConstants.CENTER);
        NAME.setOpaque(true);
        NAME.setBackground(java.awt.Color.white);
        NAME.setForeground(java.awt.Color.black);
        NAME.setBorder(BorderFactory.createEmptyBorder(1, 3, 1, 3));
        return NAME;
    }

    /**
     * In the INGENIAS view, the box of a relationship is the size of its
     * content, the name of the relationship and its attributes: the size saved
     * in a specification may be that of a shorter text (the names of some
     * relationships were not shown), and the edges would cross the name, or
     * bigger, and they would stop short of it. Without icon, the box is the
     * one of its name (the model keeps a point). The box keeps its centre.
     */
    private void fitContent() {
        Object entity = ((DefaultGraphCell) getCell()).getUserObject();
        if (!(entity instanceof ingenias.editor.entities.Entity))
            return;
        java.awt.geom.Rectangle2D bounds = GraphConstants.getBounds(getAllAttributes());
        if (bounds == null)
            return;
        java.awt.Component name = nameComponent();
        if (name != null) {
            // without icon: the box of the name, where the relationship is
            Dimension size = name.getPreferredSize();
            setViewBounds(new java.awt.geom.Rectangle2D.Double(
                    bounds.getCenterX() - size.width / 2.0, bounds.getCenterY() - size.height / 2.0,
                    size.width, size.height));
            return;
        }
        if (((ingenias.editor.entities.Entity) entity).getPrefs().getView()
                != ingenias.editor.entities.ViewPreferences.ViewType.INGENIAS)
            return;
        Component content;
        try {
            content = getRendererComponent(null, false, false, false);
        } catch (RuntimeException e) {
            return;
        }
        if (content == null)
            return;
        // nor bigger: the box has no border, and the edges, which end at it, would stop short of the name
        Dimension size = content.getPreferredSize();
        if (size.width <= 0 || size.height <= 0 || (size.width == bounds.getWidth() && size.height == bounds.getHeight()))
            return;
        double w = size.width, h = size.height;
        setViewBounds(new java.awt.geom.Rectangle2D.Double(bounds.getCenterX() - w / 2, bounds.getCenterY() - h / 2, w, h));
    }

    /** The bounds the view is drawn with (those of the model are kept). */
    private void setViewBounds(java.awt.geom.Rectangle2D r) {
        GraphConstants.setBounds(getAllAttributes(), r);
        bounds = r;
    }

    // Default NAryView Size.
    static public Dimension getSize() {
        return new Dimension(100, 20);

    }

}
