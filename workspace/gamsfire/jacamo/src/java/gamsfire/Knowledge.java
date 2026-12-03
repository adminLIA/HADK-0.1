package gamsfire;

import java.util.*;

/**
 * The knowledge space of GAMS-Fire: the common operational picture (incident
 * hypotheses, firefront estimate, threatened zones, unsafe roads), the
 * rationales of the decisions with the evidence they depend on (provenance),
 * and the shift hand-offs.
 *
 * Its operations return the events they cause, {name, arg1, arg2...}, which the
 * KnowledgeSpace application (IAF) puts in the mental state of its owners and
 * the artifact (CArtAgO) signals to the agents that focus on it.
 */
public final class Knowledge {
    /** Reliability of each kind of source of reports. */
    private static final Map<String, Double> RELIABILITY = Map.of("citizen", 0.6, "responder", 0.9);

    /** An incident hypothesis. */
    private static final class Incident {
        final String id, kind, landmark;
        double p;
        String status = "hypothesis";
        Incident(String id, String kind, String landmark) { this.id = id; this.kind = kind; this.landmark = landmark; }
    }

    private static final Map<String, Incident> incidents = new LinkedHashMap<>();
    private static final Set<String> threatened = new TreeSet<>(), unsafe = new TreeSet<>();
    private static final Map<String, Integer> lastScan = new HashMap<>();
    /** decision id -> the evidence (incidents, firefront versions) it depends on */
    private static final Map<String, List<String>> dependsOn = new LinkedHashMap<>();
    private static final Set<String> cancelled = new HashSet<>();
    private static int firefront = 0, decisions = 0;

    private Knowledge() { }

    private static List<String[]> events(String[]... es) { return new ArrayList<>(Arrays.asList(es)); }

    /**
     * Fuses an interpreted report into the incident hypotheses (noisy-OR of
     * confidence x reliability of the source). Event IncidentConfirmed(incident,
     * kind, landmark) when the probability reaches 0.5 for the first time.
     */
    public static synchronized List<String[]> addReport(String role, String report, String kind, String landmark,
                                                         double confidence, String source) {
        String key = kind + "@" + landmark;
        Incident inc = null;
        for (Incident i : incidents.values())
            if ((i.kind + "@" + i.landmark).equals(key)) inc = i;
        if (inc == null) {
            inc = new Incident("I" + (incidents.size() + 1), kind, landmark);
            incidents.put(inc.id, inc);
        }
        double w = confidence * RELIABILITY.getOrDefault(source, 0.5);
        inc.p = 1 - (1 - inc.p) * (1 - w);
        Audit.record("REPORT_FUSED", role, report + " -> " + inc.id + " " + kind + " at " + landmark
                     + String.format(java.util.Locale.ROOT, " p=%.2f", inc.p));
        if (inc.p >= 0.5 && inc.status.equals("hypothesis")) {
            inc.status = "confirmed";
            return events(new String[] {"incidentConfirmed", inc.id, kind, landmark});
        }
        return events();
    }

    /**
     * Fuses a thermal scan of a landmark. Fire: new firefront version, the zone
     * is threatened (event ZoneThreatened(zone, population, firefront)) and its
     * roads are unsafe. Clear: the fire incidents there are invalidated, with the
     * decisions that depended on them (event Invalidated(incident, decision)).
     */
    public static synchronized List<String[]> fuseScan(String role, String landmark, String result) {
        List<String[]> out = events();
        if (result.startsWith("blocked")) return out;
        lastScan.put(landmark, World.tick());
        if (result.equals("fire")) {
            firefront++;
            Audit.record("FIREFRONT", role, "FF" + firefront + ": fire at " + landmark);
            for (String road : World.roadsOf(landmark))
                if (unsafe.add(road)) Audit.record("UNSAFE_ROAD", role, road + " (FF" + firefront + ")");
            if (World.population(landmark) > 0 && threatened.add(landmark))
                out.add(new String[] {"zoneThreatened", landmark, String.valueOf(World.population(landmark)), "FF" + firefront});
        } else {
            for (Incident i : incidents.values())
                if (i.landmark.equals(landmark) && i.kind.equals("fire") && i.status.equals("confirmed")) {
                    i.status = "invalidated";
                    List<String> decs = new ArrayList<>();
                    for (Map.Entry<String, List<String>> d : dependsOn.entrySet())
                        if (d.getValue().contains(i.id)) decs.add(d.getKey());
                    Audit.record("INFO_INVALIDATED", role, i.id + " (fire at " + landmark + "): thermal scan is clear; dependent decisions " + decs);
                    for (String d : decs) out.add(new String[] {"invalidated", i.id, d});
                    if (decs.isEmpty()) out.add(new String[] {"invalidated", i.id, ""});
                }
        }
        return out;
    }

    /** Whether a road is inside the estimated fire perimeter (ROAD-007 uses it). */
    public static synchronized boolean isUnsafe(String road) { return unsafe.contains(road); }

    /** Whether there is evidence that a zone is threatened (EVAC-001 uses it). */
    public static synchronized boolean threatened(String zone) { return threatened.contains(zone); }

    /** The tick of the last scan of a landmark (-10 if never scanned). */
    public static synchronized int lastScan(String landmark) { return lastScan.getOrDefault(landmark, -10); }

    /** The confirmed incidents, oldest first: their landmarks are candidate scan targets. */
    static synchronized List<String> confirmedLandmarks() {
        List<String> r = new ArrayList<>();
        for (Incident i : incidents.values())
            if (i.status.equals("confirmed") && !r.contains(i.landmark)) r.add(i.landmark);
        return r;
    }

    /**
     * Records a decision with its rationale and the evidence it depends on
     * (an incident or a firefront version): the persisted rationale of GAMS.
     * Returns the id of the decision.
     */
    public static synchronized String recordDecision(String role, String action, String choice, String rationale,
                                                     String evidence) {
        String id = "D" + (++decisions);
        dependsOn.put(id, evidence.isEmpty() ? List.of() : List.of(evidence));
        Audit.record("DECISION", role, id + " " + action + " " + choice + " because " + rationale
                     + (evidence.isEmpty() ? "" : " [evidence " + evidence + "]"));
        return id;
    }

    /** Cancels a decision whose evidence has been invalidated. */
    public static synchronized String cancelDecision(String role, String decision, String incident) {
        if (decision.isEmpty() || !cancelled.add(decision)) return "nothing to cancel";
        Audit.record("GOAL_DROPPED", role, decision + " cancelled: " + incident + " invalidated by thermal evidence");
        return "cancelled " + decision;
    }

    /** Shift change: what the outgoing crew of a unit leaves to its successor. */
    public static synchronized String handoff(String role, String unit) {
        String kept = "unsafe roads " + unsafe + ", threatened zones " + threatened;
        Audit.record("HANDOFF", role, unit + " -> " + unit + "-shift2, kept " + kept);
        return kept;
    }
}
