/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.assistant;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** INGENIAS context shared by all the agents: system prompt and open specification. */
final class PromptContext {

    private static final int MAX_SPEC_CHARS = 60_000;

    private PromptContext() {}

    /**
     * The system prompt: INGENIAS and what the user works with, the context of
     * the agent (with Automatic, the active profile, read on every message).
     */
    static String systemPrompt(AgentConfig cfg) {
        AgentConfig.Context context = (cfg.context == null ? AgentConfig.Context.AUTO : cfg.context).resolve();
        StringBuilder sb = new StringBuilder();
        sb.append("You are an AI assistant integrated in the IDK (INGENIAS Development Kit), ")
          .append("the editor of the INGENIAS methodology for the development of multi-agent systems. ")
          .append("The editor models agents and their mental state (beliefs, goals, tasks), ")
          .append("interactions and protocols between agents, organizations and roles with diagrams, ")
          .append("mental entities (facts, resources, goals) and tasks.\n\n");
        switch (context) {
            case IAF:
                sb.append("The user works with the IAF profile: the run-time code is generated in Java/JADE ")
                  .append("with the INGENIAS Agent Framework (IAF). In an IAF project, gensrc/ holds the code ")
                  .append("generated from the model (rewritten on each generation: it is not edited by hand), ")
                  .append("permsrc/ the code the user writes (bodies of the tasks, tests) and src/ ")
                  .append("auxiliary sources and launchers. In the folder of the project it is compiled with ")
                  .append("../../gradlew compile and run with runjade (the JADE platform) and run.\n\n")
                  .append("You can help to:\n")
                  .append("1. Complete or improve the descriptions of elements of the model.\n")
                  .append("2. Generate, review or debug the JADE/Java code, generated or written by hand.\n")
                  .append("3. Validate the semantic coherence of the model.\n")
                  .append("4. Explain concepts of INGENIAS, the IAF or JADE.\n\n");
                break;
            case AGENTSPEAK:
                sb.append("The user works with the AgentSpeak profile: the code is generated for Jason/JaCaMo ")
                  .append("(JaCaMo 1.3). Each agent is an AgentSpeak program, src/agt/<agent>.asl, with its ")
                  .append("beliefs, goals and rules \"+!goal : context <- body.\"; the rules come ")
                  .append("from the Plans of the agent (WFResponsable, each one satisfies a Goal with GTSatisfies) and ")
                  .append("from its Tasks (WFContainsTask); in the Tasks and Goals Model, a WFProduces or GTCreates from a ")
                  .append("task to a FrameFact is +belief in the body of its rule, a WFConsumes -belief and a ")
                  .append("GTCreates to a Goal !goal. Their code is in the AslCodeComponents of the model, ")
                  .append("between the marks //#start_node and //#end_node of the .asl (what is written outside is lost ")
                  .append("when generating again). The CArtAgO artifacts of the environment are Java classes of src/env ")
                  .append("(or Python modules of src/python) and the internal actions, classes of src/agt. The ")
                  .append("Moise organisation (Organization Model: groups and roles, schemes, missions, goals ")
                  .append("and norms) is generated in src/org/<organisation>.xml, and the .jcm file of the project ")
                  .append("declares agents, artifacts and organisations. It is run with ./gradlew run in the ")
                  .append("folder of the project. The messages between agents are the InteractionUnits of the ")
                  .append("Interaction Model, with a Jason performative (tell, untell, achieve, unachieve, ")
                  .append("askOne, askAll, tellHow, untellHow, askHow): agents or roles send them (UIInitiates) and ")
                  .append("receive them (UIColaborates); each sender has a rule +!unit with the .send, the ")
                  .append("task that sends it (UIExecutes of its UIInitiates) calls !unit and the one that receives it ")
                  .append("(UIExecutes of its UIColaborates) is triggered when it arrives; a tellHow or untellHow sends or ")
                  .append("removes the rules of the task chosen in its PlanLabel. A FrameFact joined with ")
                  .append("CDUsesCode to an AslCodeComponent (Component Diagram) is a rule over the other ")
                  .append("beliefs: belief :- code.\n\n")
                  .append("You can help to:\n")
                  .append("1. Complete or improve the descriptions of elements of the model.\n")
                  .append("2. Write, review or debug the AgentSpeak code (.asl), the CArtAgO artifacts, ")
                  .append("the internal actions and the Moise organisation.\n")
                  .append("3. Validate the semantic coherence of the model.\n")
                  .append("4. Explain concepts of INGENIAS, Jason, CArtAgO, Moise or JaCaMo.\n\n");
                break;
            default:
                sb.append("The user works with the Full INGENIAS profile, which offers all the elements of ")
                  .append("the methodology. From the model the run-time code is generated for the INGENIAS ")
                  .append("Agent Framework (IAF, Java/JADE) or for Jason/JaCaMo (AgentSpeak profile), and its ")
                  .append("documentation in HTML; the IAF and AgentSpeak profiles (Profiles menu) show only ")
                  .append("the elements each generator uses.\n\n")
                  .append("You can help to:\n")
                  .append("1. Complete or improve the descriptions of elements of the model.\n")
                  .append("2. Validate the semantic coherence of the model and choose the right elements and ")
                  .append("relationships of INGENIAS.\n")
                  .append("3. Explain concepts of INGENIAS and of its diagrams.\n")
                  .append("4. Review the code generated or written by hand for the IAF or for JaCaMo.\n\n");
        }
        sb.append("When you propose changes in files, always give the path relative to the ")
          .append("folder of the project and the whole block to change or the whole file.\n");
        if (cfg.keepHistory)
            sb.append("The history/ folder of the project is the record of its history (conversations, proposed ")
              .append("changes and versions of the specification): do not modify it.\n");
        // the agent answers in the language of the tool (Preferences > Language)
        sb.append(ingenias.editor.i18n.Language.spanish()
                  ? "Answer in Spanish, the language the user has chosen for the tool.\n"
                  : "Answer in English, the language the user has chosen for the tool.\n");
        if (cfg.instructions != null && !cfg.instructions.isBlank())
            sb.append("\n").append(cfg.instructions.trim()).append("\n");
        return sb.toString();
    }

