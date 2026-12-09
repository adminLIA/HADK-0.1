// Copied by HADK into every JaCaMo project with a harness, and rewritten every
// time the code is generated: do not edit it.
package harness;

import jason.asSyntax.ASSyntax;
import jason.asSyntax.ListTerm;
import jason.asSyntax.ListTermImpl;
import jason.asSyntax.Term;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * The outcome of a commission as an AgentSpeak term: the functor of its
 * OutcomeSchema with its fields in order, advice("go north", 0.8). The rules
 * of the agent turn it into beliefs annotated with their source.
 */
final class Outcomes {

    private Outcomes() {}

    /** The outcome from the values of its fields (missing ones are ""). */
    static Term outcome(Work w, Map<?, ?> values) {
        String functor = w.commission.get("outcome.functor", "outcome");
        List<String[]> fields = w.fields();
        Term[] args = new Term[fields.size()];
        for (int i = 0; i < fields.size(); i++) {
            Object v = values.get(fields.get(i)[0]);
            args[i] = typed(v == null ? "" : v, fields.get(i)[1]);
        }
        return args.length == 0 ? ASSyntax.createAtom(functor) : ASSyntax.createLiteral(functor, args);
    }

    /** A value of a field of the type it has in the OutcomeSchema. */
    static Term typed(Object v, String type) {
        String t = type.toLowerCase();
        boolean number = t.equals("int") || t.equals("integer") || t.equals("long") || t.equals("double")
                         || t.equals("float") || t.equals("number");
        if (number) {
            try {
                return ASSyntax.createNumber(Double.parseDouble(String.valueOf(v).trim()));
            } catch (NumberFormatException e) {
                return ASSyntax.createNumber(0);
            }
        }
        if (t.equals("boolean"))
            return ASSyntax.createAtom(Boolean.parseBoolean(String.valueOf(v).trim()) ? "true" : "false");
        return term(v);
    }

    /** A Java value (of JSON, of the emulator) as a term. */
    static Term term(Object v) {
        if (v instanceof Term)
            return (Term) v;
        if (v instanceof Number)
            return ASSyntax.createNumber(((Number) v).doubleValue());
        if (v instanceof Boolean)
            return ASSyntax.createAtom(v.toString());
        if (v instanceof Collection) {
            ListTerm l = new ListTermImpl();
            ListTerm tail = l;
            for (Object o : (Collection<?>) v)
                tail = tail.append(term(o));
            return l;
        }
        return ASSyntax.createString(v == null ? "" : v.toString());
    }
}
