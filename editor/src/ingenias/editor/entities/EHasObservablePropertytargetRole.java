package ingenias.editor.entities;
import java.util.*;

public class EHasObservablePropertytargetRole extends RoleEntity {
    static int idCounter = 0;

    public EHasObservablePropertytargetRole() {
        super("EHasObservablePropertytargetRole" + idCounter);
        idCounter++;
    }
    public EHasObservablePropertytargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
