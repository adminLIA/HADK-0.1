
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

package ingenias.editor.actions.diagram;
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
import java.util.Map;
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
import java.lang.reflect.*;
import ingenias.editor.entities.*;
import ingenias.editor.widget.*;
import ingenias.exception.NullEntity;
import ingenias.generator.browser.BrowserImp;
import ingenias.generator.browser.Graph;
import ingenias.generator.browser.GraphEntity;
import ingenias.exception.InvalidEntity;
import ingenias.editor.*;

// MarqueeHandler that Connects Vertices and Displays PopupMenus

public class HarnessModelActionsFactory extends DiagramMenuEntriesActionsFactory  implements java.io.Serializable {

    public HarnessModelActionsFactory(GUIResources resources, IDEState state) {
        super(resources, state);
    }

    protected Vector<AbstractAction> createChangeViewActions(final DefaultGraphCell cell, final ModelJGraph graph) {
        Vector<AbstractAction> possibleViews = new Vector<AbstractAction>();
        final ingenias.editor.entities.Entity ent = ((ingenias.editor.entities.Entity)cell.getUserObject());

        if (ent.getClass().getName().equals("ingenias.editor.entities.Agent")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Agent")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }





        if (ent.getClass().getName().equals("ingenias.editor.entities.Application")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Application")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }



        if (ent.getClass().getName().equals("ingenias.editor.entities.EnvironmentApplication")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.EnvironmentApplication")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }



        if (ent.getClass().getName().equals("ingenias.editor.entities.AgenticCapability")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.Persona")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.LLMModel")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.Skill")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.Commission")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.ConfirmationPolicy")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.ContextProjection")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.OutcomeSchema")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.ExecutionWorkspace")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.Role")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.MCPServer")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AgenticCapability")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.Persona")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.LLMModel")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.Skill")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.Commission")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.ConfirmationPolicy")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.ContextProjection")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.OutcomeSchema")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.ExecutionWorkspace")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.Role")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.MCPServer")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.TextNote")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.TextNote")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.UMLComment")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    graph.repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.UMLComment")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    graph.repaint();
                }
            });
        }
















        if (ent.getClass().getName().equals("ingenias.editor.entities.HGoverns")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HRepresents")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HEmbodies")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HUsesModel")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HLoadsSkill")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HRunsIn")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HMaxScope")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HAssignedTo")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HScope")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HUnderPolicy")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HProjects")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HProduces")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HConfirmationEscalatesTo")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HExposes")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.HGoverns")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HRepresents")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HEmbodies")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HUsesModel")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HLoadsSkill")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HRunsIn")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HMaxScope")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HAssignedTo")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HScope")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HUnderPolicy")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HProjects")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HProduces")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HConfirmationEscalatesTo")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HExposes")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.HGoverns")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HRepresents")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HEmbodies")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HUsesModel")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HLoadsSkill")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HRunsIn")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HMaxScope")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HAssignedTo")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HScope")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HUnderPolicy")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HProjects")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HProduces")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HConfirmationEscalatesTo")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }
        if (ent.getClass().getName().equals("ingenias.editor.entities.HExposes")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }










        if (ent.getClass().getName().equals("ingenias.editor.entities.UMLAnnotatedElement")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.UMLAnnotatedElement")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.UMLAnnotatedElement")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, graph);

                    graph.repaint();
                }
            });
        }

        return possibleViews;
    }

    protected Vector<AbstractAction> createDiagramSpecificInsertActions(final Point pt, final ModelJGraph graph) {
        Vector<AbstractAction> nobjects = new Vector<AbstractAction>();

        // Insert an object of type Agent
        nobjects.add(
        new AbstractAction("Insert Agent") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "Agent");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type Agent is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type Application
        nobjects.add(
        new AbstractAction("Insert Application") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "Application");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type Application is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type EnvironmentApplication
        nobjects.add(
        new AbstractAction("Insert EnvironmentApplication") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "EnvironmentApplication");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type EnvironmentApplication is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type AgenticCapability
        nobjects.add(
        new AbstractAction("Insert AgenticCapability") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "AgenticCapability");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type AgenticCapability is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type Persona
        nobjects.add(
        new AbstractAction("Insert Persona") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "Persona");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type Persona is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type LLMModel
        nobjects.add(
        new AbstractAction("Insert LLMModel") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "LLMModel");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type LLMModel is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type Skill
        nobjects.add(
        new AbstractAction("Insert Skill") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "Skill");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type Skill is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type Commission
        nobjects.add(
        new AbstractAction("Insert Commission") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "Commission");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type Commission is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type ConfirmationPolicy
        nobjects.add(
        new AbstractAction("Insert ConfirmationPolicy") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "ConfirmationPolicy");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type ConfirmationPolicy is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type ContextProjection
        nobjects.add(
        new AbstractAction("Insert ContextProjection") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "ContextProjection");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type ContextProjection is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type OutcomeSchema
        nobjects.add(
        new AbstractAction("Insert OutcomeSchema") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "OutcomeSchema");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type OutcomeSchema is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type ExecutionWorkspace
        nobjects.add(
        new AbstractAction("Insert ExecutionWorkspace") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "ExecutionWorkspace");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type ExecutionWorkspace is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type Role
        nobjects.add(
        new AbstractAction("Insert Role") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "Role");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type Role is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type MCPServer
        nobjects.add(
        new AbstractAction("Insert MCPServer") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "MCPServer");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type MCPServer is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type TextNote
        nobjects.add(
        new AbstractAction("Insert TextNote") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "TextNote");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type TextNote is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // Insert an object of type UMLComment
        nobjects.add(
        new AbstractAction("Insert UMLComment") {
            public void actionPerformed(ActionEvent ev) {
                try {
                    graph.insert(pt, "UMLComment");
                } catch (InvalidEntity e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(graph, "Object type UMLComment is not allowed in this diagram",
                                                  "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        return nobjects;
    }

}
