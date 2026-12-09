package ingenias.editor.entities;
import java.util.*;

public class HAssignedTosourceRole extends RoleEntity {
    static int idCounter = 0;

    public HAssignedTosourceRole() {
        super("HAssignedTosourceRole" + idCounter);
        idCounter++;
    }
    public HAssignedTosourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
