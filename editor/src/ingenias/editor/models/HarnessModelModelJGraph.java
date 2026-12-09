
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

public class HarnessModelModelJGraph extends ModelJGraph {

    private Preferences prefs;

    public HarnessModelModelJGraph(HarnessModelDataEntity mde,
                                       String nombre, ObjectManager om, Model
                                       m, BasicMarqueeHandler mh, Preferences prefs) {
        super(mde, nombre, m, mh, om);
        this.prefs = prefs;

        ToolTipManager.sharedInstance().registerComponent(this);
        this.getModel().addGraphModelListener(
            new ChangeNARYEdgeLocation(this));
        this.getModel().addGraphModelListener(
            new ChangeEntityLocation(this));

        this.getGraphLayoutCache().setFactory(new ingenias.editor.cellfactories.HarnessModelCellViewFactory());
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
            toolbar = new FilteredJToolBar("HarnessModel");
            toolbar.setFloatable(false);
            ImageIcon undoIcon = null;
            JButton jb = null;

            Image img_Agent =
                ImageLoader.getImage("images/magent.png");
            undoIcon = EntityIcons.forToolbar("Agent", img_Agent);
            Action Agent =
            new AbstractAction("Agent", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "Agent");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            Agent.setEnabled(true);
            jb = new JButton(Agent);
            jb.setText("");
            jb.setName("Agent");
            jb.setToolTipText("Agent");
            toolbar.add(jb);

            Image img_Application =
                ImageLoader.getImage("images/mapp.png");
            undoIcon = EntityIcons.forToolbar("Application", img_Application);
            Action Application =
            new AbstractAction("Application", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "Application");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            Application.setEnabled(true);
            jb = new JButton(Application);
            jb.setText("");
            jb.setName("Application");
            jb.setToolTipText("Application");
            toolbar.add(jb);

            Image img_EnvironmentApplication =
                ImageLoader.getImage("images/mappe.png");
            undoIcon = EntityIcons.forToolbar("EnvironmentApplication", img_EnvironmentApplication);
            Action EnvironmentApplication =
            new AbstractAction("EnvironmentApplication", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "EnvironmentApplication");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            EnvironmentApplication.setEnabled(true);
            jb = new JButton(EnvironmentApplication);
            jb.setText("");
            jb.setName("EnvironmentApplication");
            jb.setToolTipText("EnvironmentApplication");
            toolbar.add(jb);

            Image img_AgenticCapability =
                ImageLoader.getImage("images/magenticcapability.png");
            undoIcon = EntityIcons.forToolbar("AgenticCapability", img_AgenticCapability);
            Action AgenticCapability =
            new AbstractAction("AgenticCapability", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "AgenticCapability");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            AgenticCapability.setEnabled(true);
            jb = new JButton(AgenticCapability);
            jb.setText("");
            jb.setName("AgenticCapability");
            jb.setToolTipText("AgenticCapability");
            toolbar.add(jb);

            Image img_Persona =
                ImageLoader.getImage("images/mpersona.png");
            undoIcon = EntityIcons.forToolbar("Persona", img_Persona);
            Action Persona =
            new AbstractAction("Persona", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "Persona");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            Persona.setEnabled(true);
            jb = new JButton(Persona);
            jb.setText("");
            jb.setName("Persona");
            jb.setToolTipText("Persona");
            toolbar.add(jb);

            Image img_LLMModel =
                ImageLoader.getImage("images/mllmmodel.png");
            undoIcon = EntityIcons.forToolbar("LLMModel", img_LLMModel);
            Action LLMModel =
            new AbstractAction("LLMModel", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "LLMModel");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            LLMModel.setEnabled(true);
            jb = new JButton(LLMModel);
            jb.setText("");
            jb.setName("LLMModel");
            jb.setToolTipText("LLMModel");
            toolbar.add(jb);

            Image img_Skill =
                ImageLoader.getImage("images/mskill.png");
            undoIcon = EntityIcons.forToolbar("Skill", img_Skill);
            Action Skill =
            new AbstractAction("Skill", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "Skill");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            Skill.setEnabled(true);
            jb = new JButton(Skill);
            jb.setText("");
            jb.setName("Skill");
            jb.setToolTipText("Skill");
            toolbar.add(jb);

            Image img_Commission =
                ImageLoader.getImage("images/mcommission.png");
            undoIcon = EntityIcons.forToolbar("Commission", img_Commission);
            Action Commission =
            new AbstractAction("Commission", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "Commission");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            Commission.setEnabled(true);
            jb = new JButton(Commission);
            jb.setText("");
            jb.setName("Commission");
            jb.setToolTipText("Commission");
            toolbar.add(jb);

            Image img_ConfirmationPolicy =
                ImageLoader.getImage("images/mconfirmationpolicy.png");
            undoIcon = EntityIcons.forToolbar("ConfirmationPolicy", img_ConfirmationPolicy);
            Action ConfirmationPolicy =
            new AbstractAction("ConfirmationPolicy", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "ConfirmationPolicy");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            ConfirmationPolicy.setEnabled(true);
            jb = new JButton(ConfirmationPolicy);
            jb.setText("");
            jb.setName("ConfirmationPolicy");
            jb.setToolTipText("ConfirmationPolicy");
            toolbar.add(jb);

            Image img_ContextProjection =
                ImageLoader.getImage("images/mcontextprojection.png");
            undoIcon = EntityIcons.forToolbar("ContextProjection", img_ContextProjection);
            Action ContextProjection =
            new AbstractAction("ContextProjection", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "ContextProjection");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            ContextProjection.setEnabled(true);
            jb = new JButton(ContextProjection);
            jb.setText("");
            jb.setName("ContextProjection");
            jb.setToolTipText("ContextProjection");
            toolbar.add(jb);

            Image img_OutcomeSchema =
                ImageLoader.getImage("images/moutcomeschema.png");
            undoIcon = EntityIcons.forToolbar("OutcomeSchema", img_OutcomeSchema);
            Action OutcomeSchema =
            new AbstractAction("OutcomeSchema", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "OutcomeSchema");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            OutcomeSchema.setEnabled(true);
            jb = new JButton(OutcomeSchema);
            jb.setText("");
            jb.setName("OutcomeSchema");
            jb.setToolTipText("OutcomeSchema");
            toolbar.add(jb);

            Image img_ExecutionWorkspace =
                ImageLoader.getImage("images/mexecutionworkspace.png");
            undoIcon = EntityIcons.forToolbar("ExecutionWorkspace", img_ExecutionWorkspace);
            Action ExecutionWorkspace =
            new AbstractAction("ExecutionWorkspace", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "ExecutionWorkspace");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            ExecutionWorkspace.setEnabled(true);
            jb = new JButton(ExecutionWorkspace);
            jb.setText("");
            jb.setName("ExecutionWorkspace");
            jb.setToolTipText("ExecutionWorkspace");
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

            Image img_MCPServer =
                ImageLoader.getImage("images/mmcpserver.png");
            undoIcon = EntityIcons.forToolbar("MCPServer", img_MCPServer);
            Action MCPServer =
            new AbstractAction("MCPServer", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "MCPServer");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            MCPServer.setEnabled(true);
            jb = new JButton(MCPServer);
            jb.setText("");
            jb.setName("MCPServer");
            jb.setToolTipText("MCPServer");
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

        }

    }

    public static Vector<String> getAllowedRelationships() {
        Vector<String> relationships = new   Vector<String>();

        relationships.add("HGoverns");

        relationships.add("HRepresents");

        relationships.add("HEmbodies");

        relationships.add("HUsesModel");

        relationships.add("HLoadsSkill");

        relationships.add("HRunsIn");

        relationships.add("HMaxScope");

        relationships.add("HAssignedTo");

        relationships.add("HScope");

        relationships.add("HUnderPolicy");

        relationships.add("HProjects");

        relationships.add("HProduces");

        relationships.add("HConfirmationEscalatesTo");

        relationships.add("HExposes");

        relationships.add("UMLAnnotatedElement");

        return relationships;
    }

    public static Vector<String> getAllowedEntities() {
        Vector<String> entities = new   Vector<String>();

        entities.add("Agent");

        entities.add("Application");

        entities.add("EnvironmentApplication");

        entities.add("AgenticCapability");

        entities.add("Persona");

        entities.add("LLMModel");

        entities.add("Skill");

        entities.add("Commission");

        entities.add("ConfirmationPolicy");

        entities.add("ContextProjection");

        entities.add("OutcomeSchema");

        entities.add("ExecutionWorkspace");

        entities.add("Role");

        entities.add("MCPServer");

        entities.add("TextNote");

        entities.add("UMLComment");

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
                if (HGovernsEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HGoverns");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HRepresentsEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HRepresents");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HEmbodiesEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HEmbodies");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HUsesModelEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HUsesModel");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HLoadsSkillEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HLoadsSkill");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HRunsInEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HRunsIn");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HMaxScopeEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HMaxScope");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HAssignedToEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HAssignedTo");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HScopeEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HScope");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HUnderPolicyEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HUnderPolicy");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HProjectsEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HProjects");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HProducesEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HProduces");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HConfirmationEscalatesToEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HConfirmationEscalatesTo");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HExposesEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HExposes");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (UMLAnnotatedElementEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("UMLAnnotatedElement");
                }

            } else if (nAryEdgesNum == 1) {

                if (selectedEdge instanceof HGovernsEdge &&
                        (HGovernsEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HGoverns");
                }

                if (selectedEdge instanceof HRepresentsEdge &&
                        (HRepresentsEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HRepresents");
                }

                if (selectedEdge instanceof HEmbodiesEdge &&
                        (HEmbodiesEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HEmbodies");
                }

                if (selectedEdge instanceof HUsesModelEdge &&
                        (HUsesModelEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HUsesModel");
                }

                if (selectedEdge instanceof HLoadsSkillEdge &&
                        (HLoadsSkillEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HLoadsSkill");
                }

                if (selectedEdge instanceof HRunsInEdge &&
                        (HRunsInEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HRunsIn");
                }

                if (selectedEdge instanceof HMaxScopeEdge &&
                        (HMaxScopeEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HMaxScope");
                }

                if (selectedEdge instanceof HAssignedToEdge &&
                        (HAssignedToEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HAssignedTo");
                }

                if (selectedEdge instanceof HScopeEdge &&
                        (HScopeEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HScope");
                }

                if (selectedEdge instanceof HUnderPolicyEdge &&
                        (HUnderPolicyEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HUnderPolicy");
                }

                if (selectedEdge instanceof HProjectsEdge &&
                        (HProjectsEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HProjects");
                }

                if (selectedEdge instanceof HProducesEdge &&
                        (HProducesEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HProduces");
                }

                if (selectedEdge instanceof HConfirmationEscalatesToEdge &&
                        (HConfirmationEscalatesToEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HConfirmationEscalatesTo");
                }

                if (selectedEdge instanceof HExposesEdge &&
                        (HExposesEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HExposes");
                }

                if (selectedEdge instanceof UMLAnnotatedElementEdge &&
                        (UMLAnnotatedElementEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("UMLAnnotatedElement");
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
                case "HGOVERNS" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HGovernsEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HGovernsEdge(new HGoverns(getMJGraph().getNewId()));
                    }
                }
                case "HREPRESENTS" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HRepresentsEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HRepresentsEdge(new HRepresents(getMJGraph().getNewId()));
                    }
                }
                case "HEMBODIES" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HEmbodiesEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HEmbodiesEdge(new HEmbodies(getMJGraph().getNewId()));
                    }
                }
                case "HUSESMODEL" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HUsesModelEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HUsesModelEdge(new HUsesModel(getMJGraph().getNewId()));
                    }
                }
                case "HLOADSSKILL" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HLoadsSkillEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HLoadsSkillEdge(new HLoadsSkill(getMJGraph().getNewId()));
                    }
                }
                case "HRUNSIN" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HRunsInEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HRunsInEdge(new HRunsIn(getMJGraph().getNewId()));
                    }
                }
                case "HMAXSCOPE" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HMaxScopeEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HMaxScopeEdge(new HMaxScope(getMJGraph().getNewId()));
                    }
                }
                case "HASSIGNEDTO" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HAssignedToEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HAssignedToEdge(new HAssignedTo(getMJGraph().getNewId()));
                    }
                }
                case "HSCOPE" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HScopeEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HScopeEdge(new HScope(getMJGraph().getNewId()));
                    }
                }
                case "HUNDERPOLICY" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HUnderPolicyEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HUnderPolicyEdge(new HUnderPolicy(getMJGraph().getNewId()));
                    }
                }
                case "HPROJECTS" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HProjectsEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HProjectsEdge(new HProjects(getMJGraph().getNewId()));
                    }
                }
                case "HPRODUCES" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HProducesEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HProducesEdge(new HProduces(getMJGraph().getNewId()));
                    }
                }
                case "HCONFIRMATIONESCALATESTO" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HConfirmationEscalatesToEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HConfirmationEscalatesToEdge(new HConfirmationEscalatesTo(getMJGraph().getNewId()));
                    }
                }
                case "HEXPOSES" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HExposesEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HExposesEdge(new HExposes(getMJGraph().getNewId()));
                    }
                }
                case "UMLANNOTATEDELEMENT" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof UMLAnnotatedElementEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new UMLAnnotatedElementEdge(new UMLAnnotatedElement(getMJGraph().getNewId()));
                    }
                }
            }

        }

        return null;
    }

    public DefaultGraphCell createCell(String entity) throws InvalidEntity {
        switch (entity.toLowerCase()) {
            case "agent" -> {
                Agent nentity = getOM().createAgent(getMJGraph().getNewId("Agent"));
                return new AgentCell(nentity);
            }
            case "application" -> {
                Application nentity = getOM().createApplication(getMJGraph().getNewId("Application"));
                return new ApplicationCell(nentity);
            }
            case "environmentapplication" -> {
                EnvironmentApplication nentity = getOM().createEnvironmentApplication(getMJGraph().getNewId("EnvironmentApplication"));
                return new EnvironmentApplicationCell(nentity);
            }
            case "agenticcapability" -> {
                AgenticCapability nentity = getOM().createAgenticCapability(getMJGraph().getNewId("AgenticCapability"));
                return new AgenticCapabilityCell(nentity);
            }
            case "persona" -> {
                Persona nentity = getOM().createPersona(getMJGraph().getNewId("Persona"));
                return new PersonaCell(nentity);
            }
            case "llmmodel" -> {
                LLMModel nentity = getOM().createLLMModel(getMJGraph().getNewId("LLMModel"));
                return new LLMModelCell(nentity);
            }
            case "skill" -> {
                Skill nentity = getOM().createSkill(getMJGraph().getNewId("Skill"));
                return new SkillCell(nentity);
            }
            case "commission" -> {
                Commission nentity = getOM().createCommission(getMJGraph().getNewId("Commission"));
                return new CommissionCell(nentity);
            }
            case "confirmationpolicy" -> {
                ConfirmationPolicy nentity = getOM().createConfirmationPolicy(getMJGraph().getNewId("ConfirmationPolicy"));
                return new ConfirmationPolicyCell(nentity);
            }
            case "contextprojection" -> {
                ContextProjection nentity = getOM().createContextProjection(getMJGraph().getNewId("ContextProjection"));
                return new ContextProjectionCell(nentity);
            }
            case "outcomeschema" -> {
                OutcomeSchema nentity = getOM().createOutcomeSchema(getMJGraph().getNewId("OutcomeSchema"));
                return new OutcomeSchemaCell(nentity);
            }
            case "executionworkspace" -> {
                ExecutionWorkspace nentity = getOM().createExecutionWorkspace(getMJGraph().getNewId("ExecutionWorkspace"));
                return new ExecutionWorkspaceCell(nentity);
            }
            case "role" -> {
                Role nentity = getOM().createRole(getMJGraph().getNewId("Role"));
                return new RoleCell(nentity);
            }
            case "mcpserver" -> {
                MCPServer nentity = getOM().createMCPServer(getMJGraph().getNewId("MCPServer"));
                return new MCPServerCell(nentity);
            }
            case "textnote" -> {
                TextNote nentity = getOM().createTextNote(getMJGraph().getNewId("TextNote"));
                return new TextNoteCell(nentity);
            }
            case "umlcomment" -> {
                UMLComment nentity = getOM().createUMLComment(getMJGraph().getNewId("UMLComment"));
                return new UMLCommentCell(nentity);
            }
            default -> throw new ingenias.exception.InvalidEntity("Entity type " + entity + " is not allowed in this diagram");
        }
    }

    public Dimension getDefaultSize(Entity entity) throws InvalidEntity {
        switch (entity.getType().toLowerCase()) {
            case "agent" -> { return AgentView.getSize((Agent)entity); }
            case "application" -> { return ApplicationView.getSize((Application)entity); }
            case "environmentapplication" -> { return EnvironmentApplicationView.getSize((EnvironmentApplication)entity); }
            case "agenticcapability" -> { return AgenticCapabilityView.getSize((AgenticCapability)entity); }
            case "persona" -> { return PersonaView.getSize((Persona)entity); }
            case "llmmodel" -> { return LLMModelView.getSize((LLMModel)entity); }
            case "skill" -> { return SkillView.getSize((Skill)entity); }
            case "commission" -> { return CommissionView.getSize((Commission)entity); }
            case "confirmationpolicy" -> { return ConfirmationPolicyView.getSize((ConfirmationPolicy)entity); }
            case "contextprojection" -> { return ContextProjectionView.getSize((ContextProjection)entity); }
            case "outcomeschema" -> { return OutcomeSchemaView.getSize((OutcomeSchema)entity); }
            case "executionworkspace" -> { return ExecutionWorkspaceView.getSize((ExecutionWorkspace)entity); }
            case "role" -> { return RoleView.getSize((Role)entity); }
            case "mcpserver" -> { return MCPServerView.getSize((MCPServer)entity); }
            case "textnote" -> { return TextNoteView.getSize((TextNote)entity); }
            case "umlcomment" -> { return UMLCommentView.getSize((UMLComment)entity); }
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

        if (entity.getClass().equals(Agent.class)) {
            vertex = new AgentCell((Agent) entity);
            // Default Size for the new Vertex with the new entity within
            size = AgentView.getSize((Agent) entity);
        } else

                    if (entity.getClass().equals(Application.class)) {
                        vertex = new ApplicationCell((Application) entity);
                        // Default Size for the new Vertex with the new entity within
                        size = ApplicationView.getSize((Application) entity);
                    } else

                            if (entity.getClass().equals(EnvironmentApplication.class)) {
                                vertex = new EnvironmentApplicationCell((EnvironmentApplication) entity);
                                // Default Size for the new Vertex with the new entity within
                                size = EnvironmentApplicationView.getSize((EnvironmentApplication) entity);
                            } else

                                if (entity.getClass().equals(AgenticCapability.class)) {
                                    vertex = new AgenticCapabilityCell((AgenticCapability) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = AgenticCapabilityView.getSize((AgenticCapability) entity);
                                } else

                                if (entity.getClass().equals(Persona.class)) {
                                    vertex = new PersonaCell((Persona) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = PersonaView.getSize((Persona) entity);
                                } else

                                if (entity.getClass().equals(LLMModel.class)) {
                                    vertex = new LLMModelCell((LLMModel) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = LLMModelView.getSize((LLMModel) entity);
                                } else

                                if (entity.getClass().equals(Skill.class)) {
                                    vertex = new SkillCell((Skill) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = SkillView.getSize((Skill) entity);
                                } else

                                if (entity.getClass().equals(Commission.class)) {
                                    vertex = new CommissionCell((Commission) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = CommissionView.getSize((Commission) entity);
                                } else

                                if (entity.getClass().equals(ConfirmationPolicy.class)) {
                                    vertex = new ConfirmationPolicyCell((ConfirmationPolicy) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = ConfirmationPolicyView.getSize((ConfirmationPolicy) entity);
                                } else

                                if (entity.getClass().equals(ContextProjection.class)) {
                                    vertex = new ContextProjectionCell((ContextProjection) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = ContextProjectionView.getSize((ContextProjection) entity);
                                } else

                                if (entity.getClass().equals(OutcomeSchema.class)) {
                                    vertex = new OutcomeSchemaCell((OutcomeSchema) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = OutcomeSchemaView.getSize((OutcomeSchema) entity);
                                } else

                                if (entity.getClass().equals(ExecutionWorkspace.class)) {
                                    vertex = new ExecutionWorkspaceCell((ExecutionWorkspace) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = ExecutionWorkspaceView.getSize((ExecutionWorkspace) entity);
                                } else

                                if (entity.getClass().equals(Role.class)) {
                                    vertex = new RoleCell((Role) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = RoleView.getSize((Role) entity);
                                } else

                                if (entity.getClass().equals(MCPServer.class)) {
                                    vertex = new MCPServerCell((MCPServer) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = MCPServerView.getSize((MCPServer) entity);
                                } else

                                    if (entity.getClass().equals(TextNote.class)) {
                                        vertex = new TextNoteCell((TextNote) entity);
                                        // Default Size for the new Vertex with the new entity within
                                        size = TextNoteView.getSize((TextNote) entity);
                                    } else

                                        if (entity.getClass().equals(UMLComment.class)) {
                                            vertex = new UMLCommentCell((UMLComment) entity);
                                            // Default Size for the new Vertex with the new entity within
                                            size = UMLCommentView.getSize((UMLComment) entity);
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

        HarnessModelModelJGraph jg = new  HarnessModelModelJGraph(
            (HarnessModelDataEntity) this.mde, name, ids.om,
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
