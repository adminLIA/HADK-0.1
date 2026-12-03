/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.jacamo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The AgentSpeak code of the plans and tasks, kept in code components
 * (INGENIASCodeComponent or AslCodeComponent joined with CDUsesCode), as the
 * IAF does with the code of its tasks.
 *
 * The code of a component is either complete rules ("+!g : c &lt;- b.", starting
 * with a triggering event or a label) or only the body of the rule of its plan
 * ("+!plan : true &lt;- code."). In the .asl the rules of each plan, task or agent
 * go between marks, so that what is edited there can be uploaded to the model:
 *
 *   //#start_node:countRule &lt;--- DO NOT REMOVE THIS
 *   +!count : true &lt;- inc.
 *   //#end_node:countRule &lt;--- DO NOT REMOVE THIS
 */
public final class AslCode {

    public static final String START = "//#start_node:";
    public static final String END = "//#end_node:";
    public static final String MARK = " <--- DO NOT REMOVE THIS";

    private static final Pattern BLOCK = Pattern.compile(
        "^[ \\t]*//#start_node:([^\\n]*?)[ \\t]*(?:<---[^\\n]*)?\\r?\\n(.*?)^[ \\t]*//#end_node:\\1[ \\t]*(?:<---[^\\n]*)?$",
        Pattern.MULTILINE | Pattern.DOTALL);

    /**
     * Rules the generator writes from the model (the goals satisfied by
     * beliefs), between //#start_generated and //#end_generated: they are
     * neither code components nor rules lost when the code is generated again.
     */
    private static final Pattern GENERATED = Pattern.compile(
        "^[ \\t]*//#start_generated:([^\\n]*?)[ \\t]*(?:<---[^\\n]*)?\\r?\\n.*?^[ \\t]*//#end_generated:\\1[ \\t]*$",
        Pattern.MULTILINE | Pattern.DOTALL);

    /** Triggering events and plan labels that start a complete rule. */
    private static final Pattern RULE_START = Pattern.compile("^\\s*(@|[+-][!?]?\\s*[A-Za-z_.])");

    private AslCode() {}

    /** Whether some code is made of complete rules (and not only a body). */
    public static boolean isCompleteRules(String code) {
        if (code == null)
            return false;
        // the comments before the first rule do not count
        String c = withoutComments(code).strip();
        // a body may also start with + or - (adding or removing a belief): a rule has <-
        return c.startsWith("@") || (RULE_START.matcher(c).find() && c.contains("<-"));
    }

    /**
     * The rules of a plan or task: its code if they are complete rules, the
     * rule of the plan with its code as body otherwise, and a rule that says
     * what is missing when there is no code.
     */
    public static String rules(String trigger, String code, String missing) {
        return rules(trigger, TRUE, code, missing);
    }

    /** The context of a rule without condition. */
    public static final String TRUE = "true";

    /**
     * The rule of a plan or task for a trigger, with a context (the condition
     * of the task for its goal, or true): its code if they are complete rules.
     */
    public static String rules(String trigger, String context, String code, String missing) {
        String c = code == null ? "" : code.strip();
        String head = event(trigger) + " : " + (context == null || context.isBlank() ? TRUE : context.strip()) + " <-\n    ";
        if (c.isEmpty())
            return head + ".print(\"" + missing.replace("\"", "'") + "\").";
        if (isCompleteRules(c))
            return c.endsWith(".") ? c : c + ".";
        String body = c.endsWith(".") ? c.substring(0, c.length() - 1).stripTrailing() : c;
        // every line of the body indented, as the rules written by hand
        return head + body.replace("\r\n", "\n").replace("\n", "\n    ") + ".";
    }

    /**
     * The triggering event of a trigger: a goal (greetWorld → +!greetWorld) or
     * an event given as such (the signal of an artifact: +tick(N)).
     */
    public static String event(String trigger) {
        return trigger.startsWith("+") || trigger.startsWith("-") ? trigger : "+!" + trigger;
    }

    /** The name of a trigger: greetWorld, +!greetWorld, +tick(N) or +hello[source(S)] → greetWorld, tick, hello. */
    public static String triggerName(String trigger) {
        return trigger.replaceFirst("^[+-][!?]?\\s*", "").replaceFirst("[(\\[].*$", "").trim();
    }

