package cine;

import java.util.*;

/**
 * The world of the cinema example, common to the IAF and the JaCaMo versions:
 * the box offices of the cinemas (the movies, sessions, prices and free
 * seats), the virtual terminal of the buyer (the cinemas it has tried, its
 * payments) and the user (what it wants to watch). The UserGUI,
 * VirtualTerminal and BoxOffice applications (IAF) and artifacts (CArtAgO)
 * work through it. Every step is printed: [cinema] ...
 */
public final class Cines {
    /** What the user wants: {movie, maximum price, session, ms after the start}. */
    public static final String[] USER_WANTS = {"Rambo", "9", "1900", "6000"};

    /** The box office of a cinema: price of each movie and free seats of each movie and session. */
    private static final class Taquilla {
        final Map<String, Integer> price = new HashMap<>();
        final Map<String, List<String>> seats = new HashMap<>();
    }

    private static final Map<String, Taquilla> cinemas = new LinkedHashMap<>();
    static {
        Taquilla plaza = new Taquilla();
        plaza.price.put("Rambo", 12);
        plaza.seats.put("Rambo@1900", new ArrayList<>(List.of("1", "2", "3", "4", "5")));
        cinemas.put("Plaza", plaza);
        Taquilla sol = new Taquilla();
        sol.price.put("Rambo", 8);
        sol.price.put("Alien", 7);
        sol.seats.put("Rambo@1900", new ArrayList<>(List.of("7", "8", "9")));
        sol.seats.put("Alien@2200", new ArrayList<>(List.of("1", "2")));
        cinemas.put("Sol", sol);
    }

    /** The attempts of each buyer for each movie: buyer@movie -> number of cinemas asked. */
    private static final Map<String, Integer> attempts = new HashMap<>();
    private static int operations = 0;

    private Cines() { }

    private static void log(String text) {
        System.out.println("[cinema] " + text);
    }

    // ── the user (UserGUI) ─────────────────────────────────────────────────

    public static void userWants(String movie, int maxPrice, String session) {
        log("the user wants to watch " + movie + " at " + session + " for " + maxPrice + " euros at most");
    }

    public static void presentTicket(String movie, String session, String seat, int price, String cinema) {
        log("the user gets the ticket: " + movie + " at " + session + " in " + cinema + ", seat " + seat + ", " + price
            + " euros");
    }

    public static void apologizeForFailure(String movie) {
        log("sorry, there is no ticket for " + movie + " at a good price");
    }

    // ── the buyer's virtual terminal (VirtualTerminal) ─────────────────────

    /** The number of the next attempt of a buyer for a movie (0 the first one). */
    public static synchronized int nextAttempt(String buyer, String movie) {
        return attempts.merge(buyer + "@" + movie, 1, Integer::sum) - 1;
    }

    /** Pays a ticket: the id of the operation. */
    public static synchronized String pay(String buyer, String cinema, int price) {
        String op = "OP" + (++operations);
        log(buyer + " pays " + price + " euros to " + cinema + " with its virtual terminal (" + op + ")");
        return op;
    }

    // ── the box offices of the cinemas (BoxOffice) ─────────────────────────

    /** The first free seat for a movie and session, or "" if there is none. */
    public static synchronized String seat(String cinema, String movie, String session) {
        List<String> free = cinemas.get(cinema).seats.get(movie + "@" + session);
        String seat = free == null || free.isEmpty() ? "" : free.get(0);
        log(cinema + (seat.isEmpty() ? " has no seat for " + movie + " at " + session
                                     : " offers seat " + seat + " for " + movie + " at " + session + ", "
                                       + price(cinema, movie) + " euros"));
        return seat;
    }

    public static synchronized int price(String cinema, String movie) {
        return cinemas.get(cinema).price.getOrDefault(movie, 0);
    }

    public static synchronized void sell(String cinema, String movie, String session, String seat) {
        cinemas.get(cinema).seats.get(movie + "@" + session).remove(seat);
        log(cinema + " sells seat " + seat + " for " + movie + " at " + session);
    }

    /** What the buyer decides about an offer, printed. */
    public static void decision(String buyer, String cinema, String movie, int price, int maxPrice, boolean accepted) {
        log(buyer + (accepted ? " accepts" : " rejects") + " the offer of " + cinema + " for " + movie + " (" + price
            + " euros, " + maxPrice + " at most)");
    }
}
