package ingenias.editor.entities;
import java.util.*;

public class HConfirmationEscalatesTotargetRole extends RoleEntity {
    static int idCounter = 0;

    public HConfirmationEscalatesTotargetRole() {
        super("HConfirmationEscalatesTotargetRole" + idCounter);
        idCounter++;
    }
    public HConfirmationEscalatesTotargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
