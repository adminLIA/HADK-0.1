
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

package ingenias.jade.graphics;
import ingenias.editor.entities.ViewPreferences;

import java.awt.Point;
import java.awt.event.ActionEvent;
import java.util.Vector;

import javax.swing.AbstractAction;

import org.jgraph.JGraph;
import org.jgraph.graph.DefaultGraphCell;

// MarqueeHandler that Connects Vertices and Displays PopupMenus

public abstract class BasicAgentModelMarqueeHandlerIAF extends MarqueeHandlerIAF  implements java.io.Serializable {

    public BasicAgentModelMarqueeHandlerIAF(JGraph graph) {
        super(graph);
    }

    protected Vector<AbstractAction> createChangeViewActions(final DefaultGraphCell cell) {
        Vector<AbstractAction> possibleViews = new Vector<AbstractAction>();
        final ingenias.editor.entities.Entity ent = ((ingenias.editor.entities.Entity)cell.getUserObject());

        if (ent.getClass().getName().equals("ingenias.editor.entities.Agent")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Agent")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Role")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Role")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Goal")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Goal")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Plan")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Plan")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.StateGoal")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.StateGoal")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Fact")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Fact")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Task")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Task")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.FrameFact")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.FrameFact")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Believe")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Believe")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Compromise")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Compromise")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.GeneralEvent")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.GeneralEvent")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ApplicationEvent")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ApplicationEvent")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ApplicationEventSlots")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ApplicationEventSlots")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.MentalStateProcessor")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.MentalStateProcessor")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.MentalStateManager")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.MentalStateManager")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.MentalState")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.MentalState")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ConditionalMentalState")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ConditionalMentalState")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AutonomousEntityQuery")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AutonomousEntityQuery")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AgentRequirementsQuery")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AgentRequirementsQuery")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ConcreteAgent")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ConcreteAgent")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AgentModelBelieve")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AgentModelBelieve")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Conversation")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Conversation")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.UMLComment")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.UMLComment")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.TextNote")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.TextNote")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Application")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.Application")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.EnvironmentApplication")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.EnvironmentApplication")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.InternalApplication")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.InternalApplication")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.RoleWS")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.RoleWS")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.TaskWS")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.TaskWS")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.GoalStateWS")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.GoalStateWS")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AgentWS")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.UML;
            possibleViews.add(new AbstractAction("UML") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.UML);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.UML);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AgentWS")) {
            final ViewPreferences.ViewType current1 = ViewPreferences.ViewType.INGENIAS;
            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ent.getPrefs().setView(ViewPreferences.ViewType.INGENIAS);
                    //ingenias.editor.cell.TextUseCaseRenderer.setCurrent(ViewPreferences.ViewType.INGENIAS);
                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.GTPursues")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.GTPursues")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.GTPursues")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AInherits")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AInherits")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AInherits")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AHasMS")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AHasMS")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AHasMS")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AHasMSManager")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AHasMSManager")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AHasMSManager")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AHasMSProcessor")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AHasMSProcessor")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AHasMSProcessor")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.WFResponsable")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.WFResponsable")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.WFResponsable")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AInstanceOf")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AInstanceOf")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AInstanceOf")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AContainsME")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AContainsME")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.AContainsME")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.WFPlays")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.WFPlays")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.WFPlays")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ARoleInheritance")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ARoleInheritance")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ARoleInheritance")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.UMLAnnotatedElement")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.UMLAnnotatedElement")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.UMLAnnotatedElement")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.WFUses")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.WFUses")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.WFUses")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.EResourceBelongsTo")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.EResourceBelongsTo")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.EResourceBelongsTo")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ApplicationBelongsTo")) {

            possibleViews.add(new AbstractAction("NOICON") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.NOICON,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ApplicationBelongsTo")) {

            possibleViews.add(new AbstractAction("INGENIAS") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.INGENIAS,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        if (ent.getClass().getName().equals("ingenias.editor.entities.ApplicationBelongsTo")) {

            possibleViews.add(new AbstractAction("LABEL") {
                public void actionPerformed(ActionEvent e) {
                    ingenias.editor.cell.RenderComponentManager.setRelationshipView(ViewPreferences.ViewType.LABEL,
                            ent, cell, getGraph());

                    getGraph().repaint();
                }
            });
        }

        return possibleViews;
    }

    protected Vector<AbstractAction> createDiagramSpecificInsertActions(final Point pt) {
        Vector<AbstractAction> nobjects = new Vector<AbstractAction>();

        return nobjects;
    }

}
