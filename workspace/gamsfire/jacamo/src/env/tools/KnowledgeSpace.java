// CArtAgO artifact of knowledgeSpace (EnvironmentApplication): the knowledge
// space of the shared runtime (src/java/gamsfire/Knowledge.java). The events it
// causes are signals for the agents that focus on it:
//     signal("incidentConfirmed", incident, kind, landmark);
//     signal("zoneThreatened", zone, population, firefront);
//     signal("invalidated", incident, decision);
package tools;

import cartago.*;

public class KnowledgeSpace extends Artifact {

    void init() {
    }

    /** Signals each event, {name, arguments...}. */
    private void signalAll(java.util.List<String[]> events) {
        for (String[] e : events)
            switch (e[0]) {
                case "incidentConfirmed": signal("incidentConfirmed", e[1], e[2], e[3]); break;
                case "zoneThreatened": signal("zoneThreatened", e[1], Integer.parseInt(e[2]), e[3]); break;
                default: signal("invalidated", e[1], e[2]);
            }
    }

    @OPERATION
    void addReport(String role, String report, String kind, String landmark, double confidence, String source) {
        signalAll(gamsfire.Knowledge.addReport(role, report, kind, landmark, confidence, source));
    }

    @OPERATION
    void fuseScan(String role, String landmark, String result) {
        signalAll(gamsfire.Knowledge.fuseScan(role, landmark, result));
    }

    @OPERATION
    void isUnsafe(String road, OpFeedbackParam<Boolean> result) {
        result.set(gamsfire.Knowledge.isUnsafe(road));
    }

    @OPERATION
    void lastScan(String landmark, OpFeedbackParam<Integer> result) {
        result.set(gamsfire.Knowledge.lastScan(landmark));
    }

    @OPERATION
    void recordDecision(String role, String action, String choice, String rationale, String evidence, OpFeedbackParam<String> result) {
        result.set(gamsfire.Knowledge.recordDecision(role, action, choice, rationale, evidence));
    }

    @OPERATION
    void cancelDecision(String role, String decision, String incident, OpFeedbackParam<String> result) {
        result.set(gamsfire.Knowledge.cancelDecision(role, decision, incident));
    }

    @OPERATION
    void handoff(String role, String unit, OpFeedbackParam<String> result) {
        result.set(gamsfire.Knowledge.handoff(role, unit));
    }
}
