/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.codeproc;

import ingenias.exception.NullEntity;
import ingenias.generator.browser.GraphEntity;
import ingenias.generator.browser.GraphRelationship;
import ingenias.generator.browser.GraphRole;
import ingenias.module.jacamo.JaCaMoNames;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Moise organisations of the AgentSpeak profile (Organization Model), as
 * Moise 1.1 organisational specifications (src/org/&lt;organisation&gt;.xml) and
 * the organisation blocks of the .jcm that create them:
 * <pre>
 *  structural   Role                      role (ARoleInheritance: extends;
 *                                         ORoleDependency: link, in the groups
 *                                         that have the roles)
 *               Organization              root group of the organisation;
 *                                         OHasMember its roles (with their
 *                                         cardinality) and agents
 *               OHasGroup                 its groups (with their cardinality)
 *               OrganizationGroup         group; OHasMember its roles (with
 *                                         their cardinality)
 *  functional   Scheme                    scheme of the Organization (OHasWF)
 *               Mission                   mission of a Scheme (WFDecomposesWF,
 *                                         with its cardinality)
 *               GTSatisfies               goals of the scheme and missions
 *                                         (MinAgents of the Goal: its min)
 *               GTDecomposesAND / OR      plan of a goal: its subgoals in
 *                                         sequence or in parallel / choice
 *  normative    WFParticipates            Role → Mission: norm (obligation or
 *                                         permission, condition, time constraint)
 * </pre>
 * The groups and schemes that are in no Organization go to an organisation
 * named after the project. An agent plays its roles (WFPlays) in the groups
 * that have them (the root group, if the Organization has them); if it is a
 * member (OHasMember) of groups or Organizations, only in those of the
 * organisations it is a member of: in the root group and, in the groups, only
 * those it is a member of (all of them, if it is only a member of the
 * Organization).
 */
class MoiseOrganisation {

    /** What the organisation takes from the generator. */
    interface Context {
        /** The relationships of an entity that the profile uses. */
        GraphRelationship[] relationships(GraphEntity e);

        /** A warning (or an error), once, with a link to the element. */
        void problem(boolean error, String message, String element);
    }

    /** An organisation: its specification and its block of the .jcm. */
    static class Organisation {
        final String id, file;
        final StringBuilder xml = new StringBuilder();
        final StringBuilder jcm = new StringBuilder();

        Organisation(String id) {
            this.id = id;
            this.file = id + ".xml";
        }
    }

    /** The entity at the other end of a relationship, and the role it plays in it. */
    private static class End {
        final GraphEntity entity;
        final GraphRelationship rel;
        final GraphRole role;

        End(GraphEntity entity, GraphRelationship rel, GraphRole role) {
            this.entity = entity;
            this.rel = rel;
            this.role = role;
        }
    }

    private static final Pattern CARDINALITY = Pattern.compile("(\\d+)(\\.\\.(\\d+|\\*))?|\\*");

    private final Context ctx;
    private final String projectName;
    private final List<Organisation> result = new ArrayList<>();

    /** The roles each agent plays in the organisations: agent id → "role in group". */
    private final Map<String, List<String>> agentRoles = new LinkedHashMap<>();
    /** The roles whose links (ORoleDependency) have been generated. */
    private final Set<String> linkSources = new LinkedHashSet<>();
    /** The organisation (its id: the workspace of its artifacts) of each group, scheme, mission and role. */
    private final Map<String, String> organisationOf = new LinkedHashMap<>();
    /** The agents that play a role with norms: they include the obedient plans of Moise. */
    private final Set<String> obedientAgents = new LinkedHashSet<>();
    /** The groups where each role is played: role id → "organisation.group" (the instances of the .jcm). */
    private final Map<String, List<String>> roleGroups = new LinkedHashMap<>();

    MoiseOrganisation(Context ctx, String projectName) {
        this.ctx = ctx;
        this.projectName = projectName;
    }

    List<Organisation> organisations() {
        return result;
    }

    /** The roles of an agent in the groups of the organisations, as the jcm writes them ("clerk in sales"). */
    List<String> rolesOf(String agentId) {
        return agentRoles.getOrDefault(agentId, List.of());
    }

    /**
     * The organisation of a group, scheme, mission or role (the first one, for
     * a role in several), or null: its id is the workspace where JaCaMo creates
     * its artifacts.
     */
    String organisationOf(String elementId) {
        return organisationOf.get(elementId);
    }

