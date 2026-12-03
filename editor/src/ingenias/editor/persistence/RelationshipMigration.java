/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.persistence;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Updates relationships saved with a definition that has since changed, before
 * they are restored.
 *
 * UMLRealizes used to go from the realized element (application, test...) to
 * the INGENIASComponent; now the INGENIASComponent is the source and the
 * element it realizes the target, as in UML. Saved relationships with the
 * component as target get their two roles swapped; their edges and arrow are
 * rebuilt from the roles when the diagrams are loaded.
 */
final class RelationshipMigration {

    private static final String COMPONENT = "ingenias.editor.entities.INGENIASComponent";

    private RelationshipMigration() {}

    /** Migrates a relationship element of the relationships section, if needed. */
    static void migrate(Node relationship) {
        Node type = relationship.getAttributes().getNamedItem("type");
        if (type == null || !type.getNodeValue().equals("ingenias.editor.entities.UMLRealizes"))
            return;
        Element source = null, target = null;
        NodeList children = relationship.getChildNodes();
        for (int k = 0; k < children.getLength(); k++) {
            Node n = children.item(k);
            if (!(n instanceof Element) || !n.getNodeName().equalsIgnoreCase("role"))
                continue;
            String role = ((Element) n).getAttribute("roleName");
            if (role.equals("UMLRealizessource"))
                source = (Element) n;
            else if (role.equals("UMLRealizestarget"))
                target = (Element) n;
        }
        if (source == null || target == null || !target.getAttribute("class").equals(COMPONENT)
                || source.getAttribute("class").equals(COMPONENT))
            return; // already in the current direction, or ambiguous
        swap(source, "UMLRealizestarget");
        swap(target, "UMLRealizessource");
        ingenias.editor.Log.getInstance().logSYS("UMLRealizes " + ((Element) relationship).getAttribute("id")
                + " turned to the current direction: " + target.getAttribute("idEntity")
                + " realizes " + source.getAttribute("idEntity"));
    }

    private static void swap(Element role, String newRole) {
        role.setAttribute("roleName", newRole);
        role.setAttribute("type", "ingenias.editor.entities." + newRole + "Role");
    }
}
