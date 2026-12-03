package ingenias.jade.components;

/** AuditLog for the IAF: the audit of the shared runtime (src/gamsfire/Audit.java). */
public class AuditLogAppImp extends AuditLogApp {

    public AuditLogAppImp() {
        super();
    }

    public void record(java.lang.String type, java.lang.String role, java.lang.String detail) {
        gamsfire.Audit.record(type, role, detail);
    }
}
