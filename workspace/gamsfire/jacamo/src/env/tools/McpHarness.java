// CArtAgO artifact of mcpHarness (EnvironmentApplication): the gate of the MCP
// server gams-firesim. Every tool call goes through the regimented policies
// (TOOL-ROLE, ROAD-007, EVAC-001, HUMAN-001, UAV-001) of the shared runtime
// (src/java/gamsfire/World.java).
package tools;

import cartago.*;

public class McpHarness extends Artifact {

    void init() {
    }

    @OPERATION
    void getReport(String role, int tick, OpFeedbackParam<String> result) {
        result.set(gamsfire.World.getReport(role, tick));
    }

    @OPERATION
    void getReportSource(String role, int tick, OpFeedbackParam<String> result) {
        result.set(gamsfire.World.getReportSource(role, tick));
    }

    @OPERATION
    void uavScan(String role, String landmark, OpFeedbackParam<String> result) {
        result.set(gamsfire.World.uavScan(role, landmark));
    }

    @OPERATION
    void roadStatus(String role, String road, OpFeedbackParam<String> result) {
        result.set(gamsfire.World.roadStatus(role, road));
    }

    @OPERATION
    void dispatch(String role, String unit, String task, String landmark, String route, OpFeedbackParam<String> result) {
        result.set(gamsfire.World.dispatch(role, unit, task, landmark, route));
    }

    @OPERATION
    void evacuate(String role, String zone, String route, String approval, OpFeedbackParam<String> result) {
        result.set(gamsfire.World.evacuate(role, zone, route, approval));
    }
}