    /**
     * The rules of a plan or task for the goals that trigger them: its code if
     * they are complete rules; otherwise, for each goal, a rule labelled with
     * the plan or task whose body is its code (or that says what is missing):
     *
     *   @helloWorldTask
     *   +!greetWorld : true &lt;- code.
     *
     * With several goals the labels are label_goal, as Jason needs them unique.
     */
    public static String rules(List<String> triggers, String label, String code, String missing) {
        return rules(triggers, null, label, code, missing);
    }

    /**
     * The rules of a plan or task as above, each one with the context of its
     * trigger (contexts.get(i) for triggers.get(i); true without contexts):
     *
     *   @doneTask
     *   +!done : ready &amp; count(_) &lt;- code.
     */
    public static String rules(List<String> triggers, List<String> contexts, String label, String code, String missing) {
        String c = code == null ? "" : code.strip();
        if (isCompleteRules(c))
            return c.endsWith(".") ? c : c + ".";
        List<String> result = new ArrayList<>();
        for (int i = 0; i < triggers.size(); i++) {
            String trigger = triggers.get(i);
            String context = contexts == null || i >= contexts.size() ? TRUE : contexts.get(i);
            result.add("@" + (triggers.size() == 1 ? label : label + "_" + triggerName(trigger)) + "\n"
                       + rules(trigger, context, c, missing));
        }
        return String.join("\n\n", result);
    }

    private static final String BODY_MARK = "#@body@#";

