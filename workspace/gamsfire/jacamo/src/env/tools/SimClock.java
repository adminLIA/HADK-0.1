// CArtAgO artifact of simClock (EnvironmentApplication): the night of the
// scenario. After the agents start, it advances the world every 1.5 s and
// signals tick(T) to the agents that focus on it, for 12 ticks; then it prints
// the outcome and the audit summary.
//     signal("tick", tick);
package tools;

import cartago.*;

public class SimClock extends Artifact {

    void init() {
        execInternalOp("run");
    }

    @INTERNAL_OPERATION
    void run() {
        await_time(8000);
        for (int t = 1; t <= gamsfire.World.HORIZON; t++) {
            int tick = gamsfire.World.advance();
            System.out.println("[clock] tick " + tick);
            signal("tick", tick);
            await_time(1500);
        }
        System.out.println("[clock] scenario over: " + gamsfire.World.outcome() + "; " + gamsfire.Audit.summary());
    }

    @OPERATION
    void currentTick(OpFeedbackParam<Integer> result) {
        result.set(gamsfire.World.tick());
    }
}
