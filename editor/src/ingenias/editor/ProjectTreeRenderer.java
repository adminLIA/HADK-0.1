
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

package ingenias.editor;

import java.awt.*;
import javax.swing.*;
import javax.swing.tree.*;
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

public class ProjectTreeRenderer extends javax.swing.tree.DefaultTreeCellRenderer {
// Meta-models icons: the iconography of their main elements (see EntityIcons)

    static ImageIcon modeloEnvironmentModel = EntityIcons.forDiagram("EnvironmentModel");

    static ImageIcon modeloHarnessModel = EntityIcons.forDiagram("HarnessModel");

    static ImageIcon modeloComponentDiagram = EntityIcons.forDiagram("ComponentDiagram");

    static ImageIcon modeloOrganizationModel = EntityIcons.forDiagram("OrganizationModel");

    static ImageIcon modeloTasksAndGoalsModel = EntityIcons.forDiagram("TasksAndGoalsModel");

    static ImageIcon modeloInteractionModel = EntityIcons.forDiagram("InteractionModel");

    static ImageIcon modeloActivityDiagram = EntityIcons.forDiagram("ActivityDiagram");

    static ImageIcon modeloAgentModel = EntityIcons.forDiagram("AgentModel");

    static ImageIcon modeloUseCaseDiagram = EntityIcons.forDiagram("UseCaseDiagram");

    static ImageIcon modeloAUMLInteractionDiagram = EntityIcons.forDiagram("AUMLInteractionDiagram");

    static ImageIcon modeloDeployDiagram = EntityIcons.forDiagram("DeployDiagram");

// Object icons

    static ImageIcon DecisionNodeIcon = new ImageIcon(ImageLoader.getImage("images/mdecisionnode.png"));

    static ImageIcon TestingPackageIcon = new ImageIcon(ImageLoader.getImage("images/mdepl.png"));

    static ImageIcon MentalStateIcon = new ImageIcon(ImageLoader.getImage("images/mmstate.png"));

    static ImageIcon InternalApplicationIcon = new ImageIcon(ImageLoader.getImage("images/mappi.png"));

    static ImageIcon GoalIcon = new ImageIcon(ImageLoader.getImage("images/mgoal.png"));

    static ImageIcon AgentWSIcon = new ImageIcon(ImageLoader.getImage("images/magentws.png"));

    static ImageIcon FactIcon = new ImageIcon(ImageLoader.getImage("images/mfact.png"));

    static ImageIcon ShareToupleIcon = new ImageIcon(ImageLoader.getImage("images/miu.png"));

    static ImageIcon DeploymentUnitByTypeWithInitMSIcon = new ImageIcon(ImageLoader.getImage("images/mimtypedepl.png"));

    static ImageIcon JoinNodeIcon = new ImageIcon(ImageLoader.getImage("images/mforknode.png"));

    static ImageIcon RuntimeEventIcon = new ImageIcon(ImageLoader.getImage("images/mffact.png"));

    static ImageIcon InitialNodeIcon = new ImageIcon(ImageLoader.getImage("images/minitialnode.png"));

    static ImageIcon TextUseCaseIcon = new ImageIcon(ImageLoader.getImage("images/musecase.png"));

    static ImageIcon RemoteProcedureCallIcon = new ImageIcon(ImageLoader.getImage("images/miu.png"));

    static ImageIcon ResourceIcon = new ImageIcon(ImageLoader.getImage("images/mresource.png"));

    static ImageIcon AgentModelBelieveIcon = new ImageIcon(ImageLoader.getImage("images/mabel.png"));

    static ImageIcon ActivityFinalIcon = new ImageIcon(ImageLoader.getImage("images/mfinallnode.png"));

    static ImageIcon INGENIASUseCaseIcon = new ImageIcon(ImageLoader.getImage("images/miusecase.png"));

    static ImageIcon TextNoteIcon = new ImageIcon(ImageLoader.getImage("images/mtext.png"));

    static ImageIcon RuntimeFactIcon = new ImageIcon(ImageLoader.getImage("images/mffact.png"));

    static ImageIcon ForkNodeIcon = new ImageIcon(ImageLoader.getImage("images/mforknode.png"));

    static ImageIcon OrganizationNetworkIcon = new ImageIcon(ImageLoader.getImage("images/mnetwork.png"));

    static ImageIcon MessagePassingIcon = new ImageIcon(ImageLoader.getImage("images/miu.png"));

    static ImageIcon SubProtocolIcon = new ImageIcon(ImageLoader.getImage("images/prot.png"));

    static ImageIcon RuntimeConversationIcon = new ImageIcon(ImageLoader.getImage("images/mconv.png"));

