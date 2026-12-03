/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.cell;

import ingenias.editor.entities.NAryEdgeEntity;

/**
 * The UML notation of the links of a relationship, chosen by the name of the
 * relationship in INGENIAS, in every profile:
 *
 *   composition     *Has*, *Contains*, *Decomposes*: AHasMS, OHasMember,
 *                   EHasObservableProperty, IHasSpec, AContainsME,
 *                   EContainsArtifact, WFContainsTask, GTDecomposes(AND/OR),
 *                   ODecomposesGroup, WFDecomposes(WF)... A filled diamond on
 *                   the whole (the source), a plain line to the part.
 *   aggregation     *BelongsTo*: ApplicationBelongsTo, EResourceBelongsTo,
 *                   GroupBelongsToOrganization. A hollow diamond on the whole
 *                   (the source: the group or organization).
 *   generalization  *Inherit*, Generalizes: AInherits, GTInherits,
 *                   ARoleInheritance. A hollow triangle on the parent (the
 *                   target).
 *   realization     *Realizes*, *Satisfies*, *Pursue*: UMLRealizes,
 *                   GTSatisfies, GTPursues, IPursues, UseCasePursues,
 *                   WFPursue. A dashed line, a hollow triangle on what is
 *                   realized (the target).
 *   usage           *Use*, *Consumes*, *Accesses*: WFUses, WFUsesMethod,
 *                   CDUsesCode, AUMLUseProtocol, WFConsumes, Consumes,
 *                   IAccesses. A dashed line, an open arrow on what is used.
 *   dependency      *Depend*, InstanceOf, Extends, Includes, Contribute*:
 *                   GTDepends, GTAndDepends, GTOrDepends, ORoleDependency,
 *                   AInstanceOf, Extends, Includes, Contribute(Positively/
 *                   Negatively). A dashed line, an open arrow on what it
 *                   depends on.
 *
 * Two relationships refine their notation by the entities they join: a
 * GTSatisfies from a Mission to a Goal is an aggregation (the mission groups
 * goals of the tree of its scheme), and with the AgentSpeak profile an
 * AExecutes from an Agent or Role to an ApplicationEventSlots is a composition
 * (the trigger, with its rules, is part of the code of the agent). The other
 * relationships are directed associations: a plain line with an open arrow on
 * the target.
 */
public final class UmlNotation {

    public enum Kind { COMPOSITION, AGGREGATION, GENERALIZATION, REALIZATION, USAGE, DEPENDENCY }

    private UmlNotation() {}

    /** The notation of a relationship by its name, or null for a directed association. */
    public static Kind byName(String type) {
        if (type == null)
            return null;
        if (type.contains("Inherit") || type.equals("Generalizes"))
            return Kind.GENERALIZATION;
        if (type.contains("Realizes") || type.contains("Satisfies") || type.contains("Pursue"))
            return Kind.REALIZATION;
        if (type.matches("^[A-Z]*Has[A-Z].*") || type.contains("Contains") || type.contains("Decomposes"))
            return Kind.COMPOSITION;
        if (type.contains("BelongsTo"))
            return Kind.AGGREGATION;
        if (type.contains("Uses") || type.contains("UseProtocol") || type.contains("Consumes")
                || type.contains("Accesses"))
            return Kind.USAGE;
        if (type.contains("Depend") || type.contains("InstanceOf") || type.equals("Extends")
                || type.equals("Includes") || type.startsWith("Contribute"))
            return Kind.DEPENDENCY;
        return null;
    }

    /** The notation of a relationship: by its name, refined by the entities it joins. */
    public static Kind of(NAryEdgeEntity rel) {
        String type = rel.getType();
        if (type.equals("GTSatisfies") && joins(rel, ingenias.editor.entities.Mission.class,
                                                 ingenias.editor.entities.Goal.class))
            return Kind.AGGREGATION;
        if (type.equals("AExecutes")
                && ingenias.editor.ProfileManager.isActive(ingenias.editor.ProfileManager.PROFILE_AGENTSPEAK)
                && (joins(rel, ingenias.editor.entities.Agent.class, ingenias.editor.entities.ApplicationEventSlots.class)
                    || joins(rel, ingenias.editor.entities.Role.class, ingenias.editor.entities.ApplicationEventSlots.class)))
            return Kind.COMPOSITION;
        return byName(type);
    }

    /** Whether the source and target of a relationship are of these types. */
    private static boolean joins(NAryEdgeEntity rel, Class<?> sourceType, Class<?> targetType) {
        boolean source = false, target = false;
        for (String id : rel.getIds()) {
            try {
                String role = rel.getRole(id);
                Object player = rel.getEntity(id);
                if (isSource(role) && sourceType.isInstance(player))
                    source = true;
                else if (isTarget(role) && targetType.isInstance(player))
                    target = true;
            } catch (ingenias.exception.NotFound e) {
                // a role without player
            }
        }
        return source && target;
    }

    /** Whether a role ("WFUsessource", "GroupBelongsToOrganizationO") is the source end of its relationship. */
    public static boolean isSource(String role) {
        return role != null && (role.endsWith("source") || role.endsWith("sourceRole")
                                || role.endsWith("O") || role.endsWith("ORole"));
    }

    /** Whether a role ("WFUsestarget", "GroupBelongsToOrganizationT") is a target end of its relationship. */
    public static boolean isTarget(String role) {
        return role != null && (role.endsWith("target") || role.endsWith("targetRole")
                                || role.endsWith("T") || role.endsWith("TRole"));
    }

    /** The label of a relationship in the diagrams: its name, «WFUses». */
    public static String label(String type) {
        return "«" + type + "»";
    }
}
