// Copied by HADK into every JaCaMo project with a harness, and rewritten every
// time the code is generated: do not edit it.
package harness;

import jason.asSemantics.ConcurrentInternalAction;
import jason.asSemantics.TransitionSystem;
import jason.asSemantics.Unifier;
import jason.asSyntax.ListTerm;
import jason.asSyntax.NumberTerm;
import jason.asSyntax.Term;

import java.util.ArrayList;
import java.util.List;

/**
 * harness.remote(Server, Operation, [Arguments], Result): the agent runs an
 * operation of the environment of another node through its remote MCP server
 * (an MCPServer with Location remote that exposes it, HExposes). The rules
 * +!harness_call of the operations of another node use it when an
 * intelligence calls them (after the gate has checked the scope and the
 * confirmation), and the agent can use it in its own plans. Only that
 * intention waits; it fails if the server fails, refuses or does not answer.
 */
public class remote extends ConcurrentInternalAction {

    @Override
    public Object execute(TransitionSystem ts, Unifier un, Term[] args) throws Exception {
        if (args.length != 4 || !args[2].isList())
            throw new IllegalArgumentException("harness.remote(Server, Operation, [Arguments], Result)");
        String server = text(args[0]);
        String op = text(args[1]);
        List<Object> values = new ArrayList<>();
        for (Term a : (ListTerm) args[2])
            values.add(value(a));
        Term out = args[3];
        Gate gate = Gate.of(ts);
        long timeout = Mcp.timeoutMs(server);
        String key = suspendInt(ts, "remote_" + server + "_" + op, (int) Math.min(Integer.MAX_VALUE, timeout + 5000));
        Gate.WORK.execute(() -> {
            try {
                gate.log("remote " + op + values + " → MCP server " + server);
                String r = Mcp.call(server, op, values);
                gate.log("remote " + op + " ← " + r);
                if (un.unifies(out, result(r)))
                    resumeInt(ts, key);
                else
                    failInt(ts, key);
            } catch (Exception e) {
                gate.log("remote " + op + values + " at MCP server " + server + " failed: " + e.getMessage());
                failInt(ts, key);
            }
        });
        return true;
    }

    @Override
    public void timeout(TransitionSystem ts, String id) {
        System.out.println("[harness] " + ts.getAgArch().getAgName() + ": " + id + " timed out");
        failInt(ts, id);
    }

    private static String text(Term t) {
        String s = t.toString();
        return t.isString() ? s.substring(1, s.length() - 1) : s;
    }

    private static Object value(Term t) throws Exception {
        if (t.isNumeric()) {
            double d = ((NumberTerm) t).solve();
            return d == Math.rint(d) && Math.abs(d) < 1e15 ? (Object) (long) d : (Object) d;
        }
        if (t.toString().equals("true") || t.toString().equals("false"))
            return Boolean.parseBoolean(t.toString());
        return text(t);
    }

    /**
     * The result of the operation as a term: a JSON value (a number, a list...)
     * as the term of its value, a JSON object with only a "result" (the
     * structured output of an MCP tool that gives one value) as that value, and
     * anything else as a string.
     */
    private static Term result(String r) {
        String s = r == null ? "" : r.trim();
        try {
            Object v = Json.read(s);
            if (v instanceof java.util.Map<?, ?> m) {
                if (m.size() == 1 && m.containsKey("result") && !(m.get("result") instanceof java.util.Map))
                    return Outcomes.term(m.get("result"));
                return Outcomes.term(s);
            }
            return Outcomes.term(v);
        } catch (Exception e) {
            return Outcomes.term(s);
        }
    }
}
