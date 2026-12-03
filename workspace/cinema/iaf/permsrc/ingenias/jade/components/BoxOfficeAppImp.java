package ingenias.jade.components;

/** BoxOffice for the IAF: the box offices of the cinemas in the shared runtime (src/cine/Cines.java). */
public class BoxOfficeAppImp extends BoxOfficeApp {

    public BoxOfficeAppImp() {
        super();
    }

    public java.lang.String seat(java.lang.String cinema, java.lang.String movieName, java.lang.String session) {
        return cine.Cines.seat(cinema, movieName, session);
    }

    public int price(java.lang.String cinema, java.lang.String movieName) {
        return cine.Cines.price(cinema, movieName);
    }

    public void sell(java.lang.String cinema, java.lang.String movieName, java.lang.String session, java.lang.String seat) {
        cine.Cines.sell(cinema, movieName, session, seat);
    }
}