    /**
     * The body of rules written as the generator writes them for a plan or
     * task (the same labels, triggers and contexts; the same body in all of
     * them), or null if they are not: what is changed in the body of a
     * generated rule is uploaded as the body, so that its trigger and context
     * still come from the model.
     */
    public static String body(String rules, List<String> triggers, List<String> contexts, String label) {
        if (rules == null || triggers.isEmpty())
            return null;
        String[] parts = rules(triggers, contexts, label, BODY_MARK, "").split(BODY_MARK, -1);
        StringBuilder regex = new StringBuilder("\\A");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0)
                regex.append("(.*?)");
            regex.append(Pattern.quote(parts[i]));
        }
        regex.append("\\z");
        Matcher m = Pattern.compile(regex.toString(), Pattern.DOTALL).matcher(rules.replace("\r\n", "\n").strip());
        if (!m.matches())
            return null;
        String body = null;
        for (int i = 1; i <= m.groupCount(); i++) {
            // the lines of the body without the indentation the generator gives them
            String b = m.group(i).replace("\n    ", "\n").strip();
            if (body != null && !body.equals(b))
                return null;
            body = b;
        }
        if (body == null || body.isEmpty() || isCompleteRules(body)
                || !same(rules(triggers, contexts, label, body, ""), rules))
            return null;
        return body;
    }

    private static final Pattern ACHIEVE = Pattern.compile("(?m)^\\s*(?:@\\S+\\s+)?\\+!\\s*([a-z][A-Za-z0-9_]*)");

    private static final Pattern TRIGGER = Pattern.compile("(?m)^\\s*(?:@\\S+\\s+)?[+-][!?]?\\s*([a-z][A-Za-z0-9_]*)");

    /** The names of the goals and events that trigger complete rules (+!goal, +event(...)), in order. */
    public static List<String> triggerNames(String code) {
        List<String> result = new ArrayList<>();
        Matcher m = TRIGGER.matcher(code == null ? "" : code);
        while (m.find())
            if (!result.contains(m.group(1)))
                result.add(m.group(1));
        return result;
    }

    /** The goals whose achievement triggers complete rules (+!goal ...), in order. */
    public static List<String> achieveTriggers(String code) {
        List<String> result = new ArrayList<>();
        Matcher m = ACHIEVE.matcher(code == null ? "" : code);
        while (m.find())
            if (!result.contains(m.group(1)))
                result.add(m.group(1));
        return result;
    }

    /**
     * A rule of AgentSpeak code: its text (with the comments before it), its
     * label (without @, or null), its triggering event (+!goal, +tick(N); null
     * if it is not a plan rule, as a rule of beliefs "a :- b."), its context
     * (true without one) and its body (without the final dot, its lines
     * without the indentation they share).
     */
    public record Rule(String text, String label, String trigger, String context, String body) {

        /** Whether it is a plan rule, with a triggering event. */
        public boolean isPlan() {
            return trigger != null;
        }

        /** The rule without its label and comments, to compare it with another one. */
        public String withoutLabel() {
            return event(trigger == null ? "" : trigger) + " : " + context + " <- " + body;
        }
    }

    private static final Pattern LABEL = Pattern.compile("\\A@\\s*([a-z][A-Za-z0-9_]*)\\s*(\\[[^\\]]*\\])?\\s*");

    /**
     * The rules of some AgentSpeak code, in order. A rule ends with a dot
     * outside strings, comments and brackets that is followed by blank space
     * or the end (not .print, nor 1.5). Text after the last rule that is not a
     * comment is a rule without its final dot.
     */
    public static List<Rule> splitRules(String code) {
        List<Rule> result = new ArrayList<>();
        String s = code == null ? "" : code.replace("\r\n", "\n");
        int start = 0, depth = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\'') {
                for (i++; i < s.length() && s.charAt(i) != c; i++)
                    if (s.charAt(i) == '\\')
                        i++;
            } else if (c == '/' && i + 1 < s.length() && s.charAt(i + 1) == '/') {
                while (i < s.length() && s.charAt(i) != '\n')
                    i++;
            } else if (c == '/' && i + 1 < s.length() && s.charAt(i + 1) == '*') {
                int end = s.indexOf("*/", i + 2);
                i = end < 0 ? s.length() : end + 1;
            } else if (c == '(' || c == '[' || c == '{') {
                depth++;
            } else if (c == ')' || c == ']' || c == '}') {
                depth = Math.max(0, depth - 1);
            } else if (c == '.' && depth == 0 && (i + 1 == s.length() || Character.isWhitespace(s.charAt(i + 1)))) {
                result.add(rule(s.substring(start, i + 1)));
                start = i + 1;
            }
        }
        String rest = s.substring(start);
        if (!withoutComments(rest).isBlank())
            result.add(rule(rest));
        return result;
    }

    /** A rule from its text (see Rule). */
    private static Rule rule(String text) {
        String t = text.strip();
        String r = withoutComments(t).strip();
        if (r.endsWith("."))
            r = r.substring(0, r.length() - 1).strip();
        String label = null;
        Matcher m = LABEL.matcher(r);
        if (m.find()) {
            label = m.group(1);
            r = r.substring(m.end());
        }
        if (!r.startsWith("+") && !r.startsWith("-"))
            return new Rule(t, label, null, TRUE, r);
        int colon = topLevel(r, ":", 0), arrow = topLevel(r, "<-", 0);
        if (colon >= 0 && arrow >= 0 && colon > arrow)
            colon = -1;
        int headEnd = colon >= 0 ? colon : arrow >= 0 ? arrow : r.length();
        String trigger = r.substring(0, headEnd).strip();
        String context = colon < 0 ? TRUE : r.substring(colon + 1, arrow >= 0 ? arrow : r.length()).strip();
        String body = arrow < 0 ? "" : unindent(r.substring(arrow + 2));
        return new Rule(t, label, trigger, context.isEmpty() ? TRUE : context, body);
    }

    // ── rules of beliefs: a FrameFact with code ─────────────────────────────────

    /** Whether some code is complete rules of beliefs (head :- body.), and not only the body of one. */
    public static boolean isBeliefRules(String code) {
        return code != null && topLevel(withoutComments(code), ":-", 0) >= 0;
    }

    /**
     * The rule of a belief defined by code (a FrameFact with a code component):
     * the code if it is complete rules, else the rule with the head given and
     * the code as its body:
     *
     *   expensive(Price) :-
     *       price(Price) &amp; Price &gt; 30.
     */
    public static String beliefRule(String head, String code) {
        String c = code == null ? "" : code.strip();
        if (isBeliefRules(c))
            return c.endsWith(".") ? c : c + ".";
        String body = c.endsWith(".") ? c.substring(0, c.length() - 1).stripTrailing() : c;
        return head + " :-\n    " + body.replace("\r\n", "\n").replace("\n", "\n    ") + ".";
    }

    /**
     * The body of a rule of a belief written as beliefRule writes it for a
     * head, or null if it is not: only its body is uploaded, so that its head
     * still comes from the model.
     */
    public static String beliefBody(String rules, String head) {
        List<Rule> rs = splitRules(rules);
        if (rs.size() != 1 || rs.get(0).isPlan())
            return null;
        String r = withoutComments(rs.get(0).text()).strip();
        if (r.endsWith("."))
            r = r.substring(0, r.length() - 1).strip();
        int at = topLevel(r, ":-", 0);
        if (at < 0 || !r.substring(0, at).replaceAll("\\s+", "").equals(head.replaceAll("\\s+", "")))
            return null;
        String body = unindent(r.substring(at + 2));
        return body.isEmpty() || !same(beliefRule(head, body), rules) ? null : body;
    }

    /** The first position of a text outside strings and brackets, or -1. */
    private static int topLevel(String s, String what, int from) {
        int depth = 0;
        for (int i = from; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\'') {
                for (i++; i < s.length() && s.charAt(i) != c; i++)
                    if (s.charAt(i) == '\\')
                        i++;
            } else if (c == '(' || c == '[' || c == '{') {
                depth++;
            } else if (c == ')' || c == ']' || c == '}') {
                depth--;
            } else if (depth == 0 && s.startsWith(what, i)
                       && !(what.equals(":") && s.startsWith(":-", i))) {
                return i;
            }
        }
        return -1;
    }

    /** The terms of a context joined with &amp; outside brackets: ready &amp; count(_) → ready, count(_). */
    public static List<String> contextTerms(String context) {
        List<String> result = new ArrayList<>();
        String c = context == null ? "" : context.strip();
        int from = 0;
        for (int at = topLevel(c, "&", 0); ; at = topLevel(c, "&", from)) {
            String term = (at < 0 ? c.substring(from) : c.substring(from, at)).strip();
            if (!term.isEmpty() && !term.equals(TRUE))
                result.add(term);
            if (at < 0)
                return result;
            from = at + 1;
        }
    }

    /** Code without its comments (// and /* *&#47;), outside strings. */
    private static String withoutComments(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' || c == '\'') {
                int j = i;
                for (j++; j < s.length() && s.charAt(j) != c; j++)
                    if (s.charAt(j) == '\\')
                        j++;
                sb.append(s, i, Math.min(j + 1, s.length()));
                i = j;
            } else if (c == '/' && i + 1 < s.length() && s.charAt(i + 1) == '/') {
                while (i < s.length() && s.charAt(i) != '\n')
                    i++;
                sb.append('\n');
            } else if (c == '/' && i + 1 < s.length() && s.charAt(i + 1) == '*') {
                int end = s.indexOf("*/", i + 2);
                i = end < 0 ? s.length() : end + 1;
                sb.append(' ');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /** A body without the indentation its lines (after the first) share. */
    private static String unindent(String body) {
        String[] lines = body.strip().split("\n", -1);
        int indent = Integer.MAX_VALUE;
        for (int i = 1; i < lines.length; i++)
            if (!lines[i].isBlank())
                indent = Math.min(indent, lines[i].length() - lines[i].stripLeading().length());
        StringBuilder sb = new StringBuilder(lines[0].strip());
        for (int i = 1; i < lines.length; i++)
            sb.append('\n').append(lines[i].isBlank() ? "" : lines[i].substring(indent).stripTrailing());
        return sb.toString();
    }

    /** Whether two rules are the same but for their labels and comments (blank space aside). */
    public static boolean sameRule(Rule a, Rule b) {
        return a.isPlan() && b.isPlan()
               && a.withoutLabel().replaceAll("\\s+", "").equals(b.withoutLabel().replaceAll("\\s+", ""));
    }

    /** The rules between marks of an .asl, by the id of their plan, task or agent. */
    public static Map<String, String> blocks(String asl) {
        Map<String, String> result = new LinkedHashMap<>();
        Matcher m = BLOCK.matcher(asl.replace("\r\n", "\n"));
        while (m.find())
            result.put(m.group(1).trim(), m.group(2).strip());
        return result;
    }

    /**
     * Lines with rules outside the marks: they are lost when the code is
     * generated again (the .asl is rewritten from the model).
     */
    public static List<String> rulesOutsideBlocks(String asl) {
        String rest = BLOCK.matcher(asl.replace("\r\n", "\n")).replaceAll("");
        rest = GENERATED.matcher(rest).replaceAll("");
        List<String> result = new ArrayList<>();
        for (String line : rest.split("\n")) {
            String l = line.strip();
            if (isCompleteRules(l) && !l.startsWith("//"))
                result.add(l);
        }
        return result;
    }

    /**
     * Code compared ignoring blank space at the ends of the lines (the
     * indentation too: the bodies of the rules were not indented before).
     */
    public static boolean same(String a, String b) {
        return normalize(a).equals(normalize(b));
    }

    private static String normalize(String s) {
        if (s == null)
            return "";
        StringBuilder sb = new StringBuilder();
        for (String line : s.replace("\r\n", "\n").strip().split("\n"))
            sb.append(line.strip()).append('\n');
        return sb.toString();
    }
}
