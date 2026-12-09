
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

public class DeployDiagramModelJGraph extends ModelJGraph {

    private Preferences prefs;

    public DeployDiagramModelJGraph(DeployDiagramDataEntity mde,
                                    String nombre, ObjectManager om, Model
                                    m, BasicMarqueeHandler mh, Preferences prefs) {
        super(mde, nombre, m, mh, om);
        this.prefs = prefs;

        ToolTipManager.sharedInstance().registerComponent(this);
        this.getModel().addGraphModelListener(
            new ChangeNARYEdgeLocation(this));
        this.getModel().addGraphModelListener(
            new ChangeEntityLocation(this));

        this.getGraphLayoutCache().setFactory(new ingenias.editor.cellfactories.DeployDiagramCellViewFactory());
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
            toolbar = new FilteredJToolBar("DeployDiagram");
            toolbar.setFloatable(false);
            ImageIcon undoIcon = null;
            JButton jb = null;

            Image img_TestingPackage =
                ImageLoader.getImage("images/mdepl.png");
            undoIcon = EntityIcons.forToolbar("TestingPackage", img_TestingPackage);
            Action TestingPackage =
            new AbstractAction("TestingPackage", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "TestingPackage");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            TestingPackage.setEnabled(true);
            jb = new JButton(TestingPackage);
            jb.setText("");
            jb.setName("TestingPackage");
            jb.setToolTipText("TestingPackage");
            toolbar.add(jb);

            Image img_DeploymentPackage =
                ImageLoader.getImage("images/mdepl.png");
            undoIcon = EntityIcons.forToolbar("DeploymentPackage", img_DeploymentPackage);
            Action DeploymentPackage =
            new AbstractAction("DeploymentPackage", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "DeploymentPackage");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            DeploymentPackage.setEnabled(true);
            jb = new JButton(DeploymentPackage);
            jb.setText("");
            jb.setName("DeploymentPackage");
            jb.setToolTipText("DeploymentPackage");
            toolbar.add(jb);

            Image img_Sandbox =
                ImageLoader.getImage("images/msandbox.png");
            undoIcon = EntityIcons.forToolbar("Sandbox", img_Sandbox);
            Action Sandbox =
            new AbstractAction("Sandbox", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "Sandbox");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            Sandbox.setEnabled(true);
            jb = new JButton(Sandbox);
            jb.setText("");
            jb.setName("Sandbox");
            jb.setToolTipText("Sandbox");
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

            Image img_INGENIASComponent =
                ImageLoader.getImage("images/micomponent.png");
            undoIcon = EntityIcons.forToolbar("INGENIASComponent", img_INGENIASComponent);
            Action INGENIASComponent =
            new AbstractAction("INGENIASComponent", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "INGENIASComponent");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            INGENIASComponent.setEnabled(true);
            jb = new JButton(INGENIASComponent);
            jb.setText("");
            jb.setName("INGENIASComponent");
            jb.setToolTipText("INGENIASComponent");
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

            Image img_DeploymentUnitByType =
                ImageLoader.getImage("images/mtypedepl.png");
            undoIcon = EntityIcons.forToolbar("DeploymentUnitByType", img_DeploymentUnitByType);
            Action DeploymentUnitByType =
            new AbstractAction("DeploymentUnitByType", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "DeploymentUnitByType");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            DeploymentUnitByType.setEnabled(true);
            jb = new JButton(DeploymentUnitByType);
            jb.setText("");
            jb.setName("DeploymentUnitByType");
            jb.setToolTipText("DeploymentUnitByType");
            toolbar.add(jb);

            Image img_DeploymentUnitByTypeEnumInitMS =
                ImageLoader.getImage("images/mimtypedepl.png");
            undoIcon = EntityIcons.forToolbar("DeploymentUnitByTypeEnumInitMS", img_DeploymentUnitByTypeEnumInitMS);
            Action DeploymentUnitByTypeEnumInitMS =
            new AbstractAction("DeploymentUnitByTypeEnumInitMS", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "DeploymentUnitByTypeEnumInitMS");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            DeploymentUnitByTypeEnumInitMS.setEnabled(true);
            jb = new JButton(DeploymentUnitByTypeEnumInitMS);
            jb.setText("");
            jb.setName("DeploymentUnitByTypeEnumInitMS");
            jb.setToolTipText("DeploymentUnitByTypeEnumInitMS");
            toolbar.add(jb);

            Image img_DeploymentUnitByTypeMSEntity =
                ImageLoader.getImage("images/mimtypedepl.png");
            undoIcon = EntityIcons.forToolbar("DeploymentUnitByTypeMSEntity", img_DeploymentUnitByTypeMSEntity);
            Action DeploymentUnitByTypeMSEntity =
            new AbstractAction("DeploymentUnitByTypeMSEntity", undoIcon) {
                public void actionPerformed(ActionEvent e) {
                    try {
                        insert(new Point(0, 0), "DeploymentUnitByTypeMSEntity");
                    } catch (InvalidEntity e1) {
                        e1.printStackTrace();
                    }
                }
            };
            DeploymentUnitByTypeMSEntity.setEnabled(true);
            jb = new JButton(DeploymentUnitByTypeMSEntity);
            jb.setText("");
            jb.setName("DeploymentUnitByTypeMSEntity");
            jb.setToolTipText("DeploymentUnitByTypeMSEntity");
            toolbar.add(jb);

        }

    }

    public static Vector<String> getAllowedRelationships() {
        Vector<String> relationships = new   Vector<String>();

        relationships.add("UMLAnnotatedElement");

        relationships.add("DefinesDeployment");

        relationships.add("HRunsIn");

        return relationships;
    }

    public static Vector<String> getAllowedEntities() {
        Vector<String> entities = new   Vector<String>();

        entities.add("TestingPackage");

        entities.add("DeploymentPackage");

        entities.add("Sandbox");

        entities.add("AgenticCapability");

        entities.add("MCPServer");

        entities.add("INGENIASComponent");

        entities.add("Application");

        entities.add("EnvironmentApplication");

        entities.add("InternalApplication");

        entities.add("UMLComment");

        entities.add("DeploymentUnitByType");

        entities.add("DeploymentUnitByTypeEnumInitMS");

        entities.add("DeploymentUnitByTypeMSEntity");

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
                if (DefinesDeploymentEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("DefinesDeployment");
                }

                // N-ary relationships. Sometimes they can be also binary.
                if (HRunsInEdge.acceptConnection(this.getModel(), selected)) {
                    v.add("HRunsIn");
                }

            } else if (nAryEdgesNum == 1) {

                if (selectedEdge instanceof UMLAnnotatedElementEdge &&
                        (UMLAnnotatedElementEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("UMLAnnotatedElement");
                }

                if (selectedEdge instanceof DefinesDeploymentEdge &&
                        (DefinesDeploymentEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("DefinesDeployment");
                }

                if (selectedEdge instanceof HRunsInEdge &&
                        (HRunsInEdge.acceptConnection(this.getModel(), selected))) {
                    v.add("HRunsIn");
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
                case "DEFINESDEPLOYMENT" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof DefinesDeploymentEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new DefinesDeploymentEdge(new DefinesDeployment(getMJGraph().getNewId()));
                    }
                }
                case "HRUNSIN" -> {
                    if (nAryEdgesNum == 1 && selectedEdge instanceof HRunsInEdge) {
                        return selectedEdge;
                    } else if (nAryEdgesNum == 0) {
                        return new HRunsInEdge(new HRunsIn(getMJGraph().getNewId()));
                    }
                }
            }

        }

        return null;
    }

    public DefaultGraphCell createCell(String entity) throws InvalidEntity {
        switch (entity.toLowerCase()) {
            case "testingpackage" -> {
                TestingPackage nentity = getOM().createTestingPackage(getMJGraph().getNewId("TestingPackage"));
                return new TestingPackageCell(nentity);
            }
            case "deploymentpackage" -> {
                DeploymentPackage nentity = getOM().createDeploymentPackage(getMJGraph().getNewId("DeploymentPackage"));
                return new DeploymentPackageCell(nentity);
            }
            case "sandbox" -> {
                Sandbox nentity = getOM().createSandbox(getMJGraph().getNewId("Sandbox"));
                return new SandboxCell(nentity);
            }
            case "agenticcapability" -> {
                AgenticCapability nentity = getOM().createAgenticCapability(getMJGraph().getNewId("AgenticCapability"));
                return new AgenticCapabilityCell(nentity);
            }
            case "mcpserver" -> {
                MCPServer nentity = getOM().createMCPServer(getMJGraph().getNewId("MCPServer"));
                return new MCPServerCell(nentity);
            }
            case "ingeniascomponent" -> {
                INGENIASComponent nentity = getOM().createINGENIASComponent(getMJGraph().getNewId("INGENIASComponent"));
                return new INGENIASComponentCell(nentity);
            }
            case "application" -> {
                Application nentity = getOM().createApplication(getMJGraph().getNewId("Application"));
                return new ApplicationCell(nentity);
            }
            case "environmentapplication" -> {
                EnvironmentApplication nentity = getOM().createEnvironmentApplication(getMJGraph().getNewId("EnvironmentApplication"));
                return new EnvironmentApplicationCell(nentity);
            }
            case "internalapplication" -> {
                InternalApplication nentity = getOM().createInternalApplication(getMJGraph().getNewId("InternalApplication"));
                return new InternalApplicationCell(nentity);
            }
            case "umlcomment" -> {
                UMLComment nentity = getOM().createUMLComment(getMJGraph().getNewId("UMLComment"));
                return new UMLCommentCell(nentity);
            }
            case "deploymentunitbytype" -> {
                DeploymentUnitByType nentity = getOM().createDeploymentUnitByType(getMJGraph().getNewId("DeploymentUnitByType"));
                return new DeploymentUnitByTypeCell(nentity);
            }
            case "deploymentunitbytypeenuminitms" -> {
                DeploymentUnitByTypeEnumInitMS nentity = getOM().createDeploymentUnitByTypeEnumInitMS(getMJGraph().getNewId("DeploymentUnitByTypeEnumInitMS"));
                return new DeploymentUnitByTypeEnumInitMSCell(nentity);
            }
            case "deploymentunitbytypemsentity" -> {
                DeploymentUnitByTypeMSEntity nentity = getOM().createDeploymentUnitByTypeMSEntity(getMJGraph().getNewId("DeploymentUnitByTypeMSEntity"));
                return new DeploymentUnitByTypeMSEntityCell(nentity);
            }
            default -> throw new ingenias.exception.InvalidEntity("Entity type " + entity + " is not allowed in this diagram");
        }
    }

    public Dimension getDefaultSize(Entity entity) throws InvalidEntity {
        switch (entity.getType().toLowerCase()) {
            case "testingpackage" -> { return TestingPackageView.getSize((TestingPackage)entity); }
            case "deploymentpackage" -> { return DeploymentPackageView.getSize((DeploymentPackage)entity); }
            case "sandbox" -> { return SandboxView.getSize((Sandbox)entity); }
            case "agenticcapability" -> { return AgenticCapabilityView.getSize((AgenticCapability)entity); }
            case "mcpserver" -> { return MCPServerView.getSize((MCPServer)entity); }
            case "ingeniascomponent" -> { return INGENIASComponentView.getSize((INGENIASComponent)entity); }
            case "application" -> { return ApplicationView.getSize((Application)entity); }
            case "environmentapplication" -> { return EnvironmentApplicationView.getSize((EnvironmentApplication)entity); }
            case "internalapplication" -> { return InternalApplicationView.getSize((InternalApplication)entity); }
            case "umlcomment" -> { return UMLCommentView.getSize((UMLComment)entity); }
            case "deploymentunitbytype" -> { return DeploymentUnitByTypeView.getSize((DeploymentUnitByType)entity); }
            case "deploymentunitbytypeenuminitms" -> { return DeploymentUnitByTypeEnumInitMSView.getSize((DeploymentUnitByTypeEnumInitMS)entity); }
            case "deploymentunitbytypemsentity" -> { return DeploymentUnitByTypeMSEntityView.getSize((DeploymentUnitByTypeMSEntity)entity); }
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

        if (entity.getClass().equals(TestingPackage.class)) {
            vertex = new TestingPackageCell((TestingPackage) entity);
            // Default Size for the new Vertex with the new entity within
            size = TestingPackageView.getSize((TestingPackage) entity);
        } else

            if (entity.getClass().equals(DeploymentPackage.class)) {
                vertex = new DeploymentPackageCell((DeploymentPackage) entity);
                // Default Size for the new Vertex with the new entity within
                size = DeploymentPackageView.getSize((DeploymentPackage) entity);
            } else

            if (entity.getClass().equals(Sandbox.class)) {
                vertex = new SandboxCell((Sandbox) entity);
                // Default Size for the new Vertex with the new entity within
                size = SandboxView.getSize((Sandbox) entity);
            } else

            if (entity.getClass().equals(AgenticCapability.class)) {
                vertex = new AgenticCapabilityCell((AgenticCapability) entity);
                // Default Size for the new Vertex with the new entity within
                size = AgenticCapabilityView.getSize((AgenticCapability) entity);
            } else

            if (entity.getClass().equals(MCPServer.class)) {
                vertex = new MCPServerCell((MCPServer) entity);
                // Default Size for the new Vertex with the new entity within
                size = MCPServerView.getSize((MCPServer) entity);
            } else

                if (entity.getClass().equals(INGENIASComponent.class)) {
                    vertex = new INGENIASComponentCell((INGENIASComponent) entity);
                    // Default Size for the new Vertex with the new entity within
                    size = INGENIASComponentView.getSize((INGENIASComponent) entity);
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

                            if (entity.getClass().equals(InternalApplication.class)) {
                                vertex = new InternalApplicationCell((InternalApplication) entity);
                                // Default Size for the new Vertex with the new entity within
                                size = InternalApplicationView.getSize((InternalApplication) entity);
                            } else

                                if (entity.getClass().equals(UMLComment.class)) {
                                    vertex = new UMLCommentCell((UMLComment) entity);
                                    // Default Size for the new Vertex with the new entity within
                                    size = UMLCommentView.getSize((UMLComment) entity);
                                } else

                                    if (entity.getClass().equals(DeploymentUnitByType.class)) {
                                        vertex = new DeploymentUnitByTypeCell((DeploymentUnitByType) entity);
                                        // Default Size for the new Vertex with the new entity within
                                        size = DeploymentUnitByTypeView.getSize((DeploymentUnitByType) entity);
                                    } else

                                        if (entity.getClass().equals(DeploymentUnitByTypeEnumInitMS.class)) {
                                            vertex = new DeploymentUnitByTypeEnumInitMSCell((DeploymentUnitByTypeEnumInitMS) entity);
                                            // Default Size for the new Vertex with the new entity within
                                            size = DeploymentUnitByTypeEnumInitMSView.getSize((DeploymentUnitByTypeEnumInitMS) entity);
                                        } else

                                            if (entity.getClass().equals(DeploymentUnitByTypeMSEntity.class)) {
                                                vertex = new DeploymentUnitByTypeMSEntityCell((DeploymentUnitByTypeMSEntity) entity);
                                                // Default Size for the new Vertex with the new entity within
                                                size = DeploymentUnitByTypeMSEntityView.getSize((DeploymentUnitByTypeMSEntity) entity);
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

        DeployDiagramModelJGraph jg = new  DeployDiagramModelJGraph(
            (DeployDiagramDataEntity) this.mde, name, ids.om,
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