    static ImageIcon AUMLComponentIcon = new ImageIcon(ImageLoader.getImage("images/magent.png"));

    static ImageIcon OrganizationIcon = new ImageIcon(ImageLoader.getImage("images/morg.png"));

    static ImageIcon ConditionalMentalStateIcon = new ImageIcon(ImageLoader.getImage("images/mcmstate.png"));

    static ImageIcon ApplicationWSIcon = new ImageIcon(ImageLoader.getImage("images/mapp.png"));

    static ImageIcon AUMLSpecificationIcon = new ImageIcon(ImageLoader.getImage("images/maumlspec.png"));

    static ImageIcon ApplicationIcon = new ImageIcon(ImageLoader.getImage("images/mapp.png"));

    static ImageIcon DeploymentPackageIcon = new ImageIcon(ImageLoader.getImage("images/mdepl.png"));

    static ImageIcon PlanIcon = new ImageIcon(ImageLoader.getImage("images/mplan.png"));

    static ImageIcon AUMLPortIcon = new ImageIcon(ImageLoader.getImage("images/magent.png"));

    static ImageIcon INGENIASComponentIcon = new ImageIcon(ImageLoader.getImage("images/micomponent.png"));

    static ImageIcon OrganizationGroupIcon = new ImageIcon(ImageLoader.getImage("images/mgroup.png"));

    static ImageIcon IUConcurrenceIcon = new ImageIcon(ImageLoader.getImage("images/mconc.png"));

    static ImageIcon DeploymentUnitByTypeIcon = new ImageIcon(ImageLoader.getImage("images/mtypedepl.png"));

    static ImageIcon IUIterateIcon = new ImageIcon(ImageLoader.getImage("images/mit.png"));

    static ImageIcon AUMLAlternativeRowIcon = new ImageIcon(ImageLoader.getImage("images/altr.png"));

    static ImageIcon ColumnIcon = new ImageIcon(ImageLoader.getImage("images/col.png"));

    static ImageIcon AutonomousEntityQueryIcon = new ImageIcon(ImageLoader.getImage("images/mquery.png"));

    static ImageIcon AUMLContainerIcon = new ImageIcon(ImageLoader.getImage("images/magent.png"));

    static ImageIcon ConcreteAgentIcon = new ImageIcon(ImageLoader.getImage("images/mcaquery.png"));

    static ImageIcon UMLCommentIcon = new ImageIcon(ImageLoader.getImage("images/mumlcomment.png"));

    static ImageIcon AgentRequirementsQueryIcon = new ImageIcon(ImageLoader.getImage("images/mrquery.png"));

    static ImageIcon UMLSpecificationIcon = new ImageIcon(ImageLoader.getImage("images/mumlspec.png"));

    static ImageIcon BelieveIcon = new ImageIcon(ImageLoader.getImage("images/mbel.png"));

    static ImageIcon WorkflowBoxIcon = new ImageIcon(ImageLoader.getImage("images/mworkflow.png"));

    static ImageIcon DeploymentUnitByTypeEnumInitMSIcon = new ImageIcon(ImageLoader.getImage("images/mimtypedepl.png"));

    static ImageIcon GeneralEventIcon = new ImageIcon(ImageLoader.getImage("images/mevent.png"));

    static ImageIcon CompromiseIcon = new ImageIcon(ImageLoader.getImage("images/mcomp.png"));

    static ImageIcon RoleIcon = new ImageIcon(ImageLoader.getImage("images/mrole.png"));

    static ImageIcon EnvironmentApplicationIcon = new ImageIcon(ImageLoader.getImage("images/mappe.png"));
    static ImageIcon WorkspaceIcon = new ImageIcon(ImageLoader.getImage("images/mworkspace.png"));
    static ImageIcon AgenticCapabilityIcon = new ImageIcon(ImageLoader.getImage("images/magenticcapability.png"));
    static ImageIcon PersonaIcon = new ImageIcon(ImageLoader.getImage("images/mpersona.png"));
    static ImageIcon LLMModelIcon = new ImageIcon(ImageLoader.getImage("images/mllmmodel.png"));
    static ImageIcon SkillIcon = new ImageIcon(ImageLoader.getImage("images/mskill.png"));
    static ImageIcon CommissionIcon = new ImageIcon(ImageLoader.getImage("images/mcommission.png"));
    static ImageIcon ConfirmationPolicyIcon = new ImageIcon(ImageLoader.getImage("images/mconfirmationpolicy.png"));
    static ImageIcon ContextProjectionIcon = new ImageIcon(ImageLoader.getImage("images/mcontextprojection.png"));
    static ImageIcon OutcomeSchemaIcon = new ImageIcon(ImageLoader.getImage("images/moutcomeschema.png"));
    static ImageIcon SandboxIcon = new ImageIcon(ImageLoader.getImage("images/msandbox.png"));
    static ImageIcon MCPServerIcon = new ImageIcon(ImageLoader.getImage("images/mmcpserver.png"));

