/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic

    This file is part of HADK, an extension of INGENIAS IDE.

    HADK is free software; you can redistribute it and/or modify it under the
    terms of the GNU General Public License as published by the Free Software
    Foundation; either version 2 of the License, or (at your option) any later
    version.
 */
package ingenias.generator.harness;

import ingenias.exception.NullEntity;
import ingenias.generator.browser.Browser;
import ingenias.generator.browser.GraphCollection;
import ingenias.generator.browser.GraphEntity;
import ingenias.generator.browser.GraphRelationship;
import ingenias.generator.browser.GraphRole;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The well-formedness rules of the harness (HADK) that a generator checks
 * before writing code: R1–R11 of the proposal (R12, about the evolution of an
 * inner harness, is checked when an evolved harness is adopted, not here).
 *
 * The tools of a commission or an intelligence are the Operations (Methods
 * of an Application) chosen in its HScope or HMaxScope; a tool is named
 * "operation" or "Application.operation" in the text attributes AllowedTools
 * (Role) and CoveredTools (ConfirmationPolicy).
 */
public final class HarnessRules {

    /** A rule that does not hold: an error stops the generation. */
    public record Problem(String rule, boolean error, String message, String element, String diagram) {
        @Override
        public String toString() {
            return (error ? "ERROR " : "WARNING ") + rule + ": " + message;
        }
    }

    /** The engines that run inside the JVM of the agent: their tools are Java callbacks of the gate. */
    public static final Set<String> JVM_ENGINES = Set.of("LangChain4j", "ADK-Java", "SpringAI");

    private final Browser browser;
    private final List<Problem> problems = new ArrayList<>();

    private HarnessRules(Browser browser) {
        this.browser = browser;
    }

    /** The rules that do not hold in the specification (empty if it has no harness elements). */
    public static List<Problem> check(Browser browser) {
        HarnessRules r = new HarnessRules(browser);
        r.run();
        return r.problems;
    }

    /** True if the specification has elements of the harness. */
    public static boolean hasHarness(Browser browser) {
        for (GraphEntity e : browser.getAllEntities())
            if (e.getType().equals("AgenticCapability") || e.getType().equals("Commission")
                    || e.getType().equals("Persona"))
                return true;
        return false;
    }

    private void run() {
        List<GraphEntity> commissions = all("Commission");
        for (GraphEntity c : commissions) {
            r1ScopeWithinIssuer(c);
            r2GoalIsVerifiable(c);
            r3IrreversibleIsConfirmed(c);
            r4ToolsOnlyThroughGate(c);
            r5ScopeWithinCapability(c);
            r9OutcomeIsTyped(c);
            r11PersonaIsConsistent(c);
        }
        for (GraphEntity cap : all("AgenticCapability")) {
            r6CapabilityIsGoverned(cap);
            r7ParticularIsSpecialised(cap);
        }
        r6IssuerGoverns(commissions);
        r8EscalationAcyclic(commissions);
        for (GraphEntity p : all("Persona"))
            r10PersonaIsGovernedAndDisclosed(p);
    }

    // ── the rules ──────────────────────────────────────────────────────────

    /** R1 ScopeWithinIssuer: the scope of a commission is within the tools of the roles of the agent that issues it. */
    private void r1ScopeWithinIssuer(GraphEntity c) {
        Map<String, Tool> scope = scope(c, "HScope");
        if (scope.isEmpty())
            return;
        List<GraphEntity> issuers = issuers(c);
        if (issuers.isEmpty()) {
            error("R1", c, "Commission " + q(c) + " has tools (HScope) but no task issues it (HIssues): its scope "
                  + "cannot be checked against the roles of an agent");
            return;
        }
        for (GraphEntity agent : issuers) {
            Set<String> allowed = new HashSet<>();
            List<GraphEntity> roles = playedRoles(agent);
            for (GraphEntity role : roles)
                allowed.addAll(allowedTools(role));
            for (Tool t : scope.values())
                if (!t.in(allowed))
                    error("R1", c, "Commission " + q(c) + " can use " + t + " (HScope), but no role that agent "
                          + q(agent) + " plays allows it" + (roles.isEmpty() ? " (it plays no role, WFPlays)" : "")
                          + ": add it to the AllowedTools of one of its roles, or to the Operations of a WFUses of "
                          + "a task of the role, or take it out of the scope");
        }
    }

