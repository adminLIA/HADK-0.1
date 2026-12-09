package ingenias.editor.entities;
import java.util.*;

public class HEscalatesTotargetRole extends RoleEntity {
    static int idCounter = 0;

    public HEscalatesTotargetRole() {
        super("HEscalatesTotargetRole" + idCounter);
        idCounter++;
    }
    public HEscalatesTotargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
