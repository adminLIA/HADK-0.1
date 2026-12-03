package ingenias.jade.components;

/** Cuerpo for the IAF: the bodies of the robots in the shared runtime (src/hospital/Planta.java). */
public class CuerpoAppImp extends CuerpoApp {

    public CuerpoAppImp() {
        super();
    }

    public int bateria(java.lang.String robot) {
        return hospital.Planta.bateria(robot);
    }

    public boolean ocupado(java.lang.String robot) {
        return hospital.Planta.ocupado(robot);
    }

    public boolean otroPiso(java.lang.String robot, java.lang.String sala) {
        return hospital.Planta.otroPiso(robot, sala);
    }

    public boolean ir(java.lang.String robot, java.lang.String sala) {
        return hospital.Planta.ir(robot, sala);
    }

    public boolean recoger(java.lang.String robot, java.lang.String pedido) {
        return hospital.Planta.recoger(robot, pedido);
    }

    public void dejar(java.lang.String robot, java.lang.String pedido) {
        hospital.Planta.dejar(robot, pedido);
    }
}