    /** R2 GoalIsVerifiable: the goal a commission serves can be checked, not only believed. */
    private void r2GoalIsVerifiable(GraphEntity c) {
        List<GraphEntity> goals = out(c, "HServes");
        if (goals.isEmpty())
            error("R2", c, "Commission " + q(c) + " serves no goal (HServes): its outcome cannot be verified");
        for (GraphEntity g : goals)
            if (attr(g, "VerificationCriterion").isBlank() && !hasSatisfactionBeliefs(g))
                error("R2", g, "Goal " + q(g) + ", served by commission " + q(c) + ", has no VerificationCriterion "
                      + "and no GTSatisfies with SatisfactionBeliefs: give it one, so that the agent can check "
                      + "the outcome");
    }

    /** R3 IrreversibleIsConfirmed: every irreversible tool of the scope needs a confirmation. */
    private void r3IrreversibleIsConfirmed(GraphEntity c) {
        List<Tool> irreversible = new ArrayList<>();
        for (Tool t : scope(c, "HScope").values())
            if ("irreversible".equals(attr(t.op, "EffectClass")))
                irreversible.add(t);
        if (irreversible.isEmpty())
            return;
        List<GraphEntity> policies = out(c, "HUnderPolicy");
        if (policies.isEmpty()) {
            error("R3", c, "Commission " + q(c) + " can use irreversible tools (" + list(irreversible) + ") but has "
                  + "no ConfirmationPolicy (HUnderPolicy)");
            return;
        }
        Set<String> covered = new HashSet<>();
        for (GraphEntity p : policies)
            covered.addAll(names(attr(p, "CoveredTools")));
        for (Tool t : irreversible)
            if (!t.in(covered))
                error("R3", c, "Irreversible tool " + t + " of commission " + q(c) + " is not in the CoveredTools of "
                      + "its ConfirmationPolicy " + q(policies.get(0)) + ": the agent must confirm it");
    }

    /** R4 ToolsOnlyThroughGate: an engine outside the JVM only reaches the tools through an MCP server. */
    private void r4ToolsOnlyThroughGate(GraphEntity c) {
        for (GraphEntity cap : out(c, "HAssignedTo")) {
            String engine = attrDef(cap, "Engine", "LangChain4j");
            if (JVM_ENGINES.contains(engine))
                continue;   // its tools are Java callbacks of the gate, generated from the scope
            Set<String> exposed = new HashSet<>();
            for (GraphRelationship rel : rels("HExposes"))
                for (Tool t : tools(rel).values())
                    exposed.add(t.key());
            for (Tool t : scope(c, "HScope").values()) {
                if (!exposed.contains(t.key()))
                    error("R4", c, "Commission " + q(c) + " is carried out by " + q(cap) + " (engine " + engine
                          + ", outside the JVM), but its tool " + t + " is not exposed by an MCPServer (HExposes): "
                          + "it could only reach it without passing through the gate");
                else if (!"yes".equals(attr(t.op, "ExposeMCP")))
                    warning("R4", c, "Tool " + t + " is exposed by an MCPServer but its ExposeMCP is not yes");
            }
        }
    }

