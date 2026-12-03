/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor;

import java.util.List;
import java.util.Map;

/**
 * The performatives (SpeechAct) of the messages of the interaction model: an
 * InteractionUnit or a UMLSendsMessage. Each profile offers those of its
 * platform (the attributeValues of its filter): the AgentSpeak profile those of
 * Jason (KQML, .send), the IAF and INGENIAS profiles those of FIPA-ACL (JADE).
 * A message modelled with another profile keeps its value: the editor shows
 * its equivalent in the profile active, and the AgentSpeak generator writes it.
 */
public final class Performatives {

    /** The performatives of Jason (.send): the AgentSpeak profile. */
    public static final List<String> JASON = List.of(
        "tell", "untell", "achieve", "unachieve", "askOne", "askAll", "tellHow", "untellHow", "askHow");

    /** The communicative acts of FIPA-ACL: the IAF and INGENIAS profiles. */
    public static final List<String> FIPA = List.of(
        "inform", "inform-if", "inform-ref", "confirm", "disconfirm", "request", "request-when",
        "request-whenever", "cancel", "query-if", "query-ref", "agree", "refuse", "failure", "not-understood",
        "propose", "accept-proposal", "reject-proposal", "cfp", "subscribe", "proxy", "propagate");

    /** The FIPA-ACL acts with an equivalent in Jason. */
    private static final Map<String, String> FIPA_TO_JASON = Map.ofEntries(
        Map.entry("inform", "tell"), Map.entry("inform-if", "tell"), Map.entry("inform-ref", "tell"),
        Map.entry("confirm", "tell"), Map.entry("disconfirm", "untell"),
        Map.entry("request", "achieve"), Map.entry("request-when", "achieve"),
        Map.entry("request-whenever", "achieve"), Map.entry("cancel", "unachieve"),
        Map.entry("query-if", "askOne"), Map.entry("query-ref", "askAll"));

    /** The Jason performatives with an equivalent in FIPA-ACL (tellHow, untellHow and askHow have none). */
    private static final Map<String, String> JASON_TO_FIPA = Map.of(
        "tell", "inform", "untell", "disconfirm", "achieve", "request", "unachieve", "cancel",
        "askOne", "query-if", "askAll", "query-ref");

    private Performatives() {}

    /** The Jason performative of a FIPA-ACL act (or of a Jason one, itself), or null if it has none. */
    public static String toJason(String performative) {
        String p = performative == null ? "" : performative.trim();
        return JASON.contains(p) ? p : FIPA_TO_JASON.get(p.toLowerCase());
    }

    /** The FIPA-ACL act of a Jason performative (or of a FIPA-ACL one, itself), or null if it has none. */
    public static String toFipa(String performative) {
        String p = performative == null ? "" : performative.trim();
        return FIPA.contains(p.toLowerCase()) ? p.toLowerCase() : JASON_TO_FIPA.get(p);
    }

    /** Whether a value is a FIPA-ACL act. */
    public static boolean isFipa(String performative) {
        return performative != null && FIPA.contains(performative.trim().toLowerCase());
    }

    /**
     * The value of a list of a profile that stands for a performative modelled
     * with another one (inform for tell, tell for inform), or null.
     */
    public static String equivalent(String performative, List<String> allowed) {
        if (performative == null || performative.isBlank())
            return null;
        if (allowed.contains(performative.trim()))
            return performative.trim();
        for (String p : new String[] {toJason(performative), toFipa(performative)})
            if (p != null && allowed.contains(p))
                return p;
        return null;
    }

    /**
     * Whether a message with this performative names one of the tasks or plans
     * of the model (PlanLabel): tellHow sends its rules, untellHow removes them.
     */
    public static boolean needsPlanLabel(String performative) {
        return "tellHow".equals(performative) || "untellHow".equals(performative);
    }
}
