// Copied by HADK into every JaCaMo project with a harness, and rewritten every
// time the code is generated: do not edit it.
package harness;

import jason.asSemantics.DefaultInternalAction;
import jason.asSemantics.TransitionSystem;
import jason.asSemantics.Unifier;
import jason.asSyntax.Term;

/**
 * harness.reply(Call, Result): the agent gives the result of a tool it ran for an
 * intelligence (+!harness_call) to the gate, which gives it to the intelligence.
 */
public class reply extends DefaultInternalAction {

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