    static ImageIcon ApplicationEventSlotsIcon = new ImageIcon(ImageLoader.getImage("images/meventas.png"));

    static ImageIcon ProtocolIcon = new ImageIcon(ImageLoader.getImage("images/prot.png"));

    static ImageIcon MentalInstanceSpecificationIcon = new ImageIcon(ImageLoader.getImage("images/mmispec.png"));

    static ImageIcon ActionUMLIcon = new ImageIcon(ImageLoader.getImage("images/miusecase.png"));

    static ImageIcon InteractionUnitIcon = new ImageIcon(ImageLoader.getImage("images/miu.png"));

    static ImageIcon GRASIASpecificationIcon = new ImageIcon(ImageLoader.getImage("images/mgspec.png"));

    static ImageIcon MentalStateProcessorIcon = new ImageIcon(ImageLoader.getImage("images/mproc.png"));

    static ImageIcon MergeNodeIcon = new ImageIcon(ImageLoader.getImage("images/mdecisionnode.png"));

    static ImageIcon EndNodeIcon = new ImageIcon(ImageLoader.getImage("images/mendnode.png"));

    static ImageIcon FrameFactIcon = new ImageIcon(ImageLoader.getImage("images/mffact.png"));

    static ImageIcon TestIcon = new ImageIcon(ImageLoader.getImage("images/mdepl.png"));

    static ImageIcon LifelineIcon = new ImageIcon(ImageLoader.getImage("images/col.png"));

    static ImageIcon InteractionIcon = new ImageIcon(ImageLoader.getImage("images/minter.png"));

    static ImageIcon AgentIcon = new ImageIcon(ImageLoader.getImage("images/magent.png"));

    static ImageIcon MentalStateManagerIcon = new ImageIcon(ImageLoader.getImage("images/mman.png"));

    static ImageIcon INGENIASCodeComponentIcon = new ImageIcon(ImageLoader.getImage("images/miccomponent.png"));
    static ImageIcon AslCodeComponentIcon = new ImageIcon(ImageLoader.getImage("images/maslcomponent.png"));

    static ImageIcon CommunicationEventIcon = new ImageIcon(ImageLoader.getImage("images/meventa.png"));

    static ImageIcon TaskWSIcon = new ImageIcon(ImageLoader.getImage("images/mtaskws.png"));

    static ImageIcon GoalStateWSIcon = new ImageIcon(ImageLoader.getImage("images/mgoalstatews.png"));

    static ImageIcon StateGoalIcon = new ImageIcon(ImageLoader.getImage("images/msgoal.png"));

    static ImageIcon ConversationIcon = new ImageIcon(ImageLoader.getImage("images/mconv.png"));

    static ImageIcon ApplicationEventIcon = new ImageIcon(ImageLoader.getImage("images/meventa.png"));

    static ImageIcon TaskIcon = new ImageIcon(ImageLoader.getImage("images/mtask.png"));

    static ImageIcon DeploymentUnitByTypeMSEntityIcon = new ImageIcon(ImageLoader.getImage("images/mimtypedepl.png"));

    static ImageIcon RoleWSIcon = new ImageIcon(ImageLoader.getImage("images/mrolews.png"));

    static ImageIcon AUMLAlternativeBoxIcon = new ImageIcon(ImageLoader.getImage("images/altb.png"));

    static ImageIcon WorkflowIcon = new ImageIcon(ImageLoader.getImage("images/mworkflow.png"));
    static ImageIcon SchemeIcon = new ImageIcon(ImageLoader.getImage("images/mscheme.png"));
    static ImageIcon MissionIcon = new ImageIcon(ImageLoader.getImage("images/mmission.png"));

    static ImageIcon ConventionalFolderIcon = new ImageIcon(ImageLoader.getImage("images/folder.png"));

    static ImageIcon RootFolderIcon = new ImageIcon(ImageLoader.getImage("images/world.png"));

    public ProjectTreeRenderer() {

        super();

    }

