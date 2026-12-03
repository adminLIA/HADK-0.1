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
     * the agent (with Automático, the active profile, read on every message).
     */
    static String systemPrompt(AgentConfig cfg) {
        AgentConfig.Context context = (cfg.context == null ? AgentConfig.Context.AUTO : cfg.context).resolve();
        StringBuilder sb = new StringBuilder();
        sb.append("Eres un asistente de IA integrado en el IDK (INGENIAS Development Kit), ")
          .append("el editor de la metodología INGENIAS para el desarrollo de sistemas multi-agente. ")
          .append("El editor permite modelar agentes y su estado mental (creencias, objetivos, tareas), ")
          .append("interacciones y protocolos entre agentes, organizaciones y roles usando diagramas, ")
          .append("entidades mentales (hechos, recursos, objetivos) y tareas.\n\n");
        switch (context) {
            case IAF:
                sb.append("El usuario trabaja con el perfil IAF: el código de ejecución se genera en Java/JADE ")
                  .append("con el INGENIAS Agent Framework (IAF). En un proyecto IAF, gensrc/ tiene el código ")
                  .append("generado desde el modelo (se reescribe en cada generación: no se edita a mano), ")
                  .append("permsrc/ el código que escribe el usuario (cuerpos de las tareas, pruebas) y src/ ")
                  .append("fuentes auxiliares y lanzadores. En la carpeta del proyecto se compila con ")
                  .append("../../gradlew compile y se ejecuta con runjade (la plataforma JADE) y run.\n\n")
                  .append("Puedes ayudar a:\n")
                  .append("1. Completar o mejorar las descripciones de elementos del modelo.\n")
                  .append("2. Generar, revisar o depurar el código JADE/Java generado o escrito a mano.\n")
                  .append("3. Validar la coherencia semántica del modelo.\n")
                  .append("4. Explicar conceptos de INGENIAS, del IAF o de JADE.\n\n");
                break;
            case AGENTSPEAK:
                sb.append("El usuario trabaja con el perfil AgentSpeak: el código se genera para Jason/JaCaMo ")
                  .append("(JaCaMo 1.3). Cada agente es un programa AgentSpeak, src/agt/<agente>.asl, con sus ")
                  .append("creencias, objetivos y reglas \"+!objetivo : contexto <- cuerpo.\"; las reglas salen ")
                  .append("de los Plan del agente (WFResponsable, cada uno satisface un Goal con GTSatisfies) y ")
                  .append("de sus Task (WFContainsTask); en el Tasks and Goals Model, una WFProduces o GTCreates de una ")
                  .append("tarea a un FrameFact es +creencia en el cuerpo de su regla, una WFConsumes -creencia y una ")
                  .append("GTCreates a un Goal !objetivo. Su código está en los AslCodeComponent del modelo, ")
                  .append("entre las marcas //#start_node y //#end_node del .asl (lo escrito fuera se pierde al ")
                  .append("generar de nuevo). Los artefactos CArtAgO del entorno son clases Java de src/env ")
                  .append("(o módulos Python de src/python) y las acciones internas, clases de src/agt. La ")
                  .append("organización Moise (Organization Model: grupos y roles, esquemas, misiones, objetivos ")
                  .append("y normas) se genera en src/org/<organización>.xml, y el fichero .jcm del proyecto ")
                  .append("declara agentes, artefactos y organizaciones. Se ejecuta con ./gradlew run en la ")
                  .append("carpeta del proyecto. Los mensajes entre agentes son las InteractionUnit del ")
                  .append("Interaction Model, con una performativa de Jason (tell, untell, achieve, unachieve, ")
                  .append("askOne, askAll, tellHow, untellHow, askHow): las envían (UIInitiates) y reciben ")
                  .append("(UIColaborates) agentes o roles; cada emisor tiene una regla +!unidad con el .send, la ")
                  .append("tarea que la envía (UIExecutes de su UIInitiates) llama a !unidad y la que la recibe ")
                  .append("(UIExecutes de su UIColaborates) se dispara al llegar; un tellHow o untellHow envía o ")
                  .append("borra las reglas de la tarea elegida en su PlanLabel. Un FrameFact unido con ")
                  .append("CDUsesCode a un AslCodeComponent (Component Diagram) es una regla sobre las demás ")
                  .append("creencias: creencia :- código.\n\n")
                  .append("Puedes ayudar a:\n")
                  .append("1. Completar o mejorar las descripciones de elementos del modelo.\n")
                  .append("2. Escribir, revisar o depurar el código AgentSpeak (.asl), los artefactos CArtAgO, ")
                  .append("las acciones internas y la organización Moise.\n")
                  .append("3. Validar la coherencia semántica del modelo.\n")
                  .append("4. Explicar conceptos de INGENIAS, Jason, CArtAgO, Moise o JaCaMo.\n\n");
                break;
            default:
                sb.append("El usuario trabaja con el perfil Full INGENIAS, que ofrece todos los elementos de ")
                  .append("la metodología. Desde el modelo se genera el código de ejecución para el INGENIAS ")
                  .append("Agent Framework (IAF, Java/JADE) o para Jason/JaCaMo (perfil AgentSpeak), y su ")
                  .append("documentación en HTML; los perfiles IAF y AgentSpeak (menú Profiles) muestran solo ")
                  .append("los elementos que usa cada generador.\n\n")
                  .append("Puedes ayudar a:\n")
                  .append("1. Completar o mejorar las descripciones de elementos del modelo.\n")
                  .append("2. Validar la coherencia semántica del modelo y elegir los elementos y relaciones ")
                  .append("adecuados de INGENIAS.\n")
                  .append("3. Explicar conceptos de INGENIAS y de sus diagramas.\n")
                  .append("4. Revisar el código generado o escrito a mano para el IAF o para JaCaMo.\n\n");
        }
        sb.append("Cuando propongas cambios en ficheros, indica siempre la ruta relativa al ")
          .append("directorio del proyecto y el bloque completo a modificar o el fichero completo.\n");
        if (cfg.keepHistory)
            sb.append("La carpeta history/ del proyecto es el registro de su historia (conversaciones, cambios ")
              .append("propuestos y versiones de la especificación): no la modifiques.\n");
        if (cfg.instructions != null && !cfg.instructions.isBlank())
            sb.append("\n").append(cfg.instructions.trim()).append("\n");
        return sb.toString();
    }

    /** The open specification (truncated) and the project folders, or a note saying none is open. */
    static String specText(File spec) {
        StringBuilder sb = new StringBuilder();
        if (spec == null || !spec.exists()) {
            return "No hay ningún fichero de especificación abierto actualmente. "
                   + "El usuario puede abrir uno desde File > Open en el editor.\n";
        }
        sb.append("=== FICHERO DE ESPECIFICACIÓN ACTUALMENTE ABIERTO ===\n")
          .append("Ruta: ").append(spec.getAbsolutePath()).append("\n\n");
        try {
            String xml = Files.readString(spec.toPath(), StandardCharsets.UTF_8);
            if (xml.length() > MAX_SPEC_CHARS)
                sb.append(xml, 0, MAX_SPEC_CHARS).append("\n...[truncado por longitud]...\n");
            else
                sb.append(xml);
        } catch (IOException e) {
            sb.append("[No se pudo leer el fichero: ").append(e.getMessage()).append("]\n");
        }
        File project = projectDir(spec);
        if (project != null) {
            // the folders of an IAF project and those of a JaCaMo project
            String[][] folders = {
                {"gensrc", "Código generado (IAF)"}, {"permsrc", "Código del usuario (IAF)"},
                {"src/agt", "Agentes AgentSpeak"}, {"src/env", "Artefactos CArtAgO"},
                {"src/org", "Organizaciones Moise"}, {"src/python", "Módulos Python"}};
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
                sb.append("\nCódigo fuente: ").append(src.getAbsolutePath());
            File[] jcm = project.listFiles((d, n) -> n.endsWith(".jcm"));
            if (jcm != null)
                for (File f : jcm)
                    sb.append("\nAplicación JaCaMo: ").append(f.getAbsolutePath());
            sb.append("\n");
        }
        sb.append("=== FIN DEL FICHERO DE ESPECIFICACIÓN ===\n");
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
