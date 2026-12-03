package ingenias.jade.components;

import ingenias.jade.mental.*;

/**
 * KnowledgeSpace for the IAF: the knowledge space of the shared runtime
 * (src/gamsfire/Knowledge.java). The events it causes (IncidentConfirmed,
 * ZoneThreatened, Invalidated) go to the mental state of its owners; the
 * tasks of the agents that perceive them consume them.
 */
public class KnowledgeSpaceAppImp extends KnowledgeSpaceApp {

    /**
     * The events go to the owners from a thread of their own: a task keeps the
     * mental state of its agent while it runs, so two tasks of different agents
     * that put events in each other's mental state would wait for each other.
     */
    private static final java.util.concurrent.ExecutorService DELIVERY =
        java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "KnowledgeSpace events");
            t.setDaemon(true);
            return t;
        });

    public KnowledgeSpaceAppImp() {
        super();
    }

    /** Puts each event, {name, arguments...}, in the mental state of every owner (in the delivery thread). */
    private void notifyOwners(java.util.List<String[]> events) {
        if (events.isEmpty())
            return;
        java.util.List<ingenias.jade.JADEAgent> owners = new java.util.ArrayList<>(getMultipleOwners());
        DELIVERY.execute(() -> deliver(events, owners));
    }

    private static void deliver(java.util.List<String[]> events, java.util.List<ingenias.jade.JADEAgent> owners) {
        for (String[] e : events)
            for (ingenias.jade.JADEAgent owner : owners) {
                ingenias.editor.entities.RuntimeEvent event;
                switch (e[0]) {
                    case "incidentConfirmed": {
                        IncidentConfirmed ev = new IncidentConfirmed();
                        ev.setincident(e[1]); ev.setkind(e[2]); ev.setlandmark(e[3]);
                        event = ev;
                        break;
                    }
                    case "zoneThreatened": {
                        ZoneThreatened ev = new ZoneThreatened();
                        ev.setzone(e[1]); ev.setpopulation(Integer.parseInt(e[2])); ev.setfirefront(e[3]);
                        event = ev;
                        break;
                    }
                    default: {
                        Invalidated ev = new Invalidated();
                        ev.setincident(e[1]); ev.setdecision(e[2]);
                        event = ev;
                    }
                }
                try {
                    owner.getMSM().addMentalEntity(event);
                } catch (ingenias.exception.InvalidEntity ex) {
                    ex.printStackTrace();
                }
            }
    }

    public void addReport(java.lang.String role, java.lang.String report, java.lang.String kind,
                          java.lang.String landmark, double confidence, java.lang.String source) {
        notifyOwners(gamsfire.Knowledge.addReport(role, report, kind, landmark, confidence, source));
    }

    public void fuseScan(java.lang.String role, java.lang.String landmark, java.lang.String result) {
        notifyOwners(gamsfire.Knowledge.fuseScan(role, landmark, result));
    }

    public boolean isUnsafe(java.lang.String road) {
        return gamsfire.Knowledge.isUnsafe(road);
    }

    public int lastScan(java.lang.String landmark) {
        return gamsfire.Knowledge.lastScan(landmark);
    }

    public java.lang.String recordDecision(java.lang.String role, java.lang.String action, java.lang.String choice,
                                           java.lang.String rationale, java.lang.String evidence) {
        return gamsfire.Knowledge.recordDecision(role, action, choice, rationale, evidence);
    }

    public java.lang.String cancelDecision(java.lang.String role, java.lang.String decision, java.lang.String incident) {
        return gamsfire.Knowledge.cancelDecision(role, decision, incident);
    }

    public java.lang.String handoff(java.lang.String role, java.lang.String unit) {
        return gamsfire.Knowledge.handoff(role, unit);
    }
}