    public Component getTreeCellRendererComponent(
        JTree tree,
        Object value,
        boolean sel,
        boolean expanded,
        boolean leaf,
        int row,
        boolean hasFocus) {

        super.getTreeCellRendererComponent(
            tree, value, sel,
            expanded, leaf, row,
            hasFocus);
        // the folder of the model with the AgentSpeak profile (see EntitiesTreeModel)
        if (EntitiesTreeModel.isMasModel(value))
            setText("MASMODEL");
        ImageIcon img = this.selectIcon(value);
        if (row == 0) {
            img = RootFolderIcon;
            // the root ("Project", "Objects") is a label of the tool, the other nodes are names
            setText(ingenias.editor.i18n.Translator.tr(getText()));
        }

        if (img != null) {
            setIcon(img);
            return this;
        } else
            return super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
    }

    public static ImageIcon selectIcon(Object value) {
        DefaultMutableTreeNode node =
            (DefaultMutableTreeNode)value;
        return selectIconByUserObject(node.getUserObject());
    }

    public static String getIconNameByUserObject(Object userObject) {
        if (userObject.getClass().equals(String.class))
            return "images/folder.png";

        if (userObject.getClass().equals(DecisionNode.class))
            return "images/mdecisionnode.png";

        if (userObject.getClass().equals(TestingPackage.class))
            return "images/mdepl.png";

        if (userObject.getClass().equals(MentalState.class))
            return "images/mmstate.png";

        if (userObject.getClass().equals(InternalApplication.class))
            return "images/mappi.png";

        if (userObject.getClass().equals(Goal.class))
            return "images/mgoal.png";

        if (userObject.getClass().equals(AgentWS.class))
            return "images/magentws.png";

        if (userObject.getClass().equals(Fact.class))
            return "images/mfact.png";

        if (userObject.getClass().equals(ShareTouple.class))
            return "images/miu.png";

        if (userObject.getClass().equals(DeploymentUnitByTypeWithInitMS.class))
            return "images/mimtypedepl.png";

        if (userObject.getClass().equals(JoinNode.class))
            return "images/mforknode.png";

        if (userObject.getClass().equals(RuntimeEvent.class))
            return "images/mffact.png";

        if (userObject.getClass().equals(InitialNode.class))
            return "images/minitialnode.png";

        if (userObject.getClass().equals(TextUseCase.class))
            return "images/musecase.png";

        if (userObject.getClass().equals(RemoteProcedureCall.class))
            return "images/miu.png";

        if (userObject.getClass().equals(Resource.class))
            return "images/mresource.png";

        if (userObject.getClass().equals(AgentModelBelieve.class))
            return "images/mabel.png";

        if (userObject.getClass().equals(ActivityFinal.class))
            return "images/mfinallnode.png";

        if (userObject.getClass().equals(INGENIASUseCase.class))
            return "images/miusecase.png";

        if (userObject.getClass().equals(TextNote.class))
            return "images/mtext.png";

        if (userObject.getClass().equals(RuntimeFact.class))
            return "images/mffact.png";

        if (userObject.getClass().equals(ForkNode.class))
            return "images/mforknode.png";

        if (userObject.getClass().equals(OrganizationNetwork.class))
            return "images/mnetwork.png";

        if (userObject.getClass().equals(MessagePassing.class))
            return "images/miu.png";

        if (userObject.getClass().equals(SubProtocol.class))
            return "images/prot.png";

        if (userObject.getClass().equals(RuntimeConversation.class))
            return "images/mconv.png";

        if (userObject.getClass().equals(AUMLComponent.class))
            return "images/magent.png";

        if (userObject.getClass().equals(Organization.class))
            return "images/morg.png";

        if (userObject.getClass().equals(ConditionalMentalState.class))
            return "images/mcmstate.png";

        if (userObject.getClass().equals(ApplicationWS.class))
            return "images/mapp.png";

        if (userObject.getClass().equals(AUMLSpecification.class))
            return "images/maumlspec.png";

        if (userObject.getClass().equals(Application.class))
            return "images/mapp.png";

        if (userObject.getClass().equals(DeploymentPackage.class))
            return "images/mdepl.png";

        if (userObject.getClass().equals(Plan.class))
            return "images/mplan.png";

        if (userObject.getClass().equals(AUMLPort.class))
            return "images/magent.png";

        if (userObject.getClass().equals(INGENIASComponent.class))
            return "images/micomponent.png";

        if (userObject.getClass().equals(OrganizationGroup.class))
            return "images/mgroup.png";

        if (userObject.getClass().equals(IUConcurrence.class))
            return "images/mconc.png";

        if (userObject.getClass().equals(DeploymentUnitByType.class))
            return "images/mtypedepl.png";

        if (userObject.getClass().equals(IUIterate.class))
            return "images/mit.png";

        if (userObject.getClass().equals(AUMLAlternativeRow.class))
            return "images/altr.png";

        if (userObject.getClass().equals(Column.class))
            return "images/col.png";

        if (userObject.getClass().equals(AutonomousEntityQuery.class))
            return "images/mquery.png";

        if (userObject.getClass().equals(AUMLContainer.class))
            return "images/magent.png";

        if (userObject.getClass().equals(ConcreteAgent.class))
            return "images/mcaquery.png";

        if (userObject.getClass().equals(UMLComment.class))
            return "images/mumlcomment.png";

        if (userObject.getClass().equals(AgentRequirementsQuery.class))
            return "images/mrquery.png";

        if (userObject.getClass().equals(UMLSpecification.class))
            return "images/mumlspec.png";

        if (userObject.getClass().equals(Believe.class))
            return "images/mbel.png";

        if (userObject.getClass().equals(WorkflowBox.class))
            return "images/mworkflow.png";

        if (userObject.getClass().equals(DeploymentUnitByTypeEnumInitMS.class))
            return "images/mimtypedepl.png";

        if (userObject.getClass().equals(GeneralEvent.class))
            return "images/mevent.png";

        if (userObject.getClass().equals(Compromise.class))
            return "images/mcomp.png";

        if (userObject.getClass().equals(Role.class))
            return "images/mrole.png";

        if (userObject.getClass().equals(EnvironmentApplication.class))
            return "images/mappe.png";
        if (userObject.getClass().equals(Workspace.class))
            return "images/mworkspace.png";
        if (userObject.getClass().equals(AgenticCapability.class))
            return "images/magenticcapability.png";
        if (userObject.getClass().equals(Persona.class))
            return "images/mpersona.png";
        if (userObject.getClass().equals(LLMModel.class))
            return "images/mllmmodel.png";
        if (userObject.getClass().equals(Skill.class))
            return "images/mskill.png";
        if (userObject.getClass().equals(Commission.class))
            return "images/mcommission.png";
        if (userObject.getClass().equals(ConfirmationPolicy.class))
            return "images/mconfirmationpolicy.png";
        if (userObject.getClass().equals(ContextProjection.class))
            return "images/mcontextprojection.png";
        if (userObject.getClass().equals(OutcomeSchema.class))
            return "images/moutcomeschema.png";
        if (userObject.getClass().equals(Sandbox.class))
            return "images/msandbox.png";
        if (userObject.getClass().equals(MCPServer.class))
            return "images/mmcpserver.png";

        if (userObject.getClass().equals(ApplicationEventSlots.class))
            return "images/meventas.png";

        if (userObject.getClass().equals(Protocol.class))
            return "images/prot.png";

        if (userObject.getClass().equals(MentalInstanceSpecification.class))
            return "images/mmispec.png";

        if (userObject.getClass().equals(ActionUML.class))
            return "images/miusecase.png";

        if (userObject.getClass().equals(InteractionUnit.class))
            return "images/miu.png";

        if (userObject.getClass().equals(GRASIASpecification.class))
            return "images/mgspec.png";

        if (userObject.getClass().equals(MentalStateProcessor.class))
            return "images/mproc.png";

        if (userObject.getClass().equals(MergeNode.class))
            return "images/mdecisionnode.png";

        if (userObject.getClass().equals(EndNode.class))
            return "images/mendnode.png";

        if (userObject.getClass().equals(FrameFact.class))
            return "images/mffact.png";

        if (userObject.getClass().equals(Test.class))
            return "images/mdepl.png";

        if (userObject.getClass().equals(Lifeline.class))
            return "images/col.png";

        if (userObject.getClass().equals(Interaction.class))
            return "images/minter.png";

        if (userObject.getClass().equals(Agent.class))
            return "images/magent.png";

        if (userObject.getClass().equals(MentalStateManager.class))
            return "images/mman.png";

        if (userObject.getClass().equals(INGENIASCodeComponent.class))
            return "images/miccomponent.png";

        if (userObject.getClass().equals(ingenias.editor.entities.AslCodeComponent.class))
            return "images/maslcomponent.png";

        if (userObject.getClass().equals(CommunicationEvent.class))
            return "images/meventa.png";

        if (userObject.getClass().equals(TaskWS.class))
            return "images/mtaskws.png";

        if (userObject.getClass().equals(GoalStateWS.class))
            return "images/mgoalstatews.png";

        if (userObject.getClass().equals(StateGoal.class))
            return "images/msgoal.png";

        if (userObject.getClass().equals(Conversation.class))
            return "images/mconv.png";

        if (userObject.getClass().equals(ApplicationEvent.class))
            return "images/meventa.png";

        if (userObject.getClass().equals(Task.class))
            return "images/mtask.png";

        if (userObject.getClass().equals(DeploymentUnitByTypeMSEntity.class))
            return "images/mimtypedepl.png";

        if (userObject.getClass().equals(RoleWS.class))
            return "images/mrolews.png";

        if (userObject.getClass().equals(AUMLAlternativeBox.class))
            return "images/altb.png";

        if (userObject.getClass().equals(Workflow.class))
            return "images/mworkflow.png";

        if (userObject.getClass().equals(Scheme.class))
            return "images/mscheme.png";

        if (userObject.getClass().equals(Mission.class))
            return "images/mmission.png";

        if (userObject.getClass().equals(ingenias.editor.models.EnvironmentModelModelJGraph.class))
            return EntityIcons.diagramImage("EnvironmentModel");

        if (userObject.getClass().equals(ingenias.editor.models.HarnessModelModelJGraph.class))
            return EntityIcons.diagramImage("HarnessModel");

        if (userObject.getClass().equals(ingenias.editor.models.ComponentDiagramModelJGraph.class))
            return EntityIcons.diagramImage("ComponentDiagram");

        if (userObject.getClass().equals(ingenias.editor.models.OrganizationModelModelJGraph.class))
            return EntityIcons.diagramImage("OrganizationModel");

        if (userObject.getClass().equals(ingenias.editor.models.TasksAndGoalsModelModelJGraph.class))
            return EntityIcons.diagramImage("TasksAndGoalsModel");

        if (userObject.getClass().equals(ingenias.editor.models.InteractionModelModelJGraph.class))
            return EntityIcons.diagramImage("InteractionModel");

        if (userObject.getClass().equals(ingenias.editor.models.ActivityDiagramModelJGraph.class))
            return EntityIcons.diagramImage("ActivityDiagram");

        if (userObject.getClass().equals(ingenias.editor.models.AgentModelModelJGraph.class))
            return EntityIcons.diagramImage("AgentModel");

        if (userObject.getClass().equals(ingenias.editor.models.UseCaseDiagramModelJGraph.class))
            return EntityIcons.diagramImage("UseCaseDiagram");

        if (userObject.getClass().equals(ingenias.editor.models.AUMLInteractionDiagramModelJGraph.class))
            return EntityIcons.diagramImage("AUMLInteractionDiagram");

        if (userObject.getClass().equals(ingenias.editor.models.DeployDiagramModelJGraph.class))
            return EntityIcons.diagramImage("DeployDiagram");

        return null;
    }

