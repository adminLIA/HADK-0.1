/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor;

import ingenias.editor.cell.NAryEdge;
import ingenias.editor.entities.Entity;
import ingenias.editor.filters.DiagramFilter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.jgraph.graph.DefaultEdge;
import org.jgraph.graph.DefaultGraphCell;
import org.jgraph.graph.DefaultPort;
import org.jgraph.graph.GraphCell;

/**
 * Explains why the selected elements of a diagram cannot be related, so that
 * the editor can tell the user what each element can be related with, which
 * relationships the active profile hides and in which diagram they could be
 * related instead.
 */
final class RelationshipDiagnosis {

    private static final List<String> DIAGRAM_TYPES = Arrays.asList(
        "AgentModel", "TasksAndGoalsModel", "InteractionModel", "OrganizationModel",
        "EnvironmentModel", "ComponentDiagram", "DeployDiagram", "UseCaseDiagram",
        "AUMLInteractionDiagram", "ActivityDiagram");

    private RelationshipDiagnosis() {}

    /** Type of a diagram: the name of its class without ModelJGraph. */
    static String diagramType(ModelJGraph graph) {
        String name = graph.getClass().getSimpleName();
        return name.endsWith("ModelJGraph") ? name.substring(0, name.length() - "ModelJGraph".length()) : name;
    }

    /**
     * Whether the active profile offers a relationship in a diagram type. The
     * Full INGENIAS profile offers every relationship of the metamodel.
     */
    static boolean offered(String diagramType, String relationship) {
        DiagramFilter filter = ProfileManager.getActiveFilter();
        if (filter == null || ProfileManager.isActive(ProfileManager.PROFILE_INGENIAS)
                || !filter.isValidDiagram(diagramType))
            return true;
        return filter.isValidRelationship(diagramType, relationship);
    }

    /** The relationships proposed for the selection that the active profile offers in this diagram. */
    static Object[] offeredRelationships(Object[] possible, ModelJGraph graph) {
        String type = diagramType(graph);
        List<Object> result = new ArrayList<>();
        for (Object r : possible)
            if (offered(type, r.toString()))
                result.add(r);
        return result.toArray();
    }

    /**
     * The relationships proposed for the selection that the active profile
     * offers in this diagram and whose connection rules admit the selected
     * entities at some of their ends.
     */
    static Object[] offeredRelationships(Object[] possible, ModelJGraph graph, GraphCell[] selected) {
        List<Object> result = new ArrayList<>();
        for (Object r : offeredRelationships(possible, graph)) {
            NAryEdge edge = prototype(r.toString());
            if (edge == null || findEdge(selected) != null) {
                result.add(r);
                continue;
            }
            GraphCell[] cells = edge.prepareSelected(selected);
            for (Object roles : edge.assignRoles(cells, true))
                if (acceptsAssignation(graph, edge, cells, (List<?>) roles)) {
                    result.add(r);
                    break;
                }
        }
        return result.toArray();
    }

    private static NAryEdge findEdge(GraphCell[] selected) {
        for (GraphCell c : selected)
            if (c instanceof NAryEdge)
                return (NAryEdge) c;
        return null;
    }

    /** The active profile, when it has connection rules for the diagram type; null otherwise. */
    private static DiagramFilter rules(String diagramType) {
        DiagramFilter filter = ProfileManager.getActiveFilter();
        if (filter == null || ProfileManager.isActive(ProfileManager.PROFILE_INGENIAS)
                || !filter.isValidDiagram(diagramType))
            return null;
        return filter;
    }

    /**
     * Whether the connection rules of the active profile admit a relationship
     * between sources and targets of these types (each source with each target).
     */
    static boolean connectionAllowed(String diagramType, String relationship,
                                     List<String> sources, List<String> targets) {
        DiagramFilter filter = rules(diagramType);
        if (filter == null)
            return true;
        for (String s : sources)
            for (String t : targets)
                if (!filter.isValidConnection(diagramType, relationship, s, t))
                    return false;
        return true;
    }