    /** Records the organisation of its groups, schemes, their missions and their roles. */
    private void place(Organisation org, GraphEntity root, List<GraphEntity> groups, List<GraphEntity> schemes) {
        if (root != null)
            for (End r : ends(root, "OHasMember", "source", "Role"))
                organisationOf.putIfAbsent(r.entity.getID(), org.id);
        for (GraphEntity g : groups) {
            organisationOf.putIfAbsent(g.getID(), org.id);
            for (End r : ends(g, "OHasMember", "source", "Role"))
                organisationOf.putIfAbsent(r.entity.getID(), org.id);
        }
        for (GraphEntity sc : schemes) {
            organisationOf.putIfAbsent(sc.getID(), org.id);
            for (End m : ends(sc, "WFDecomposesWF", "source", "Mission"))
                organisationOf.putIfAbsent(m.entity.getID(), org.id);
        }
    }

    /**
     * The groups where a role is played, as "organisation.group" (the workspace
     * and the name of the artifact of the group): who plays it is in the play/3
     * of those groups, which an agent sees when it focuses on them.
     */
    List<String> groupsOf(String roleId) {
        return roleGroups.getOrDefault(roleId, List.of());
    }

    /** Whether an agent plays a role that has norms in the organisation. */
    boolean isObedient(String agentId) {
        return obedientAgents.contains(agentId);
    }

    // ── relationships ─────────────────────────────────────────────────────────

    /** The ends of the relationships of a type in which the entity plays the end ("source" or "target"). */
    private List<End> ends(GraphEntity e, String relType, String myEnd) {
        List<End> out = new ArrayList<>();
        for (GraphRelationship rel : ctx.relationships(e)) {
            if (!relType.equals(rel.getType()))
                continue;
            boolean mine = false;
            for (GraphRole r : rel.getRoles())
                if (r.getName().endsWith(myEnd) && id(player(r)).equals(e.getID()))
                    mine = true;
            if (!mine)
                continue;
            for (GraphRole r : rel.getRoles()) {
                GraphEntity other = player(r);
                if (other != null && !other.getID().equals(e.getID()) && !r.getName().endsWith(myEnd))
                    out.add(new End(other, rel, r));
            }
        }
        // in the order they were created (the ids of the relationships are numbers)
        out.sort(Comparator.comparing((End x) -> number(x.rel.getID())).thenComparing(x -> x.entity.getID()));
        return out;
    }

    private List<End> ends(GraphEntity e, String relType, String myEnd, String otherType) {
        List<End> out = new ArrayList<>();
        for (End end : ends(e, relType, myEnd))
            if (otherType.equals(end.entity.getType()))
                out.add(end);
        return out;
    }

    private static long number(String id) {
        try { return Long.parseLong(id.replaceAll("\\D", "")); }
        catch (NumberFormatException ex) { return Long.MAX_VALUE; }
    }

    private static GraphEntity player(GraphRole r) {
        try { return r.getPlayer(); } catch (NullEntity ex) { return null; }
    }

    private static String id(GraphEntity e) {
        return e == null ? "" : e.getID();
    }

    private static String attr(Object element, String name) {
        try {
            String v;
            if (element instanceof GraphRelationship)
                v = ((GraphRelationship) element).getAttributeByName(name).getSimpleValue();
            else if (element instanceof GraphEntity)
                v = ((GraphEntity) element).getAttributeByName(name).getSimpleValue();
            else
                v = ((GraphRole) element).getAttributeByName(name).getSimpleValue();
            return v == null ? "" : v.trim();
        } catch (Exception ex) {
            return "";
        }
    }

    /** min and max attributes of a cardinality ("1", "0..*", "2..5", "*"); max is omitted when unbounded. */
    private static String minMax(String cardinality) {
        String c = cardinality == null ? "" : cardinality.replaceAll("\\s+", "");
        Matcher m = CARDINALITY.matcher(c);
        if (c.isEmpty() || !m.matches())
            c = "1";
        m = CARDINALITY.matcher(c);
        m.matches();
        if (c.equals("*"))
            return " min=\"0\"";
        String min = m.group(1), max = m.group(3) == null ? min : m.group(3);
        return " min=\"" + min + "\"" + (max.equals("*") ? "" : " max=\"" + max + "\"");
    }

