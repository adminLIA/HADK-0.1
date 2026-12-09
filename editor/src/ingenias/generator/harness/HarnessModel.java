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
 * The harness elements of a specification (HADK), read through the browser of
 * the generators: the relationships of an element as source or target, the
 * tools (Operations of an Application) of a scope, the agents that issue a
 * commission. Shared by the rules (HarnessRules) and the code generators.
 */
public class HarnessModel {

    protected final Browser browser;

    public HarnessModel(Browser browser) {
        this.browser = browser;
    }

    // ── model ──────────────────────────────────────────────────────────────

    /** An operation (Method) of an application. */
    public record Tool(GraphEntity op, String app) {
        public String name() {
            String n = attrOf(op, "Name");
            return n.isBlank() ? op.getID() : n;
        }
        public String key() { return app + "." + name(); }
        public boolean in(Set<String> names) { return names.contains(name()) || names.contains(key()); }
        @Override public String toString() { return "'" + key() + "'"; }
    }

    /** The tools (Operations) of the scope relationships of e (HScope, HMaxScope), by key. */
    public Map<String, Tool> scope(GraphEntity e, String relType) {
        Map<String, Tool> result = new LinkedHashMap<>();
        for (GraphRelationship rel : relsOf(e, relType, true))
            result.putAll(tools(rel));
        return result;
    }

    public Map<String, Tool> tools(GraphRelationship rel) {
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

    /**
     * The remote MCP server (an MCPServer with Location remote) that exposes a
     * tool (HExposes), or null: a tool of such a server is an operation of the
     * environment of another node, which the agent runs through the server.
     */
    public GraphEntity remoteServer(Tool t) {
        for (GraphRelationship rel : rels("HExposes"))
            for (GraphEntity s : players(rel, true))
                if ("remote".equals(attr(s, "Location")) && tools(rel).containsKey(t.key()))
                    return s;
        return null;
    }

    /** The agents responsible for the task or plan that issues the commission. */
    public List<GraphEntity> issuers(GraphEntity c) {
        Map<String, GraphEntity> agents = new LinkedHashMap<>();
        for (GraphEntity task : in(c, "HIssues"))
            for (GraphEntity a : responsible(task, new HashSet<>()))
                agents.put(a.getID(), a);
        return new ArrayList<>(agents.values());
    }

    /** The agents responsible for a task or plan: directly, through a role, or through the plan that contains it. */
    public List<GraphEntity> responsible(GraphEntity task, Set<String> seen) {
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

    public List<GraphEntity> playedRoles(GraphEntity agent) {
        return out(agent, "WFPlays");
    }

    /** The tools a role allows: its AllowedTools, or else the Operations of the WFUses of its tasks. */
    public Set<String> allowedTools(GraphEntity role) {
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

    public boolean hasSatisfactionBeliefs(GraphEntity goal) {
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

    public List<GraphEntity> all(String type) {
        List<GraphEntity> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (GraphEntity e : browser.getAllEntities())
            if (e.getType().equals(type) && seen.add(e.getID()))
                result.add(e);
        return result;
    }

    public List<GraphRelationship> rels(String type) {
        List<GraphRelationship> result = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (GraphEntity e : browser.getAllEntities())
            for (GraphRelationship r : relsOf(e, type, true))
                if (seen.add(r.getID()))
                    result.add(r);
        return result;
    }

    /** The relationships of a type where e is the source (or the target). */
    public List<GraphRelationship> relsOf(GraphEntity e, String type, boolean asSource) {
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

    public static List<GraphEntity> players(GraphRelationship r, boolean source) {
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
    public List<GraphEntity> out(GraphEntity e, String type) {
        return others(e, type, true);
    }

    /** The sources of the relationships of a type where e is the target. */
    public List<GraphEntity> in(GraphEntity e, String type) {
        return others(e, type, false);
    }

    public List<GraphEntity> others(GraphEntity e, String type, boolean asSource) {
        Map<String, GraphEntity> result = new LinkedHashMap<>();
        for (GraphRelationship r : relsOf(e, type, asSource))
            for (GraphEntity p : players(r, !asSource))
                if (!p.getID().equals(e.getID()) || type.equals("HEscalatesTo"))
                    result.put(p.getID(), p);
        return new ArrayList<>(result.values());
    }

    // ── values and reports ─────────────────────────────────────────────────

    public static String attrOf(GraphEntity e, String name) {
        try {
            String v = e.getAttributeByName(name).getSimpleValue();
            return v == null ? "" : v.trim();
        } catch (Exception ex) {
            return "";
        }
    }

    public static String attr(GraphEntity e, String name) {
        return attrOf(e, name);
    }

    public static String attrDef(GraphEntity e, String name, String def) {
        String v = attrOf(e, name);
        return v.isBlank() ? def : v;
    }

    /** The names in a text attribute: separated by commas, spaces or lines. */
    public static Set<String> names(String text) {
        Set<String> result = new HashSet<>();
        for (String s : text.split("[,;\\s]+"))
            if (!s.isBlank())
                result.add(s.trim());
        return result;
    }

    public static Set<String> ids(List<GraphEntity> es) {
        Set<String> result = new HashSet<>();
        for (GraphEntity e : es)
            result.add(e.getID());
        return result;
    }

    public static String q(GraphEntity e) {
        return "'" + e.getID() + "'";
    }

    public static String list(List<Tool> tools) {
        return String.join(", ", tools.stream().map(Tool::toString).toList());
    }

}