    /**
     * Whether the active profile admits an assignation of the ends of a
     * relationship (roles, one for each cell) to the selected entities.
     */
    static boolean acceptsAssignation(ModelJGraph graph, NAryEdge edge, GraphCell[] cells, List<?> roles) {
        List<String> sources = new ArrayList<>(), targets = new ArrayList<>();
        for (int i = 0; i < cells.length && i < roles.size(); i++) {
            if (!(cells[i] instanceof DefaultGraphCell) || !(((DefaultGraphCell) cells[i]).getUserObject() instanceof Entity))
                continue;
            String entityType = ((Entity) ((DefaultGraphCell) cells[i]).getUserObject()).getType();
            String role = String.valueOf(roles.get(i));
            if (role.endsWith("source"))
                sources.add(entityType);
            else if (role.endsWith("target"))
                targets.add(entityType);
        }
        return connectionAllowed(diagramType(graph), relationshipType(edge), sources, targets);
    }

    /** Whether the active profile admits the entities an existing relationship joins. */
    static boolean edgeAllowed(ModelJGraph graph, NAryEdge edge) {
        String type = diagramType(graph);
        if (rules(type) == null)
            return true;
        List<String> sources = new ArrayList<>(), targets = new ArrayList<>();
        try {
            for (String role : edge.getRoles()) {
                List<String> end = role.endsWith("source") ? sources : role.endsWith("target") ? targets : null;
                if (end == null)
                    continue;
                for (GraphCell c : edge.getObjects(role))
                    if (c instanceof DefaultGraphCell && ((DefaultGraphCell) c).getUserObject() instanceof Entity)
                        end.add(((Entity) ((DefaultGraphCell) c).getUserObject()).getType());
            }
        } catch (RuntimeException e) {
            return true; // a relationship whose lines are not joined yet
        }
        return connectionAllowed(type, relationshipType(edge), sources, targets);
    }

    /** The type of a relationship (also of a prototype without entity): CDUsesCodeEdge → CDUsesCode. */
    private static String relationshipType(NAryEdge edge) {
        if (edge.getUserObject() instanceof Entity)
            return ((Entity) edge.getUserObject()).getType();
        String name = edge.getClass().getSimpleName();
        return name.endsWith("Edge") ? name.substring(0, name.length() - "Edge".length()) : name;
    }

    /**
     * HTML text that explains why the selected elements cannot be related.
     * possible are the relationships of the metamodel that accept them.
     */
    static String explain(GraphCell[] selected, ModelJGraph graph, Object[] possible) {
        String type = diagramType(graph);
        String profile = ProfileManager.getActiveProfile();
        List<Entity> entities = new ArrayList<>();
        List<NAryEdge> relationships = new ArrayList<>();
        int lines = 0;
        for (GraphCell cell : selected) {
            if (cell instanceof NAryEdge)
                relationships.add((NAryEdge) cell);
            else if (cell instanceof DefaultEdge)
                lines++;
            else if (cell instanceof DefaultGraphCell && !(cell instanceof DefaultPort)
                     && ((DefaultGraphCell) cell).getUserObject() instanceof Entity)
                entities.add((Entity) ((DefaultGraphCell) cell).getUserObject());
        }

        StringBuilder text = new StringBuilder();
        if (lines > 0) {
            text.append("The selection includes a line of an existing relationship.")
                .append(p("To create a relationship, select only entities. To add an entity to an existing "
                          + "relationship, select the entity and the relationship itself (its label), not its lines."));
        } else if (relationships.size() > 1) {
            text.append("The selection includes ").append(relationships.size()).append(" relationships.")
                .append(p("Entities can only be added to one relationship at a time: select the entities and that relationship."));
        } else if (entities.size() + relationships.size() < 2) {
            text.append("Select at least two entities (or an entity and a relationship) to relate them.");
        } else if (relationships.size() == 1) {
            explainAddition(text, entities, relationships.get(0), type, profile);
        } else {
            explainNew(text, entities, type, profile, possible);
        }
        return html(text.toString());
    }

