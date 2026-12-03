package hospital;

import java.util.*;

/**
 * The hospital ward of the example, common to the IAF and the JaCaMo
 * versions: the board of material orders, the contract net of each order,
 * the lift (one robot at a time) and the bodies of the robots (battery,
 * location, load). The Pedidos, Ascensor and Cuerpo applications (IAF) and
 * artifacts (CArtAgO) work through it. Every change is printed: [planta] ...
 */
public final class Planta {
    /** The floor of each place. */
    private static final Map<String, Integer> PISO = Map.of(
        "base", 0, "farmacia", 0, "almacen", 1, "sala3", 2, "sala5", 2);
    /** The battery of the robots, in the order they connect. */
    private static final int[] BATERIA_INICIAL = {80, 55, 70, 65};

    /** An order of material: from where to where, its urgency, who asked for it. */
    private static final class Pedido {
        final String id, origen, destino, urgencia, enfermero;
        boolean preparado, entregado;
        String robot = "";
        int esperadas;
        final Map<String, Integer> ofertas = new LinkedHashMap<>();
        Pedido(String id, String origen, String destino, String urgencia, String enfermero) {
            this.id = id; this.origen = origen; this.destino = destino; this.urgencia = urgencia; this.enfermero = enfermero;
        }
    }

    /** The body of a robot. */
    private static final class Cuerpo {
        int bateria;
        String ubicacion = "base", carga = "";
        boolean ocupado;
    }

    private static final Map<String, Pedido> pedidos = new LinkedHashMap<>();
    private static final Map<String, Cuerpo> cuerpos = new LinkedHashMap<>();
    private static String ascensor = null;
    private static int entregados = 0;

    private Planta() { }

    private static void log(String text) {
        System.out.println("[planta] " + text);
    }

    // ── the needs of the ward: the nurses turn them into orders ────────────

    /** The needs of material of the shift: {id, origin, destination, urgency, ms after the start}. */
    public static final String[][] NECESIDADES = {
        {"p1", "farmacia", "sala3", "urgente", "6000"},
        {"p2", "almacen", "sala5", "normal", "7000"}};

    // ── the board of orders (Pedidos) ──────────────────────────────────────

    public static synchronized void publicar(String id, String origen, String destino, String urgencia, String enfermero) {
        pedidos.put(id, new Pedido(id, origen, destino, urgencia, enfermero));
        log(enfermero + " publica el pedido " + id + ": " + origen + " -> " + destino + " (" + urgencia + ")");
    }

    /** Opens the contract net of an order: how many offers are expected. */
    public static synchronized void abrirSubasta(String id, int robots) {
        pedidos.get(id).esperadas = robots;
        log("subasta de " + id + " entre " + robots + " robots");
    }

    /**
     * Records the offer of a robot (a cost, or -1 if it does not bid). When all
     * the expected offers are in, it returns the winner (the lowest cost), or
     * "ninguno" if nobody bid; before, "".
     */
    public static synchronized String registrarOferta(String id, String robot, int coste) {
        Pedido p = pedidos.get(id);
        p.ofertas.put(robot, coste);
        log(robot + (coste < 0 ? " no oferta por " + id : " oferta " + coste + " por " + id));
        if (p.ofertas.size() < p.esperadas)
            return "";
        String ganador = "ninguno";
        int mejor = Integer.MAX_VALUE;
        for (Map.Entry<String, Integer> o : p.ofertas.entrySet())
            if (o.getValue() >= 0 && o.getValue() < mejor) {
                mejor = o.getValue();
                ganador = o.getKey();
            }
        return ganador;
    }

    public static synchronized void adjudicar(String id, String robot) {
        Pedido p = pedidos.get(id);
        p.robot = robot;
        cuerpo(robot).ocupado = true;
        log(id + " adjudicado a " + robot);
    }

    public static synchronized String origen(String id) { return pedidos.get(id).origen; }

    public static synchronized String destino(String id) { return pedidos.get(id).destino; }

    public static synchronized void preparar(String id) {
        pedidos.get(id).preparado = true;
        log(id + " preparado en " + pedidos.get(id).origen);
    }

    public static synchronized void retirar(String id, String robot) {
        Pedido p = pedidos.get(id);
        p.entregado = true;
        cuerpo(robot).ocupado = false;
        entregados++;
        log("pedido " + id + " entregado por " + robot + " y retirado del tablon (" + entregados + " de "
            + NECESIDADES.length + ")");
        if (entregados == NECESIDADES.length)
            log("todos los pedidos entregados; baterias " + baterias());
    }

    // ── the lift (Ascensor): one robot at a time ───────────────────────────

    public static synchronized boolean reservar(String robot) {
        if (ascensor != null && !ascensor.equals(robot)) {
            log("ascensor ocupado por " + ascensor + ": " + robot + " espera");
            return false;
        }
        ascensor = robot;
        return true;
    }

    public static synchronized void liberar(String robot) {
        if (robot.equals(ascensor))
            ascensor = null;
    }

    // ── the bodies of the robots (Cuerpo) ──────────────────────────────────

    private static Cuerpo cuerpo(String robot) {
        Cuerpo c = cuerpos.get(robot);
        if (c == null) {
            c = new Cuerpo();
            c.bateria = BATERIA_INICIAL[cuerpos.size() % BATERIA_INICIAL.length];
            cuerpos.put(robot, c);
            log(robot + " conectado en base con bateria " + c.bateria);
        }
        return c;
    }

    public static synchronized int bateria(String robot) { return cuerpo(robot).bateria; }

    public static synchronized boolean ocupado(String robot) { return cuerpo(robot).ocupado; }

    /** Whether going to a place changes floor (the robot needs the lift). */
    public static synchronized boolean otroPiso(String robot, String sala) {
        return !PISO.getOrDefault(cuerpo(robot).ubicacion, 0).equals(PISO.getOrDefault(sala, 0));
    }

    /** Moves the robot (5 % of battery); false without battery or, between floors, without the lift. */
    public static boolean ir(String robot, String sala) {
        synchronized (Planta.class) {
            Cuerpo c = cuerpo(robot);
            if (c.bateria < 5) {
                log(robot + " sin bateria");
                return false;
            }
            boolean cambio = !PISO.getOrDefault(c.ubicacion, 0).equals(PISO.getOrDefault(sala, 0));
            if (cambio && !robot.equals(ascensor)) {
                log(robot + " no puede cambiar de piso sin el ascensor");
                return false;
            }
            log(robot + " va de " + c.ubicacion + " a " + sala + (cambio ? " en ascensor" : ""));
        }
        try { Thread.sleep(500); } catch (InterruptedException e) { }   // the trip, outside the lock
        synchronized (Planta.class) {
            Cuerpo c = cuerpo(robot);
            c.bateria -= 5;
            c.ubicacion = sala;
        }
        return true;
    }

    /** Picks up an order: false while it is not prepared. */
    public static synchronized boolean recoger(String robot, String id) {
        Pedido p = pedidos.get(id);
        if (!p.preparado)
            return false;
        cuerpo(robot).carga = id;
        log(robot + " recoge " + id + " en " + cuerpo(robot).ubicacion);
        return true;
    }

    public static synchronized void dejar(String robot, String id) {
        cuerpo(robot).carga = "";
        log(robot + " deja " + id + " en " + cuerpo(robot).ubicacion);
    }

    private static String baterias() {
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, Cuerpo> c : cuerpos.entrySet())
            b.append(b.length() == 0 ? "" : ", ").append(c.getKey()).append(' ').append(c.getValue().bateria);
        return b.toString();
    }
}
