// CArtAgO artifact of userGUI (EnvironmentApplication): the user, simulated by
// the shared runtime (src/java/cine/Cines.java). A while after the start it
// wants to watch a movie:
//     signal("userWantsMovie", movieName, maxPrice, session);
package tools;

import cartago.*;

public class UserGUI extends Artifact {

    void init() {
        execInternalOp("user");
    }

    @INTERNAL_OPERATION
    void user() {
        await_time(Long.parseLong(cine.Cines.USER_WANTS[3]));
        String movie = cine.Cines.USER_WANTS[0], session = cine.Cines.USER_WANTS[2];
        int maxPrice = Integer.parseInt(cine.Cines.USER_WANTS[1]);
        cine.Cines.userWants(movie, maxPrice, session);
        signal("userWantsMovie", movie, maxPrice, session);
    }

    @OPERATION
    void presentTicket(String movieName, String session, String seat, int price, String cinema) {
        cine.Cines.presentTicket(movieName, session, seat, price, cinema);
    }
}
