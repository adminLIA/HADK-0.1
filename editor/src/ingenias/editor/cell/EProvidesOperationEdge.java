package ingenias.editor.cell;

import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import org.jgraph.graph.*;
import ingenias.editor.entities.*;

/**
 * AgentSpeak profile, EnvironmentModel: an application offers an operation.
 * Source: Application (EnvironmentApplication = CArtAgO artifact,
 *         InternalApplication = Jason internal actions)
 * Target: ApplicationEventSlots (operations the agents can use; the slots are
 *         their parameters)
 */
public class EProvidesOperationEdge extends NAryEdge {

    public EProvidesOperationEdge(EProvidesOperation userObject) {
        super(userObject);

        this.addRole("EProvidesOperationsource");
        this.setArity("EProvidesOperationsource", true, 1);
        this.setArity("EProvidesOperationsource", false, 1);
        // Application covers EnvironmentApplication, InternalApplication and ApplicationWS
        this.addClass("EProvidesOperationsource", "ingenias.editor.entities.Application");

        this.addRole("EProvidesOperationtarget");
        this.setArity("EProvidesOperationtarget", true, 1);
        this.setArity("EProvidesOperationtarget", false, 2147483647);
        this.addClass("EProvidesOperationtarget", "ingenias.editor.entities.ApplicationEventSlots");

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
                !((selectedEdge == null) || (selectedEdge instanceof EProvidesOperationEdge)))
            return false;

        EProvidesOperationEdge edge = new EProvidesOperationEdge(null);
        if (nAryEdgesNum == 1 && selectedEdge instanceof EProvidesOperationEdge)
            edge = (EProvidesOperationEdge) selectedEdge;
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
                if (roles[i].equalsIgnoreCase("EProvidesOperationsource"))
                    edges.add(new DefaultEdge(new EProvidesOperationsourceRole()));
                if (roles[i].equalsIgnoreCase("EProvidesOperationtarget"))
                    edges.add(new DefaultEdge(new EProvidesOperationtargetRole()));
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
