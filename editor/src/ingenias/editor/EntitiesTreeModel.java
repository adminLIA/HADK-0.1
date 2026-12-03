/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor;

import ingenias.editor.cell.NAryEdge;
import ingenias.editor.entities.Entity;
import ingenias.editor.entities.NAryEdgeEntity;
import ingenias.editor.entities.RoleEntity;
import ingenias.editor.filters.DiagramFilter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

/**
 * Model of the entities tree: it shows only the folders of the entity types
 * that hold entities of the specification, directly or in the folders of
 * their subtypes (Task when there are Plans). The ObjectManager keeps a folder
 * for every type of the metamodel; the empty ones are not shown, and a folder
 * appears as soon as an entity of its type is created (ObjectManager reloads
 * the model whenever it changes).
 *
 * With the AgentSpeak profile, the entities of the organisation can be
 * expanded to see their relationships, as the Moise specification generated
 * from them: under an organization its groups and schemes; under a group its
 * roles (with their cardinality) and subgroups; under a role the role it
 * extends, its links (ORoleDependency), its goals and its norms (obligation
 * or permission of a mission);
 * under a scheme its missions and goals; under a goal its subgoals (sequence,
 * parallel or choice). Each of these nodes holds the related entity, so it is
 * shown, edited and used as the entity itself.
 *
 * The folders also follow the organisation with the AgentSpeak profile: the
 * folder INGENIASObject is MASMODEL (see ProjectTreeRenderer), and its first
 * nodes are the organizations, with their roles, groups (and theirs), member
 * agents and schemes (with their missions and goals); under a role of the
 * organization or of a group, the agents that play it there (as the Moise
 * organisation: a member of groups or organizations only in those). The
 * organizations, and the groups, roles, schemes and missions that are in one,
 * are no longer in the folders of their types, which keep the rest.
 */
public class EntitiesTreeModel extends DefaultTreeModel {

    /** Relationships shown in the tree, from their source; the text that comes before the target. */
    private static final Map<String, String> ORGANISATION = new LinkedHashMap<>();
    static {
        ORGANISATION.put("OHasGroup", "group");
        ORGANISATION.put("OHasMember", null);        // "role" or "agent"
        ORGANISATION.put("OHasWF", "scheme");
        ORGANISATION.put("WFPlays", "plays");
        ORGANISATION.put("ARoleInheritance", "extends");
        ORGANISATION.put("ORoleDependency", null);   // acquaintance, communication or authority link
        ORGANISATION.put("GTPursues", "pursues");
        ORGANISATION.put("WFParticipates", null);    // obligation or permission
        ORGANISATION.put("WFDecomposesWF", "mission");
        ORGANISATION.put("GTSatisfies", "goal");
        ORGANISATION.put("GTDecomposesAND", null);   // sequence or parallel
        ORGANISATION.put("GTDecomposesOR", "choice");
    }

    /** A node for an entity related with the entity of its parent node. */
    public static class RelatedNode extends DefaultMutableTreeNode {
        private String text;

        RelatedNode(Entity entity, String text, TreeNode parent) {
            super(entity, true);
            this.text = text;
            setParent((javax.swing.tree.MutableTreeNode) parent);
        }

        @Override
        public String toString() {
            return text;
        }
    }

    /** A relationship of an entity: its text in the tree and the entity related. */
    private static class Link {
        final String key, text;
        final Entity target;
        /** Kind of relationship (its place in ORGANISATION) and order of creation (the id of the relationship). */
        final long kind, order;

        Link(String key, String text, Entity target, long kind, long order) {
            this.key = key;
            this.text = text;
            this.target = target;
            this.kind = kind;
            this.order = order;
        }
    }

    private GraphManager gm;

    /** Relationships of each entity, from the diagrams; computed again when the model is reloaded. */
    private Map<Entity, List<Link>> links;

    /** The organisation, from the same relationships (AgentSpeak profile). */
    private final Set<Entity> placed = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Map<Entity, List<Entity>> players = new IdentityHashMap<>();
    private final Map<Entity, Set<Entity>> memberships = new IdentityHashMap<>();
    private final Map<Entity, Entity> organizationOfGroup = new IdentityHashMap<>();
    /** The node of each organization under MASMODEL, kept while the tree is reloaded. */
    private final Map<Entity, RelatedNode> organizationNodes = new IdentityHashMap<>();

