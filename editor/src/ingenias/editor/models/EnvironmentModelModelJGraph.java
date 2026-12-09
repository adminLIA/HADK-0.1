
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

public class EnvironmentModelModelJGraph extends ModelJGraph {

    private Preferences prefs;

    public EnvironmentModelModelJGraph(EnvironmentModelDataEntity mde,
                                       String nombre, ObjectManager om, Model
                                       m, BasicMarqueeHandler mh, Preferences prefs) {
        super(mde, nombre, m, mh, om);
        this.prefs = prefs;

        ToolTipManager.sharedInstance().registerComponent(this);
        this.getModel().addGraphModelListener(
            new ChangeNARYEdgeLocation(this));
        this.getModel().addGraphModelListener(
            new ChangeEntityLocation(this));

        this.getGraphLayoutCache().setFactory(new ingenias.editor.cellfactories.EnvironmentModelCellViewFactory());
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
            toolbar = new FilteredJToolBar("EnvironmentModel");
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

            Image img_Organization =
                ImageLoader.getImage("images/morg.png");
            undoIcon = EntityIcons.forToolbar("Organization", img_Organization);
            Action Organization =
            new AbstractAction("Organization", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "Organization");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            Organization.setEnabled(true);
            jb = new JButton(Organization);
            jb.setText("");
            jb.setName("Organization");
            jb.setToolTipText("Organization");
            toolbar.add(jb);

            Image img_OrganizationGroup =
                ImageLoader.getImage("images/mgroup.png");
            undoIcon = EntityIcons.forToolbar("OrganizationGroup", img_OrganizationGroup);
            Action OrganizationGroup =
            new AbstractAction("OrganizationGroup", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "OrganizationGroup");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            OrganizationGroup.setEnabled(true);
            jb = new JButton(OrganizationGroup);
            jb.setText("");
            jb.setName("OrganizationGroup");
            jb.setToolTipText("OrganizationGroup");
            toolbar.add(jb);

            Image img_Resource =
                ImageLoader.getImage("images/mresource.png");
            undoIcon = EntityIcons.forToolbar("Resource", img_Resource);
            Action Resource =
            new AbstractAction("Resource", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "Resource");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            Resource.setEnabled(true);
            jb = new JButton(Resource);
            jb.setText("");
            jb.setName("Resource");
            jb.setToolTipText("Resource");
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

            Image img_InternalApplication =
                ImageLoader.getImage("images/mappi.png");
            undoIcon = EntityIcons.forToolbar("InternalApplication", img_InternalApplication);
            Action InternalApplication =
            new AbstractAction("InternalApplication", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "InternalApplication");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            InternalApplication.setEnabled(true);
            jb = new JButton(InternalApplication);
            jb.setText("");
            jb.setName("InternalApplication");
            jb.setToolTipText("InternalApplication");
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

            Image img_Workspace =
                ImageLoader.getImage("images/mworkspace.png");
            undoIcon = EntityIcons.forToolbar("Workspace", img_Workspace);
            Action Workspace =
            new AbstractAction("Workspace", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "Workspace");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            Workspace.setEnabled(true);
            jb = new JButton(Workspace);
            jb.setText("");
            jb.setName("Workspace");
            jb.setToolTipText("Workspace");
            toolbar.add(jb);

            Image img_ApplicationWS =
                ImageLoader.getImage("images/mapp.png");
            undoIcon = EntityIcons.forToolbar("ApplicationWS", img_ApplicationWS);
            Action ApplicationWS =
            new AbstractAction("ApplicationWS", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "ApplicationWS");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            ApplicationWS.setEnabled(true);
            jb = new JButton(ApplicationWS);
            jb.setText("");
            jb.setName("ApplicationWS");
            jb.setToolTipText("ApplicationWS");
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

            Image img_FrameFact =
                ImageLoader.getImage("images/mffact.png");
            undoIcon = EntityIcons.forToolbar("FrameFact", img_FrameFact);
            Action FrameFact =
            new AbstractAction("FrameFact", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "FrameFact");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            FrameFact.setEnabled(true);
            jb = new JButton(FrameFact);
            jb.setText("");
            jb.setName("FrameFact");
            jb.setToolTipText("FrameFact");
            toolbar.add(jb);

            Image img_ApplicationEventSlots =
                ImageLoader.getImage("images/meventas.png");
            undoIcon = EntityIcons.forToolbar("ApplicationEventSlots", img_ApplicationEventSlots);
            Action ApplicationEventSlots =
            new AbstractAction("ApplicationEventSlots", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "ApplicationEventSlots");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            ApplicationEventSlots.setEnabled(true);
            jb = new JButton(ApplicationEventSlots);
            jb.setText("");
            jb.setName("ApplicationEventSlots");
            jb.setToolTipText("ApplicationEventSlots");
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

        relationships.add("EPerceives");

        relationships.add("EPerceivesNotification");

        relationships.add("EPerceivesPolling");

        relationships.add("EResourceBelongsTo");

        relationships.add("ApplicationBelongsTo");

        relationships.add("EProvidesOperation");

        relationships.add("EHasObservableProperty");

        relationships.add("EContainsArtifact");

        relationships.add("HExposes");

        relationships.add("EJoinsWorkspace");

        relationships.add("AExecutes");

        relationships.add("UMLAnnotatedElement");

        return relationships;
    }

