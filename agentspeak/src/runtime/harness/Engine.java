// Copied by HADK into every JaCaMo project with a harness, and rewritten every
// time the code is generated: do not edit it.
package harness;

import jason.asSyntax.Term;

/**
 * The inner harness of an intelligence: the engine that does the work of a
 * commission, calling its tools through the gate of the agent.
 *
 * The engine is the one of the intelligence (Engine), unless the model is the
 * emulator: its LLMModel has the provider emulator, the environment variable
 * HADK_MODEL is emulator (ModelPerEnvironment of the deployment, for tests),
 * or the key of its model is not set (a warning says so). The emulator needs
 * no network nor key: it follows src/resources/harness/emulator/&lt;commission&gt;.txt.
 */
interface Engine {

    String name();

    Term run(Work w) throws Exception;

    static Engine of(Config capability) {
        String forced = System.getenv("HADK_MODEL");
        if (forced == null)
            forced = System.getProperty("hadk.model", "");
        if (forced.equalsIgnoreCase("emulator") || capability.get("provider").equals("emulator"))
            return new EmulatorEngine();
        String engine = capability.get("engine", "LangChain4j");
        switch (engine) {
            case "LangChain4j", "ADK-Java", "SpringAI" -> {
                String key = capability.get("apiKeyVariable");
                boolean local = capability.get("provider").equals("ollama");
                if (!local && (key.isEmpty() || System.getenv(key) == null || System.getenv(key).isBlank())) {
                    System.out.println("[harness] intelligence " + capability.id + ": the environment variable "
                                       + (key.isEmpty() ? "of the key of its model (ApiKeyVariable)" : key)
                                       + " is not set, so the emulator does its work");
                    return new EmulatorEngine();
                }
                String sandbox = capability.get("sandbox.kind", "inProcess");
                if (!sandbox.equals("inProcess"))
                    System.out.println("[harness] intelligence " + capability.id + ": its Sandbox is " + sandbox
                                       + ", but HADK 0.1 runs engines inside the JVM in the process of the agent");
                if (!engine.equals("LangChain4j"))
                    System.out.println("[harness] intelligence " + capability.id + ": engine " + engine
                                       + " runs with LangChain4j in HADK 0.1");
                return new LangChain4jEngine();
            }
            default -> throw new IllegalStateException("Engine " + engine + " of intelligence " + capability.id
                    + " is not available in HADK 0.1 (only engines inside the JVM: LangChain4j)");
        }
    }
}
