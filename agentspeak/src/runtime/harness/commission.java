// Copied by HADK into every JaCaMo project with a harness, and rewritten every
// time the code is generated: do not edit it.
package harness;

import jason.asSemantics.ConcurrentInternalAction;
import jason.asSemantics.TransitionSystem;
import jason.asSemantics.Unifier;
import jason.asSyntax.Term;

/**
 * harness.commission(Commission, Outcome) or
 * harness.commission(Commission, Context, Outcome): the agent commissions the
 * work to the intelligence the commission is assigned to, and its intention
 * waits (the agent goes on with the others) until the intelligence gives the
 * outcome. It fails if the intelligence fails or its Timeout passes; the rule
 * that handles the failure escalates the commission (HEscalatesTo).
 */
public class commission extends ConcurrentInternalAction {

    @Override
    public Object execute(TransitionSystem ts, Unifier un, Term[] args) throws Exception {
        if (args.length < 2 || args.length > 3)
            throw new IllegalArgumentException("harness.commission(Commission, [Context,] Outcome)");
        String c = args[0].isString() ? args[0].toString().replace("\"", "") : args[0].toString();
        String context = args.length == 3 ? args[1].toString() : "";
        Term out = args[args.length - 1];
        Gate gate = Gate.of(ts);
        long timeout = Config.commission(c).number("timeout", 60) * 1000L;
        String key = suspendInt(ts, "harness_" + c, (int) Math.min(Integer.MAX_VALUE, timeout + 5000));
        startInternalAction(ts, () -> {
            try {
                Term outcome = gate.run(c, context);
                if (un.unifies(out, outcome))
                    resumeInt(ts, key);
                else
                    failInt(ts, key);
            } catch (Exception e) {
                gate.log("commission " + c + " failed: " + e.getMessage());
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
}
