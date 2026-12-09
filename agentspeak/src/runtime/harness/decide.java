// Copied by HADK into every JaCaMo project with a harness, and rewritten every
// time the code is generated: do not edit it.
package harness;

import jason.asSemantics.DefaultInternalAction;
import jason.asSemantics.TransitionSystem;
import jason.asSemantics.Unifier;
import jason.asSyntax.Term;

/**
 * harness.decide(Call, accept | reject): the decision of the agent on an action
 * an intelligence wants to do and its ConfirmationPolicy covers
 * (+!harness_confirm). Without a decision in time, the DefaultResponse (reject).
 */
public class decide extends DefaultInternalAction {

    @Override
    public int getMinArgs() {
        return 2;
    }

    @Override
    public int getMaxArgs() {
        return 2;
    }

    @Override
    public Object execute(TransitionSystem ts, Unifier un, Term[] args) throws Exception {
        Gate.of(ts).answer(args[0].toString(), args[1]);
        return true;
    }
}
