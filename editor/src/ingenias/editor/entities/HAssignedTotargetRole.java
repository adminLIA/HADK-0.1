package ingenias.editor.entities;
import java.util.*;

public class HAssignedTotargetRole extends RoleEntity {
    static int idCounter = 0;

    public HAssignedTotargetRole() {
        super("HAssignedTotargetRole" + idCounter);
        idCounter++;
    }
    public HAssignedTotargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