    /** The related nodes of each node, kept while the tree is reloaded so that it keeps them expanded. */
    private final Map<TreeNode, Map<String, RelatedNode>> related = new IdentityHashMap<>();

    public EntitiesTreeModel(TreeNode root) {
        super(root);
        // the relationships are shown or hidden when the profile changes (a weak
        // reference, so that the models of the specifications closed are freed)
        java.lang.ref.WeakReference<EntitiesTreeModel> model = new java.lang.ref.WeakReference<>(this);
        ProfileManager.addListener(profile -> {
            EntitiesTreeModel m = model.get();
            if (m != null)
                SwingUtilities.invokeLater(m::reload);
        });
    }

    /** The diagrams from which the relationships of the entities are taken. */
    public void setGraphManager(GraphManager gm) {
        this.gm = gm;
    }

    @Override
    public void reload() {
        synchronized (this) {
            links = null;
        }
        super.reload();
    }

    private static boolean isEntity(Object node) {
        return node instanceof DefaultMutableTreeNode && ((DefaultMutableTreeNode) node).getUserObject() instanceof Entity;
    }

    /**
     * Whether a node is shown: an entity, or a folder with entities in it or in its subfolders.
     * With the AgentSpeak profile, the entities in the organisation are under MASMODEL instead.
     */
    private boolean shown(TreeNode node) {
        if (isMasModel(node) && !organizations().isEmpty())
            return true;
        if (isEntity(node))
            return node instanceof RelatedNode || !placed().contains(((DefaultMutableTreeNode) node).getUserObject());
        for (int i = 0; i < node.getChildCount(); i++)
            if (shown(node.getChildAt(i)))
                return true;
        return false;
    }

    // ── relationships of the organisation (AgentSpeak profile) ────────────────

    // synchronized: the model can be reloaded from other threads than the event one
    private synchronized Map<Entity, List<Link>> links() {
        if (links != null)
            return links;
        links = new IdentityHashMap<>();
        placed.clear();
        players.clear();
        memberships.clear();
        organizationOfGroup.clear();
        if (gm == null || !ProfileManager.isActive(ProfileManager.PROFILE_AGENTSPEAK))
            return links;
        for (Entity o : organizations())
            placed.add(o);
        DiagramFilter filter = ProfileManager.getActiveFilter();
        Map<NAryEdgeEntity, Boolean> relationships = new IdentityHashMap<>();
        try {
            for (ModelJGraph diagram : gm.getUOModels()) {
                String type = diagramType(diagram);
                for (int i = 0; i < diagram.getModel().getRootCount(); i++) {
                    Object cell = diagram.getModel().getRootAt(i);
                    if (!(cell instanceof NAryEdge) || !(((NAryEdge) cell).getUserObject() instanceof NAryEdgeEntity))
                        continue;
                    NAryEdgeEntity rel = (NAryEdgeEntity) ((NAryEdge) cell).getUserObject();
                    if (!ORGANISATION.containsKey(String.valueOf(rel.getType())))
                        continue;
                    // a relationship the profile does not use in its diagram is hidden
                    boolean valid = filter == null || filter.isValidRelationship(type, rel.getType());
                    relationships.merge(rel, valid, Boolean::logicalOr);
                }
            }
        } catch (RuntimeException e) {
            // the diagrams are being loaded: the tree is reloaded when they are
            return links;
        }
        for (Map.Entry<NAryEdgeEntity, Boolean> r : relationships.entrySet())
            if (r.getValue())
                addLinks(r.getKey());
        // by kind of relationship and in the order they were created (the order of the
        // subgoals of a sequence in Moise)
        for (List<Link> l : links.values())
            l.sort(java.util.Comparator.comparingLong((Link x) -> x.kind).thenComparingLong(x -> x.order)
                                       .thenComparing(x -> x.text, String.CASE_INSENSITIVE_ORDER));
        return links;
    }

    private static String diagramType(ModelJGraph diagram) {
        String name = diagram.getClass().getSimpleName();
        int end = name.lastIndexOf("Model");
        return end > 0 ? name.substring(0, end) : name;
    }

