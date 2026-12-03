package ingenias.jade.components;

/**
 * McpHarness for the IAF: the gate of the MCP server gams-firesim. Every tool
 * call goes through the regimented policies (TOOL-ROLE, ROAD-007, EVAC-001,
 * HUMAN-001, UAV-001) of the shared runtime (src/gamsfire/World.java).
 */
public class McpHarnessAppImp extends McpHarnessApp {

    public McpHarnessAppImp() {
        super();
    }

    public java.lang.String getReport(java.lang.String role, int tick) {
        return gamsfire.World.getReport(role, tick);
    }

    public java.lang.String getReportSource(java.lang.String role, int tick) {
        return gamsfire.World.getReportSource(role, tick);
    }

    public java.lang.String uavScan(java.lang.String role, java.lang.String landmark) {
        return gamsfire.World.uavScan(role, landmark);
    }

    public java.lang.String roadStatus(java.lang.String role, java.lang.String road) {
        return gamsfire.World.roadStatus(role, road);
    }

    public java.lang.String dispatch(java.lang.String role, java.lang.String unit, java.lang.String task,
                                     java.lang.String landmark, java.lang.String route) {
        return gamsfire.World.dispatch(role, unit, task, landmark, route);
    }

    public java.lang.String evacuate(java.lang.String role, java.lang.String zone, java.lang.String route,
                                     java.lang.String approval) {
        return gamsfire.World.evacuate(role, zone, route, approval);
    }
}
