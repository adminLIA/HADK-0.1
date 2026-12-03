package gamsfire;

import java.util.*;

/**
 * The LLM advisor of GAMS-Fire, emulated (as GAMS_LLM=mock in the original
 * case study): it interprets reports and proposes routes and scan targets.
 * Its proposals are only proposals: the agents filter them (BDI deliberation)
 * and the harness gate checks the actions.
 *
 * Capabilities (sovereignty specification of the model):
 *   ReportInterpretation  accept if confidence >= 0.5 and the landmark is known
 *   ScanTargetProposal    best target not scanned in the last 2 ticks
 *   RouteProposal         best route not unsafe in the knowledge space
 */
public final class Advisor {
    private static final List<String> LANDMARKS = List.of("Aldea", "Vilar", "Monte", "C1");

    /** Ranked routes to each landmark (the first ones may cross the fire). */
    private static final Map<String, List<String>> ROUTES = Map.of(
        "Aldea", List.of("R3", "A52", "C1"),
        "Vilar", List.of("N7", "A52", "C1"),
        "Monte", List.of("C1", "R3"),
        "C1", List.of("C1", "A52"));

    private Advisor() { }

    /** The kind of incident a report describes: fire, trapped, corridor, supply or none. */
    public static String classifyKind(String text) {
        String t = text.toLowerCase();
        if (t.contains("fire") || t.contains("flames") || t.contains("smoke")) return "fire";
        if (t.contains("trapped")) return "trapped";
        if (t.contains("blocked")) return "corridor";
        if (t.contains("needs") || t.contains("water")) return "supply";
        return "none";
    }

    /** The landmark a report refers to, or "unknown". */
    public static String classifyLandmark(String text) {
        for (String l : LANDMARKS)
            if (text.contains(l)) return l;
        return "unknown";
    }

    /** The confidence of the interpretation. */
    public static double classifyConfidence(String text) {
        if (text.contains("I think")) return 0.3;
        return text.contains("huge") ? 0.95 : 0.9;
    }

    /** The route of rank n (0 the best) to a landmark, or "" when there are no more. */
    public static String proposeRoute(String landmark, String purpose, int rank) {
        List<String> r = ROUTES.getOrDefault(landmark, List.of("A52"));
        return rank < r.size() ? r.get(rank) : "";
    }

    /**
     * The scan target of rank n, grounded on the knowledge space: the landmarks
     * of the confirmed incidents and the populated zones, the ones scanned
     * longest ago first.
     */
    public static String proposeScanTarget(int rank) {
        List<String> targets = new ArrayList<>(Knowledge.confirmedLandmarks());
        for (String z : List.of("Aldea", "Vilar", "Monte"))
            if (!targets.contains(z)) targets.add(z);
        targets.remove("C1");
        targets.sort(Comparator.comparingInt(Knowledge::lastScan));
        return rank < targets.size() ? targets.get(rank) : "";
    }
}
