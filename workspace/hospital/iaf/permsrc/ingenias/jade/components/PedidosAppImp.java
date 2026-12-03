package ingenias.jade.components;

import ingenias.jade.mental.*;

/**
 * Pedidos for the IAF: the board of orders of the shared runtime
 * (src/hospital/Planta.java). Its events (NecesidadMaterial, PedidoPublicado,
 * PedidoAdjudicado) go to the mental state of its owners from a thread of
 * their own: a task keeps the mental state of its agent while it runs.
 */
public class PedidosAppImp extends PedidosApp {

    private static final java.util.concurrent.ExecutorService DELIVERY =
        java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "Pedidos events");
            t.setDaemon(true);
            return t;
        });

    public PedidosAppImp() {
        super();
        // the needs of material of the shift, at their time
        Thread turno = new Thread(() -> {
            long inicio = System.currentTimeMillis();
            for (String[] n : hospital.Planta.NECESIDADES) {
                try {
                    Thread.sleep(Math.max(0, inicio + Long.parseLong(n[4]) - System.currentTimeMillis()));
                } catch (InterruptedException e) {
                    return;
                }
                notifyOwners(() -> {
                    NecesidadMaterial ev = new NecesidadMaterial();
                    ev.setpedido(n[0]); ev.setorigen(n[1]); ev.setdestino(n[2]); ev.seturgencia(n[3]);
                    return ev;
                });
            }
        }, "Turno");
        turno.setDaemon(true);
        turno.start();
    }

    /** Puts an event (a new instance for each owner) in the mental state of the owners. */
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

    public void publicar(java.lang.String pedido, java.lang.String origen, java.lang.String destino,
                         java.lang.String urgencia, java.lang.String enfermero) {
        hospital.Planta.publicar(pedido, origen, destino, urgencia, enfermero);
        notifyOwners(() -> {
            PedidoPublicado ev = new PedidoPublicado();
            ev.setpedido(pedido); ev.setorigen(origen); ev.setdestino(destino); ev.seturgencia(urgencia);
            return ev;
        });
    }

    public void abrirSubasta(java.lang.String pedido, int robots) {
        hospital.Planta.abrirSubasta(pedido, robots);
    }

    public java.lang.String registrarOferta(java.lang.String pedido, java.lang.String robot, int coste) {
        return hospital.Planta.registrarOferta(pedido, robot, coste);
    }

    public void adjudicar(java.lang.String pedido, java.lang.String robot) {
        hospital.Planta.adjudicar(pedido, robot);
        notifyOwners(() -> {
            PedidoAdjudicado ev = new PedidoAdjudicado();
            ev.setpedido(pedido); ev.setrobot(robot);
            return ev;
        });
    }

    public java.lang.String origen(java.lang.String pedido) {
        return hospital.Planta.origen(pedido);
    }

    public java.lang.String destino(java.lang.String pedido) {
        return hospital.Planta.destino(pedido);
    }

    public void preparar(java.lang.String pedido) {
        hospital.Planta.preparar(pedido);
    }

    public void retirar(java.lang.String pedido, java.lang.String robot) {
        hospital.Planta.retirar(pedido, robot);
    }
}