    private void addLinks(NAryEdgeEntity rel) {
        String type = rel.getType();
        List<Entity> sources = new ArrayList<>();
        List<String[]> targets = new ArrayList<>();   // cell id, cardinality
        List<Entity> targetEntities = new ArrayList<>();
        for (String id : rel.getIds()) {
            try {
                String role = rel.getRole(id);
                Entity e = rel.getEntity(id);
                if (e == null || role == null)
                    continue;
                if (role.endsWith("source"))
                    sources.add(e);
                else if (role.endsWith("target")) {
                    targetEntities.add(e);
                    targets.add(new String[] {id, cardinality(rel.getRoleEntity(id))});
                }
            } catch (ingenias.exception.NotFound e) {
                // not a player of the relationship any longer
            }
        }
        for (Entity source : sources)
            for (int i = 0; i < targetEntities.size(); i++) {
                Entity target = targetEntities.get(i);
                if (target == source)
                    continue;
                structure(type, source, target);
                String text = prefix(rel, target) + " " + target.getId();
                String card = targets.get(i)[1];
                // the cardinality of a role in a group or Organization, and of a mission (not of an agent)
                if (card != null && (("OHasMember".equals(type) && "Role".equals(target.getType()))
                                     || "WFDecomposesWF".equals(type)))
                    text += " [" + card + "]";
                links.computeIfAbsent(source, k -> new ArrayList<>())
                     .add(new Link(rel.getId() + "/" + target.getId(), text, target,
                                   new ArrayList<>(ORGANISATION.keySet()).indexOf(type), number(rel.getId())));
            }
    }

    /** The organisation: what is placed in it, who plays each role and who is a member of what. */
    private void structure(String type, Entity source, Entity target) {
        switch (type) {
            case "OHasGroup":
                organizationOfGroup.put(target, source);
                placed.add(target);
                break;
            case "OHasMember":
                if ("Role".equals(target.getType()))
                    placed.add(target);
                else if ("Agent".equals(target.getType()))
                    memberships.computeIfAbsent(target, k -> Collections.newSetFromMap(new IdentityHashMap<>())).add(source);
                break;
            case "OHasWF":
                placed.add(target);
                break;
            case "WFDecomposesWF":
                if ("Scheme".equals(source.getType()) && "Mission".equals(target.getType()))
                    placed.add(target);
                break;
            case "WFPlays":
                if ("Role".equals(target.getType()) && "Agent".equals(source.getType()))
                    players.computeIfAbsent(target, k -> new ArrayList<>()).add(source);
                break;
            default:
        }
    }

    private Set<Entity> placed() {
        links();
        return placed;
    }

    /** The organizations of the specification, in the order of their folder. */
    private List<Entity> organizations() {
        List<Entity> out = new ArrayList<>();
        java.util.Enumeration<TreeNode> nodes = ((DefaultMutableTreeNode) getRoot()).depthFirstEnumeration();
        while (nodes.hasMoreElements()) {
            TreeNode n = nodes.nextElement();
            if (isEntity(n) && "Organization".equals(((Entity) ((DefaultMutableTreeNode) n).getUserObject()).getType()))
                out.add((Entity) ((DefaultMutableTreeNode) n).getUserObject());
        }
        return out;
    }

    /** The folder INGENIASObject, shown as MASMODEL with the organizations first (AgentSpeak profile). */
    public static boolean isMasModel(Object node) {
        return ProfileManager.isActive(ProfileManager.PROFILE_AGENTSPEAK)
               && node instanceof DefaultMutableTreeNode
               && "INGENIASObject".equals(((DefaultMutableTreeNode) node).getUserObject())
               && ((DefaultMutableTreeNode) node).getParent() != null
               && ((DefaultMutableTreeNode) node).getParent().getParent() == null;
    }

    /** The nodes of the organizations, the first ones of MASMODEL. */
    private List<RelatedNode> organizationNodes(TreeNode masModel) {
        List<RelatedNode> out = new ArrayList<>();
        Map<Entity, RelatedNode> now = new IdentityHashMap<>();
        for (Entity o : placed().isEmpty() ? List.<Entity>of() : organizations()) {
            RelatedNode n = organizationNodes.get(o);
            if (n == null || n.getParent() != masModel)
                n = new RelatedNode(o, o.getId(), masModel);
            n.text = o.getId();
            now.put(o, n);
            out.add(n);
        }
        organizationNodes.clear();
        organizationNodes.putAll(now);
        return out;
    }

