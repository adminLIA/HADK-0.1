
/*
    Copyright (C) 2002 Jorge Gomez Sanz, Ruben Fuentes, Juan Pavon
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic

    Modifications over original code from jgraph.sourceforge.net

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
package ingenias.editor.models;

import java.awt.*;
import javax.swing.*;
import javax.swing.event.*;
import java.awt.event.*;
import java.util.Map;
import java.util.Hashtable;

import java.awt.*;
import java.awt.image.*;
import javax.swing.*;
import java.awt.event.*;
import java.net.URL;
import java.util.*;
import java.util.Hashtable;
import java.util.ArrayList;
import javax.swing.event.UndoableEditEvent;
import org.jgraph.JGraph;
import org.jgraph.graph.*;
import org.jgraph.event.*;
import java.util.Vector;
import org.jgraph.JGraph;
import org.jgraph.graph.*;
import org.jgraph.event.*;
import org.jgraph.plaf.basic.*;
import ingenias.editor.entities.*;
import ingenias.editor.cell.*;
import ingenias.editor.events.*;
import ingenias.exception.InvalidEntity;
import ingenias.editor.*;

public class ActivityDiagramModelJGraph extends ModelJGraph {

    private Preferences prefs;

    public ActivityDiagramModelJGraph(ActivityDiagramDataEntity mde,
                                      String nombre, ObjectManager om, Model
                                      m, BasicMarqueeHandler mh, Preferences prefs) {
        super(mde, nombre, m, mh, om);
        this.prefs = prefs;

        ToolTipManager.sharedInstance().registerComponent(this);
        this.getModel().addGraphModelListener(
            new ChangeNARYEdgeLocation(this));
        this.getModel().addGraphModelListener(
            new ChangeEntityLocation(this));

        this.getGraphLayoutCache().setFactory(new ingenias.editor.cellfactories.ActivityDiagramCellViewFactory());
    }

    //
    // Adding Tooltips
    //

    // Return Cell Label as a Tooltip
    public String getToolTipText(MouseEvent e) {
        if (e != null) {
            // Fetch Cell under Mousepointer
            Object c = getFirstCellForLocation(e.getX(), e.getY());
            if (c != null) {

                // Convert Cell to String and Return
                return convertValueToString(c);
            }
        }
        return null;
    }

    public JToolBar getPaleta() {
        return toolbar;

    }

    protected void creaToolBar() {
        if (toolbar == null) {
            toolbar = new FilteredJToolBar("ActivityDiagram");
            toolbar.setFloatable(false);
            ImageIcon undoIcon = null;
            JButton jb = null;

            Image img_InitialNode =
                ImageLoader.getImage("images/minitialnode.png");
            undoIcon = EntityIcons.forToolbar("InitialNode", img_InitialNode);
            Action InitialNode =
            new AbstractAction("InitialNode", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "InitialNode");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            InitialNode.setEnabled(true);
            jb = new JButton(InitialNode);
            jb.setText("");
            jb.setName("InitialNode");
            jb.setToolTipText("InitialNode");
            toolbar.add(jb);

            Image img_DecisionNode =
                ImageLoader.getImage("images/mdecisionnode.png");
            undoIcon = EntityIcons.forToolbar("DecisionNode", img_DecisionNode);
            Action DecisionNode =
            new AbstractAction("DecisionNode", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "DecisionNode");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            DecisionNode.setEnabled(true);
            jb = new JButton(DecisionNode);
            jb.setText("");
            jb.setName("DecisionNode");
            jb.setToolTipText("DecisionNode");
            toolbar.add(jb);

            Image img_ForkNode =
                ImageLoader.getImage("images/mforknode.png");
            undoIcon = EntityIcons.forToolbar("ForkNode", img_ForkNode);
            Action ForkNode =
            new AbstractAction("ForkNode", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "ForkNode");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            ForkNode.setEnabled(true);
            jb = new JButton(ForkNode);
            jb.setText("");
            jb.setName("ForkNode");
            jb.setToolTipText("ForkNode");
            toolbar.add(jb);

            Image img_EndNode =
                ImageLoader.getImage("images/mendnode.png");
            undoIcon = EntityIcons.forToolbar("EndNode", img_EndNode);
            Action EndNode =
            new AbstractAction("EndNode", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "EndNode");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            EndNode.setEnabled(true);
            jb = new JButton(EndNode);
            jb.setText("");
            jb.setName("EndNode");
            jb.setToolTipText("EndNode");
            toolbar.add(jb);

            Image img_Task =
                ImageLoader.getImage("images/mtask.png");
            undoIcon = EntityIcons.forToolbar("Task", img_Task);
            Action Task =
            new AbstractAction("Task", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "Task");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            Task.setEnabled(true);
            jb = new JButton(Task);
            jb.setText("");
            jb.setName("Task");
            jb.setToolTipText("Task");
            toolbar.add(jb);

            Image img_Role =
                ImageLoader.getImage("images/mrole.png");
            undoIcon = EntityIcons.forToolbar("Role", img_Role);
            Action Role =
            new AbstractAction("Role", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "Role");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            Role.setEnabled(true);
            jb = new JButton(Role);
            jb.setText("");
            jb.setName("Role");
            jb.setToolTipText("Role");
            toolbar.add(jb);

            Image img_WorkflowBox =
                ImageLoader.getImage("images/mworkflow.png");
            undoIcon = EntityIcons.forToolbar("WorkflowBox", img_WorkflowBox);
            Action WorkflowBox =
            new AbstractAction("WorkflowBox", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "WorkflowBox");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            WorkflowBox.setEnabled(true);
            jb = new JButton(WorkflowBox);
            jb.setText("");
            jb.setName("WorkflowBox");
            jb.setToolTipText("WorkflowBox");
            toolbar.add(jb);

            Image img_UMLComment =
                ImageLoader.getImage("images/mumlcomment.png");
            undoIcon = EntityIcons.forToolbar("UMLComment", img_UMLComment);
            Action UMLComment =
            new AbstractAction("UMLComment", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "UMLComment");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            UMLComment.setEnabled(true);
            jb = new JButton(UMLComment);
            jb.setText("");
            jb.setName("UMLComment");
            jb.setToolTipText("UMLComment");
            toolbar.add(jb);

            Image img_TextNote =
                ImageLoader.getImage("images/mtext.png");
            undoIcon = EntityIcons.forToolbar("TextNote", img_TextNote);
            Action TextNote =
            new AbstractAction("TextNote", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "TextNote");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            TextNote.setEnabled(true);
            jb = new JButton(TextNote);
            jb.setText("");
            jb.setName("TextNote");
            jb.setToolTipText("TextNote");
            toolbar.add(jb);

        }

    }

    public static Vector<String> getAllowedRelationships() {
        Vector<String> relationships = new   Vector<String>();

        relationships.add("UMLAnnotatedElement");

        relationships.add("WFStarts");

        relationships.add("WFEnds");

        relationships.add("WFDecides");

        relationships.add("WFFollows");

        relationships.add("WFFollowsGuarded");

        return relationships;
    }

    public static Vector<String> getAllowedEntities() {
        Vector<String> entities = new   Vector<String>();

        entities.add("InitialNode");

        entities.add("DecisionNode");

        entities.add("ForkNode");

        entities.add("EndNode");

        entities.add("Task");

        entities.add("Role");

        entities.add("WorkflowBox");

        entities.add("UMLComment");

        entities.add("TextNote");

        return entities;
    }

    // Gets the name of the possible relationships for the selected GraphCells.
    // A relationship can be binary (DefaultEdge) or n-ary (NAryEdge).
    // The requested action is slightly different depending on selected items.
    // According to the number of Edges in selected, the action can be:
    // 0 => Propose a relationship between selected according included classes.
    // 1 and it is NAryEdge => The class of that NAryEdge if it is possible according implements java.io.Serializable
    //      current cardinality and included classes..
    // other cases => Error, no relationships are allowed.
    public Object[] getPossibleRelationships(GraphCell[] selected) {
        // Possible relationships initialization.
        Vector v = new Vector();

        // Search for NAryEdges in selected.
        int nAryEdgesNum = 0;
        int edgesNum = 0;
        NAryEdge selectedEdge = null;
        for (int i = 0; i < selected.length; i++) {
            if (selected[i] instanceof NAryEdge) {
                nAryEdgesNum++;
                selectedEdge = (NAryEdge) selected[i];
            } else if (selected[i] instanceof DefaultEdge) {
                edgesNum++;

                // Connections are only possible with two or more elements and without binary edges.
            }
        }
        if (selected.length >= 2 && edgesNum == 0) {

            // The number of NAryEdges is considered.
            if (nAryEdgesNum == 0) {
                // acceptConnection methods only admits vertex parameters.
                // Binary relationships.

                // N-ary relationships. Sometimes they can be also binary.
                if (UMLAnnotatedElementEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("UMLAnnotatedElement");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (WFStartsEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("WFStarts");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (WFEndsEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("WFEnds");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (WFDecidesEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("WFDecides");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (WFFollowsEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("WFFollows");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (WFFollowsGuardedEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("WFFollowsGuarded");
                }

            } else if (nAryEdgesNum == 1) {

                if (selectedEdge instanceof UMLAnnotatedElementEdge &&
                        (UMLAnnotatedElementEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("UMLAnnotatedElement");
                }

                if (selectedEdge instanceof WFStartsEdge &&
                        (WFStartsEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("WFStarts");
                }

                if (selectedEdge instanceof WFEndsEdge &&
                        (WFEndsEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("WFEnds");
                }

                if (selectedEdge instanceof WFDecidesEdge &&
                        (WFDecidesEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("WFDecides");
                }

                if (selectedEdge instanceof WFFollowsEdge &&
                        (WFFollowsEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("WFFollows");
                }

                if (selectedEdge instanceof WFFollowsGuardedEdge &&
                        (WFFollowsGuardedEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("WFFollowsGuarded");
                }

            }
        }

        return v.toArray();
    }

    public DefaultGraphCell getInstanciaNRelacion(String relacion,
            GraphCell[] selected) {

        // Search for NAryEdges in selected.
        int nAryEdgesNum = 0;
        int edgesNum = 0;
        NAryEdge selectedEdge = null;
        for (int i = 0; i < selected.length; i++) {
            if (selected[i] instanceof NAryEdge) {
                nAryEdgesNum++;
                selectedEdge = (NAryEdge) selected[i];
            } else if (selected[i] instanceof DefaultEdge) {
                edgesNum++;

            }
        }
        if (nAryEdgesNum <= 1 && edgesNum == 0) {

            switch (relacion.toUpperCase()) {
                case "UMLANNOTATEDELEMENT" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof UMLAnnotatedElementEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new UMLAnnotatedElementEdge(new UMLAnnotatedElement(getMJGraph().getNewId()));
                    }
                }
                case "WFSTARTS" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof WFStartsEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new WFStartsEdge(new WFStarts(getMJGraph().getNewId()));
                    }
                }
                case "WFENDS" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof WFEndsEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new WFEndsEdge(new WFEnds(getMJGraph().getNewId()));
                    }
                }
                case "WFDECIDES" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof WFDecidesEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new WFDecidesEdge(new WFDecides(getMJGraph().getNewId()));
                    }
                }
                case "WFFOLLOWS" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof WFFollowsEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new WFFollowsEdge(new WFFollows(getMJGraph().getNewId()));
                    }
                }
                case "WFFOLLOWSGUARDED" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof WFFollowsGuardedEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new WFFollowsGuardedEdge(new WFFollowsGuarded(getMJGraph().getNewId()));
                    }
                }
            }

        }

        return null;
    }

    public DefaultGraphCell createCell(String entity) throws InvalidEntity {
        switch (entity.toLowerCase()) {
            case "initialnode" -> {
                InitialNode nentity = getOM().createInitialNode(getMJGraph().getNewId("InitialNode"));
                return new InitialNodeCell(nentity);
            }
            case "decisionnode" -> {
                DecisionNode nentity = getOM().createDecisionNode(getMJGraph().getNewId("DecisionNode"));
                return new DecisionNodeCell(nentity);
            }
            case "forknode" -> {
                ForkNode nentity = getOM().createForkNode(getMJGraph().getNewId("ForkNode"));
                return new ForkNodeCell(nentity);
            }
            case "endnode" -> {
                EndNode nentity = getOM().createEndNode(getMJGraph().getNewId("EndNode"));
                return new EndNodeCell(nentity);
            }
            case "task" -> {
                Task nentity = getOM().createTask(getMJGraph().getNewId("Task"));
                return new TaskCell(nentity);
            }
            case "role" -> {
                Role nentity = getOM().createRole(getMJGraph().getNewId("Role"));
                return new RoleCell(nentity);
            }
            case "workflowbox" -> {
                WorkflowBox nentity = getOM().createWorkflowBox(getMJGraph().getNewId("WorkflowBox"));
                return new WorkflowBoxCell(nentity);
            }
            case "umlcomment" -> {
                UMLComment nentity = getOM().createUMLComment(getMJGraph().getNewId("UMLComment"));
                return new UMLCommentCell(nentity);
            }
            case "textnote" -> {
                TextNote nentity = getOM().createTextNote(getMJGraph().getNewId("TextNote"));
                return new TextNoteCell(nentity);
            }
            default -> throw new ingenias.exception.InvalidEntity("Entity type " + entity + " is not allowed in this diagram");
        }
    }

    public Dimension getDefaultSize(Entity entity) throws InvalidEntity {
        switch (entity.getType().toLowerCase()) {
            case "initialnode" -> { return InitialNodeView.getSize((InitialNode)entity); }
            case "decisionnode" -> { return DecisionNodeView.getSize((DecisionNode)entity); }
            case "forknode" -> { return ForkNodeView.getSize((ForkNode)entity); }
            case "endnode" -> { return EndNodeView.getSize((EndNode)entity); }
            case "task" -> { return TaskView.getSize((Task)entity); }
            case "role" -> { return RoleView.getSize((Role)entity); }
            case "workflowbox" -> { return WorkflowBoxView.getSize((WorkflowBox)entity); }
            case "umlcomment" -> { return UMLCommentView.getSize((UMLComment)entity); }
            case "textnote" -> { return TextNoteView.getSize((TextNote)entity); }
            default -> throw new ingenias.exception.InvalidEntity("Entity type " + entity + " is not allowed in this diagram");
        }
    }

    public DefaultGraphCell insert(Point point, String entity) throws InvalidEntity {
        // CellView information is not available after creating the cell.

        // Create a Map that holds the attributes for the Vertex
        Map map = new Hashtable();
        // Snap the Point to the Grid
        point = convert(this.snap(new Point(point)));

        // Construct Vertex with no Label
        DefaultGraphCell vertex;
        Dimension size;

        vertex = this.createCell(entity);
        size = this.getDefaultSize((Entity)vertex.getUserObject());

        // Add a Bounds Attribute to the Map
        GraphConstants.setBounds(map, new Rectangle(point, size));

        // Construct a Map from cells to Maps (for insert)
        Hashtable attributes = new Hashtable();
        // Associate the Vertex with its Attributes
        attributes.put(vertex, map);
        // Insert the Vertex and its Attributes
        this.getModel().insert(new Object[] {vertex}, attributes
                               , null, null, null);

        Entity newEntity = (Entity) vertex.getUserObject();
        if (prefs.getModelingLanguage() == Preferences.ModelingLanguage.UML)
            newEntity.getPrefs().setView(ViewPreferences.ViewType.UML);
        if (prefs.getModelingLanguage() == Preferences.ModelingLanguage.INGENIAS)
            newEntity.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);

        return vertex;
    }

    public DefaultGraphCell insertDuplicated(Point point, ingenias.editor.entities.Entity
            entity) {
        // CellView information is not available after creating the cell.

        // Create a Map that holds the attributes for the Vertex
        Map map = new Hashtable();
        // Snap the Point to the Grid
        point = convert(this.snap(new Point(point)));

        // Construct Vertex with no Label
        DefaultGraphCell vertex = null;
        Dimension size = null;

        if (entity.getClass().equals(InitialNode.class)) {
            vertex = new InitialNodeCell((InitialNode) entity);
            // Default Size for the new Vertex with the new entity within
            size = InitialNodeView.getSize((InitialNode) entity);
        } else

            if (entity.getClass().equals(DecisionNode.class)) {
                vertex = new DecisionNodeCell((DecisionNode) entity);
                // Default Size for the new Vertex with the new entity within
                size = DecisionNodeView.getSize((DecisionNode) entity);
            } else

                if (entity.getClass().equals(ForkNode.class)) {
                    vertex = new ForkNodeCell((ForkNode) entity);
                    // Default Size for the new Vertex with the new entity within
                    size = ForkNodeView.getSize((ForkNode) entity);
                } else

                    if (entity.getClass().equals(EndNode.class)) {
                        vertex = new EndNodeCell((EndNode) entity);
                        // Default Size for the new Vertex with the new entity within
                        size = EndNodeView.getSize((EndNode) entity);
                    } else

                        if (entity.getClass().equals(Task.class)) {
                            vertex = new TaskCell((Task) entity);
                            // Default Size for the new Vertex with the new entity within
                            size = TaskView.getSize((Task) entity);
                        } else

                            if (entity.getClass().equals(Role.class)) {
                                vertex = new RoleCell((Role) entity);
                                // Default Size for the new Vertex with the new entity within
                                size = RoleView.getSize((Role) entity);
                            } else

                                if (entity.getClass().equals(WorkflowBox.class)) {
                                    vertex = new WorkflowBoxCell((WorkflowBox) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = WorkflowBoxView.getSize((WorkflowBox) entity);
                                } else

                                    if (entity.getClass().equals(UMLComment.class)) {
                                        vertex = new UMLCommentCell((UMLComment) entity);
                                        // Default Size for the new Vertex with the new entity within
                                        size = UMLCommentView.getSize((UMLComment) entity);
                                    } else

                                        if (entity.getClass().equals(TextNote.class)) {
                                            vertex = new TextNoteCell((TextNote) entity);
                                            // Default Size for the new Vertex with the new entity within
                                            size = TextNoteView.getSize((TextNote) entity);
                                        } else

                                        {}; // Just in case there is no allowed entity in the diagram

        if (vertex == null) {
            JOptionPane.showMessageDialog(this,
                                          "Object not allowed in this diagram " + this.getID() + ":" +
                                          entity.getId() + ":" + entity.getClass().getName() +
                                          this.getClass().getName(), "Warning", JOptionPane.WARNING_MESSAGE);
        } else {

            // Add a Bounds Attribute to the Map
            GraphConstants.setBounds(map, new Rectangle(point, size));

            // Construct a Map from cells to Maps (for insert)
            Hashtable attributes = new Hashtable();
            // Associate the Vertex with its Attributes
            attributes.put(vertex, map);
            // Insert the Vertex and its Attributes
            this.getModel().insert(new Object[] {vertex}, attributes
                                   , null, null, null);
        }
        return vertex;

    }

    public synchronized JGraph cloneJGraph(IDEState ids) {

        ActivityDiagramModelJGraph jg = new  ActivityDiagramModelJGraph(
            (ActivityDiagramDataEntity) this.mde, name, ids.om,
            new Model(ids), new BasicMarqueeHandler(), ids.prefs);

        this.setSelectionCells(getGraphLayoutCache().getCells(false, true, false, false));
        Action copyaction = new EventRedirectorForGraphCopy(this, this.getTransferHandler().getCopyAction(), null);
        Action pasteaction = new EventRedirectorPasteForGraphCopy(jg, jg.getTransferHandler().getPasteAction(), null);
        copyaction.actionPerformed(new ActionEvent(this, 0, "hello"));
        pasteaction.actionPerformed(new ActionEvent(this, 0, "hello"));
        jg.invalidate();
        jg.doLayout();

        return jg;

    }

    public String toString() {
        return this.getID();
    }

}
