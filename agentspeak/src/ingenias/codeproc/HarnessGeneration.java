/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic

    This file is part of HADK, an extension of INGENIAS IDE.

    HADK is free software; you can redistribute it and/or modify it under the
    terms of the GNU General Public License as published by the Free Software
    Foundation; either version 2 of the License, or (at your option) any later
    version.
 */
package ingenias.codeproc;

import ingenias.editor.Log;
import ingenias.generator.browser.Browser;
import ingenias.generator.browser.GraphCollection;
import ingenias.generator.browser.GraphEntity;
import ingenias.generator.browser.GraphRelationship;
import ingenias.generator.harness.HarnessModel;
import ingenias.generator.harness.HarnessRules;
import ingenias.module.jacamo.JaCaMoNames;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * HADK: the code of the harness in a JaCaMo project (AgentSpeak profile).
 *
 *   src/java/harness/                  the runtime: the gate of each agent, the
 *                                      engines (LangChain4j, emulator) and the
 *                                      internal actions harness.* (rewritten)
 *   src/resources/harness/commissions/ what each commission is: its intelligence,
 *   src/resources/harness/capabilities/ tools, policy, outcome (rewritten)
 *   src/resources/harness/emulator/    what the emulator does for each commission
 *                                      (generated once: yours)
 *   src/resources/harness/mcp/         the remote MCP servers (the environment of
 *                                      other nodes) and their operations (rewritten)
 *   in the .asl of each agent          its intelligences, the rules of its
 *                                      commissions (commission, verification,
 *                                      escalation), its tools and confirmations
 */
final class HarnessGeneration {

    /** The version of LangChain4j the projects use. */
    static final String LANGCHAIN4J = "1.24.1";

    /** The version of its MCP client (still published as beta). */
    static final String LANGCHAIN4J_MCP = "1.24.1-beta34";

    private static final String[] RUNTIME = {"Config", "Engine", "EmulatorEngine", "LangChain4jEngine", "Gate",
                                             "Json", "Mcp", "Outcomes", "Work", "commission", "decide", "remote", "reply"};

    private final HarnessModel m;

    private HarnessGeneration(Browser browser) {
        this.m = new HarnessModel(browser);
    }

    /** The harness of a specification, or null if it has none. */
    static HarnessGeneration of(Browser browser) {
        return HarnessRules.hasHarness(browser) ? new HarnessGeneration(browser) : null;
    }

    // ── files of the project ──────────────────────────────────────────────