    /**
     * The agents that play a role in the organization or group of the parent of its node: those that
     * are members of nothing, or of that organization (all its groups, if of none of them), or of that group.
     */
    private List<Link> playersHere(TreeNode node, Entity role) {
        List<Link> out = new ArrayList<>();
        TreeNode parent = node.getParent();
        if (!(node instanceof RelatedNode) || !(parent instanceof DefaultMutableTreeNode)
                || !(((DefaultMutableTreeNode) parent).getUserObject() instanceof Entity))
            return out;
        Entity container = (Entity) ((DefaultMutableTreeNode) parent).getUserObject();
        boolean isGroup = "OrganizationGroup".equals(container.getType());
        if (!isGroup && !"Organization".equals(container.getType()))
            return out;
        Entity organization = isGroup ? organizationOfGroup.get(container) : container;
        for (Entity agent : players.getOrDefault(role, List.of())) {
            Set<Entity> of = memberships.getOrDefault(agent, Set.of());
            boolean inGroups = of.stream().anyMatch(g -> organization != null && organizationOfGroup.get(g) == organization);
            boolean inOrganisation = of.isEmpty() || inGroups || of.contains(organization);
            if (!inOrganisation || (isGroup && inGroups && !of.contains(container)))
                continue;
            out.add(new Link("player/" + agent.getId(), "agent " + agent.getId(), agent, -1, 0));
        }
        return out;
    }

    /**
     * The path shown for a node of the ObjectManager: that of its entity in the organisation, if it is
     * there instead of in its folder (AgentSpeak profile), or the path of the node.
     */
    public TreePath visiblePath(TreePath real) {
        Object last = real.getLastPathComponent();
        if (!isEntity(last) || last instanceof RelatedNode || !placed().contains(((DefaultMutableTreeNode) last).getUserObject()))
            return real;
        Object entity = ((DefaultMutableTreeNode) last).getUserObject();
        Object masModel = null;
        for (int i = 0; i < getChildCount(getRoot()); i++)
            if (isMasModel(getChild(getRoot(), i)))
                masModel = getChild(getRoot(), i);
        if (masModel == null)
            return real;
        // breadth first, through the organizations, groups and schemes: the place of the
        // entity in the organisation (not one of its relationships, as the norm of a role)
        List<TreePath> level = new ArrayList<>();
        for (RelatedNode o : organizationNodes((TreeNode) masModel))
            level.add(new TreePath(new Object[] {getRoot(), masModel, o}));
        for (int depth = 0; depth < 5 && !level.isEmpty(); depth++) {
            List<TreePath> next = new ArrayList<>();
            for (TreePath p : level) {
                Object n = p.getLastPathComponent();
                if (((DefaultMutableTreeNode) n).getUserObject() == entity)
                    return p;
                if (!java.util.Arrays.asList("Organization", "OrganizationGroup", "Scheme")
                        .contains(((Entity) ((DefaultMutableTreeNode) n).getUserObject()).getType()))
                    continue;
                for (int i = 0; i < getChildCount(n); i++)
                    next.add(p.pathByAddingChild(getChild(n, i)));
            }
            level = next;
        }
        return real;
    }

    private static long number(String id) {
        try {
            return Long.parseLong(id.replaceAll("\\D", ""));
        } catch (NumberFormatException e) {
            return Long.MAX_VALUE;
        }
    }

    private static String prefix(NAryEdgeEntity rel, Entity target) {
        String fixed = ORGANISATION.get(rel.getType());
        if (fixed != null)
            return fixed;
        switch (rel.getType()) {
            case "OHasMember":
                return "Role".equals(target.getType()) ? "role" : String.valueOf(target.getType()).toLowerCase();
            case "WFParticipates":
                return attribute(rel, "Deontic", "obligation");
            case "GTDecomposesAND":
                return attribute(rel, "Operator", "sequence");
            case "ORoleDependency":
                return attribute(rel, "LinkType", "acquaintance") + " link";
            default:
                return rel.getType();
        }
    }