    public static Vector<String> getAllowedEntities() {
        Vector<String> entities = new   Vector<String>();

        entities.add("Agent");

        entities.add("OrganizationGroup");

        entities.add("Resource");

        entities.add("Application");

        entities.add("InternalApplication");

        entities.add("EnvironmentApplication");

        entities.add("Workspace");

        entities.add("ApplicationWS");

        entities.add("MCPServer");

        entities.add("ApplicationEventSlots");

        entities.add("FrameFact");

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
                if (EPerceivesEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("EPerceives");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (EPerceivesNotificationEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("EPerceivesNotification");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (EPerceivesPollingEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("EPerceivesPolling");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (EResourceBelongsToEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("EResourceBelongsTo");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (ApplicationBelongsToEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("ApplicationBelongsTo");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (EProvidesOperationEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("EProvidesOperation");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (EHasObservablePropertyEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("EHasObservableProperty");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (EContainsArtifactEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("EContainsArtifact");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HExposesEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HExposes");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (EJoinsWorkspaceEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("EJoinsWorkspace");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (AExecutesEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("AExecutes");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (UMLAnnotatedElementEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("UMLAnnotatedElement");
                }

            } else if (nAryEdgesNum == 1) {

                if (selectedEdge instanceof EPerceivesEdge &&
                        (EPerceivesEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("EPerceives");
                }

                if (selectedEdge instanceof EPerceivesNotificationEdge &&
                        (EPerceivesNotificationEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("EPerceivesNotification");
                }

                if (selectedEdge instanceof EPerceivesPollingEdge &&
                        (EPerceivesPollingEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("EPerceivesPolling");
                }

                if (selectedEdge instanceof EResourceBelongsToEdge &&
                        (EResourceBelongsToEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("EResourceBelongsTo");
                }

                if (selectedEdge instanceof ApplicationBelongsToEdge &&
                        (ApplicationBelongsToEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("ApplicationBelongsTo");
                }

                if (selectedEdge instanceof EProvidesOperationEdge &&
                        (EProvidesOperationEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("EProvidesOperation");
                }

                if (selectedEdge instanceof EHasObservablePropertyEdge &&
                        (EHasObservablePropertyEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("EHasObservableProperty");
                }

                if (selectedEdge instanceof EContainsArtifactEdge &&
                        (EContainsArtifactEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("EContainsArtifact");
                }

                if (selectedEdge instanceof HExposesEdge &&
                        (HExposesEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HExposes");
                }

                if (selectedEdge instanceof EJoinsWorkspaceEdge &&
                        (EJoinsWorkspaceEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("EJoinsWorkspace");
                }

                if (selectedEdge instanceof AExecutesEdge &&
                        (AExecutesEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("AExecutes");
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
                case "EPERCEIVES" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof EPerceivesEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new EPerceivesEdge(new EPerceives(getMJGraph().getNewId()));
                    }
                }
                case "EPERCEIVESNOTIFICATION" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof EPerceivesNotificationEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new EPerceivesNotificationEdge(new EPerceivesNotification(getMJGraph().getNewId()));
                    }
                }
                case "EPERCEIVESPOLLING" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof EPerceivesPollingEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new EPerceivesPollingEdge(new EPerceivesPolling(getMJGraph().getNewId()));
                    }
                }
                case "ERESOURCEBELONGSTO" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof EResourceBelongsToEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new EResourceBelongsToEdge(new EResourceBelongsTo(getMJGraph().getNewId()));
                    }
                }
                case "APPLICATIONBELONGSTO" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof ApplicationBelongsToEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new ApplicationBelongsToEdge(new ApplicationBelongsTo(getMJGraph().getNewId()));
                    }
                }
                case "EPROVIDESOPERATION" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof EProvidesOperationEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new EProvidesOperationEdge(new EProvidesOperation(getMJGraph().getNewId()));
                    }
                }
                case "EHASOBSERVABLEPROPERTY" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof EHasObservablePropertyEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new EHasObservablePropertyEdge(new EHasObservableProperty(getMJGraph().getNewId()));
                    }
                }
                case "ECONTAINSARTIFACT" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof EContainsArtifactEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new EContainsArtifactEdge(new EContainsArtifact(getMJGraph().getNewId()));
                    }
                }
                case "HEXPOSES" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HExposesEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HExposesEdge(new HExposes(getMJGraph().getNewId()));
                    }
                }
                case "EJOINSWORKSPACE" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof EJoinsWorkspaceEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new EJoinsWorkspaceEdge(new EJoinsWorkspace(getMJGraph().getNewId()));
                    }
                }
                case "AEXECUTES" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof AExecutesEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new AExecutesEdge(new AExecutes(getMJGraph().getNewId()));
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
            case "organizationgroup" -> {
                OrganizationGroup nentity = getOM().createOrganizationGroup(getMJGraph().getNewId("OrganizationGroup"));
                return new OrganizationGroupCell(nentity);
            }
            case "resource" -> {
                Resource nentity = getOM().createResource(getMJGraph().getNewId("Resource"));
                return new ResourceCell(nentity);
            }
            case "application" -> {
                Application nentity = getOM().createApplication(getMJGraph().getNewId("Application"));
                return new ApplicationCell(nentity);
            }
            case "internalapplication" -> {
                InternalApplication nentity = getOM().createInternalApplication(getMJGraph().getNewId("InternalApplication"));
                return new InternalApplicationCell(nentity);
            }
            case "environmentapplication" -> {
                EnvironmentApplication nentity = getOM().createEnvironmentApplication(getMJGraph().getNewId("EnvironmentApplication"));
                return new EnvironmentApplicationCell(nentity);
            }
            case "workspace" -> {
                Workspace nentity = getOM().createWorkspace(getMJGraph().getNewId("Workspace"));
                return new WorkspaceCell(nentity);
            }
            case "applicationws" -> {
                ApplicationWS nentity = getOM().createApplicationWS(getMJGraph().getNewId("ApplicationWS"));
                return new ApplicationWSCell(nentity);
            }
            case "mcpserver" -> {
                MCPServer nentity = getOM().createMCPServer(getMJGraph().getNewId("MCPServer"));
                return new MCPServerCell(nentity);
            }
            case "framefact" -> {
                FrameFact nentity = getOM().createFrameFact(getMJGraph().getNewId("FrameFact"));
                return new FrameFactCell(nentity);
            }
            case "applicationeventslots" -> {
                ApplicationEventSlots nentity = getOM().createApplicationEventSlots(getMJGraph().getNewId("ApplicationEventSlots"));
                return new ApplicationEventSlotsCell(nentity);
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
            case "organizationgroup" -> { return OrganizationGroupView.getSize((OrganizationGroup)entity); }
            case "resource" -> { return ResourceView.getSize((Resource)entity); }
            case "application" -> { return ApplicationView.getSize((Application)entity); }
            case "internalapplication" -> { return InternalApplicationView.getSize((InternalApplication)entity); }
            case "environmentapplication" -> { return EnvironmentApplicationView.getSize((EnvironmentApplication)entity); }
            case "workspace" -> { return WorkspaceView.getSize((Workspace)entity); }
            case "applicationws" -> { return ApplicationWSView.getSize((ApplicationWS)entity); }
            case "mcpserver" -> { return MCPServerView.getSize((MCPServer)entity); }
            case "framefact" -> { return FrameFactView.getSize((FrameFact)entity); }
            case "applicationeventslots" -> { return ApplicationEventSlotsView.getSize((ApplicationEventSlots)entity); }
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

            if (entity.getClass().equals(OrganizationGroup.class)) {
                vertex = new OrganizationGroupCell((OrganizationGroup) entity);
                // Default Size for the new Vertex with the new entity within
                size = OrganizationGroupView.getSize((OrganizationGroup) entity);
            } else

                if (entity.getClass().equals(Resource.class)) {
                    vertex = new ResourceCell((Resource) entity);
                    // Default Size for the new Vertex with the new entity within
                    size = ResourceView.getSize((Resource) entity);
                } else

                    if (entity.getClass().equals(Application.class)) {
                        vertex = new ApplicationCell((Application) entity);
                        // Default Size for the new Vertex with the new entity within
                        size = ApplicationView.getSize((Application) entity);
                    } else

                        if (entity.getClass().equals(InternalApplication.class)) {
                            vertex = new InternalApplicationCell((InternalApplication) entity);
                            // Default Size for the new Vertex with the new entity within
                            size = InternalApplicationView.getSize((InternalApplication) entity);
                        } else

                            if (entity.getClass().equals(EnvironmentApplication.class)) {
                                vertex = new EnvironmentApplicationCell((EnvironmentApplication) entity);
                                // Default Size for the new Vertex with the new entity within
                                size = EnvironmentApplicationView.getSize((EnvironmentApplication) entity);
                            } else

                            if (entity.getClass().equals(Workspace.class)) {
                                vertex = new WorkspaceCell((Workspace) entity);
                                // Default Size for the new Vertex with the new entity within
                                size = WorkspaceView.getSize((Workspace) entity);
                            } else

                                if (entity.getClass().equals(ApplicationWS.class)) {
                                    vertex = new ApplicationWSCell((ApplicationWS) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = ApplicationWSView.getSize((ApplicationWS) entity);
                                } else

                                if (entity.getClass().equals(MCPServer.class)) {
                                    vertex = new MCPServerCell((MCPServer) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = MCPServerView.getSize((MCPServer) entity);
                                } else

                                    if (entity.getClass().equals(FrameFact.class)) {
                                        vertex = new FrameFactCell((FrameFact) entity);
                                        // Default Size for the new Vertex with the new entity within
                                        size = FrameFactView.getSize((FrameFact) entity);
                                    } else

                                    if (entity.getClass().equals(ApplicationEventSlots.class)) {
                                        vertex = new ApplicationEventSlotsCell((ApplicationEventSlots) entity);
                                        // Default Size for the new Vertex with the new entity within
                                        size = ApplicationEventSlotsView.getSize((ApplicationEventSlots) entity);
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

        EnvironmentModelModelJGraph jg = new  EnvironmentModelModelJGraph(
            (EnvironmentModelDataEntity) this.mde, name, ids.om,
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