    /** R5 ScopeWithinCapability: the scope of a commission is within the maximum scope of its intelligence. */
    private void r5ScopeWithinCapability(GraphEntity c) {
        Map<String, Tool> scope = scope(c, "HScope");
        List<GraphEntity> caps = out(c, "HAssignedTo");
        if (caps.isEmpty()) {
            error("R5", c, "Commission " + q(c) + " is assigned to no intelligence (HAssignedTo)");
            return;
        }
        for (GraphEntity cap : caps) {
            Map<String, Tool> max = scope(cap, "HMaxScope");
            for (Tool t : scope.values())
                if (!max.containsKey(t.key()))
                    error("R5", c, "Commission " + q(c) + " can use " + t + " (HScope), but it is not in the maximum "
                          + "scope of intelligence " + q(cap) + " (HMaxScope)");
        }
    }

    /** R6 CapabilityIsGoverned: every intelligence is governed by an agent. */
    private void r6CapabilityIsGoverned(GraphEntity cap) {
        if (in(cap, "HGoverns").isEmpty())
            error("R6", cap, "Intelligence " + q(cap) + " is governed by no agent (HGoverns)");
    }

    /** R6, second part: the agent that issues a commission governs the intelligence it is assigned to. */
    private void r6IssuerGoverns(List<GraphEntity> commissions) {
        for (GraphEntity c : commissions)
            for (GraphEntity cap : out(c, "HAssignedTo")) {
                Set<String> governors = ids(in(cap, "HGoverns"));
                for (GraphEntity agent : issuers(c))
                    if (!governors.contains(agent.getID()))
                        error("R6", c, "Commission " + q(c) + " is issued by agent " + q(agent) + " but is assigned to "
                              + "intelligence " + q(cap) + ", which that agent does not govern (HGoverns)");
            }
    }

    /** R7 ParticularIsSpecialised: a particular intelligence has skills or a smaller scope than a generic one. */
    private void r7ParticularIsSpecialised(GraphEntity cap) {
        if (!"particular".equals(attrDef(cap, "Kind", "particular")))
            return;
        if (!out(cap, "HLoadsSkill").isEmpty())
            return;
        Set<String> mine = scope(cap, "HMaxScope").keySet();
        for (GraphEntity agent : in(cap, "HGoverns"))
            for (GraphEntity other : out(agent, "HGoverns"))
                if ("generic".equals(attr(other, "Kind"))) {
                    Set<String> generic = scope(other, "HMaxScope").keySet();
                    if (generic.containsAll(mine) && generic.size() > mine.size())
                        return;
                }
        error("R7", cap, "Intelligence " + q(cap) + " is particular but loads no skill (HLoadsSkill) and its maximum "
              + "scope is not smaller than the one of a generic intelligence of the same agent: specialise it");
    }

    /** R8 EscalationAcyclic: escalation has no cycles and its last link falls back on the agent. */
    private void r8EscalationAcyclic(List<GraphEntity> commissions) {
        Map<String, List<GraphEntity>> next = new HashMap<>();
        for (GraphEntity c : commissions)
            next.put(c.getID(), out(c, "HEscalatesTo"));
        Set<String> done = new HashSet<>();
        for (GraphEntity c : commissions)
            cycle(c, next, new LinkedHashSet<>(), done);
        // the last link of a chain: a generic intelligence, or a confirmation raised to a human role
        for (GraphEntity c : commissions) {
            if (in(c, "HEscalatesTo").isEmpty() || !next.get(c.getID()).isEmpty())
                continue;
            boolean generic = out(c, "HAssignedTo").stream().anyMatch(cap -> "generic".equals(attr(cap, "Kind")));
            boolean human = out(c, "HUnderPolicy").stream().anyMatch(p -> !out(p, "HConfirmationEscalatesTo").isEmpty());
            if (!generic && !human)
                warning("R8", c, "Commission " + q(c) + " is the last link of an escalation (HEscalatesTo) but is "
                        + "neither assigned to a generic intelligence nor raises its confirmations to a human role: "
                        + "if it fails, the agent keeps the decision (sovereignty fallback) with no further help");
        }
    }

