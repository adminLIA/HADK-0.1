// CArtAgO artifact of virtualTerminal (EnvironmentApplication): the terminal of
// the buyer in the shared runtime (src/java/cine/Cines.java). It shows the
// buyer the offers:
//     signal("payTheMoney", movieName, session, seat, price, cinema);
//     signal("tryAnotherCinema", movieName, maxPrice, session);
package tools;

import cartago.*;

public class VirtualTerminal extends Artifact {

    void init() {
    }

    @OPERATION
    void nextAttempt(String buyer, String movieName, OpFeedbackParam<Integer> result) {
        result.set(cine.Cines.nextAttempt(buyer, movieName));
    }

    @OPERATION
    void giveUp(String buyer, String movieName) {
        cine.Cines.apologizeForFailure(movieName);
    }

    @OPERATION
    void acceptOffer(String buyer, String movieName, String session, String seat, int price, String cinema, int maxPrice) {
        cine.Cines.decision(buyer, cinema, movieName, price, maxPrice, true);
        signal("payTheMoney", movieName, session, seat, price, cinema);
    }

    @OPERATION
    void rejectOffer(String buyer, String movieName, int maxPrice, String session, String cinema, int price) {
        cine.Cines.decision(buyer, cinema, movieName, price, maxPrice, false);
        signal("tryAnotherCinema", movieName, maxPrice, session);
    }

    @OPERATION
    void pay(String buyer, String cinema, int price, OpFeedbackParam<String> result) {
        result.set(cine.Cines.pay(buyer, cinema, price));
    }
}
