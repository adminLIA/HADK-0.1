package ingenias.jade.components;

import ingenias.jade.mental.*;

/**
 * UserGUI for the IAF: the user, simulated by the shared runtime
 * (src/cine/Cines.java). A while after the start it wants to watch a movie
 * (event UserWantsMovie, in the mental state of the interface agent); it is
 * shown the ticket it gets.
 */
public class UserGUIAppImp extends UserGUIApp {

    private static final java.util.concurrent.ExecutorService DELIVERY =
        java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "UserGUI events");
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

    public UserGUIAppImp() {
        super();
        Thread user = new Thread(() -> {
            try {
                Thread.sleep(Long.parseLong(cine.Cines.USER_WANTS[3]));
            } catch (InterruptedException e) {
                return;
            }
            String movie = cine.Cines.USER_WANTS[0], session = cine.Cines.USER_WANTS[2];
            int maxPrice = Integer.parseInt(cine.Cines.USER_WANTS[1]);
            cine.Cines.userWants(movie, maxPrice, session);
            notifyOwners(() -> {
                UserWantsMovie ev = new UserWantsMovie();
                ev.setmovieName(movie); ev.setmaxPrice(maxPrice); ev.setsession(session);
                return ev;
            });
        }, "User");
        user.setDaemon(true);
        user.start();
    }

    public void presentTicket(java.lang.String movieName, java.lang.String session, java.lang.String seat, int price,
                              java.lang.String cinema) {
        cine.Cines.presentTicket(movieName, session, seat, price, cinema);
    }
}