    private void cycle(GraphEntity c, Map<String, List<GraphEntity>> next, LinkedHashSet<String> path, Set<String> done) {
        if (done.contains(c.getID()))
            return;
        if (!path.add(c.getID())) {
            List<String> loop = new ArrayList<>(path);
            loop = loop.subList(loop.indexOf(c.getID()), loop.size());
            error("R8", c, "The escalation of commissions has a cycle: " + String.join(" → ", loop) + " → " + c.getID());
            return;
        }
        for (GraphEntity n : next.getOrDefault(c.getID(), List.of()))
            cycle(n, next, path, done);
        path.remove(c.getID());
        done.add(c.getID());
    }

    /** R9 OutcomeIsTyped: every commission has a typed outcome that updates beliefs with their source. */
    private void r9OutcomeIsTyped(GraphEntity c) {
        List<GraphEntity> schemas = out(c, "HProduces");
        if (schemas.isEmpty()) {
            error("R9", c, "Commission " + q(c) + " has no OutcomeSchema (HProduces)");
            return;
        }
        for (GraphEntity s : schemas) {
            if (out(s, "HOutcomeUpdates").isEmpty())
                error("R9", s, "OutcomeSchema " + q(s) + " of commission " + q(c) + " updates no belief "
                      + "(HOutcomeUpdates)");
            if (attr(s, "SourceAnnotation").isBlank())
                error("R9", s, "OutcomeSchema " + q(s) + " has no SourceAnnotation: the beliefs it produces must say "
                      + "where they come from");
        }
    }

    /** R10 PersonaIsGovernedAndDisclosed. */
    private void r10PersonaIsGovernedAndDisclosed(GraphEntity p) {
        int represented = in(p, "HRepresents").size();
        if (represented != 1)
            error("R10", p, "Persona " + q(p) + " must be represented by exactly one agent (HRepresents); it is by "
                  + represented);
        long embodied = in(p, "HEmbodies").stream().filter(cap -> "persona".equals(attr(cap, "Kind"))).count();
        if (embodied != 1)
            error("R10", p, "Persona " + q(p) + " must be embodied by exactly one intelligence of Kind persona "
                  + "(HEmbodies); it is by " + embodied);
        if (!"yes".equals(attrDef(p, "Disclosure", "yes")))
            error("R10", p, "Persona " + q(p) + " must disclose that it is simulated (Disclosure = yes)");
        if ("realPerson".equals(attr(p, "Provenance")) && attr(p, "Consent").isBlank())
            error("R10", p, "Persona " + q(p) + " is based on a real person but has no recorded Consent");
    }

    /** R11 PersonaIsConsistent: what a persona does is checked against its profile. */
    private void r11PersonaIsConsistent(GraphEntity c) {
        for (GraphEntity cap : out(c, "HAssignedTo")) {
            if (!"persona".equals(attr(cap, "Kind")))
                continue;
            for (GraphEntity g : out(c, "HServes"))
                if (attr(g, "VerificationCriterion").isBlank())
                    error("R11", g, "Commission " + q(c) + " is carried out by persona intelligence " + q(cap)
                          + ": goal " + q(g) + " needs a VerificationCriterion of coherence with the profile");
            for (GraphEntity p : out(cap, "HEmbodies"))
                if (attr(p, "PlausibilityCriteria").isBlank())
                    error("R11", p, "Persona " + q(p) + " has no PlausibilityCriteria: say how its plausibility is "
                          + "validated");
        }
    }

    // ── model ──────────────────────────────────────────────────────────────

    /** An operation (Method) of an application. */
    private record Tool(GraphEntity op, String app) {
        String name() {
            String n = attrOf(op, "Name");
            return n.isBlank() ? op.getID() : n;
        }
        String key() { return app + "." + name(); }
        boolean in(Set<String> names) { return names.contains(name()) || names.contains(key()); }
        @Override public String toString() { return "'" + key() + "'"; }
    }