    /** The open specification (truncated) and the project folders, or a note saying none is open. */
    static String specText(File spec) {
        StringBuilder sb = new StringBuilder();
        if (spec == null || !spec.exists()) {
            return "There is no specification file open now. "
                   + "The user can open one with File > Load in the editor.\n";
        }
        sb.append("=== SPECIFICATION FILE OPEN NOW ===\n")
          .append("Path: ").append(spec.getAbsolutePath()).append("\n\n");
        try {
            String xml = Files.readString(spec.toPath(), StandardCharsets.UTF_8);
            if (xml.length() > MAX_SPEC_CHARS)
                sb.append(xml, 0, MAX_SPEC_CHARS).append("\n...[truncated because of its length]...\n");
            else
                sb.append(xml);
        } catch (IOException e) {
            sb.append("[The file could not be read: ").append(e.getMessage()).append("]\n");
        }
        File project = projectDir(spec);
        if (project != null) {
            // the folders of an IAF project and those of a JaCaMo project
            String[][] folders = {
                {"gensrc", "Generated code (IAF)"}, {"permsrc", "Code of the user (IAF)"},
                {"src/agt", "AgentSpeak agents"}, {"src/env", "CArtAgO artifacts"},
                {"src/org", "Moise organisations"}, {"src/python", "Python modules"}};
            boolean jacamo = false;
            for (String[] f : folders) {
                File dir = new File(project, f[0]);
                if (dir.exists()) {
                    sb.append("\n").append(f[1]).append(": ").append(dir.getAbsolutePath());
                    jacamo = jacamo || f[0].startsWith("src/");
                }
            }
            File src = new File(project, "src");
            if (src.exists() && !jacamo)
                sb.append("\nSource code: ").append(src.getAbsolutePath());
            File[] jcm = project.listFiles((d, n) -> n.endsWith(".jcm"));
            if (jcm != null)
                for (File f : jcm)
                    sb.append("\nJaCaMo application: ").append(f.getAbsolutePath());
            sb.append("\n");
        }
        sb.append("=== END OF THE SPECIFICATION FILE ===\n");
        return sb.toString();
    }

    /** Project folder of a specification: the parent of spec/ (projects keep models in spec/). */
    static File projectDir(File spec) {
        if (spec == null)
            return null;
        File dir = spec.getAbsoluteFile().getParentFile();
        if (dir != null && dir.getName().equalsIgnoreCase("spec") && dir.getParentFile() != null)
            dir = dir.getParentFile();
        return dir;
    }

    /** Identifies the content of the open specification, to resend it only when it changes. */
    static String specFingerprint(File spec) {
        if (spec == null || !spec.exists())
            return "none";
        return spec.getAbsolutePath() + ":" + spec.lastModified() + ":" + spec.length();
    }
}
