// CArtAgO artifact of ascensor (EnvironmentApplication): the lift of the shared
// runtime (src/java/hospital/Planta.java), one robot at a time.
package tools;

import cartago.*;

public class Ascensor extends Artifact {

    void init() {
    }

    @OPERATION
    void reservar(String robot, OpFeedbackParam<Boolean> result) {
        result.set(hospital.Planta.reservar(robot));
    }

    @OPERATION
    void liberar(String robot) {
        hospital.Planta.liberar(robot);
    }
}
