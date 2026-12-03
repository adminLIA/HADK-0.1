package ingenias.jade.components;

import ingenias.jade.mental.*;

/**
 * SimClock for the IAF: the night of the scenario. After the agents start, it
 * advances the world every 1.5 s and puts a Tick in the mental state of its
 * owners, for 12 ticks; then it prints the outcome and the audit summary.
 */
public class SimClockAppImp extends SimClockApp {

    public SimClockAppImp() {
        super();
        Thread clock = new Thread(() -> {
            try {
                Thread.sleep(8000);
                for (int t = 1; t <= gamsfire.World.HORIZON; t++) {
                    int tick = gamsfire.World.advance();
                    System.out.println("[clock] tick " + tick);
                    for (ingenias.jade.JADEAgent owner : getMultipleOwners()) {
                        Tick event = new Tick();
                        event.settick(tick);
                        owner.getMSM().addMentalEntity(event);
                    }
                    Thread.sleep(1500);
                }
                System.out.println("[clock] scenario over: " + gamsfire.World.outcome() + "; " + gamsfire.Audit.summary());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "SimClock");
        clock.setDaemon(true);
        clock.start();
    }

    public int currentTick() {
        return gamsfire.World.tick();
    }
}
