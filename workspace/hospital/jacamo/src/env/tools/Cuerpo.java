// CArtAgO artifact of cuerpo (EnvironmentApplication): the bodies of the robots
// in the shared runtime (src/java/hospital/Planta.java).
package tools;

import cartago.*;

public class Cuerpo extends Artifact {

    void init() {
    }

    @OPERATION
    void bateria(String robot, OpFeedbackParam<Integer> result) {
        result.set(hospital.Planta.bateria(robot));
    }

    @OPERATION
    void ocupado(String robot, OpFeedbackParam<Boolean> result) {
        result.set(hospital.Planta.ocupado(robot));
    }

    @OPERATION
    void otroPiso(String robot, String sala, OpFeedbackParam<Boolean> result) {
        result.set(hospital.Planta.otroPiso(robot, sala));
    }

    @OPERATION
    void ir(String robot, String sala, OpFeedbackParam<Boolean> result) {
        result.set(hospital.Planta.ir(robot, sala));
    }

    @OPERATION
    void recoger(String robot, String pedido, OpFeedbackParam<Boolean> result) {
        result.set(hospital.Planta.recoger(robot, pedido));
    }

    @OPERATION
    void dejar(String robot, String pedido) {
        hospital.Planta.dejar(robot, pedido);
    }
}
