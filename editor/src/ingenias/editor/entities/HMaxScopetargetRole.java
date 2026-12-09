package ingenias.editor.entities;
import java.util.*;

public class HMaxScopetargetRole extends RoleEntity {
    static int idCounter = 0;

    public HMaxScopetargetRole() {
        super("HMaxScopetargetRole" + idCounter);
        idCounter++;
    }
    public HMaxScopetargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
