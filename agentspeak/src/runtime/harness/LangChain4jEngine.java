// Copied by HADK into every JaCaMo project with a harness, and rewritten every
// time the code is generated: do not edit it.
package harness;

import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.tool.ToolExecutor;
import jason.asSyntax.Term;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An intelligence run by LangChain4j inside the JVM of the agent: its tools
 * are the operations of the scope of the commission, and each one is a
 * callback of the gate of the agent (never a direct call), so that the agent
 * checks, confirms and runs it.
 */
final class LangChain4jEngine implements Engine {

    /** The worker the intelligence is: it receives the task and answers with the JSON of the outcome. */
    interface Worker {
        String work(String task);
    }

    @Override
    public String name() {
        return "LangChain4j";
    }

    @Override
    public Term run(Work w) throws Exception {
        Map<ToolSpecification, ToolExecutor> tools = new LinkedHashMap<>();
        for (String op : w.tools()) {
            List<String> params = w.commission.list("tool." + op + ".params");
            JsonObjectSchema.Builder schema = JsonObjectSchema.builder();
            for (String p : params)
                schema.addStringProperty(p);
            schema.required(params);
            ToolSpecification spec = ToolSpecification.builder()
                .name(op)
                .description(w.commission.get("tool." + op + ".description", op) + " (effect: "
                             + w.commission.get("tool." + op + ".effect", "reversible") + ")")
                .parameters(schema.build())
                .build();
            tools.put(spec, (request, memoryId) -> {
                Object parsed = Json.read(request.arguments() == null || request.arguments().isBlank()
                                          ? "{}" : request.arguments());
                List<Object> args = new ArrayList<>();
                if (parsed instanceof Map)
                    for (String p : params)
                        args.add(((Map<?, ?>) parsed).get(p));
                return w.gate.tool(w, op, args);
            });
        }
        String system = w.system();
        Worker worker = AiServices.builder(Worker.class)
            .chatModel(model(w.capability))
            .tools(tools)
            .systemMessageProvider(memoryId -> system)
            .build();
        String answer = worker.work(w.task());
        return Outcomes.outcome(w, json(answer));
    }

    /** The JSON object of the answer (the text around it is left out). */
    private static Map<?, ?> json(String answer) {
        int a = answer.indexOf('{'), b = answer.lastIndexOf('}');
        if (a >= 0 && b > a) {
            Object o = Json.read(answer.substring(a, b + 1));
            if (o instanceof Map)
                return (Map<?, ?>) o;
        }
        throw new IllegalStateException("the intelligence did not answer with the JSON of its outcome: " + answer);
    }

    /** The model of the intelligence (LLMModel). */
    private static ChatModel model(Config c) {
        String provider = c.get("provider", "anthropic");
        String key = c.get("apiKeyVariable").isEmpty() ? "" : System.getenv(c.get("apiKeyVariable"));
        double temperature = c.decimal("temperature", 0.2);
        String name = c.get("model");
        String url = c.get("baseUrl");
        return switch (provider) {
            case "openai" -> {
                OpenAiChatModel.OpenAiChatModelBuilder b = OpenAiChatModel.builder().apiKey(key).modelName(name)
                    .temperature(temperature);
                if (!url.isEmpty())
                    b.baseUrl(url);
                yield b.build();
            }
            case "ollama" -> OllamaChatModel.builder().baseUrl(url.isEmpty() ? "http://localhost:11434" : url)
                .modelName(name).temperature(temperature).build();
            default -> {
                AnthropicChatModel.AnthropicChatModelBuilder b = AnthropicChatModel.builder().apiKey(key)
                    .modelName(name.isEmpty() ? "claude-sonnet-5-5" : name).temperature(temperature);
                if (!url.isEmpty())
                    b.baseUrl(url);
                yield b.build();
            }
        };
    }
}