    /** The tools (Operations) of the scope relationships of e (HScope, HMaxScope), by key. */
    private Map<String, Tool> scope(GraphEntity e, String relType) {
        Map<String, Tool> result = new LinkedHashMap<>();
        for (GraphRelationship rel : relsOf(e, relType, true))
            result.putAll(tools(rel));
        return result;
    }

    private Map<String, Tool> tools(GraphRelationship rel) {
        Map<String, Tool> result = new LinkedHashMap<>();
        String app = "";
        for (GraphEntity t : players(rel, false))
            app = t.getID();
        try {
            GraphCollection ops = rel.getAttributeByName("Operations").getCollectionValue();
            for (int i = 0; i < ops.size(); i++) {
                Tool t = new Tool(ops.getElementAt(i), app);
                result.put(t.key(), t);
            }
        } catch (Exception ex) {
            // without Operations
        }
        return result;
    }

    /** The agents responsible for the task or plan that issues the commission. */
    private List<GraphEntity> issuers(GraphEntity c) {
        Map<String, GraphEntity> agents = new LinkedHashMap<>();
        for (GraphEntity task : in(c, "HIssues"))
            for (GraphEntity a : responsible(task, new HashSet<>()))
                agents.put(a.getID(), a);
        return new ArrayList<>(agents.values());
    }

    /** The agents responsible for a task or plan: directly, through a role, or through the plan that contains it. */
    private List<GraphEntity> responsible(GraphEntity task, Set<String> seen) {
        List<GraphEntity> result = new ArrayList<>();
        if (!seen.add(task.getID()))
            return result;
        for (GraphEntity r : in(task, "WFResponsable")) {
            if (r.getType().equals("Agent"))
                result.add(r);
            else if (r.getType().equals("Role"))
                result.addAll(in(r, "WFPlays"));
        }
        for (GraphEntity plan : in(task, "WFContainsTask"))
            result.addAll(responsible(plan, seen));
        return result;
    }

    private List<GraphEntity> playedRoles(GraphEntity agent) {
        return out(agent, "WFPlays");
    }

    /** The tools a role allows: its AllowedTools, or else the Operations of the WFUses of its tasks. */
    private Set<String> allowedTools(GraphEntity role) {
        Set<String> explicit = names(attr(role, "AllowedTools"));
        if (!explicit.isEmpty())
            return explicit;
        Set<String> derived = new HashSet<>();
        for (GraphEntity task : out(role, "WFResponsable"))
            for (GraphRelationship rel : relsOf(task, "WFUses", true))
                for (Tool t : tools(rel).values())
                    derived.add(t.key());
        return derived;
    }

    private boolean hasSatisfactionBeliefs(GraphEntity goal) {
        for (GraphRelationship rel : relsOf(goal, "GTSatisfies", false))
            try {
                if (rel.getAttributeByName("SatisfactionBeliefs").getCollectionValue().size() > 0)
                    return true;
            } catch (Exception ex) {
                // without SatisfactionBeliefs
            }
        return false;
    }

    // ── navigation ─────────────────────────────────────────────────────────

    private List<GraphEntity> all(String type) {
        List<GraphEntity> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (GraphEntity e : browser.getAllEntities())
            if (e.getType().equals(type) && seen.add(e.getID()))
                result.add(e);
        return result;
    }

    private List<GraphRelationship> rels(String type) {
        List<GraphRelationship> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (GraphEntity e : browser.getAllEntities())
            for (GraphRelationship r : relsOf(e, type, true))
                if (seen.add(r.getID()))
                    result.add(r);
        return result;
    }

