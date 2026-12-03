// CArtAgO artifact of auditLog (EnvironmentApplication): the audit of the
// shared runtime (src/java/gamsfire/Audit.java).
package tools;

import cartago.*;

public class AuditLog extends Artifact {

    void init() {
    }

    @OPERATION
    void record(String type, String role, String detail) {
        gamsfire.Audit.record(type, role, detail);
    }
}
