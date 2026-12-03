// CArtAgO artifact of boxOffice (EnvironmentApplication): the box offices of
// the cinemas in the shared runtime (src/java/cine/Cines.java).
package tools;

import cartago.*;

public class BoxOffice extends Artifact {

    void init() {
    }

    @OPERATION
    void seat(String cinema, String movieName, String session, OpFeedbackParam<String> result) {
        result.set(cine.Cines.seat(cinema, movieName, session));
    }

    @OPERATION
    void price(String cinema, String movieName, OpFeedbackParam<Integer> result) {
        result.set(cine.Cines.price(cinema, movieName));
    }

    @OPERATION
    void sell(String cinema, String movieName, String session, String seat) {
        cine.Cines.sell(cinema, movieName, session, seat);
    }
}
