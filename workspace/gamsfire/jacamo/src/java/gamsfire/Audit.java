package gamsfire;

import java.util.*;

/**
 * The audit of GAMS-Fire: every relevant event (tool calls, decisions,
 * delegations, overrides, invalidations, hand-offs) with the role that
 * caused it and its detail. Common to the IAF and the JaCaMo versions: the
 * AuditLog application (IAF) and artifact (CArtAgO) record through it, and so
 * do the other components of the environment.
 */
public final class Audit {
    private static final List<String> events = new ArrayList<>();
    private static final Map<String, Integer> byType = new TreeMap<>();

    private Audit() { }

    /** Records an event and prints it: [audit] #n t=tick TYPE role: detail */
    public static synchronized void record(String type, String role, String detail) {
        String line = String.format("[audit] #%02d t=%02d %-17s %s: %s", events.size() + 1, World.tick(), type, role, detail);
        events.add(line);
        byType.merge(type, 1, Integer::sum);
        System.out.println(line);
    }

    /** The number of events of each type, printed at the end of the scenario. */
    public static synchronized String summary() {
        return events.size() + " audit events " + byType;
    }
}