    /** An entity cannot be added to an existing relationship. */
    private static void explainAddition(StringBuilder text, List<Entity> entities, NAryEdge edge,
                                        String type, String profile) {
        Entity rel = (Entity) edge.getUserObject();
        String relType = rel.getType();
        text.append("These entities cannot be added to the ").append(b(relType)).append(" relationship ")
            .append(q(rel.getId())).append(".");
        StringBuilder items = new StringBuilder();
        for (Entity e : entities) {
            List<String> roles = rolesFor(edge, e.getClass());
            if (roles.isEmpty())
                items.append(li(describe(e) + " cannot take part in " + b(relType) + ": " + ends(edge) + "."));
            else
                items.append(li(describe(e) + " could be the " + roleList(edge, roles) + " of " + b(relType)
                                + ", but that end already has all the elements it admits."));
        }
        text.append(ul(items.toString()));
        if (!offered(type, relType))
            text.append(p("Besides, the " + b(profile) + " profile does not use " + b(relType) + " in "
                          + b(diagramName(type)) + " diagrams."));
    }

    /** A new relationship between the entities is not possible. */
    private static void explainNew(StringBuilder text, List<Entity> entities, String type,
                                   String profile, Object[] possible) {
        text.append(describeAll(entities)).append(" cannot be related in ").append(a(diagramName(type))).append(" diagram");
        if (!ProfileManager.isActive(ProfileManager.PROFILE_INGENIAS))
            text.append(" with the ").append(b(profile)).append(" profile");
        text.append(".");

        // the metamodel admits them, but the profile does not use those relationships here
        List<String> hidden = new ArrayList<>();
        for (Object r : possible)
            if (!offered(type, r.toString()))
                hidden.add(r.toString());
        if (!hidden.isEmpty()) {
            text.append(p("INGENIAS relates them with " + bList(hidden) + ", but the " + b(profile)
                          + " profile does not use " + (hidden.size() == 1 ? "it" : "them") + " in "
                          + b(diagramName(type)) + " diagrams. Model it as the profile expects (see below) or choose "
                          + b(ProfileManager.PROFILE_INGENIAS) + " in the Profiles menu."));
        }

        // what each entity can be related with in this diagram
        List<Class<?>> classes = new ArrayList<>();
        StringBuilder items = new StringBuilder();
        Set<Class<?>> described = new LinkedHashSet<>();
        for (Entity e : entities) {
            classes.add(e.getClass());
            if (!described.add(e.getClass()))
                continue;
            // relationships grouped by the elements they join it with
            java.util.Map<String, List<String>> options = new java.util.LinkedHashMap<>();
            for (String rel : relationshipsOf(type)) {
                if (!offered(type, rel))
                    continue;
                NAryEdge edge = prototype(rel);
                if (edge == null)
                    continue;
                List<String> roles = profileRoles(type, rel, rolesFor(edge, e.getClass()), e.getType());
                if (!roles.isEmpty())
                    options.computeIfAbsent(partners(type, rel, edge, roles, e.getType()), k -> new ArrayList<>()).add(rel);
            }
            DiagramFilter filter = ProfileManager.getActiveFilter();
            if (filter != null && !ProfileManager.isActive(ProfileManager.PROFILE_INGENIAS)
                    && filter.isValidDiagram(type) && !filter.isValidEntity(type, e.getType())) {
                items.append(li("The " + b(profile) + " profile does not use " + b(e.getType()) + " in "
                                + b(diagramName(type)) + " diagrams (this one comes from a model made with another "
                                + "profile or version)."));
            } else if (options.isEmpty()) {
                items.append(li(cap(a(e.getType())) + " takes part in no relationship of " + a(diagramName(type))
                                + " diagram" + (ProfileManager.isActive(ProfileManager.PROFILE_INGENIAS) ? "" : " in this profile") + "."));
            } else {
                List<String> parts = new ArrayList<>();
                for (java.util.Map.Entry<String, List<String>> o : options.entrySet())
                    parts.add(bList(o.getValue()) + (o.getKey().isEmpty() ? "" : " " + o.getKey()));
                items.append(li(cap(a(e.getType())) + " can be related here with " + String.join("; ", parts) + "."));
            }
        }
        if (hidden.isEmpty()) {
            // relationships that accept each of them, but not together
            for (String rel : relationshipsOf(type)) {
                NAryEdge edge = prototype(rel);
                if (edge == null || !offered(type, rel))
                    continue;
                boolean all = true;
                for (Class<?> c : classes)
                    all = all && !profileRoles(type, rel, rolesFor(edge, c), c.getSimpleName()).isEmpty();
                if (all && !fits(edge, classes))
                    items.append(li("All of them can take part in " + b(rel) + ", but not together: " + ends(edge) + "."));
                else if (all && entities.size() == 2 && !pairAllowed(type, rel, edge, entities))
                    items.append(li("The " + b(profile) + " profile only uses " + b(rel) + " in "
                                    + b(diagramName(type)) + " diagrams to join " + rulesText(type, rel) + "."));
            }
        }
        text.append(ul(items.toString()));

        // other diagrams where they can be related
        List<String> elsewhere = new ArrayList<>();
        for (String other : diagramTypes()) {
            if (other.equals(type))
                continue;
            List<String> rels = new ArrayList<>();
            for (String rel : relationshipsOf(other)) {
                if (!offered(other, rel))
                    continue;
                NAryEdge edge = prototype(rel);
                if (edge != null && fits(edge, classes) && entitiesAllowed(other, classes))
                    rels.add(rel);
            }
            if (!rels.isEmpty())
                elsewhere.add(a(diagramName(other)) + " diagram with " + bList(rels));
        }
        if (!elsewhere.isEmpty())
            text.append(p("They can be related in " + String.join("; or in ", elsewhere) + "."));
        else if (mentalHint(classes))
            text.append(p("The beliefs (FrameFact), goals and events of an agent or role are connected to it "
                          + "through its mental state: in an " + b("Agent Model") + " diagram, join the agent or role "
                          + "to a " + b("MentalState") + " with " + b("AHasMS") + " and the MentalState to each "
                          + "element with " + b("AContainsME") + "."));
        else if (hidden.isEmpty())
            text.append(p("No diagram of " + (ProfileManager.isActive(ProfileManager.PROFILE_INGENIAS)
                          ? "INGENIAS" : "this profile") + " has a relationship between them."));
    }