    /**
     * The icon of a node of the project and entities trees (and of the tabs of
     * diagrams and properties). Entities show the image the diagrams draw for
     * them, as in the diagram toolbars (see EntityIcons).
     */
    public static ImageIcon selectIconByUserObject(Object userObject) {
        ImageIcon icon = ownIcon(userObject);
        if (userObject instanceof Entity)
            return EntityIcons.forTree(((Entity) userObject).getType(), icon == null ? null : icon.getImage());
        return icon;
    }

    private static ImageIcon ownIcon(Object userObject) {

        if (userObject.getClass().equals(String.class))
            return ConventionalFolderIcon;

        if (userObject.getClass().equals(DecisionNode.class))
            return DecisionNodeIcon;

        if (userObject.getClass().equals(TestingPackage.class))
            return TestingPackageIcon;

        if (userObject.getClass().equals(MentalState.class))
            return MentalStateIcon;

        if (userObject.getClass().equals(InternalApplication.class))
            return InternalApplicationIcon;

        if (userObject.getClass().equals(Goal.class))
            return GoalIcon;

        if (userObject.getClass().equals(AgentWS.class))
            return AgentWSIcon;

        if (userObject.getClass().equals(Fact.class))
            return FactIcon;

        if (userObject.getClass().equals(ShareTouple.class))
            return ShareToupleIcon;

        if (userObject.getClass().equals(DeploymentUnitByTypeWithInitMS.class))
            return DeploymentUnitByTypeWithInitMSIcon;

        if (userObject.getClass().equals(JoinNode.class))
            return JoinNodeIcon;

        if (userObject.getClass().equals(RuntimeEvent.class))
            return RuntimeEventIcon;

        if (userObject.getClass().equals(InitialNode.class))
            return InitialNodeIcon;

        if (userObject.getClass().equals(TextUseCase.class))
            return TextUseCaseIcon;

        if (userObject.getClass().equals(RemoteProcedureCall.class))
            return RemoteProcedureCallIcon;

        if (userObject.getClass().equals(Resource.class))
            return ResourceIcon;

        if (userObject.getClass().equals(AgentModelBelieve.class))
            return AgentModelBelieveIcon;

        if (userObject.getClass().equals(ActivityFinal.class))
            return ActivityFinalIcon;

        if (userObject.getClass().equals(INGENIASUseCase.class))
            return INGENIASUseCaseIcon;

        if (userObject.getClass().equals(TextNote.class))
            return TextNoteIcon;

        if (userObject.getClass().equals(RuntimeFact.class))
            return RuntimeFactIcon;

        if (userObject.getClass().equals(ForkNode.class))
            return ForkNodeIcon;

        if (userObject.getClass().equals(OrganizationNetwork.class))
            return OrganizationNetworkIcon;

        if (userObject.getClass().equals(MessagePassing.class))
            return MessagePassingIcon;

        if (userObject.getClass().equals(SubProtocol.class))
            return SubProtocolIcon;

        if (userObject.getClass().equals(RuntimeConversation.class))
            return RuntimeConversationIcon;

        if (userObject.getClass().equals(AUMLComponent.class))
            return AUMLComponentIcon;

        if (userObject.getClass().equals(Organization.class))
            return OrganizationIcon;

        if (userObject.getClass().equals(ConditionalMentalState.class))
            return ConditionalMentalStateIcon;

        if (userObject.getClass().equals(ApplicationWS.class))
            return ApplicationWSIcon;

        if (userObject.getClass().equals(AUMLSpecification.class))
            return AUMLSpecificationIcon;

        if (userObject.getClass().equals(Application.class))
            return ApplicationIcon;

        if (userObject.getClass().equals(DeploymentPackage.class))
            return DeploymentPackageIcon;

        if (userObject.getClass().equals(Plan.class))
            return PlanIcon;

        if (userObject.getClass().equals(AUMLPort.class))
            return AUMLPortIcon;

        if (userObject.getClass().equals(INGENIASComponent.class))
            return INGENIASComponentIcon;

        if (userObject.getClass().equals(OrganizationGroup.class))
            return OrganizationGroupIcon;

        if (userObject.getClass().equals(IUConcurrence.class))
            return IUConcurrenceIcon;

        if (userObject.getClass().equals(DeploymentUnitByType.class))
            return DeploymentUnitByTypeIcon;

        if (userObject.getClass().equals(IUIterate.class))
            return IUIterateIcon;

        if (userObject.getClass().equals(AUMLAlternativeRow.class))
            return AUMLAlternativeRowIcon;

        if (userObject.getClass().equals(Column.class))
            return ColumnIcon;

        if (userObject.getClass().equals(AutonomousEntityQuery.class))
            return AutonomousEntityQueryIcon;

        if (userObject.getClass().equals(AUMLContainer.class))
            return AUMLContainerIcon;

        if (userObject.getClass().equals(ConcreteAgent.class))
            return ConcreteAgentIcon;

        if (userObject.getClass().equals(UMLComment.class))
            return UMLCommentIcon;

        if (userObject.getClass().equals(AgentRequirementsQuery.class))
            return AgentRequirementsQueryIcon;

        if (userObject.getClass().equals(UMLSpecification.class))
            return UMLSpecificationIcon;

        if (userObject.getClass().equals(Believe.class))
            return BelieveIcon;

        if (userObject.getClass().equals(WorkflowBox.class))
            return WorkflowBoxIcon;

        if (userObject.getClass().equals(DeploymentUnitByTypeEnumInitMS.class))
            return DeploymentUnitByTypeEnumInitMSIcon;

        if (userObject.getClass().equals(GeneralEvent.class))
            return GeneralEventIcon;

        if (userObject.getClass().equals(Compromise.class))
            return CompromiseIcon;

        if (userObject.getClass().equals(Role.class))
            return RoleIcon;

        if (userObject.getClass().equals(EnvironmentApplication.class))
            return EnvironmentApplicationIcon;

        if (userObject.getClass().equals(Workspace.class))
            return WorkspaceIcon;

        if (userObject.getClass().equals(AgenticCapability.class))
            return AgenticCapabilityIcon;

        if (userObject.getClass().equals(Persona.class))
            return PersonaIcon;

        if (userObject.getClass().equals(LLMModel.class))
            return LLMModelIcon;

        if (userObject.getClass().equals(Skill.class))
            return SkillIcon;

        if (userObject.getClass().equals(Commission.class))
            return CommissionIcon;

        if (userObject.getClass().equals(ConfirmationPolicy.class))
            return ConfirmationPolicyIcon;

        if (userObject.getClass().equals(ContextProjection.class))
            return ContextProjectionIcon;

        if (userObject.getClass().equals(OutcomeSchema.class))
            return OutcomeSchemaIcon;

        if (userObject.getClass().equals(Sandbox.class))
            return SandboxIcon;

        if (userObject.getClass().equals(MCPServer.class))
            return MCPServerIcon;

        if (userObject.getClass().equals(ApplicationEventSlots.class))
            return ApplicationEventSlotsIcon;

        if (userObject.getClass().equals(Protocol.class))
            return ProtocolIcon;

        if (userObject.getClass().equals(MentalInstanceSpecification.class))
            return MentalInstanceSpecificationIcon;

        if (userObject.getClass().equals(ActionUML.class))
            return ActionUMLIcon;

        if (userObject.getClass().equals(InteractionUnit.class))
            return InteractionUnitIcon;

        if (userObject.getClass().equals(GRASIASpecification.class))
            return GRASIASpecificationIcon;

        if (userObject.getClass().equals(MentalStateProcessor.class))
            return MentalStateProcessorIcon;

        if (userObject.getClass().equals(MergeNode.class))
            return MergeNodeIcon;

        if (userObject.getClass().equals(EndNode.class))
            return EndNodeIcon;

        if (userObject.getClass().equals(FrameFact.class))
            return FrameFactIcon;

        if (userObject.getClass().equals(Test.class))
            return TestIcon;

        if (userObject.getClass().equals(Lifeline.class))
            return LifelineIcon;

        if (userObject.getClass().equals(Interaction.class))
            return InteractionIcon;

        if (userObject.getClass().equals(Agent.class))
            return AgentIcon;

        if (userObject.getClass().equals(MentalStateManager.class))
            return MentalStateManagerIcon;

        if (userObject.getClass().equals(INGENIASCodeComponent.class))
            return INGENIASCodeComponentIcon;

        if (userObject.getClass().equals(ingenias.editor.entities.AslCodeComponent.class))
            return AslCodeComponentIcon;

        if (userObject.getClass().equals(CommunicationEvent.class))
            return CommunicationEventIcon;

        if (userObject.getClass().equals(TaskWS.class))
            return TaskWSIcon;

        if (userObject.getClass().equals(GoalStateWS.class))
            return GoalStateWSIcon;

        if (userObject.getClass().equals(StateGoal.class))
            return StateGoalIcon;

        if (userObject.getClass().equals(Conversation.class))
            return ConversationIcon;

        if (userObject.getClass().equals(ApplicationEvent.class))
            return ApplicationEventIcon;

        if (userObject.getClass().equals(Task.class))
            return TaskIcon;

        if (userObject.getClass().equals(DeploymentUnitByTypeMSEntity.class))
            return DeploymentUnitByTypeMSEntityIcon;

        if (userObject.getClass().equals(RoleWS.class))
            return RoleWSIcon;

        if (userObject.getClass().equals(AUMLAlternativeBox.class))
            return AUMLAlternativeBoxIcon;

        if (userObject.getClass().equals(Workflow.class))
            return WorkflowIcon;

        if (userObject.getClass().equals(Scheme.class))
            return SchemeIcon;

        if (userObject.getClass().equals(Mission.class))
            return MissionIcon;

        if (userObject.getClass().equals(ingenias.editor.models.EnvironmentModelModelJGraph.class))
            return modeloEnvironmentModel;

        if (userObject.getClass().equals(ingenias.editor.models.HarnessModelModelJGraph.class))
            return modeloHarnessModel;

        if (userObject.getClass().equals(ingenias.editor.models.ComponentDiagramModelJGraph.class))
            return modeloComponentDiagram;

        if (userObject.getClass().equals(ingenias.editor.models.OrganizationModelModelJGraph.class))
            return modeloOrganizationModel;

        if (userObject.getClass().equals(ingenias.editor.models.TasksAndGoalsModelModelJGraph.class))
            return modeloTasksAndGoalsModel;

        if (userObject.getClass().equals(ingenias.editor.models.InteractionModelModelJGraph.class))
            return modeloInteractionModel;

        if (userObject.getClass().equals(ingenias.editor.models.ActivityDiagramModelJGraph.class))
            return modeloActivityDiagram;

        if (userObject.getClass().equals(ingenias.editor.models.AgentModelModelJGraph.class))
            return modeloAgentModel;

        if (userObject.getClass().equals(ingenias.editor.models.UseCaseDiagramModelJGraph.class))
            return modeloUseCaseDiagram;

        if (userObject.getClass().equals(ingenias.editor.models.AUMLInteractionDiagramModelJGraph.class))
            return modeloAUMLInteractionDiagram;

        if (userObject.getClass().equals(ingenias.editor.models.DeployDiagramModelJGraph.class))
            return modeloDeployDiagram;

        return null;
    }

}
