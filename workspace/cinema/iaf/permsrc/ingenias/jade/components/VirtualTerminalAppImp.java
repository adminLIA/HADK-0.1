package ingenias.jade.components;

import ingenias.jade.mental.*;

/**
 * VirtualTerminal for the IAF: the terminal of the buyer in the shared runtime
 * (src/cine/Cines.java). It shows the buyer the offers: when it accepts one it
 * raises PayTheMoney, when it rejects one, TryAnotherCinema.
 */
public class VirtualTerminalAppImp extends VirtualTerminalApp {

    private static final java.util.concurrent.ExecutorService DELIVERY =
        java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "VirtualTerminal events");
            t.setDaemon(true);
            return t;
        });

    /** Puts an event (a new instance for each owner) in the mental state of the owners, from the delivery thread. */
    private void notifyOwners(java.util.function.Supplier<ingenias.editor.entities.RuntimeEvent> event) {
        java.util.List<ingenias.jade.JADEAgent> owners = new java.util.ArrayList<>(getMultipleOwners());
        DELIVERY.execute(() -> {
            for (ingenias.jade.JADEAgent owner : owners)
                try {
                    owner.getMSM().addMentalEntity(event.get());
                } catch (ingenias.exception.InvalidEntity e) {
                    e.printStackTrace();
                }
        });
    }

    public VirtualTerminalAppImp() {
        super();
    }

    public int nextAttempt(java.lang.String buyer, java.lang.String movieName) {
        return cine.Cines.nextAttempt(buyer, movieName);
    }

    public void giveUp(java.lang.String buyer, java.lang.String movieName) {
        cine.Cines.apologizeForFailure(movieName);
    }

    public void acceptOffer(java.lang.String buyer, java.lang.String movieName, java.lang.String session,
                            java.lang.String seat, int price, java.lang.String cinema, int maxPrice) {
        cine.Cines.decision(buyer, cinema, movieName, price, maxPrice, true);
        notifyOwners(() -> {
            PayTheMoney ev = new PayTheMoney();
            ev.setmovieName(movieName); ev.setsession(session); ev.setseat(seat); ev.setprice(price); ev.setcinema(cinema);
            return ev;
        });
    }

    public void rejectOffer(java.lang.String buyer, java.lang.String movieName, int maxPrice, java.lang.String session,
                            java.lang.String cinema, int price) {
        cine.Cines.decision(buyer, cinema, movieName, price, maxPrice, false);
        notifyOwners(() -> {
            TryAnotherCinema ev = new TryAnotherCinema();
            ev.setmovieName(movieName); ev.setmaxPrice(maxPrice); ev.setsession(session);
            return ev;
        });
    }

    public java.lang.String pay(java.lang.String buyer, java.lang.String cinema, int price) {
        return cine.Cines.pay(buyer, cinema, price);
    }
}