    /** A text attribute of a relationship, or its default value. */
    private static String attribute(Entity e, String name, String byDefault) {
        try {
            Object v = e.getClass().getField(name).get(e);
            return v == null || v.toString().isBlank() ? byDefault : v.toString().trim();
        } catch (ReflectiveOperationException ex) {
            return byDefault;
        }
    }

    private static String cardinality(RoleEntity role) {
        if (role == null)
            return null;
        try {
            Object v = role.getClass().getField("Cardinality").get(role);
            return v == null || v.toString().isBlank() ? null : v.toString();
        } catch (ReflectiveOperationException ex) {
            return null;
        }
    }

    /** Whether the entity is already in the path of the node (a cycle of relationships). */
    private static boolean inPath(TreeNode node, Entity entity) {
        for (TreeNode n = node; n != null; n = n.getParent())
            if (n instanceof DefaultMutableTreeNode && ((DefaultMutableTreeNode) n).getUserObject() == entity)
                return true;
        return false;
    }

    /** The nodes of the entities related with the entity of a node. */
    private List<RelatedNode> relatedNodes(TreeNode node) {
        Entity entity = (Entity) ((DefaultMutableTreeNode) node).getUserObject();
        List<Link> l = links().get(entity);
        if ("Role".equals(entity.getType())) {
            List<Link> here = playersHere(node, entity);
            if (!here.isEmpty()) {
                here.addAll(l == null ? List.of() : l);
                l = here;
            }
        }
        if (l == null || l.isEmpty() || (node instanceof RelatedNode && inPath(node.getParent(), entity))) {
            related.remove(node);
            return Collections.emptyList();
        }
        Map<String, RelatedNode> old = related.getOrDefault(node, Collections.emptyMap());
        Map<String, RelatedNode> now = new LinkedHashMap<>();
        for (Link link : l) {
            RelatedNode rn = old.get(link.key);
            if (rn == null || rn.getUserObject() != link.target)
                rn = new RelatedNode(link.target, link.text, node);
            rn.text = link.text;
            now.put(link.key, rn);
        }
        related.put(node, now);
        return new ArrayList<>(now.values());
    }

    // ── tree model ────────────────────────────────────────────────────────────

    @Override
    public int getChildCount(Object parent) {
        if (isEntity(parent))
            return relatedNodes((TreeNode) parent).size();
        TreeNode node = (TreeNode) parent;
        int count = isMasModel(parent) ? organizationNodes(node).size() : 0;
        for (int i = 0; i < node.getChildCount(); i++)
            if (shown(node.getChildAt(i)))
                count++;
        return count;
    }

    @Override
    public Object getChild(Object parent, int index) {
        if (isEntity(parent)) {
            List<RelatedNode> l = relatedNodes((TreeNode) parent);
            return index >= 0 && index < l.size() ? l.get(index) : null;
        }
        TreeNode node = (TreeNode) parent;
        int count = -1;
        if (isMasModel(parent)) {
            List<RelatedNode> organizations = organizationNodes(node);
            if (index < organizations.size())
                return organizations.get(index);
            count += organizations.size();
        }
        for (int i = 0; i < node.getChildCount(); i++)
            if (shown(node.getChildAt(i)) && ++count == index)
                return node.getChildAt(i);
        return null;
    }

    @Override
    public int getIndexOfChild(Object parent, Object child) {
        if (parent == null || child == null)
            return -1;
        if (isEntity(parent))
            return relatedNodes((TreeNode) parent).indexOf(child);
        TreeNode node = (TreeNode) parent;
        int count = -1;
        if (isMasModel(parent)) {
            List<RelatedNode> organizations = organizationNodes(node);
            if (organizations.contains(child))
                return organizations.indexOf(child);
            count += organizations.size();
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            TreeNode c = node.getChildAt(i);
            if (shown(c)) {
                count++;
                if (c == child)
                    return count;
            }
        }
        return -1;
    }

    @Override
    public boolean isLeaf(Object node) {
        // an entity without relationships of the organisation; an empty folder
        // is only shown when it is the root
        if (isEntity(node))
            return relatedNodes((TreeNode) node).isEmpty();
        return ((TreeNode) node).isLeaf() && !(isMasModel(node) && !organizationNodes((TreeNode) node).isEmpty());
    }
}
