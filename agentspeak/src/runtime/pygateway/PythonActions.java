// Copied by the IDK (AgentSpeak profile) into every JaCaMo project with Python
// code, and rewritten every time the code is generated: do not edit it.
package pygateway;

import jason.JasonException;
import jason.asSemantics.Unifier;
import jason.asSyntax.ASSyntax;
import jason.asSyntax.Atom;
import jason.asSyntax.ListTerm;
import jason.asSyntax.ListTermImpl;
import jason.asSyntax.NumberTerm;
import jason.asSyntax.StringTerm;
import jason.asSyntax.Term;

import java.util.ArrayList;
import java.util.List;

/**
 * What the internal actions implemented in Python share: they turn their
 * arguments (Jason terms) into Java values, call the function of the module
 * of their library and unify the values it returns with their output
 * arguments.
 */
public final class PythonActions {

    private PythonActions() {}

    /**
     * Runs an internal action: output[i] says whether args[i] is an output
     * argument (the function returns its value) or an input one (it is given
     * to the function).
     */
    public static boolean call(String module, String function, boolean[] output, Unifier un, Term[] args)
            throws JasonException {
        List<Object> inputs = new ArrayList<>();
        int outputs = 0;
        for (int i = 0; i < args.length; i++) {
            if (i < output.length && output[i])
                outputs++;
            else
                inputs.add(toJava(args[i], un));
        }
        Object[] values;
        try {
            values = PythonGateway.shared(module).call(function, inputs.toArray()).outputs(outputs);
        } catch (PythonGateway.PythonError e) {
            throw new JasonException(e.getMessage());
        }
        int k = 0;
        for (int i = 0; i < args.length; i++)
            if (i < output.length && output[i] && !un.unifies(args[i], toTerm(values[k++])))
                return false;
        return true;
    }

    /** .pycall(Function, [Args], Result): any function of the module of the library. */
    public static boolean pycall(String module, Unifier un, Term[] args) throws JasonException {
        Object function = toJava(args[0], un);
        Object a = toJava(args[1], un);
        Object[] values = a instanceof List ? ((List<?>) a).toArray() : new Object[] {a};
        Object result;
        try {
            result = PythonGateway.shared(module).call(String.valueOf(function), values).result;
        } catch (PythonGateway.PythonError e) {
            throw new JasonException(e.getMessage());
        }
        return args.length < 3 || un.unifies(args[2], toTerm(result));
    }

    /** A Jason term as a Java value: number, string, atom (as string), list or text. */
    public static Object toJava(Term t, Unifier un) {
        Term term = t.capply(un);
        if (term.isVar())
            return null;
        if (term.isNumeric()) {
            try {
                double d = ((NumberTerm) term).solve();
                return d == Math.rint(d) && Math.abs(d) < 1e15 ? (Object) (long) d : (Object) d;
            } catch (Exception e) {
                return term.toString();
            }
        }
        if (term.isString())
            return ((StringTerm) term).getString();
        if (term.isList()) {
            List<Object> l = new ArrayList<>();
            for (Term e : (ListTerm) term)
                l.add(toJava(e, un));
            return l;
        }
        if (term.isAtom())
            return ((Atom) term).getFunctor();
        return term.toString();
    }

    /** A Java value (as Python returned it; a dict is a list of pairs) as a Jason term. */
    public static Term toTerm(Object v) {
        if (v == null)
            return ASSyntax.createAtom("none");
        if (v instanceof Boolean)
            return ((Boolean) v) ? Atom.LTrue : Atom.LFalse;
        if (v instanceof Number)
            return ASSyntax.createNumber(((Number) v).doubleValue());
        if (v instanceof Object[]) {
            ListTerm l = new ListTermImpl();
            ListTerm tail = l;
            for (Object o : (Object[]) v)
                tail = tail.append(toTerm(o));
            return l;
        }
        return ASSyntax.createString(v.toString());
    }
}
