/*
    Copyright (C) 2002 Jorge Gomez Sanz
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

package ingenias.generator.browser;

import ingenias.editor.Editor;
import ingenias.editor.IDEState;
import ingenias.editor.Model;
import ingenias.editor.ModelJGraph;
import ingenias.editor.entities.Entity;
import ingenias.editor.entities.EnvironmentModelDataEntity;
import ingenias.exception.InvalidGraph;
import ingenias.exception.NullEntity;

import java.util.*;

import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import javax.swing.JPanel;
import javax.swing.JScrollPane;

import org.jgraph.JGraph;
import org.jgraph.graph.BasicMarqueeHandler;

import java.awt.BorderLayout;
import java.awt.Container;

class GraphImp
    extends AttributedElementImp
    implements Graph {

    private ingenias.editor.ModelJGraph mjg;
    private IDEState ids;

    GraphImp(ingenias.editor.ModelJGraph mjg, IDEState ids) {
        super(mjg.getProperties(), mjg, ids);
        this.mjg = mjg;
        this.ids = ids;
    }

    public String getName() {
        return mjg.getID();
    }

    public String getType() {
        String name = mjg.getClass().getName();
        int endName = name.lastIndexOf("Model");
        int startName = name.lastIndexOf(".") + 1;
        name = name.substring(startName, endName);
        return name;
    }

    public String[] getPath() {
        try {
            return ids.gm.getModelPath(this.
                                       getName());
        } catch (ingenias.exception.NotFound nf) {
            nf.printStackTrace();
        }
        return null;

    }

    public GraphRelationship[] getRelationships() {
        int max = mjg.getModel().getRootCount();
        Vector v = new Vector();

        boolean found = false;
        int k = 0;
        org.jgraph.graph.DefaultGraphCell dgc = null;
        while (k < max) {
            Object o = mjg.getModel().getRootAt(k);
            if (org.jgraph.graph.DefaultGraphCell.class.isAssignableFrom(o.getClass())) {
                dgc = (org.jgraph.graph.DefaultGraphCell) o;
                if (ingenias.editor.entities.NAryEdgeEntity.class.isAssignableFrom(dgc.
                        getUserObject().getClass())) {
                    ingenias.editor.entities.NAryEdgeEntity ne =
                        (ingenias.editor.entities.NAryEdgeEntity) dgc.getUserObject();

                    v.add(new GraphRelationshipImp(ne, mjg, ids));
                }

            }
            k++;
        }

        GraphRelationship[] result = new GraphRelationship[v.size()];
        for (k = 0; k < result.length; k++) {
            result[k] = (GraphRelationship) v.elementAt(k);
        }

        return result;

    }

    public GraphEntity[] getEntitiesWithDuplicates()  throws NullEntity {
        int max = mjg.getModel().getRootCount();
        java.util.Vector v = new java.util.Vector();

        boolean found = false;
        int k = 0;
        org.jgraph.graph.DefaultGraphCell dgc = null;
        while (k < max) {
            Object o = mjg.getModel().getRootAt(k);
            if (o instanceof org.jgraph.graph.DefaultGraphCell) {
                dgc = (org.jgraph.graph.DefaultGraphCell) o;
                if (!(dgc.getUserObject()instanceof ingenias.editor.entities.
                        NAryEdgeEntity) &&
                        !(dgc.getUserObject()instanceof ingenias.editor.entities.
                          RoleEntity)) {
                    ingenias.editor.entities.Entity ne =
                        (ingenias.editor.entities.Entity) dgc.getUserObject();
                    GraphEntity ge = null;

                    ge = new GraphEntityImp(ne, dgc, mjg, ids);

                    v.add(ge);

                }

            }
            k++;
        }

        GraphEntity[] result = new GraphEntity[v.size()];
        Iterator it = v.iterator();
        k = 0;
        while (it.hasNext()) {
            result[k] = (GraphEntity) it.next();
            k++;
        }
        //      System.err.println("terminado con" +result.length);
        return result;
    }

    public GraphEntity[] getEntities() throws NullEntity {
        int max = mjg.getModel().getRootCount();
        java.util.Vector v = new java.util.Vector();

        boolean found = false;
        int k = 0;
        org.jgraph.graph.DefaultGraphCell dgc = null;
        while (k < max) {
            Object o = mjg.getModel().getRootAt(k);
            if (o instanceof org.jgraph.graph.DefaultGraphCell) {
                dgc = (org.jgraph.graph.DefaultGraphCell) o;
                if (!(dgc.getUserObject()instanceof ingenias.editor.entities.
                        NAryEdgeEntity) &&
                        !(dgc.getUserObject()instanceof ingenias.editor.entities.
                          RoleEntity)) {
                    ingenias.editor.entities.Entity ne =
                        (ingenias.editor.entities.Entity) dgc.getUserObject();
                    GraphEntity ge = null;

                    ge = new GraphEntityImp(ne, mjg, ids);

                    if (!v.contains(ge)) {
                        v.add(ge);
                    }
                }

            }
            k++;
        }

        GraphEntity[] result = new GraphEntity[v.size()];
        Iterator it = v.iterator();
        k = 0;
        while (it.hasNext()) {
            result[k] = (GraphEntity) it.next();
            k++;
        }
        //    System.err.println("terminado con" +result.length);
        return result;
    }

    private void createSubFolders(File f) {
        if (!f.exists()) {
            createSubFolders(new File(f.getParent()));
            try {
                f.createNewFile();
            } catch (IOException ioe) {
                ioe.printStackTrace();
            }

        }

    }

    /**
     * Writes a PNG image of the diagram. It paints the diagram itself at scale
     * 1, without selection, grid nor ports, from (0, 0), so that the bounds of its
     * cells are their coordinates in the image (the image maps of the HTML
     * documentation use them). It used to paint a copy made with copy and
     * paste (cloneJGraph), which came out empty, so no image was written.
     */
    public void generateImage(String filename) {
        File target = new File(filename);
        if (target.getParentFile() != null)
            target.getParentFile().mkdirs();
        double scale = mjg.getScale();
        Object[] selection = mjg.getSelectionCells();
        java.awt.Dimension size = mjg.getSize();
        boolean doubleBuffered = mjg.isDoubleBuffered();
        boolean grid = mjg.isGridVisible();
        boolean ports = mjg.isPortsVisible();
        // a diagram that is not shown (not open in a tab) is painted in a hidden
        // window, as the diagram exporter does, so that its cells are laid out
        Container parent = mjg.getParent();
        javax.swing.JWindow window = null;
        try {
            mjg.setScale(1);
            mjg.clearSelection();
            mjg.setGridVisible(false);
            mjg.setPortsVisible(false);
            // the diagram paints its cells directly (not from its offscreen image),
            // with the size of its content
            mjg.setDoubleBuffered(false);
            if (!mjg.isDisplayable()) {
                window = new javax.swing.JWindow();
                window.getContentPane().setLayout(new BorderLayout());
                window.getContentPane().add(mjg, BorderLayout.CENTER);
                window.pack();
            }
            java.awt.Dimension pref = mjg.getPreferredSize();
            int width = Math.max(pref.width, 100), height = Math.max(pref.height, 50);
            mjg.setSize(width, height);
            mjg.doLayout();
            java.awt.image.BufferedImage image =
                ingenias.editor.export.Diagram2SVG.createImage(mjg, new java.awt.Rectangle(0, 0, width, height));
            javax.imageio.ImageIO.write(image, "png", target);
        } catch (IOException | RuntimeException e) {
            ingenias.editor.Log.getInstance().logERROR("The image of diagram " + getName() + " could not be written to "
                    + target + ": " + e.getMessage());
        } finally {
            if (window != null) {
                window.getContentPane().remove(mjg);
                window.dispose();
                if (parent instanceof javax.swing.JViewport)
                    ((javax.swing.JViewport) parent).setView(mjg);
                else if (parent != null)
                    parent.add(mjg);
            }
            mjg.setSize(size);
            mjg.setDoubleBuffered(doubleBuffered);
            mjg.setGridVisible(grid);
            mjg.setPortsVisible(ports);
            mjg.setScale(scale);
            mjg.setSelectionCells(selection);
            mjg.refresh();
        }
    }

    public ingenias.editor.ModelJGraph getGraph() {
        return this.mjg;
    }

}