    /** The relationships of a type where e is the source (or the target). */
    private List<GraphRelationship> relsOf(GraphEntity e, String type, boolean asSource) {
        List<GraphRelationship> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Object o : e.getAllRelationships()) {
            if (!(o instanceof GraphRelationship))
                continue;
            GraphRelationship r = (GraphRelationship) o;
            if (!type.equals(r.getType()) || !seen.add(r.getID()))
                continue;
            for (GraphEntity p : players(r, asSource))
                if (p.getID().equals(e.getID())) {
                    result.add(r);
                    break;
                }
        }
        return result;
    }

    private static List<GraphEntity> players(GraphRelationship r, boolean source) {
        List<GraphEntity> result = new ArrayList<>();
        for (GraphRole role : r.getRoles()) {
            if (role.getName().endsWith("source") != source)
                continue;
            try {
                GraphEntity p = role.getPlayer();
                if (p != null)
                    result.add(p);
            } catch (NullEntity ex) {
                // a role without player
            }
        }
        return result;
    }

    /** The targets of the relationships of a type where e is the source. */
    private List<GraphEntity> out(GraphEntity e, String type) {
        return others(e, type, true);
    }

    /** The sources of the relationships of a type where e is the target. */
    private List<GraphEntity> in(GraphEntity e, String type) {
        return others(e, type, false);
    }

    private List<GraphEntity> others(GraphEntity e, String type, boolean asSource) {
        Map<String, GraphEntity> result = new LinkedHashMap<>();
        for (GraphRelationship r : relsOf(e, type, asSource))
            for (GraphEntity p : players(r, !asSource))
                if (!p.getID().equals(e.getID()) || type.equals("HEscalatesTo"))
                    result.put(p.getID(), p);
        return new ArrayList<>(result.values());
    }

    // ── values and reports ─────────────────────────────────────────────────

    static String attrOf(GraphEntity e, String name) {
        try {
            String v = e.getAttributeByName(name).getSimpleValue();
            return v == null ? "" : v.trim();
        } catch (Exception ex) {
            return "";
        }
    }

    private static String attr(GraphEntity e, String name) {
        return attrOf(e, name);
    }

    private static String attrDef(GraphEntity e, String name, String def) {
        String v = attrOf(e, name);
        return v.isBlank() ? def : v;
    }

    /** The names in a text attribute: separated by commas, spaces or lines. */
    private static Set<String> names(String text) {
        Set<String> result = new HashSet<>();
        for (String s : text.split("[,;\\s]+"))
            if (!s.isBlank())
                result.add(s.trim());
        return result;
    }

    private static Set<String> ids(List<GraphEntity> es) {
        Set<String> result = new HashSet<>();
        for (GraphEntity e : es)
            result.add(e.getID());
        return result;
    }

    private static String q(GraphEntity e) {
        return "'" + e.getID() + "'";
    }

    private static String list(List<Tool> tools) {
        return String.join(", ", tools.stream().map(Tool::toString).toList());
    }

    private void error(String rule, GraphEntity e, String message) {
        add(rule, true, e, message);
    }

    private void warning(String rule, GraphEntity e, String message) {
        add(rule, false, e, message);
    }

    private void add(String rule, boolean error, GraphEntity e, String message) {
        // the diagram of one of its relationships, to open it from the message
        String diagram = "";
        try {
            for (Object o : e.getAllRelationships())
                if (o instanceof GraphRelationship) {
                    diagram = ((GraphRelationship) o).getGraph().getName();
                    break;
                }
        } catch (Exception ex) {
            // an entity without relationships
        }
        Problem p = new Problem(rule, error, rule + " " + message, e.getID(), diagram);
        for (Problem old : problems)
            if (old.message().equals(p.message()))
                return;
        problems.add(p);
    }

    /** The rules in short, for messages and documentation. */
    public static final List<String> RULES = Arrays.asList(
        "R1 ScopeWithinIssuer", "R2 GoalIsVerifiable", "R3 IrreversibleIsConfirmed", "R4 ToolsOnlyThroughGate",
        "R5 ScopeWithinCapability", "R6 CapabilityIsGoverned", "R7 ParticularIsSpecialised",
        "R8 EscalationAcyclic", "R9 OutcomeIsTyped", "R10 PersonaIsGovernedAndDisclosed", "R11 PersonaIsConsistent");
}
