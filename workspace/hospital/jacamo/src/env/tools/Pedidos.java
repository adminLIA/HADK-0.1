// CArtAgO artifact of pedidos (EnvironmentApplication): the board of orders of
// the shared runtime (src/java/hospital/Planta.java). Its signals:
//     signal("necesidadMaterial", pedido, origen, destino, urgencia);
//     signal("pedidoPublicado", pedido, origen, destino, urgencia);
//     signal("pedidoAdjudicado", pedido, robot);
package tools;

import cartago.*;

public class Pedidos extends Artifact {

    void init() {
        execInternalOp("turno");
    }

    /** The needs of material of the shift, at their time. */
    @INTERNAL_OPERATION
    void turno() {
        long inicio = System.currentTimeMillis();
        for (String[] n : hospital.Planta.NECESIDADES) {
            await_time(Math.max(0, inicio + Long.parseLong(n[4]) - System.currentTimeMillis()));
            signal("necesidadMaterial", n[0], n[1], n[2], n[3]);
        }
    }

    @OPERATION
    void publicar(String pedido, String origen, String destino, String urgencia, String enfermero) {
        hospital.Planta.publicar(pedido, origen, destino, urgencia, enfermero);
        signal("pedidoPublicado", pedido, origen, destino, urgencia);
    }

    @OPERATION
    void abrirSubasta(String pedido, int robots) {
        hospital.Planta.abrirSubasta(pedido, robots);
    }

    @OPERATION
    void registrarOferta(String pedido, String robot, int coste, OpFeedbackParam<String> result) {
        result.set(hospital.Planta.registrarOferta(pedido, robot, coste));
    }

    @OPERATION
    void adjudicar(String pedido, String robot) {
        hospital.Planta.adjudicar(pedido, robot);
        signal("pedidoAdjudicado", pedido, robot);
    }

    @OPERATION
    void origen(String pedido, OpFeedbackParam<String> result) {
        result.set(hospital.Planta.origen(pedido));
    }

    @OPERATION
    void destino(String pedido, OpFeedbackParam<String> result) {
        result.set(hospital.Planta.destino(pedido));
    }

    @OPERATION
    void preparar(String pedido) {
        hospital.Planta.preparar(pedido);
    }

    @OPERATION
    void retirar(String pedido, String robot) {
        hospital.Planta.retirar(pedido, robot);
    }
}