    // ── metamodel queries ──────────────────────────────────────────────────

    private static List<String> diagramTypes() {
        DiagramFilter filter = ProfileManager.getActiveFilter();
        List<String> result = new ArrayList<>();
        for (String d : DIAGRAM_TYPES)
            if (filter == null || ProfileManager.isActive(ProfileManager.PROFILE_INGENIAS) || filter.isValidDiagram(d))
                result.add(d);
        return result;
    }

    @SuppressWarnings("unchecked")
    private static List<String> relationshipsOf(String diagramType) {
        try {
            Class<?> c = Class.forName("ingenias.editor.models." + diagramType + "ModelJGraph");
            Set<String> rels = new LinkedHashSet<>((Vector<String>) c.getMethod("getAllowedRelationships").invoke(null));
            // comments can be attached to anything: they never explain an error
            rels.remove("UMLAnnotatedElement");
            return new ArrayList<>(rels);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private static boolean entitiesAllowed(String diagramType, List<Class<?>> classes) {
        DiagramFilter filter = ProfileManager.getActiveFilter();
        for (Class<?> c : classes) {
            boolean ok;
            if (filter == null || ProfileManager.isActive(ProfileManager.PROFILE_INGENIAS) || !filter.isValidDiagram(diagramType))
                ok = diagramEntities(diagramType).contains(c.getSimpleName());
            else
                ok = filter.isValidEntity(diagramType, c.getSimpleName());
            if (!ok)
                return false;
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    private static List<String> diagramEntities(String diagramType) {
        try {
            Class<?> c = Class.forName("ingenias.editor.models." + diagramType + "ModelJGraph");
            return new ArrayList<>((Vector<String>) c.getMethod("getAllowedEntities").invoke(null));
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /** An empty relationship of a type, to read its ends and the classes they admit. */
    private static NAryEdge prototype(String relationship) {
        try {
            Class<?> entity = Class.forName("ingenias.editor.entities." + relationship);
            Class<?> edge = Class.forName("ingenias.editor.cell." + relationship + "Edge");
            return (NAryEdge) edge.getConstructor(entity).newInstance(new Object[] {null});
        } catch (Exception e) {
            return null;
        }
    }

    /** The ends of a relationship where an element of a class can be. */
    private static List<String> rolesFor(NAryEdge edge, Class<?> c) {
        List<String> result = new ArrayList<>();
        for (String role : edge.getRoles())
            if (admits(edge, role, c))
                result.add(role);
        return result;
    }

    private static boolean admits(NAryEdge edge, String role, Class<?> c) {
        Set<?> classes = edge.getClasses(role);
        if (classes == null)
            return false;
        for (Object name : classes) {
            try {
                if (Class.forName(name.toString()).isAssignableFrom(c))
                    return true;
            } catch (ClassNotFoundException e) {
                // not a class of this editor
            }
        }
        return false;
    }

    /** Whether the elements can take the ends of a new relationship of this kind together. */
    private static boolean fits(NAryEdge edge, List<Class<?>> classes) {
        List<String> roles = new ArrayList<>(edge.getRoles());
        int[] used = new int[roles.size()];
        return assign(edge, roles, used, classes, 0);
    }

    private static boolean assign(NAryEdge edge, List<String> roles, int[] used, List<Class<?>> classes, int i) {
        if (i == classes.size()) {
            for (int r = 0; r < roles.size(); r++) {
                Integer min = edge.getArity(roles.get(r), true);
                if (min != null && used[r] < min)
                    return false;
            }
            return true;
        }
        for (int r = 0; r < roles.size(); r++) {
            Integer max = edge.getArity(roles.get(r), false);
            if (admits(edge, roles.get(r), classes.get(i)) && (max == null || used[r] < max)) {
                used[r]++;
                if (assign(edge, roles, used, classes, i + 1))
                    return true;
                used[r]--;
            }
        }
        return false;
    }

    private static boolean mentalHint(List<Class<?>> classes) {
        boolean mental = false, owner = false;
        for (Class<?> c : classes) {
            mental = mental || isA(c, "MentalEntity");
            owner = owner || isA(c, "Agent") || isA(c, "Role");
        }
        return mental && owner;
    }

    private static boolean isA(Class<?> c, String simpleName) {
        try {
            return Class.forName("ingenias.editor.entities." + simpleName).isAssignableFrom(c);
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /** The ends of a relationship where the connection rules of the active profile admit an element of a type. */
    private static List<String> profileRoles(String diagramType, String relationship, List<String> roles, String entityType) {
        DiagramFilter filter = rules(diagramType);
        if (filter == null)
            return roles;
        List<String> result = new ArrayList<>();
        for (String role : roles) {
            String end = role.endsWith("source") ? "source" : role.endsWith("target") ? "target" : null;
            if (end == null || filter.isValidEnd(diagramType, relationship, end, entityType))
                result.add(role);
        }
        return result;
    }

    /** Whether two entities can be joined by a relationship, one at each end, as the metamodel and the profile admit. */
    private static boolean pairAllowed(String diagramType, String relationship, NAryEdge edge, List<Entity> pair) {
        for (int i = 0; i < 2; i++) {
            Entity s = pair.get(i), t = pair.get(1 - i);
            for (String role : edge.getRoles()) {
                if (!role.endsWith("source") || !admits(edge, role, s.getClass()))
                    continue;
                for (String other : edge.getRoles())
                    if (other.endsWith("target") && admits(edge, other, t.getClass())
                            && connectionAllowed(diagramType, relationship, List.of(s.getType()), List.of(t.getType())))
                        return true;
            }
        }
        return false;
    }

    /** "Task, Plan or Agent with AslCodeComponent; Application with INGENIASCodeComponent". */
    private static String rulesText(String diagramType, String relationship) {
        List<String> parts = new ArrayList<>();
        DiagramFilter filter = rules(diagramType);
        if (filter != null)
            for (String[][] rule : filter.getConnections(diagramType, relationship))
                parts.add(orList(rule[0]) + " (source) with " + orList(rule[1]) + " (target)");
        return String.join("; ", parts);
    }

    private static String orList(String[] names) {
        List<String> bold = new ArrayList<>();
        for (String n : names)
            bold.add(b(n));
        return bold.size() == 1 ? bold.get(0)
               : String.join(", ", bold.subList(0, bold.size() - 1)) + " or " + bold.get(bold.size() - 1);
    }

    // ── text ───────────────────────────────────────────────────────────────

    /**
     * "(with Goal as target)" for the other ends of a relationship: those of the
     * connection rules of the active profile for an element of this type, if the
     * relationship has rules in the diagram.
     */
    private static String partners(String diagramType, String relationship, NAryEdge edge,
                                   List<String> rolesOfEntity, String entityType) {
        DiagramFilter filter = rules(diagramType);
        if (filter == null || filter.getConnections(diagramType, relationship).isEmpty())
            return partners(edge, rolesOfEntity);
        Set<String> others = new LinkedHashSet<>();
        String otherEnd = null;
        for (String role : rolesOfEntity) {
            boolean source = role.endsWith("source");
            otherEnd = source ? "target" : "source";
            for (String[][] rule : filter.getConnections(diagramType, relationship))
                if (Arrays.asList(source ? rule[0] : rule[1]).contains(entityType))
                    others.addAll(Arrays.asList(source ? rule[1] : rule[0]));
        }
        return others.isEmpty() ? "" : "(with " + String.join(" or ", others) + " as " + otherEnd + ")";
    }

    /** "(with Goal as target)" for the other ends of a relationship. */
    private static String partners(NAryEdge edge, List<String> rolesOfEntity) {
        List<String> parts = new ArrayList<>();
        for (String role : edge.getRoles()) {
            if (rolesOfEntity.contains(role) && rolesOfEntity.size() == 1)
                continue;
            parts.add(classList(edge, role) + " as " + roleName(edge, role));
        }
        return parts.isEmpty() ? "" : "(with " + String.join(", ", parts) + ")";
    }

    /** "its source admits Agent or Role; its target admits Goal". */
    private static String ends(NAryEdge edge) {
        List<String> parts = new ArrayList<>();
        for (String role : edge.getRoles())
            parts.add("its " + roleName(edge, role) + " admits " + classList(edge, role));
        return String.join("; ", parts);
    }

    private static String roleList(NAryEdge edge, List<String> roles) {
        List<String> names = new ArrayList<>();
        for (String r : roles)
            names.add(roleName(edge, r));
        return String.join(" or ", names);
    }

    /** source, target... (the role names add a prefix to them). */
    private static String roleName(NAryEdge edge, String role) {
        if (role.endsWith("source"))
            return "source";
        if (role.endsWith("target"))
            return "target";
        return role;
    }

    private static String classList(NAryEdge edge, String role) {
        List<String> names = new ArrayList<>();
        for (Object c : edge.getClasses(role)) {
            String n = c.toString();
            names.add(n.substring(n.lastIndexOf('.') + 1));
        }
        return String.join(" or ", names);
    }

    /** OrganizationModel → Organization Model. */
    private static String diagramName(String type) {
        return type.replaceAll("(?<=[a-z])(?=[A-Z])", " ");
    }

    /** "a Goal", "an Agent", with the name in bold. */
    private static String a(String name) {
        return ("AEIOU".indexOf(Character.toUpperCase(name.charAt(0))) >= 0 ? "an " : "a ") + b(name);
    }

    private static String cap(String s) {
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static String describe(Entity e) {
        return e.getType() + " " + q(e.getId());
    }

    private static String describeAll(List<Entity> entities) {
        List<String> names = new ArrayList<>();
        for (Entity e : entities)
            names.add(describe(e));
        if (names.size() <= 1)
            return String.join("", names);
        return String.join(", ", names.subList(0, names.size() - 1)) + " and " + names.get(names.size() - 1);
    }

    private static String bList(List<String> names) {
        List<String> bold = new ArrayList<>();
        for (String n : names)
            bold.add(b(n));
        return String.join(", ", bold);
    }

    private static String b(String s) {
        return "<b>" + esc(s) + "</b>";
    }

    private static String q(String s) {
        return "“" + esc(s) + "”";
    }

    private static String p(String s) {
        return "<p style='margin-top:6px'>" + s + "</p>";
    }

    private static String ul(String items) {
        return items.isEmpty() ? "" : "<ul style='margin-top:4px; margin-left:16px'>" + items + "</ul>";
    }

    private static String li(String s) {
        return "<li>" + s + "</li>";
    }

    private static String html(String body) {
        return "<html><body style='width:460px'>" + body + "</body></html>";
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