    void writeFiles(File project) throws IOException {
        for (String f : RUNTIME) {
            InputStream is = getClass().getClassLoader().getResourceAsStream("runtime/harness/" + f + ".java");
            if (is == null)
                throw new IOException("runtime/harness/" + f + ".java is not in the AgentSpeak module (modagentspeak.jar)");
            File target = new File(project, "src/java/harness/" + f + ".java");
            target.getParentFile().mkdirs();
            try (is) {
                Files.copy(is, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        for (GraphEntity c : m.all("Commission")) {
            write(new File(project, "src/resources/harness/commissions/" + atom(c) + ".properties"),
                  commissionProperties(c), true);
            write(new File(project, "src/resources/harness/emulator/" + atom(c) + ".txt"), emulatorScript(c), false);
        }
        for (GraphEntity s : remoteServers())
            write(new File(project, "src/resources/harness/mcp/" + atom(s) + ".properties"), mcpProperties(s), true);
        for (GraphEntity cap : m.all("AgenticCapability")) {
            write(new File(project, "src/resources/harness/capabilities/" + atom(cap) + ".properties"),
                  capabilityProperties(cap), true);
            for (GraphEntity skill : skills(cap)) {
                String content = HarnessModel.attr(skill, "Content");
                if (!content.isBlank())
                    write(new File(project, content), "# Skill " + skill.getID() + "\n\n"
                          + HarnessModel.attrDef(skill, "Description", "Write here the instructions or knowledge of "
                                                 + "this skill.") + "\n", false);
            }
        }
    }

    private static void write(File f, String text, boolean overwrite) throws IOException {
        if (!overwrite && f.exists())
            return;
        f.getParentFile().mkdirs();
        Files.writeString(f.toPath(), text, StandardCharsets.UTF_8);
    }

    private String commissionProperties(GraphEntity c) {
        Map<String, String> p = new LinkedHashMap<>();
        GraphEntity cap = first(m.out(c, "HAssignedTo"));
        p.put("capability", cap == null ? "" : atom(cap));
        p.put("description", HarnessModel.attr(c, "Description"));
        GraphEntity goal = first(m.out(c, "HServes"));
        p.put("goal", goal == null ? "" : atom(goal));
        p.put("goal.description", goal == null ? "" : HarnessModel.attr(goal, "Description"));
        p.put("timeout", HarnessModel.attrDef(c, "Timeout", cap == null ? "60" : HarnessModel.attrDef(cap, "Timeout", "60")));
        p.put("budget", HarnessModel.attr(c, "Budget"));
        GraphEntity policy = first(m.out(c, "HUnderPolicy"));
        p.put("policy", policy == null ? "" : atom(policy));
        p.put("risk", policy == null ? "high" : HarnessModel.attrDef(policy, "RiskThreshold", "medium"));
        p.put("covered", policy == null ? "" : String.join(",", HarnessModel.names(HarnessModel.attr(policy, "CoveredTools"))));
        p.put("defaultResponse", policy == null ? "reject" : HarnessModel.attrDef(policy, "DefaultResponse", "reject"));
        List<String> tools = new ArrayList<>();
        for (HarnessModel.Tool t : m.scope(c, "HScope").values()) {
            String op = opName(t.op());
            tools.add(op);
            p.put("tool." + op + ".artifact", JaCaMoNames.atom(t.app()));
            p.put("tool." + op + ".effect", HarnessModel.attrDef(t.op(), "EffectClass", "readOnly"));
            p.put("tool." + op + ".params", String.join(",", inParams(t.op())));
            p.put("tool." + op + ".description", HarnessModel.attr(t.op(), "Description"));
            GraphEntity server = m.remoteServer(t);
            if (server != null)
                p.put("tool." + op + ".server", atom(server));
        }
        p.put("tools", String.join(",", tools));
        GraphEntity schema = first(m.out(c, "HProduces"));
        p.put("outcome.functor", schema == null ? "outcome" : atom(schema));
        List<String[]> fields = schema == null ? List.of() : fields(schema);
        p.put("outcome.fields", String.join(",", fields.stream().map(f -> f[0]).toList()));
        p.put("outcome.types", String.join(",", fields.stream().map(f -> f[1]).toList()));
        return properties("Commission " + c.getID(), p);
    }

    private String capabilityProperties(GraphEntity cap) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("kind", HarnessModel.attrDef(cap, "Kind", "particular"));
        p.put("engine", HarnessModel.attrDef(cap, "Engine", "LangChain4j"));
        p.put("description", HarnessModel.attr(cap, "Description"));
        p.put("maxIterations", HarnessModel.attrDef(cap, "MaxIterations", "20"));
        p.put("timeout", HarnessModel.attrDef(cap, "Timeout", "60"));
        p.put("costBudget", HarnessModel.attr(cap, "CostBudget"));
        GraphEntity model = first(m.out(cap, "HUsesModel"));
        for (String a : List.of("Provider", "Model", "BaseUrl", "ApiKeyVariable", "Temperature"))
            p.put(Character.toLowerCase(a.charAt(0)) + a.substring(1), model == null
                  ? (a.equals("Provider") ? "emulator" : "") : HarnessModel.attr(model, a));
        List<String> skills = new ArrayList<>();
        for (GraphEntity s : skills(cap))
            if (!HarnessModel.attr(s, "Content").isBlank())
                skills.add(HarnessModel.attr(s, "Content"));
        p.put("skills", String.join(",", skills));
        GraphEntity sandbox = first(m.out(cap, "HRunsIn"));
        p.put("sandbox", sandbox == null ? "" : atom(sandbox));
        p.put("sandbox.kind", sandbox == null ? "inProcess" : HarnessModel.attrDef(sandbox, "Kind", "inProcess"));
        for (String a : List.of("ServerUrl", "Image", "NetworkIsolation"))
            p.put("sandbox." + Character.toLowerCase(a.charAt(0)) + a.substring(1),
                  sandbox == null ? "" : HarnessModel.attr(sandbox, a));
        GraphEntity persona = first(m.out(cap, "HEmbodies"));
        if (persona != null)
            for (String a : List.of("Profile", "Traits", "Values", "DailyRoutine", "Biography"))
                p.put("persona." + (a.equals("DailyRoutine") ? "routine" : a.toLowerCase()),
                      HarnessModel.attr(persona, a));
        return properties("Intelligence " + cap.getID(), p);
    }

    /** The MCP servers of the environment of other nodes (Location remote). */
    private List<GraphEntity> remoteServers() {
        List<GraphEntity> result = new ArrayList<>();
        for (GraphEntity s : m.all("MCPServer"))
            if ("remote".equals(HarnessModel.attr(s, "Location")))
                result.add(s);
        return result;
    }

    private String mcpProperties(GraphEntity s) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("transport", HarnessModel.attrDef(s, "Transport", "http"));
        p.put("endpoint", HarnessModel.attr(s, "Endpoint"));
        p.put("protocolVersion", HarnessModel.attr(s, "ProtocolVersion"));
        p.put("trustLevel", HarnessModel.attr(s, "TrustLevel"));
        p.put("timeout", "30");
        List<String> tools = new ArrayList<>();
        for (GraphRelationship rel : m.relsOf(s, "HExposes", true))
            for (HarnessModel.Tool t : m.tools(rel).values()) {
                String op = opName(t.op());
                if (tools.contains(op))
                    continue;
                tools.add(op);
                p.put("tool." + op + ".application", t.app());
                p.put("tool." + op + ".params", String.join(",", inParams(t.op())));
                p.put("tool." + op + ".effect", HarnessModel.attrDef(t.op(), "EffectClass", "readOnly"));
            }
        p.put("tools", String.join(",", tools));
        return properties("Remote MCP server " + s.getID() + " (the environment of another node)", p);
    }

    private String emulatorScript(GraphEntity c) {
        StringBuilder sb = new StringBuilder();
        sb.append("# What the emulator does for commission ").append(c.getID()).append(" (HADK) when its\n")
          .append("# intelligence runs without a language model: its LLMModel has the provider\n")
          .append("# emulator, HADK_MODEL=emulator, or the key of its model is not set.\n")
          .append("# One line each (generated once: change it as you need):\n")
          .append("#   tool <operation> <argument>, <argument>    calls a tool, through the gate\n")
          .append("#   outcome <field>=<value>; <field>=<value>   the outcome it gives\n")
          .append("#   fail <reason>                              the commission fails\n")
          .append("# A value $last is the result of the last tool it called.\n");
        for (HarnessModel.Tool t : m.scope(c, "HScope").values()) {
            List<String> args = new ArrayList<>();
            for (String param : inParams(t.op()))
                args.add("\"" + param + "\"");
            sb.append("tool ").append(opName(t.op())).append(args.isEmpty() ? "" : " " + String.join(", ", args))
              .append("\n");
        }
        GraphEntity schema = first(m.out(c, "HProduces"));
        if (schema != null) {
            List<String> kv = new ArrayList<>();
            for (String[] f : fields(schema))
                kv.add(f[0] + "=" + (isNumber(f[1]) ? "1" : "emulated " + f[0]));
            sb.append("outcome ").append(String.join("; ", kv)).append("\n");
        }
        return sb.toString();
    }

    // ── AgentSpeak ────────────────────────────────────────────────────────

    /** What a task or plan does for the harness: it issues its commissions (HIssues): !commission_c. */
    List<String[]> actions(GraphEntity element) {
        List<String[]> result = new ArrayList<>();
        for (GraphEntity c : m.out(element, "HIssues")) {
            GraphEntity cap = first(m.out(c, "HAssignedTo"));
            String g = "commission_" + atom(c);
            result.add(new String[] {"!" + g, "!" + g, "commissions " + c.getID() + " to intelligence "
                                     + (cap == null ? "?" : cap.getID()) + " (!" + g + ")", "HIssues"});
        }
        return result;
    }

    /** The harness block of the .asl of an agent (empty if it governs nothing and issues nothing). */
    String rules(GraphEntity agent) {
        List<GraphEntity> caps = m.out(agent, "HGoverns");
        List<GraphEntity> personas = m.out(agent, "HRepresents");
        // the commissions its tasks issue, and the ones they escalate to
        Set<GraphEntity> commissions = new LinkedHashSet<>();
        List<GraphEntity> todo = new ArrayList<>();
        for (GraphEntity c : m.all("Commission"))
            if (m.issuers(c).stream().anyMatch(a -> a.getID().equals(agent.getID())))
                todo.add(c);
        while (!todo.isEmpty()) {
            GraphEntity c = todo.remove(0);
            if (commissions.stream().noneMatch(x -> x.getID().equals(c.getID()))) {
                commissions.add(c);
                todo.addAll(m.out(c, "HEscalatesTo"));
            }
        }
        if (caps.isEmpty() && personas.isEmpty() && commissions.isEmpty())
            return "";
        StringBuilder sb = new StringBuilder();
        sb.append("// --- Harness (HADK): the intelligences it governs and the work it commissions --\n")
          .append("// The agent is their outer harness: it chooses the intelligence, projects its\n")
          .append("// context, limits its tools to the scope of each commission, confirms the\n")
          .append("// risky actions and verifies the outcome against the goal. The runtime is in\n")
          .append("// src/java/harness; what each commission is, in src/resources/harness. A rule\n")
          .append("// with the same trigger in the code of the agent (above) is used instead.\n");
        for (GraphEntity cap : caps) {
            List<String> skills = new ArrayList<>();
            for (GraphEntity s : skills(cap))
                skills.add(atom(s));
            List<String> scope = new ArrayList<>();
            for (HarnessModel.Tool t : m.scope(cap, "HMaxScope").values())
                scope.add(opName(t.op()));
            sb.append("intelligence(").append(atom(cap)).append(", ")
              .append(HarnessModel.attrDef(cap, "Kind", "particular")).append(", [").append(String.join(", ", skills))
              .append("], [").append(String.join(", ", scope)).append("]).\n");
        }
        for (GraphEntity p : personas) {
            sb.append("// the agent represents persona ").append(p.getID()).append(": everything it produces is simulated\n")
              .append("persona(").append(atom(p)).append(", ").append(str(HarnessModel.attr(p, "Traits"))).append(", ")
              .append(str(HarnessModel.attr(p, "Values"))).append(").\n")
              .append("simulated(").append(atom(p)).append(").\n");
            String routine = HarnessModel.attr(p, "DailyRoutine");
            if (!routine.isBlank())
                sb.append("routine(").append(atom(p)).append(", ").append(str(routine)).append(").\n");
        }
        Set<String> tools = new LinkedHashSet<>();
        List<HarnessModel.Tool> toolList = new ArrayList<>();
        for (GraphEntity c : commissions) {
            commissionRules(sb, c);
            for (HarnessModel.Tool t : m.scope(c, "HScope").values())
                if (tools.add(opName(t.op())))
                    toolList.add(t);
        }
        if (!toolList.isEmpty()) {
            sb.append("\n// tools of its commissions: the agent runs them when an intelligence calls them\n")
              .append("// (those of the environment of another node, through its remote MCP server)\n");
            for (HarnessModel.Tool t : toolList) {
                List<String> in = new ArrayList<>();
                for (String p : inParams(t.op()))
                    in.add(variable(p));
                GraphEntity server = m.remoteServer(t);
                if (server != null) {
                    // an operation of the environment of another node: through its remote MCP server
                    sb.append("+!harness_call(Call, ").append(opName(t.op())).append(", [").append(String.join(", ", in))
                      .append("]) <-\n    harness.remote(").append(atom(server)).append(", ").append(opName(t.op()))
                      .append(", [").append(String.join(", ", in)).append("], Result);\n")
                      .append("    harness.reply(Call, Result).\n");
                    continue;
                }
                boolean result = hasResult(t.op());
                List<String> call = new ArrayList<>(in);
                if (result)
                    call.add("Result");
                sb.append("+!harness_call(Call, ").append(opName(t.op())).append(", [").append(String.join(", ", in))
                  .append("]) <-\n    ").append(opName(t.op()))
                  .append(call.isEmpty() ? "" : "(" + String.join(", ", call) + ")").append(";\n")
                  .append("    harness.reply(Call, ").append(result ? "Result" : "done").append(").\n");
            }
            sb.append("-!harness_call(Call, Op, _) <- harness.reply(Call, failed(Op)).\n");
            sb.append("\n// confirmations (ConfirmationPolicy): its DefaultResponse. To decide, write in the\n")
              .append("// code of the agent a rule +!harness_confirm(Call, Commission, Op, Args, Risk)\n")
              .append("// that ends with harness.decide(Call, accept) or harness.decide(Call, reject).\n")
              .append("+!harness_confirm(Call, Commission, Op, Args, Risk) <-\n")
              .append("    .print(\"[harness] \", Commission, \" wants to do \", Op, Args, \" (risk \", Risk, \"): rejected\");\n")
              .append("    harness.decide(Call, reject).\n");
        }
        return sb.toString();
    }

    private void commissionRules(StringBuilder sb, GraphEntity c) {
        String id = atom(c);
        GraphEntity cap = first(m.out(c, "HAssignedTo"));
        GraphEntity goal = first(m.out(c, "HServes"));
        GraphEntity schema = first(m.out(c, "HProduces"));
        sb.append("\n// commission ").append(c.getID()).append(": to intelligence ")
          .append(cap == null ? "?" : cap.getID()).append(goal == null ? "" : ", for goal " + goal.getID()).append("\n");
        List<String> patterns = new ArrayList<>();
        for (GraphEntity proj : m.out(c, "HProjects")) {
            patterns.addAll(patterns(HarnessModel.attr(proj, "BeliefPatterns")));
            patterns.addAll(patterns(HarnessModel.attr(proj, "PersonaMemory")));
        }
        if (patterns.isEmpty())
            sb.append("+!commission_").append(id).append(" <-\n    harness.commission(").append(id)
              .append(", Outcome);\n");
        else
            sb.append("+!commission_").append(id).append(" : harness_ctx(").append(id).append(", Ctx) <-\n")
              .append("    harness.commission(").append(id).append(", Ctx, Outcome);\n");
        sb.append("    !verify_").append(id).append("(Outcome).\n");
        sb.append("-!commission_").append(id).append(" <- !escalate_").append(id).append(".\n");
        // verification against the goal, and the beliefs the outcome becomes
        List<String[]> fields = schema == null ? List.of() : fields(schema);
        String term = (schema == null ? "outcome" : atom(schema))
                      + (fields.isEmpty() ? "" : "(" + String.join(", ", fields.stream().map(f -> variable(f[0])).toList()) + ")");
        String criterion = goal == null ? "" : HarnessModel.attr(goal, "VerificationCriterion");
        sb.append("+!verify_").append(id).append("(Outcome) : Outcome = ").append(term)
          .append(criterion.isBlank() ? "" : " & (" + criterion.replace("\n", " ") + ")").append(" <-\n");
        List<String> updates = new ArrayList<>();
        String annotation = "[source(" + (cap == null ? "intelligence" : atom(cap)) + ")"
                            + (cap != null && "persona".equals(HarnessModel.attr(cap, "Kind")) ? ", simulated" : "") + "]";
        if (schema != null)
            for (GraphRelationship rel : m.relsOf(schema, "HOutcomeUpdates", true)) {
                String template = "";
                try {
                    template = rel.getAttributeByName("LiteralTemplate").getSimpleValue();
                } catch (Exception ex) {
                    // without template
                }
                for (GraphEntity fact : HarnessModel.players(rel, false)) {
                    String t = template == null || template.isBlank()
                               ? atom(fact) + (fields.isEmpty() ? "" : "(" + String.join(", ",
                                   fields.stream().map(f -> variable(f[0])).toList()) + ")")
                               : template.trim();
                    updates.add("+" + t + annotation);
                }
            }
        if (updates.isEmpty())
            updates.add(".print(\"[harness] outcome of " + id + ": \", Outcome)");
        sb.append("    ").append(String.join(";\n    ", updates)).append(".\n");
        sb.append("-!verify_").append(id).append("(Outcome) <-\n    .print(\"[harness] the outcome of ").append(id)
          .append(" does not verify ").append(goal == null ? "its goal" : "goal " + atom(goal))
          .append(": \", Outcome);\n    !escalate_").append(id).append(".\n");
        // escalation (HEscalatesTo), in its Order; the last link: the agent keeps the decision
        List<GraphEntity> next = m.out(c, "HEscalatesTo");
        if (next.isEmpty())
            sb.append("+!escalate_").append(id).append(" <-\n    .print(\"[harness] commission ").append(id)
              .append(" did not succeed: the agent keeps the decision\").\n");
        else
            sb.append("+!escalate_").append(id).append(" <- !commission_").append(atom(next.get(0))).append(".\n");
        if (!patterns.isEmpty()) {
            List<String> parts = new ArrayList<>();
            List<String> lists = new ArrayList<>();
            for (int i = 0; i < patterns.size(); i++) {
                parts.add(".findall(" + patterns.get(i) + ", " + patterns.get(i) + ", L" + i + ")");
                lists.add("L" + i);
            }
            sb.append("harness_ctx(").append(id).append(", Ctx) :-\n    ").append(String.join(" &\n    ", parts));
            if (lists.size() == 1)
                sb.append(" &\n    Ctx = L0.\n");
            else
                sb.append(" &\n    .concat(").append(String.join(", ", lists)).append(", Ctx).\n");
        }
    }

    // ── helpers ───────────────────────────────────────────────────────────

    private List<GraphEntity> skills(GraphEntity cap) {
        List<GraphEntity> result = new ArrayList<>(m.out(cap, "HLoadsSkill"));
        return result;
    }

    /** The fields of an OutcomeSchema: "name:type" separated by commas or lines. */
    static List<String[]> fields(GraphEntity schema) {
        List<String[]> result = new ArrayList<>();
        for (String f : HarnessModel.attr(schema, "Fields").split("[,;\\n]")) {
            if (f.isBlank())
                continue;
            String[] p = f.trim().split("\\s*[:\\s]\\s*", 2);
            result.add(new String[] {JaCaMoNames.javaName(p[0]), p.length > 1 ? p[1].trim() : "String"});
        }
        return result;
    }

    private static List<String> patterns(String text) {
        List<String> result = new ArrayList<>();
        for (String p : text.split("[;\\n]"))
            if (!p.isBlank())
                result.add(p.trim());
        return result;
    }

    private static List<String> inParams(GraphEntity op) {
        List<String> result = new ArrayList<>();
        try {
            GraphCollection params = op.getAttributeByName("Parameter").getCollectionValue();
            for (int i = 0; i < params.size(); i++) {
                GraphEntity param = params.getElementAt(i);
                String name = HarnessModel.attr(param, "Name");
                result.add(JaCaMoNames.javaName(name.isBlank() ? param.getID() : name));
            }
        } catch (Exception ex) {
            // without parameters
        }
        return result;
    }

    private static boolean hasResult(GraphEntity op) {
        String r = HarnessModel.attr(op, "Result");
        return !r.isBlank() && !r.equals("void");
    }

    private static String opName(GraphEntity op) {
        String name = HarnessModel.attr(op, "Name");
        return JaCaMoNames.atom(name.isBlank() ? op.getID() : name);
    }

    private static String atom(GraphEntity e) {
        return JaCaMoNames.atom(e.getID());
    }

    private static String variable(String name) {
        String n = JaCaMoNames.javaName(name);
        return n.isEmpty() ? "V" : Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }

    private static boolean isNumber(String type) {
        return List.of("int", "integer", "long", "double", "float", "number").contains(type.toLowerCase());
    }

    private static String str(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ") + "\"";
    }

    private static GraphEntity first(List<GraphEntity> l) {
        return l.isEmpty() ? null : l.get(0);
    }

    private static String properties(String what, Map<String, String> p) {
        StringBuilder sb = new StringBuilder("# ").append(what)
            .append(": generated by HADK from the Harness Model, rewritten every time\n");
        for (Map.Entry<String, String> e : p.entrySet())
            sb.append(e.getKey()).append('=').append(escape(e.getValue() == null ? "" : e.getValue())).append('\n');
        return sb.toString();
    }

    private static String escape(String v) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < v.length(); i++) {
            char ch = v.charAt(i);
            switch (ch) {
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> { }
                default -> sb.append(i == 0 && ch == ' ' ? "\\ " : String.valueOf(ch));
            }
        }
        return sb.toString();
    }

    static void log(String message) {
        Log.getInstance().logWARNING(message);
    }
}
