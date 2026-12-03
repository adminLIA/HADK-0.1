/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.jacamo;

import ingenias.editor.Performatives;
import ingenias.generator.browser.Browser;
import ingenias.generator.browser.GraphCollection;
import ingenias.generator.browser.GraphEntity;
import ingenias.generator.browser.GraphRelationship;
import ingenias.generator.browser.GraphRole;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The messages of the interaction model in a JaCaMo project (Jason's .send).
 * A message is an InteractionUnit (Interaction Model) with:
 * <ul>
 * <li>a performative of Jason (SpeechAct);</li>
 * <li>what it transfers (TransferredInfo): FrameFacts (beliefs) and Goals;</li>
 * <li>the agents or roles that send it (UIInitiates) and the task that sends
 * it (UIExecutes of the UIInitiates);</li>
 * <li>the agents or roles that receive it (UIColaborates) and the task
 * triggered when it arrives (UIExecutes of the UIColaborates);</li>
 * <li>for tellHow and untellHow, the task or plan whose rules it sends or
 * removes (PlanLabel: their label in the .asl).</li>
 * </ul>
 * A UMLSendsMessage between two agents is a message too: its content is its
 * Message. The generator writes in the .asl of each sender a rule that sends
 * it (+!message), and the task that sends it has !message in its body; it
 * gives the task that receives it the trigger of its arrival. The
 * synchronizers use the same triggers (see receptionTriggers).
 */
public final class JaCaMoMessages {

    private JaCaMoMessages() {}

    /** A message of the model. */
    public static final class Message {
        /** The goal that sends it (!id): the atom of the InteractionUnit. */
        public final String id;
        /** What it is in the model: "InteractionUnit ask_price". */
        public final String what;
        public final GraphEntity unit;
        public final GraphRelationship rel;
        /** The performative as it is modelled. */
        public final String modelled;
        /** The Jason performative it is sent with (null if it has none). */
        public final String performative;
        /** The FIPA-ACL act without equivalent in Jason that wraps the content of a tell (propose), or null. */
        public final String wrapper;
        public final List<GraphEntity> senders = new ArrayList<>(), receivers = new ArrayList<>();
        public final List<GraphEntity> senderTasks = new ArrayList<>(), receiverTasks = new ArrayList<>();
        /** The InteractionUnits that precede it in its protocol (the sources of its UIPrecedes). */
        public final List<GraphEntity> preceding = new ArrayList<>();
        /** The FrameFacts and Goals it transfers. */
        public final List<GraphEntity> contents = new ArrayList<>();
        /** The Message of a UMLSendsMessage (a term), or null. */
        public final String text;
        /** The task or plan whose rules a tellHow sends or an untellHow removes, or null. */
        public final String planLabel;
        /**
         * The message it replies to, or null: the one that precedes it in its
         * protocol (UIPrecedes), received by the task that sends this one and
         * sent by those that receive it. A reply goes to the sender of that
         * message (its source), as in a conversation of the IAF.
         */
        public Message inReplyTo;

        Message(String id, String what, GraphEntity unit, GraphRelationship rel, String modelled, String text,
                String planLabel) {
            this.id = id;
            this.what = what;
            this.unit = unit;
            this.rel = rel;
            this.modelled = modelled == null || modelled.isBlank() ? "tell" : modelled.trim();
            String jason = Performatives.toJason(this.modelled);
            if (jason == null && Performatives.isFipa(this.modelled)) {
                this.performative = "tell";
                this.wrapper = JaCaMoNames.atom(this.modelled.toLowerCase());
            } else {
                this.performative = jason;
                this.wrapper = null;
            }
            this.text = text == null || text.isBlank() ? null : text.strip().replaceFirst("\\.$", "").strip();
            this.planLabel = planLabel == null || planLabel.isBlank() ? null : planLabel.trim();
        }

        /** The terms it transfers: its FrameFacts (with variables, or _ for each slot), Goals and Message, or its id. */
        public List<String> terms(boolean variables) {
            List<String> result = new ArrayList<>();
            if (text != null)
                result.add(text);
            for (GraphEntity c : contents)
                result.add("FrameFact".equals(c.getType()) ? factTerm(c, variables) : JaCaMoNames.atom(c.getID()));
            if (result.isEmpty())
                result.add(id);
            return result;
        }

        /** A term as it is sent: wrapped in the FIPA-ACL act that has no equivalent in Jason (propose(T)). */
        public String wrap(String term) {
            return wrapper == null ? term : wrapper + "(" + term + ")";
        }

        /**
         * The triggers of the rules of a task that receives it: +price(Value)[source(Sender)]
         * for a tell, -price(Value)[source(Sender)] for an untell, +!deliver[source(Sender)]
         * for an achieve, +?price(Value) for an askOne or askAll (the rule that answers it);
         * none for the others (Jason handles them).
         */
        public List<String> receptionTriggers() {
            List<String> result = new ArrayList<>();
            if (performative == null)
                return result;
            for (String t : terms(true)) {
                String trigger = switch (performative) {
                    case "tell" -> "+" + wrap(t) + "[source(Sender)]";
                    case "untell" -> "-" + wrap(t) + "[source(Sender)]";
                    case "achieve" -> "+!" + t + "[source(Sender)]";
                    case "askOne", "askAll" -> "+?" + t;
                    default -> null;
                };
                if (trigger != null && !result.contains(trigger))
                    result.add(trigger);
            }
            return result;
        }

        /** Whether the task that receives it is triggered when it arrives (Jason handles the others itself). */
        public boolean triggersReceiver() {
            return !receptionTriggers().isEmpty();
        }

        @Override
        public String toString() {
            return what;
        }
    }

    // ── the messages of the model ───────────────────────────────────────────────

    /** The messages of the model: its InteractionUnits and the UMLSendsMessage between agents. */
    public static List<Message> all(Browser browser) {
        List<Message> result = new ArrayList<>();
        Set<String> ids = new LinkedHashSet<>();
        Set<String> rels = new LinkedHashSet<>();
        try {
            for (GraphEntity e : browser.getAllEntities()) {
                if ("InteractionUnit".equals(e.getType())) {
                    Message m = ofUnit(e);
                    ids.add(m.id);
                    result.add(m);
                }
            }
            for (GraphEntity e : browser.getAllEntities()) {
                if (!"Agent".equals(e.getType()))
                    continue;
                for (GraphRelationship rel : relationships(e)) {
                    if (!"UMLSendsMessage".equals(rel.getType()) || !rels.add(rel.getID()))
                        continue;
                    Message m = ofSendsMessage(rel, ids);
                    if (m != null) {
                        ids.add(m.id);
                        result.add(m);
                    }
                }
            }
        } catch (Exception ex) {
            // a model without interactions
        }
        for (Message m : result)
            for (Message p : result)
                if (p != m && p.unit != null && m.preceding.stream().anyMatch(u -> u.getID().equals(p.unit.getID()))
                        && overlap(m.senderTasks, p.receiverTasks) && overlap(p.senders, m.receivers)) {
                    m.inReplyTo = p;
                    break;
                }
        return result;
    }

    private static boolean overlap(List<GraphEntity> a, List<GraphEntity> b) {
        return a.stream().anyMatch(x -> b.stream().anyMatch(y -> y.getID().equals(x.getID())));
    }

    /** The message an InteractionUnit stands for. */
    public static Message ofUnit(GraphEntity unit) {
        Message m = new Message(JaCaMoNames.atom(unit.getID()), "InteractionUnit " + unit.getID(), unit, null,
                                attr(unit, "SpeechAct"), null, attr(unit, "PlanLabel"));
        for (GraphRelationship rel : relationships(unit)) {
            if ("UIPrecedes".equals(rel.getType()) && plays(rel, unit, "UIPrecedestarget"))
                for (GraphRole role : rel.getRoles()) {
                    GraphEntity p = player(role);
                    if (p != null && role.getName().equals("UIPrecedessource") && "InteractionUnit".equals(p.getType()))
                        add(m.preceding, p);
                }
            boolean sends = "UIInitiates".equals(rel.getType()), receives = "UIColaborates".equals(rel.getType());
            if ((!sends && !receives) || !plays(rel, unit, rel.getType() + "source"))
                continue;
            for (GraphRole role : rel.getRoles()) {
                GraphEntity p = player(role);
                if (p == null)
                    continue;
                if (role.getName().equals(rel.getType() + "target") && isParty(p))
                    add(sends ? m.senders : m.receivers, p);
                else if (role.getName().equals("UIExecutestarget") && isTask(p))
                    add(sends ? m.senderTasks : m.receiverTasks, p);
            }
        }
        try {
            GraphCollection info = unit.getAttributeByName("TransferredInfo").getCollectionValue();
            for (int i = 0; i < info.size(); i++) {
                GraphEntity c = info.getElementAt(i);
                if (c != null && ("FrameFact".equals(c.getType()) || "Goal".equals(c.getType())
                                  || "StateGoal".equals(c.getType())))
                    add(m.contents, c);
            }
        } catch (Exception ex) {
            // nothing transferred
        }
        return m;
    }

    /** The message a UMLSendsMessage between two agents stands for, or null. */
    private static Message ofSendsMessage(GraphRelationship rel, Set<String> ids) {
        GraphEntity source = null, target = null;
        for (GraphRole role : rel.getRoles()) {
            GraphEntity p = player(role);
            if (p == null || !"Agent".equals(p.getType()))
                continue;
            if (role.getName().endsWith("source"))
                source = p;
            else if (role.getName().endsWith("target"))
                target = p;
        }
        if (source == null || target == null)
            return null;
        String act = attr(rel, "SpeechAct"), text = attr(rel, "Message"), label = attr(rel, "PlanLabel");
        String functor = Performatives.needsPlanLabel(act) && label != null && !label.isBlank() ? label.trim()
                         : text == null || text.isBlank() ? "message" : AslCode.triggerName(text.strip());
        String base = JaCaMoNames.atom((act == null || act.isBlank() ? "tell" : act) + "_" + functor + "_to_"
                                       + JaCaMoNames.atom(target.getID()));
        String id = base;
        for (int i = 2; ids.contains(id); i++)
            id = base + "_" + i;
        Message m = new Message(id, "UMLSendsMessage from " + source.getID() + " to " + target.getID(), null, rel,
                                act, text, label);
        m.senders.add(source);
        m.receivers.add(target);
        return m;
    }

    // ── the tasks that receive messages ─────────────────────────────────────────

    /** The messages a task or plan receives (it is the UIExecutes of their UIColaborates). */
    public static List<Message> receivedBy(GraphEntity element) {
        List<Message> result = new ArrayList<>();
        for (GraphRelationship rel : relationships(element)) {
            if (!"UIColaborates".equals(rel.getType()) || !plays(rel, element, "UIExecutestarget"))
                continue;
            for (GraphRole role : rel.getRoles()) {
                GraphEntity unit = player(role);
                if (unit != null && role.getName().equals("UIColaboratessource")
                        && "InteractionUnit".equals(unit.getType())
                        && result.stream().noneMatch(m -> m.id.equals(JaCaMoNames.atom(unit.getID()))))
                    result.add(ofUnit(unit));
            }
        }
        return result;
    }

    /** The triggers of the rules of a task or plan for the messages it receives (see Message.receptionTriggers). */
    public static List<String> receptionTriggers(GraphEntity element) {
        List<String> result = new ArrayList<>();
        for (Message m : receivedBy(element))
            for (String t : m.receptionTriggers())
                if (!result.contains(t))
                    result.add(t);
        return result;
    }

    /**
     * The triggers of a task or plan (its signals or goals) and those of the
     * messages it receives: a goal it satisfies is not repeated for an achieve
     * of that goal.
     */
    public static List<String> merge(List<String> triggers, List<String> messages) {
        List<String> result = new ArrayList<>(triggers);
        for (String t : messages) {
            boolean same = result.contains(t) || (t.startsWith("+!") && result.stream().anyMatch(
                x -> !x.startsWith("+") && !x.startsWith("-") && x.equals(AslCode.triggerName(t))));
            if (!same)
                result.add(t);
        }
        return result;
    }

    // ── helpers ──────────────────────────────────────────────────────────────────

    /** A belief as the content of a message: price(Value) with a variable for each slot, or price(_). */
    public static String factTerm(GraphEntity fact, boolean variables) {
        List<String> vars = JaCaMoNames.slotVariables(fact);
        if (!variables)
            vars = java.util.Collections.nCopies(vars.size(), "_");
        return JaCaMoNames.atom(fact.getID()) + (vars.isEmpty() ? "" : "(" + String.join(", ", vars) + ")");
    }

    private static boolean isParty(GraphEntity e) {
        return "Agent".equals(e.getType()) || "Role".equals(e.getType());
    }

    private static boolean isTask(GraphEntity e) {
        return "Task".equals(e.getType()) || "Plan".equals(e.getType());
    }

    private static void add(List<GraphEntity> list, GraphEntity e) {
        if (list.stream().noneMatch(x -> x.getID().equals(e.getID())))
            list.add(e);
    }

    private static GraphEntity player(GraphRole role) {
        try {
            return role.getPlayer();
        } catch (Exception ex) {
            return null;
        }
    }

    private static boolean plays(GraphRelationship rel, GraphEntity e, String roleName) {
        for (GraphRole role : rel.getRoles()) {
            GraphEntity p = player(role);
            if (p != null && p.getID().equals(e.getID()) && role.getName().equals(roleName))
                return true;
        }
        return false;
    }

    private static List<GraphRelationship> relationships(GraphEntity e) {
        List<GraphRelationship> result = new ArrayList<>();
        try {
            for (Object o : e.getAllRelationships())
                if (o instanceof GraphRelationship)
                    result.add((GraphRelationship) o);
        } catch (Exception ex) {
            // without relationships
        }
        return result;
    }

    private static String attr(GraphEntity e, String name) {
        try {
            return e.getAttributeByName(name).getSimpleValue();
        } catch (Exception ex) {
            return null;
        }
    }

    private static String attr(GraphRelationship r, String name) {
        try {
            return r.getAttributeByName(name).getSimpleValue();
        } catch (Exception ex) {
            return null;
        }
    }
}