    private static String atom(GraphEntity e) {
        return JaCaMoNames.atom(e.getID());
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String q(String id) {
        return "\"" + id + "\"";
    }

    // ── building ──────────────────────────────────────────────────────────────

    /** Builds the organisations of the specification. */
    void build(List<GraphEntity> organizations, List<GraphEntity> groups, List<GraphEntity> schemesOfSpec,
               List<GraphEntity> missionsOfSpec, List<GraphEntity> rolesOfSpec, List<GraphEntity> agents) {
        Set<String> placedGroups = new LinkedHashSet<>(), placedSchemes = new LinkedHashSet<>();
        Map<Organisation, List<GraphEntity>> orgGroups = new LinkedHashMap<>(), orgSchemes = new LinkedHashMap<>();
        Map<Organisation, GraphEntity> orgRoot = new LinkedHashMap<>();
        Map<String, String> groupCardinality = new LinkedHashMap<>();

        for (GraphEntity o : organizations) {
            List<GraphEntity> gs = new ArrayList<>(), ss = new ArrayList<>();
            for (End g : ends(o, "OHasGroup", "source", "OrganizationGroup"))
                if (placedGroups.add(g.entity.getID())) {
                    gs.add(g.entity);
                    groupCardinality.put(g.entity.getID(), attr(g.role, "Cardinality"));
                } else
                    ctx.problem(false, "Group " + q(g.entity.getID()) + " is in more than one Organization; Moise "
                            + "generates it only in the first one", g.entity.getID());
            for (End s : ends(o, "OHasWF", "source", "Scheme"))
                if (placedSchemes.add(s.entity.getID()))
                    ss.add(s.entity);
            if (gs.isEmpty() && ss.isEmpty() && ends(o, "OHasMember", "source").isEmpty())
                continue;
            Organisation org = new Organisation(atom(o));
            orgGroups.put(org, gs);
            orgSchemes.put(org, ss);
            orgRoot.put(org, o);
        }

        // groups and schemes in no Organization
        List<GraphEntity> lonelyGroups = new ArrayList<>(), lonelySchemes = new ArrayList<>();
        for (GraphEntity g : groups)
            if (!placedGroups.contains(g.getID()) && !ends(g, "OHasMember", "source").isEmpty())
                lonelyGroups.add(g);
        for (GraphEntity w : schemesOfSpec)
            if (!placedSchemes.contains(w.getID()) && (!ends(w, "WFDecomposesWF", "source", "Mission").isEmpty()
                    || !ends(w, "GTSatisfies", "source", "Goal").isEmpty()))
                lonelySchemes.add(w);
        for (GraphEntity m : missionsOfSpec) {
            List<End> of = ends(m, "WFDecomposesWF", "target", "Scheme");
            if (of.isEmpty())
                ctx.problem(false, "Mission " + q(m.getID()) + " is in no Scheme (WFDecomposesWF from the scheme to "
                        + "the mission), so it is not generated", m.getID());
            else if (of.size() > 1)
                ctx.problem(false, "Mission " + q(m.getID()) + " is in more than one Scheme; in Moise a mission belongs "
                        + "to one scheme, so it is generated only in " + q(of.get(0).entity.getID()), m.getID());
        }
        if (!lonelyGroups.isEmpty() || !lonelySchemes.isEmpty()) {
            String name = JaCaMoNames.atom(projectName) + "_org";
            for (GraphEntity e : lonelyGroups)
                ctx.problem(false, "Group " + q(e.getID()) + " is in no Organization (OHasGroup), so it is generated in "
                        + "the Moise organisation " + name + ". Join it to an Organization to choose its organisation",
                        e.getID());
            for (GraphEntity e : lonelySchemes)
                ctx.problem(false, "Scheme " + q(e.getID()) + " is in no Organization (OHasWF), so it is generated in "
                        + "the Moise organisation " + name + ". Join it to an Organization to choose its organisation",
                        e.getID());
            Organisation org = new Organisation(name);
            orgGroups.put(org, lonelyGroups);
            orgSchemes.put(org, lonelySchemes);
        }

        for (Organisation org : orgGroups.keySet()) {
            place(org, orgRoot.get(org), orgGroups.get(org), orgSchemes.get(org));
            organisation(org, orgRoot.get(org), orgGroups.get(org), orgSchemes.get(org), groupCardinality, agents);
            result.add(org);
        }
        for (GraphEntity r : rolesOfSpec)
            if (!linkSources.contains(r.getID()) && !ends(r, "ORoleDependency", "source", "Role").isEmpty())
                ctx.problem(false, "Role " + q(r.getID()) + " has links (ORoleDependency) but is in no group or "
                        + "Organization (OHasMember), so its links are not generated", r.getID());
    }

    private void organisation(Organisation org, GraphEntity root, List<GraphEntity> groups, List<GraphEntity> schemes,
                              Map<String, String> groupCardinality, List<GraphEntity> agents) {
        // roles of the root group (OHasMember from the Organization, with the cardinality of the role)
        List<End> rootRoles = root == null ? List.of() : ends(root, "OHasMember", "source", "Role");
        Set<GraphEntity> roles = new LinkedHashSet<>();
        for (End r : rootRoles)
            roles.add(r.entity);
        // roles of each group
        Map<GraphEntity, List<End>> groupRoles = new LinkedHashMap<>();
        for (GraphEntity g : groups) {
            List<End> rs = ends(g, "OHasMember", "source", "Role");
            groupRoles.put(g, rs);
            for (End r : rs)
                roles.add(r.entity);
            if (rs.isEmpty())
                ctx.problem(false, "Group " + q(g.getID()) + " has no roles (OHasMember from the group to a Role), so "
                        + "no agent can play in it", g.getID());
        }

        // missions and norms of the schemes
        StringBuilder fs = new StringBuilder(), ns = new StringBuilder();
        Map<String, Set<String>> schemesOfRole = new LinkedHashMap<>();
        int[] norm = {0};
        Set<String> goalIds = new LinkedHashSet<>(), missionIds = new LinkedHashSet<>();
        Set<GraphEntity> normRoles = new LinkedHashSet<>();
        for (GraphEntity s : schemes)
            scheme(s, fs, ns, norm, roles, normRoles, schemesOfRole, goalIds, missionIds);

        // links between roles (ORoleDependency), in the groups that have the roles (null: the root group)
        Map<GraphEntity, List<String>> groupLinks = new LinkedHashMap<>();
        Set<GraphEntity> linkRoles = new LinkedHashSet<>();
        Set<GraphEntity> sources = new LinkedHashSet<>(roles);
        sources.addAll(normRoles);
        for (GraphEntity from : sources)
            for (End to : ends(from, "ORoleDependency", "source", "Role"))
                link(org, from, to, rootRoles, groups, groupRoles, groupLinks, linkRoles);

        // role definitions: the roles of the groups, of the norms and of the links, and the roles they extend
        List<GraphEntity> defined = new ArrayList<>(roles);
        for (GraphEntity r : linkRoles)
            if (!defined.contains(r))
                defined.add(r);
        for (GraphEntity r : normRoles)
            if (!defined.contains(r))
                defined.add(r);
        for (int i = 0; i < defined.size(); i++)
            for (End parent : ends(defined.get(i), "ARoleInheritance", "source", "Role"))
                if (!defined.contains(parent.entity))
                    defined.add(parent.entity);
        // Moise needs a role defined before the roles that extend it
        List<GraphEntity> ordered = new ArrayList<>();
        for (GraphEntity r : defined)
            parentsFirst(r, ordered, new LinkedHashSet<>());
        defined = ordered;

        StringBuilder x = org.xml;
        x.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        x.append("<!-- Moise organisation ").append(org.id).append(", generated by the IDK from the Organization Model\n");
        x.append("     diagrams of the AgentSpeak profile (rewritten every time the code is generated). -->\n");
        x.append("<organisational-specification id=\"").append(org.id).append("\" os-version=\"0.8\"\n");
        x.append("    xmlns=\"http://moise.sourceforge.net/os\"\n");
        x.append("    xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n");
        x.append("    xsi:schemaLocation=\"http://moise.sourceforge.net/os http://moise.sourceforge.net/xml/os.xsd\">\n\n");

        x.append("<structural-specification>\n");
        x.append("    <role-definitions>\n");
        for (GraphEntity r : defined) {
            List<End> parents = ends(r, "ARoleInheritance", "source", "Role");
            if (parents.isEmpty())
                x.append("        <role id=\"").append(atom(r)).append("\"/>\n");
            else {
                x.append("        <role id=\"").append(atom(r)).append("\">");
                for (End p : parents)
                    x.append(" <extends role=\"").append(atom(p.entity)).append("\"/>");
                x.append(" </role>\n");
            }
        }
        x.append("    </role-definitions>\n\n");
        String rootGroup = org.id;
        x.append("    <group-specification id=\"").append(rootGroup).append("\">\n");
        roles(rootRoles, x, "        ");
        links(groupLinks.get(null), x, "        ");
        if (!groups.isEmpty()) {
            x.append("        <subgroups>\n");
            for (GraphEntity g : groups) {
                x.append("            <group-specification id=\"").append(atom(g)).append("\"")
                 .append(minMax(groupCardinality.get(g.getID()))).append(">\n");
                roles(groupRoles.get(g), x, "                ");
                links(groupLinks.get(g), x, "                ");
                x.append("            </group-specification>\n");
            }
            x.append("        </subgroups>\n");
        }
        x.append("    </group-specification>\n");
        x.append("</structural-specification>\n\n");

        if (fs.length() > 0)
            x.append("<functional-specification>\n").append(fs).append("</functional-specification>\n\n");
        if (ns.length() > 0)
            x.append("<normative-specification>\n").append(ns).append("</normative-specification>\n\n");
        x.append("</organisational-specification>\n");

        // the roles played by the agents (WFPlays), in the groups that have them (the root group,
        // if the Organization has them); the members of groups or Organizations (OHasMember), only
        // in the organisations they are members of: in the root group and in their groups (all, if
        // they are only members of the Organization)
        String rootInstance = rootGroup + "_group";
        for (End r : rootRoles)
            roleGroups.computeIfAbsent(r.entity.getID(), k -> new ArrayList<>()).add(org.id + "." + rootInstance);
        for (GraphEntity g : groups)
            for (End r : groupRoles.get(g))
                roleGroups.computeIfAbsent(r.entity.getID(), k -> new ArrayList<>()).add(org.id + "." + atom(g));
        for (GraphEntity a : agents) {
            Set<String> memberOf = new LinkedHashSet<>();
            for (End g : ends(a, "OHasMember", "target"))
                memberOf.add(g.entity.getID());
            boolean inGroups = groups.stream().anyMatch(g -> memberOf.contains(g.getID()));
            boolean inOrganisation = memberOf.isEmpty() || inGroups || (root != null && memberOf.contains(root.getID()));
            if (!inOrganisation)
                continue;
            for (End played : ends(a, "WFPlays", "source", "Role")) {
                List<String> in = new ArrayList<>();
                if (rootRoles.stream().anyMatch(r -> r.entity.getID().equals(played.entity.getID())))
                    in.add(rootInstance);
                for (GraphEntity g : groups)
                    for (End r : groupRoles.get(g))
                        if (r.entity.getID().equals(played.entity.getID())
                                && (!inGroups || memberOf.contains(g.getID())))
                            in.add(atom(g));
                for (String g : in)
                    agentRoles.computeIfAbsent(a.getID(), k -> new ArrayList<>())
                              .add(atom(played.entity) + " in " + org.id + "." + g);
                if (!in.isEmpty() && hasNorms(played.entity, schemesOfRole))
                    obedientAgents.add(a.getID());
            }
        }

        // the block of the .jcm: the groups (the ones with roles that have norms in a scheme
        // are responsible for it) and the schemes
        StringBuilder j = org.jcm;
        j.append("    organisation ").append(org.id).append(" : ").append(org.file).append(" {\n");
        j.append("        group ").append(rootInstance).append(" : ").append(rootGroup).append(" {\n");
        Set<String> withResponsible = new LinkedHashSet<>();
        for (GraphEntity g : groups) {
            Set<String> responsibleFor = new LinkedHashSet<>();
            for (End r : groupRoles.get(g))
                for (GraphEntity role : withAscendants(r.entity))
                    responsibleFor.addAll(schemesOfRole.getOrDefault(role.getID(), Set.of()));
            j.append("            group ").append(atom(g)).append(" : ").append(atom(g));
            if (responsibleFor.isEmpty())
                j.append("\n");
            else {
                j.append(" {\n                responsible-for: ").append(String.join(", ", responsibleFor))
                 .append("\n            }\n");
                withResponsible.addAll(responsibleFor);
            }
        }
        // the root group: for the schemes of the norms of its roles, and for those of no group
        Set<String> ofRootRoles = new LinkedHashSet<>();
        for (End r : rootRoles)
            for (GraphEntity role : withAscendants(r.entity))
                ofRootRoles.addAll(schemesOfRole.getOrDefault(role.getID(), Set.of()));
        List<String> rootResponsible = new ArrayList<>();
        for (GraphEntity s : schemes)
            if (goalIds.contains("scheme:" + s.getID())
                    && (ofRootRoles.contains(atom(s)) || !withResponsible.contains(atom(s))))
                rootResponsible.add(atom(s));
        if (!rootResponsible.isEmpty())
            j.append("            responsible-for: ").append(String.join(", ", rootResponsible)).append("\n");
        j.append("        }\n");
        for (GraphEntity s : schemes)
            if (goalIds.contains("scheme:" + s.getID()))
                j.append("        scheme ").append(atom(s)).append(" : ").append(atom(s)).append("\n");
        j.append("    }\n");
    }

    /** A link (ORoleDependency) from a role to another, in the groups of the organisation that have them. */
    private void link(Organisation org, GraphEntity from, End to, List<End> rootRoles, List<GraphEntity> groups,
                      Map<GraphEntity, List<End>> groupRoles, Map<GraphEntity, List<String>> groupLinks,
                      Set<GraphEntity> linkRoles) {
        linkSources.add(from.getID());
        String type = attr(to.rel, "LinkType");
        if (!List.of("acquaintance", "communication", "authority").contains(type))
            type = "acquaintance";
        String scope = attr(to.rel, "Scope").equals("inter-group") ? "inter-group" : "intra-group";
        boolean subgroups = attr(to.rel, "ExtendsSubgroups").equalsIgnoreCase("true");
        boolean bidir = attr(to.rel, "BiDirectional").equalsIgnoreCase("true");
        List<GraphEntity> in = new ArrayList<>();
        // the root group (null), if the Organization has the roles
        boolean rootFrom = rootRoles.stream().anyMatch(r -> r.entity.equals(from));
        boolean rootTo = rootRoles.stream().anyMatch(r -> r.entity.equals(to.entity));
        if (rootFrom && (rootTo || scope.equals("inter-group")))
            in.add(null);
        for (GraphEntity g : groups) {
            List<End> rs = groupRoles.get(g);
            boolean hasFrom = rs.stream().anyMatch(r -> r.entity.equals(from));
            boolean hasTo = rs.stream().anyMatch(r -> r.entity.equals(to.entity));
            if (hasFrom && (hasTo || scope.equals("inter-group")))
                in.add(g);
        }
        if (in.isEmpty()) {
            ctx.problem(false, "The " + type + " link (ORoleDependency) from role " + q(from.getID()) + " to role "
                    + q(to.entity.getID()) + " is " + scope + ", but neither the Organization nor a group of "
                    + "organisation " + org.id + " has " + (scope.equals("intra-group") ? "both roles" : "role " + q(from.getID()))
                    + " (OHasMember); it is generated in the root group of the organisation, for its subgroups",
                    from.getID());
            in.add(null);
            subgroups = true;
        }
        String xml = "<link from=\"" + atom(from) + "\" to=\"" + atom(to.entity) + "\" type=\"" + type
                     + "\" scope=\"" + scope + "\" extends-subgroups=\"" + subgroups + "\" bi-dir=\"" + bidir + "\"/>";
        for (GraphEntity g : in)
            groupLinks.computeIfAbsent(g, k -> new ArrayList<>()).add(xml);
        linkRoles.add(from);
        linkRoles.add(to.entity);
    }

    /** The roles of a group, with the cardinality of each one (OHasMember). */
    private static void roles(List<End> roles, StringBuilder x, String indent) {
        if (roles == null || roles.isEmpty())
            return;
        x.append(indent).append("<roles>\n");
        for (End r : roles)
            x.append(indent).append("    <role id=\"").append(atom(r.entity)).append("\"")
             .append(minMax(attr(r.role, "Cardinality"))).append("/>\n");
        x.append(indent).append("</roles>\n");
    }

    private static void links(List<String> links, StringBuilder x, String indent) {
        if (links == null || links.isEmpty())
            return;
        x.append(indent).append("<links>\n");
        for (String l : links)
            x.append(indent).append("    ").append(l).append("\n");
        x.append(indent).append("</links>\n");
    }

    /** The min attribute of a goal (MinAgents): how many of the agents committed have to achieve it. */
    private String min(GraphEntity goal) {
        String v = attr(goal, "MinAgents");
        if (v.isEmpty() || v.equalsIgnoreCase("all"))
            return "";
        if (v.matches("\\d+"))
            return " min=\"" + v + "\"";
        ctx.problem(false, "The MinAgents of goal " + q(goal.getID()) + " is " + q(v) + ", but it is the number of "
                + "agents committed to the goal that have to achieve it (or all); it is generated as all", goal.getID());
        return "";
    }

    /** Adds a role after the roles it extends (a cycle of extensions is warned and broken). */
    private void parentsFirst(GraphEntity role, List<GraphEntity> ordered, Set<String> visiting) {
        if (ordered.contains(role))
            return;
        if (!visiting.add(role.getID())) {
            ctx.problem(false, "Role " + q(role.getID()) + " extends itself through other roles (ARoleInheritance); "
                    + "Moise does not accept it", role.getID());
            return;
        }
        for (End parent : ends(role, "ARoleInheritance", "source", "Role"))
            parentsFirst(parent.entity, ordered, visiting);
        if (!ordered.contains(role))
            ordered.add(role);
        visiting.remove(role.getID());
    }

    private boolean hasNorms(GraphEntity role, Map<String, Set<String>> schemesOfRole) {
        for (GraphEntity r : withAscendants(role))
            if (schemesOfRole.containsKey(r.getID()))
                return true;
        return false;
    }

    /** A role and the roles it extends, directly or through others. */
    private List<GraphEntity> withAscendants(GraphEntity role) {
        List<GraphEntity> out = new ArrayList<>();
        out.add(role);
        for (int i = 0; i < out.size(); i++)
            for (End p : ends(out.get(i), "ARoleInheritance", "source", "Role"))
                if (out.stream().noneMatch(e -> e.getID().equals(p.entity.getID())))
                    out.add(p.entity);
        return out;
    }

    // ── functional and normative specification ────────────────────────────────

    private void scheme(GraphEntity s, StringBuilder fs, StringBuilder ns, int[] norm, Set<GraphEntity> roles,
                        Set<GraphEntity> normRoles, Map<String, Set<String>> schemesOfRole, Set<String> goalIds, Set<String> missionIds) {
        List<End> missions = ends(s, "WFDecomposesWF", "source", "Mission");
        List<GraphEntity> initial = new ArrayList<>();
        for (End g : ends(s, "GTSatisfies", "source", "Goal"))
            initial.add(g.entity);
        Map<GraphEntity, List<GraphEntity>> missionGoals = new LinkedHashMap<>();
        for (End m : missions) {
            List<GraphEntity> gs = new ArrayList<>();
            for (End g : ends(m.entity, "GTSatisfies", "source", "Goal"))
                gs.add(g.entity);
            missionGoals.put(m.entity, gs);
            for (GraphEntity g : gs)
                if (!initial.contains(g))
                    initial.add(g);
        }
        if (initial.isEmpty()) {
            ctx.problem(false, "Scheme " + q(s.getID()) + " has no goals: give it (or its missions) the goals they "
                    + "satisfy with GTSatisfies. It is not generated", s.getID());
            return;
        }
        // the root goal: the goal of the scheme that is not a subgoal of the others
        List<GraphEntity> roots = new ArrayList<>();
        for (GraphEntity g : initial) {
            boolean sub = false;
            for (GraphEntity other : initial)
                if (!other.equals(g) && descendants(other).contains(g.getID()))
                    sub = true;
            if (!sub)
                roots.add(g);
        }
        Set<String> used = new LinkedHashSet<>();
        fs.append("    <scheme id=\"").append(atom(s)).append("\">\n");
        if (roots.size() == 1)
            goal(roots.get(0), fs, "        ", used, s);
        else {
            String root = atom(s) + "_goal";
            List<String> names = new ArrayList<>();
            for (GraphEntity r : roots)
                names.add(r.getID());
            ctx.problem(false, "Scheme " + q(s.getID()) + " has several goals that are not subgoals of one another ("
                    + String.join(", ", names) + "); in Moise a scheme has one goal, so they are generated in parallel "
                    + "as the subgoals of goal " + root + ". Decompose a goal of the scheme into the others "
                    + "(GTDecomposesAND or GTDecomposesOR) to give the plan of the scheme", s.getID());
            fs.append("        <goal id=\"").append(root).append("\">\n");
            fs.append("            <plan operator=\"parallel\">\n");
            for (GraphEntity r : roots)
                goal(r, fs, "                ", used, s);
            fs.append("            </plan>\n");
            fs.append("        </goal>\n");
        }
        goalIds.add("scheme:" + s.getID());

        for (End m : missions) {
            List<GraphEntity> gs = missionGoals.get(m.entity);
            if (gs.isEmpty()) {
                ctx.problem(false, "Mission " + q(m.entity.getID()) + " of scheme " + q(s.getID()) + " has no goals "
                        + "(GTSatisfies from the mission to its goals), so it is not generated", m.entity.getID());
                continue;
            }
            // a mission of more than one scheme is generated in the first (warned in build)
            if (!missionIds.add(m.entity.getID()))
                continue;
            fs.append("        <mission id=\"").append(atom(m.entity)).append("\"")
              .append(minMax(attr(m.role, "Cardinality"))).append(">\n");
            for (GraphEntity g : gs)
                fs.append("            <goal id=\"").append(JaCaMoNames.atom(g.getID())).append("\"/>\n");
            fs.append("        </mission>\n");

            // norms: the roles that have to (or may) commit to the mission
            for (End r : ends(m.entity, "WFParticipates", "target", "Role")) {
                String type = attr(r.rel, "Deontic").toLowerCase();
                if (!type.equals("permission"))
                    type = "obligation";
                if (!roles.contains(r.entity) && roles.stream().noneMatch(x -> withAscendants(x).contains(r.entity)))
                    ctx.problem(false, "Role " + q(r.entity.getID()) + " has a norm on mission " + q(m.entity.getID())
                            + " but neither the Organization nor its groups have it (OHasMember), so no agent plays it there",
                            r.entity.getID());
                ns.append("    <norm id=\"n").append(++norm[0]).append("\" type=\"").append(type)
                  .append("\" role=\"").append(atom(r.entity)).append("\" mission=\"").append(atom(m.entity)).append("\"");
                String condition = attr(r.rel, "Condition"), time = attr(r.rel, "TimeConstraint");
                if (!condition.isEmpty())
                    ns.append(" condition=\"").append(esc(condition)).append("\"");
                if (!time.isEmpty())
                    ns.append(" time-constraint=\"").append(esc(time)).append("\"");
                ns.append("/>\n");
                schemesOfRole.computeIfAbsent(r.entity.getID(), k -> new LinkedHashSet<>()).add(atom(s));
                normRoles.add(r.entity);
            }
        }
        fs.append("    </scheme>\n");

        // norms on the scheme itself, and not on one of its missions
        for (End r : ends(s, "WFParticipates", "target", "Role"))
            ctx.problem(false, "Role " + q(r.entity.getID()) + " participates (WFParticipates) in scheme "
                    + q(s.getID()) + ", but a Moise norm is about a mission: join the role to a mission of the scheme "
                    + "(WFDecomposesWF from the scheme to the Mission)", r.entity.getID());
    }

    /** The subgoals of a goal (GTDecomposesAND or GTDecomposesOR, from the goal), directly or through others. */
    private Set<String> descendants(GraphEntity goal) {
        Set<String> out = new LinkedHashSet<>();
        List<GraphEntity> todo = new ArrayList<>(List.of(goal));
        while (!todo.isEmpty()) {
            GraphEntity g = todo.remove(0);
            for (String rel : new String[] {"GTDecomposesAND", "GTDecomposesOR"})
                for (End sub : ends(g, rel, "source", "Goal"))
                    if (out.add(sub.entity.getID()))
                        todo.add(sub.entity);
        }
        return out;
    }

    /** A goal of a scheme and its plan (its subgoals). */
    private void goal(GraphEntity g, StringBuilder fs, String indent, Set<String> used, GraphEntity scheme) {
        String id = JaCaMoNames.atom(g.getID());
        if (!used.add(g.getID())) {
            ctx.problem(false, "Goal " + q(g.getID()) + " is twice in the plan of scheme " + q(scheme.getID())
                    + " (GTDecomposesAND/OR); in Moise a goal is only once in a scheme, so only its first place is "
                    + "generated", g.getID());
            return;
        }
        List<End> and = ends(g, "GTDecomposesAND", "source", "Goal"), or = ends(g, "GTDecomposesOR", "source", "Goal");
        if (and.isEmpty() && or.isEmpty()) {
            fs.append(indent).append("<goal id=\"").append(id).append("\"").append(min(g)).append("/>\n");
            return;
        }
        String operator;
        List<End> subs;
        if (!and.isEmpty()) {
            Set<String> ops = new LinkedHashSet<>();
            for (End e : and)
                ops.add(attr(e.rel, "Operator").equalsIgnoreCase("parallel") ? "parallel" : "sequence");
            operator = ops.iterator().next();
            if (ops.size() > 1)
                ctx.problem(false, "The GTDecomposesAND of goal " + q(g.getID()) + " have different operators (sequence "
                        + "and parallel); Moise gives a goal one plan, so it is generated as a " + operator,
                        g.getID());
            if (!or.isEmpty())
                ctx.problem(false, "Goal " + q(g.getID()) + " is decomposed with GTDecomposesAND and with "
                        + "GTDecomposesOR; Moise gives a goal one plan, so only the GTDecomposesAND are generated. "
                        + "Put the choice in a subgoal", g.getID());
            subs = and;
        } else {
            operator = "choice";
            subs = or;
        }
        fs.append(indent).append("<goal id=\"").append(id).append("\"").append(min(g)).append(">\n");
        fs.append(indent).append("    <plan operator=\"").append(operator).append("\">\n");
        for (End sub : subs)
            goal(sub.entity, fs, indent + "        ", used, scheme);
        fs.append(indent).append("    </plan>\n");
        fs.append(indent).append("</goal>\n");
    }
}
