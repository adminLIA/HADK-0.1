package ingenias.jade.components;

/** Ascensor for the IAF: the lift of the shared runtime (src/hospital/Planta.java), one robot at a time. */
public class AscensorAppImp extends AscensorApp {

    public AscensorAppImp() {
        super();
    }

    public boolean reservar(java.lang.String robot) {
        return hospital.Planta.reservar(robot);
    }

    public void liberar(java.lang.String robot) {
        hospital.Planta.liberar(robot);
    }
}
