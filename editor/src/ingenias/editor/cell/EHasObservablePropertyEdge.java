package ingenias.editor.cell;

import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import org.jgraph.graph.*;
import ingenias.editor.entities.*;

/**
 * AgentSpeak profile, EnvironmentModel: an observable property of an artifact.
 * Source: EnvironmentApplication (CArtAgO artifact)
 * Target: FrameFact (the property; its slots are its values). The agents that
 *         perceive the artifact (EPerceives, focus) get it as a belief.
 */
public class EHasObservablePropertyEdge extends NAryEdge {

    public EHasObservablePropertyEdge(EHasObservableProperty userObject) {
        super(userObject);

        this.addRole("EHasObservablePropertysource");
        this.setArity("EHasObservablePropertysource", true, 1);
        this.setArity("EHasObservablePropertysource", false, 1);
        this.addClass("EHasObservablePropertysource", "ingenias.editor.entities.EnvironmentApplication");

        this.addRole("EHasObservablePropertytarget");
        this.setArity("EHasObservablePropertytarget", true, 1);
        this.setArity("EHasObservablePropertytarget", false, 2147483647);
        this.addClass("EHasObservablePropertytarget", "ingenias.editor.entities.FrameFact");

        Iterator it = this.getRoles().iterator();
        while (it.hasNext()) {
            this.add(new DefaultPort((String) it.next()));
        }
    }

    public static boolean acceptConnection(GraphModel model, GraphCell[] selected) {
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
        if (nAryEdgesNum > 1 || edgesNum > 0 ||
                !((selectedEdge == null) || (selectedEdge instanceof EHasObservablePropertyEdge)))
            return false;

        EHasObservablePropertyEdge edge = new EHasObservablePropertyEdge(null);
        if (nAryEdgesNum == 1 && selectedEdge instanceof EHasObservablePropertyEdge)
            edge = (EHasObservablePropertyEdge) selectedEdge;
        GraphCell[] newSelected = edge.prepareSelected(selected);
        return (edge.assignRoles(newSelected, false).size() > 0);
    }

    public boolean acceptRemove(GraphCell[] selected) {
        List roles = this.getOrderedRoles();
        boolean ok = true;
        for (int i = 0; i < roles.size(); i++) {
            String roleName = (String) roles.get(i);
            Integer minAllowedTimes = this.getArity(roleName, true);
            Integer maxAllowedTimes = this.getArity(roleName, false);
            GraphCell[] roleObjects = this.getObjects(roleName);
            int currentUse = roleObjects.length;
            for (int j = 0; j < roleObjects.length; j++)
                for (int k = 0; k < selected.length; k++) {
                    Object object = null;
                    if (selected[k] instanceof DefaultEdge) {
                        DefaultPort targetPort = (DefaultPort)((DefaultEdge) selected[k]).getTarget();
                        object = targetPort.getParent();
                    } else if ((selected[k] instanceof DefaultGraphCell) &&
                               !(selected[k] instanceof DefaultPort)) {
                        object = selected[k];
                    }
                    if (roleObjects[j].equals(object)) currentUse--;
                }
            ok = ok && (minAllowedTimes.intValue() <= currentUse) &&
                 (currentUse <= maxAllowedTimes.intValue());
        }
        return ok;
    }

    public List assignRoles(GraphCell[] selectedNodes, boolean allSolutions) {
        Vector results = new Vector();
        Vector solution = new Vector();
        List roles = this.getOrderedRoles();
        int nodesIndex = 0;
        Class nodeClassc = ((DefaultGraphCell) selectedNodes[nodesIndex]).getUserObject().getClass();
        solution.add(nodesIndex, null);
        int rolesIndex = this.nextRole(roles, solution, nodesIndex).intValue();
        while ((0 <= nodesIndex) && (allSolutions || results.size() == 0)) {
            boolean roleOK = false;
            String roleName = null;
            while (rolesIndex < roles.size() && !roleOK) {
                roleName = (String) roles.get(rolesIndex);
                if (this.checkAssignation((List) solution, roleName, nodeClassc))
                    roleOK = true;
                else
                    rolesIndex++;
            }
            if (roleOK && roleName != null) {
                solution.set(nodesIndex, roleName);
                if (checkSolution(selectedNodes, (List) solution)) {
                    Vector solutionToAdd = new Vector();
                    for (int i = 0; i < solution.size(); i++)
                        solutionToAdd.add((String) solution.get(i));
                    results.add(solutionToAdd);
                }
                if (solution.size() < selectedNodes.length) {
                    nodesIndex++;
                    solution.add(nodesIndex, null);
                }
            } else {
                solution.remove(nodesIndex);
                nodesIndex--;
            }
            if (nodesIndex >= 0) {
                nodeClassc = ((DefaultGraphCell) selectedNodes[nodesIndex]).getUserObject().getClass();
                rolesIndex = this.nextRole(roles, solution, nodesIndex).intValue();
            }
        }
        return results;
    }

    public DefaultEdge[] connectionsEdges(GraphCell[] selected, String[] roles) {
        Vector edges = new Vector();
        for (int i = 0; i < selected.length; i++)
            if (!(selected[i] instanceof DefaultEdge ||
                    selected[i] instanceof NAryEdge ||
                    selected[i] instanceof DefaultPort)) {
                if (roles[i].equalsIgnoreCase("EHasObservablePropertysource"))
                    edges.add(new DefaultEdge(new EHasObservablePropertysourceRole()));
                if (roles[i].equalsIgnoreCase("EHasObservablePropertytarget"))
                    edges.add(new DefaultEdge(new EHasObservablePropertytargetRole()));
            }
        DefaultEdge[] edgesSet = new DefaultEdge[edges.size()];
        for (int i = 0; i < edges.size(); i++)
            edgesSet[i] = (DefaultEdge) edges.get(i);
        return edgesSet;
    }

    private Integer nextRole(List relationshipRoles, List currentSolution, int currentNode) {
        int rolesIndex;
        if (currentSolution.get(currentNode) == null)
            rolesIndex = 0;
        else {
            rolesIndex = 0;
            String previousRole = (String) currentSolution.get(currentNode);
            for (int i = 0; i < relationshipRoles.size(); i++)
                if (previousRole.equals(relationshipRoles.get(i)))
                    rolesIndex = i;
            rolesIndex++;
        }
        return Integer.valueOf(rolesIndex);
    }
}
