// Copied by HADK into every JaCaMo project with a harness, and rewritten every
// time the code is generated: do not edit it.
package harness;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A commission being carried out: what the agent asks (its description, the
 * goal it serves and the context it projects), the intelligence and the tools
 * it may use, and the outcome it must give.
 */
final class Work {

    final Gate gate;
    final Config commission;
    final Config capability;
    final String context;
    final AtomicInteger calls = new AtomicInteger();

    Work(Gate gate, Config commission, String context) {
        this.gate = gate;
        this.commission = commission;
        this.capability = Config.capability(commission.get("capability"));
        this.context = context;
    }

    List<String> tools() {
        return commission.list("tools");
    }

    long timeoutMs() {
        return commission.number("timeout", capability.number("timeout", 60)) * 1000L;
    }

    /** The fields of the outcome (OutcomeSchema), with their types. */
    List<String[]> fields() {
        List<String[]> result = new ArrayList<>();
        List<String> types = commission.list("outcome.types");
        List<String> names = commission.list("outcome.fields");
        for (int i = 0; i < names.size(); i++)
            result.add(new String[] {names.get(i), i < types.size() ? types.get(i) : "String"});
        return result;
    }

    /** What the intelligence is (its description, skills and persona) and how it must answer. */
    String system() {
        StringBuilder sb = new StringBuilder();
        sb.append(capability.get("description", "You are an intelligence governed by a BDI agent.")).append("\n");
        if (capability.get("kind").equals("persona")) {
            sb.append("\nYou give voice to a SIMULATED person. Never claim to be a real person.\n");
            for (String k : List.of("profile", "traits", "values", "routine", "biography"))
                if (!capability.get("persona." + k).isEmpty())
                    sb.append(k).append(": ").append(capability.get("persona." + k)).append("\n");
        }
        for (String skill : capability.list("skills"))
            sb.append("\n").append(read(skill)).append("\n");
        sb.append("\nYou can only act through the tools you are given; an action may be refused by the agent ")
          .append("that governs you. When you finish, answer ONLY with a JSON object with these fields: ");
        List<String> f = new ArrayList<>();
        for (String[] field : fields())
            f.add("\"" + field[0] + "\" (" + field[1] + ")");
        sb.append(String.join(", ", f)).append(".");
        return sb.toString();
    }

    /** What the agent asks: the commission, the goal it serves and the context. */
    String task() {
        StringBuilder sb = new StringBuilder();
        sb.append("Commission ").append(commission.id).append(": ")
          .append(commission.get("description", "carry out the commission")).append("\n");
        if (!commission.get("goal").isEmpty())
            sb.append("Goal: ").append(commission.get("goal")).append(" ").append(commission.get("goal.description"))
              .append("\n");
        if (!context.isEmpty())
            sb.append("What the agent knows (beliefs): ").append(context).append("\n");
        return sb.toString();
    }

    /** A file of the project (a skill), relative to the folder the application runs in. */
    private static String read(String file) {
        try {
            return Files.readString(Path.of(file), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }
}
