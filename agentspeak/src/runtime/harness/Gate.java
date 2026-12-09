// Copied by HADK into every JaCaMo project with a harness, and rewritten every
// time the code is generated: do not edit it.
package harness;

import jason.asSemantics.Intention;
import jason.asSemantics.TransitionSystem;
import jason.asSyntax.ASSyntax;
import jason.asSyntax.ListTerm;
import jason.asSyntax.ListTermImpl;
import jason.asSyntax.Literal;
import jason.asSyntax.Term;
import jason.util.RunnableSerializable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The policy gate of an agent: the outer harness of the intelligences it
 * governs. Every tool an intelligence calls passes through it: it is refused
 * if it is not in the scope of the commission (HScope), it is submitted to
 * the agent if the ConfirmationPolicy of the commission covers it
 * (+!harness_confirm, answered with harness.decide), and it is run by the
 * agent itself (+!harness_call, answered with harness.reply), so that the
 * operation goes through its role, its norms and its artifacts. Everything is
 * printed: [harness] ...
 */
public final class Gate {

    private static final Map<String, Gate> GATES = new ConcurrentHashMap<>();

    /**
     * The threads of the work that waits (commissions, remote operations): virtual
     * threads of their own, not the few of the scheduler of Jason, which all the
     * agents share, so that a commission waiting for its agent never holds back a
     * remote operation, another commission or the timeouts.
     */
    static final ExecutorService WORK = Executors.newVirtualThreadPerTaskExecutor();
    private static final AtomicLong CALLS = new AtomicLong();

    private final String agent;
    private volatile TransitionSystem ts;
    private final Map<String, CompletableFuture<Term>> waiting = new ConcurrentHashMap<>();

    private Gate(String agent) {
        this.agent = agent;
    }

    /** The gate of the agent that runs an internal action. */
    static Gate of(TransitionSystem ts) {
        Gate g = GATES.computeIfAbsent(ts.getAgArch().getAgName(), Gate::new);
        g.ts = ts;
        return g;
    }

    /** Runs a commission with the intelligence it is assigned to: its outcome. */
    Term run(String commission, String context) throws Exception {
        Work w = new Work(this, Config.commission(commission), context);
        Engine engine = Engine.of(w.capability);
        log("commission " + commission + " → intelligence " + w.capability.id + " (" + engine.name() + ")");
        Term outcome = engine.run(w);
        log("commission " + commission + " ← " + outcome);
        return outcome;
    }

    /** A tool an intelligence calls in a commission: the result it gets, as text. */
    String tool(Work w, String op, List<Object> args) {
        String c = w.commission.id;
        if (!w.tools().contains(op)) {
            log("REFUSED " + op + args + " in " + c + ": it is not in the scope of the commission (HScope)");
            return "error: " + op + " is not one of the tools of this commission";
        }
        if (w.calls.incrementAndGet() > w.capability.number("maxIterations", 20)) {
            log("REFUSED " + op + args + " in " + c + ": the intelligence used all its tool calls (MaxIterations)");
            return "error: no more tool calls are allowed in this commission";
        }
        String effect = w.commission.get("tool." + op + ".effect", "reversible");
        if (needsConfirmation(w, op, effect)) {
            String call = "confirm" + CALLS.incrementAndGet();
            log("confirmation " + call + ": " + op + args + " (" + effect + ") in " + c + " → agent " + agent);
            Term decision = ask(call, w.timeoutMs(), "harness_confirm", ASSyntax.createAtom(call),
                                ASSyntax.createAtom(c), ASSyntax.createAtom(op), terms(args),
                                ASSyntax.createAtom(risk(effect)));
            String d = decision == null ? w.commission.get("defaultResponse", "reject") : decision.toString();
            log("confirmation " + call + ": " + d);
            if (!d.equals("accept"))
                return "rejected by the agent: " + op + " was not done";
        }
        String call = "call" + CALLS.incrementAndGet();
        log("tool " + call + ": " + op + args + " in " + c);
        Term result = ask(call, w.timeoutMs(), "harness_call", ASSyntax.createAtom(call), ASSyntax.createAtom(op),
                          terms(args));
        String r = result == null ? "error: the agent did not run " + op + " in time" : unquote(result);
        log("tool " + call + " ← " + r);
        return r;
    }

    /** Covered by the ConfirmationPolicy, or as risky as its threshold. */
    private static boolean needsConfirmation(Work w, String op, String effect) {
        if (w.commission.get("policy").isEmpty())
            return false;
        String app = w.commission.get("tool." + op + ".artifact");
        List<String> covered = w.commission.list("covered");
        if (covered.contains(op) || covered.contains(app + "." + op))
            return true;
        return rank(risk(effect)) >= rank(w.commission.get("risk", "high"));
    }

    private static String risk(String effect) {
        return switch (effect) {
            case "irreversible" -> "high";
            case "readOnly" -> "low";
            default -> "medium";
        };
    }

    private static int rank(String risk) {
        return switch (risk) {
            case "low" -> 0;
            case "medium" -> 1;
            default -> 2;
        };
    }

    /** Asks the agent (an achievement goal it handles) and waits for its answer, null if none arrives in time. */
    private Term ask(String call, long timeoutMs, String goal, Term... args) {
        CompletableFuture<Term> f = new CompletableFuture<>();
        waiting.put(call, f);
        Literal g = ASSyntax.createLiteral(goal, args);
        TransitionSystem t = ts;
        t.runAtBeginOfNextCycle((RunnableSerializable) () -> t.getC().addAchvGoal(g, Intention.EmptyInt));
        t.getAgArch().wakeUpSense();
        try {
            return f.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            log("no answer from agent " + agent + " to " + call + " in " + timeoutMs + " ms");
            return null;
        } catch (Exception e) {
            return null;
        } finally {
            waiting.remove(call);
        }
    }

    /** The answer of the agent to a call or a confirmation (harness.reply, harness.decide). */
    void answer(String call, Term value) {
        CompletableFuture<Term> f = waiting.get(call);
        if (f != null)
            f.complete(value);
        else
            log("answer to " + call + " arrived too late: " + value);
    }

    private static ListTerm terms(List<Object> args) {
        ListTerm l = new ListTermImpl();
        ListTerm tail = l;
        for (Object a : args)
            tail = tail.append(Outcomes.term(a));
        return l;
    }

    private static String unquote(Term t) {
        String s = t.toString();
        return t.isString() ? s.substring(1, s.length() - 1) : s;
    }

    void log(String message) {
        System.out.println("[harness] " + agent + ": " + message);
    }
}
