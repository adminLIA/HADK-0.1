
/*null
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
package ingenias.editor.cellfactories;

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
import ingenias.editor.entities.*;
import ingenias.editor.cell.*;
import ingenias.editor.events.*;

public class HarnessModelCellViewFactory implements CellViewFactory {

    public HarnessModelCellViewFactory() {}

    public CellView createView(GraphModel model, Object cell) {

        CellView view = null;
        if (model.isPort(cell))
            view = new PortView(cell);
        else if (model.isEdge(cell))
            view = createEdgeView(cell);
        else
            view = createVertexView(cell);
        return view;
    }

    // Modificar agregando nuevas clases VIEW segun se vayan a?endo

    protected VertexView createVertexView(Object v) {
        Object userObject = ((DefaultGraphCell) v).getUserObject();

        // Diagram Objects start here

        if (userObject.getClass().equals(Agent.class)) {
            return new AgentView(v);
        }

        if (userObject.getClass().equals(Application.class)) {
            return new ApplicationView(v);
        }

        if (userObject.getClass().equals(EnvironmentApplication.class)) {
            return new EnvironmentApplicationView(v);
        }

        if (userObject.getClass().equals(AgenticCapability.class)) {
            return new AgenticCapabilityView(v);
        }

        if (userObject.getClass().equals(Persona.class)) {
            return new PersonaView(v);
        }

        if (userObject.getClass().equals(LLMModel.class)) {
            return new LLMModelView(v);
        }

        if (userObject.getClass().equals(Skill.class)) {
            return new SkillView(v);
        }

        if (userObject.getClass().equals(Commission.class)) {
            return new CommissionView(v);
        }

        if (userObject.getClass().equals(ConfirmationPolicy.class)) {
            return new ConfirmationPolicyView(v);
        }

        if (userObject.getClass().equals(ContextProjection.class)) {
            return new ContextProjectionView(v);
        }

        if (userObject.getClass().equals(OutcomeSchema.class)) {
            return new OutcomeSchemaView(v);
        }

        if (userObject.getClass().equals(ExecutionWorkspace.class)) {
            return new ExecutionWorkspaceView(v);
        }

        if (userObject.getClass().equals(Role.class)) {
            return new RoleView(v);
        }

        if (userObject.getClass().equals(MCPServer.class)) {
            return new MCPServerView(v);
        }

        if (userObject.getClass().equals(TextNote.class)) {
            return new TextNoteView(v);
        }

        if (userObject.getClass().equals(UMLComment.class)) {
            return new UMLCommentView(v);
        }

        // Diagram Relationships start here

        if (v.getClass().equals(HGovernsEdge.class)) {
            return new HGovernsView(v);
        }

        if (v.getClass().equals(HRepresentsEdge.class)) {
            return new HRepresentsView(v);
        }

        if (v.getClass().equals(HEmbodiesEdge.class)) {
            return new HEmbodiesView(v);
        }

        if (v.getClass().equals(HUsesModelEdge.class)) {
            return new HUsesModelView(v);
        }

        if (v.getClass().equals(HLoadsSkillEdge.class)) {
            return new HLoadsSkillView(v);
        }

        if (v.getClass().equals(HRunsInEdge.class)) {
            return new HRunsInView(v);
        }

        if (v.getClass().equals(HMaxScopeEdge.class)) {
            return new HMaxScopeView(v);
        }

        if (v.getClass().equals(HAssignedToEdge.class)) {
            return new HAssignedToView(v);
        }

        if (v.getClass().equals(HScopeEdge.class)) {
            return new HScopeView(v);
        }

        if (v.getClass().equals(HUnderPolicyEdge.class)) {
            return new HUnderPolicyView(v);
        }

        if (v.getClass().equals(HProjectsEdge.class)) {
            return new HProjectsView(v);
        }

        if (v.getClass().equals(HProducesEdge.class)) {
            return new HProducesView(v);
        }

        if (v.getClass().equals(HConfirmationEscalatesToEdge.class)) {
            return new HConfirmationEscalatesToView(v);
        }

        if (v.getClass().equals(HExposesEdge.class)) {
            return new HExposesView(v);
        }

        if (v.getClass().equals(UMLAnnotatedElementEdge.class)) {
            return new UMLAnnotatedElementView(v);
        }

        return null;
    }

    protected EdgeView createEdgeView(Object v) {
        // the label of a role (its cardinality) is shown even if it was empty when the view was made
        return new ingenias.editor.cell.RoleEdgeView(v);

//         if (v instanceof ExecuteEdge){
//           return new ExecuteView(v,this,cm);
//         }

    }

}
