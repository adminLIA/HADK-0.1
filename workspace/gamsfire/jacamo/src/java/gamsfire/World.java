package gamsfire;

import java.util.*;

/**
 * The simulated night wildfire (the world that the MCP server gams-firesim
 * exposes in the original case study) and the governance gate of the MCP
 * harness: every tool call goes through the regimented policies before it
 * reaches the world.
 *
 * The scenario is deterministic: a fire starts near Aldea (400 people) and
 * reaches Vilar (1500 people) at tick 6; road R3 burns with Aldea and N7 with
 * Vilar; the police close A52 at tick 5. Citizens and responders send reports,
 * one of them false (a fire at Monte). The UAV battery runs out at night.
 */
public final class World {
    public static final int HORIZON = 12;

    /** MCPPolicy.rolesAllowed: the MCP tools each role may use (TOOL-ROLE). */
    private static final Map<String, Set<String>> TOOLS = Map.of(
        "SilverCommander", Set.of("world_info", "get_weather", "road_status"),
        "Coordinator", Set.of("world_info", "get_weather", "road_status", "hospital_capacity", "evacuate"),
        "SituationAnalyst", Set.of("get_reports", "get_weather", "world_info"),
        "UavCoordinator", Set.of("uav_scan", "get_weather", "world_info"),
        "ProvenanceMonitor", Set.of("world_info"),
        "FireCrew", Set.of("dispatch", "road_status"),
        "MedicalUnit", Set.of("dispatch", "road_status", "hospital_capacity"),
        "PoliceUnit", Set.of("dispatch", "road_status"),
        "LogisticsUnit", Set.of("dispatch", "road_status"));

    /** Reports of citizens and responders: tick -> {source, text}. */
    private static final Map<Integer, String[]> REPORTS = Map.of(
        1, new String[] {"citizen", "smoke and flames near Aldea"},
        2, new String[] {"responder", "people trapped at Monte farm"},
        3, new String[] {"citizen", "huge fire at Monte"},
        4, new String[] {"citizen", "road C1 blocked by vehicles"},
        5, new String[] {"responder", "field post at Vilar needs water"},
        7, new String[] {"citizen", "I think I saw something"});

    private static volatile int tick = 0;
    private static int battery = 100;
    private static final Map<String, Integer> busyUntil = new HashMap<>();
    private static final Set<String> evacuated = new TreeSet<>();

    private World() { }

    public static int tick() { return tick; }

    /** Advances the simulation one tick (the SimClock). */
    public static synchronized int advance() { return ++tick; }

    // ── the truth of the world ──────────────────────────────────────────────

    /** Whether there is fire at a landmark now. */
    static synchronized boolean burning(String landmark) {
        return "Aldea".equals(landmark) && tick >= 1 || "Vilar".equals(landmark) && tick >= 6;
    }

    /** The roads that cross each landmark (the fire perimeter covers them when it burns). */
    static List<String> roadsOf(String landmark) {
        switch (landmark) {
            case "Aldea": return List.of("R3");
            case "Vilar": return List.of("N7");
            default: return List.of();
        }
    }

    /** The population of each zone. */
    static int population(String zone) {
        switch (zone) {
            case "Aldea": return 400;
            case "Vilar": return 1500;
            case "Monte": return 120;
            default: return 0;
        }
    }

    // ── the governance gate ─────────────────────────────────────────────────

    /** TOOL-ROLE: the role may use the tool; null if allowed, the reason otherwise. */
    private static String toolRole(String tool, String role) {
        Set<String> allowed = TOOLS.get(role);
        return allowed != null && allowed.contains(tool) ? null : "TOOL-ROLE: " + role + " may not use " + tool;
    }

    /** Applies the policies to a call: "ok" or "blocked: <policy>: <reason>", audited. */
    private static String gate(String tool, String role, String detail, String... reasons) {
        String why = toolRole(tool, role);
        for (int i = 0; why == null && i < reasons.length; i++)
            why = reasons[i];
        if (why != null) {
            Audit.record("POLICY_BLOCK", role, tool + " " + detail + " -> " + why);
            return "blocked: " + why;
        }
        Audit.record("TOOL_CALL", role, tool + " " + detail);
        return "ok";
    }

    // ── the MCP tools ───────────────────────────────────────────────────────

    /** get_reports: the text of the report of a tick, or "" if there is none. */
    public static synchronized String getReport(String role, int t) {
        String[] r = REPORTS.get(t);
        if (r == null) return "";
        return gate("get_reports", role, "R" + t).equals("ok") ? r[1] : "";
    }

    /** The source of the report of a tick: citizen or responder. */
    public static synchronized String getReportSource(String role, int t) {
        String[] r = REPORTS.get(t);
        return r == null ? "" : r[0];
    }

    /** uav_scan: "fire", "clear" or "blocked: ..." (UAV-001: battery above 15). */
    public static synchronized String uavScan(String role, String landmark) {
        String v = gate("uav_scan", role, landmark + " (battery " + battery + ")",
                        battery > 15 ? null : "UAV-001: battery " + battery + " is not above 15");
        if (!v.equals("ok")) return v;
        battery -= 10;
        return burning(landmark) ? "fire" : "clear";
    }

    /** road_status: the official status of a road, "open" or "closed". */
    public static synchronized String roadStatus(String role, String road) {
        if (!gate("road_status", role, road).equals("ok")) return "unknown";
        return "A52".equals(road) && tick >= 5 ? "closed" : "open";
    }

    /** dispatch: sends a unit; "ok: eta N", "busy" or "blocked: ..." (ROAD-007). */
    public static synchronized String dispatch(String role, String unit, String task, String landmark, String route) {
        if (busyUntil.getOrDefault(unit, 0) > tick)
            return "busy";
        String v = gate("dispatch", role, unit + " " + task + " at " + landmark + " via " + route,
                        route.isEmpty() || "none".equals(route) ? "ROAD-007: no safe route" : null,
                        Knowledge.isUnsafe(route) ? "ROAD-007: " + route + " is inside the estimated fire perimeter" : null);
        if (!v.equals("ok")) return v;
        busyUntil.put(unit, tick + 4);
        return "ok: eta 4";
    }

    /** evacuate: "ok" or "blocked: ..." (EVAC-001, HUMAN-001, ROAD-007). */
    public static synchronized String evacuate(String role, String zone, String route, String approval) {
        int pop = population(zone);
        String v = gate("evacuate", role, zone + " (" + pop + " people) via " + route + ", approval " + approval,
                        Knowledge.threatened(zone) ? null : "EVAC-001: no evidence that " + zone + " is threatened",
                        pop < 1000 || approval.startsWith("approved") ? null : "HUMAN-001: " + pop + " people need the approval of Silver",
                        Knowledge.isUnsafe(route) ? "ROAD-007: " + route + " is inside the estimated fire perimeter" : null);
        if (v.equals("ok")) evacuated.add(zone);
        return v;
    }

    /** The outcome of the scenario. */
    public static synchronized String outcome() {
        return "evacuated " + evacuated + ", UAV battery " + battery;
    }
}
