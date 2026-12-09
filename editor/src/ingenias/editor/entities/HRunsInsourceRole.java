package ingenias.editor.entities;
import java.util.*;

public class HRunsInsourceRole extends RoleEntity {
    static int idCounter = 0;

    public HRunsInsourceRole() {
        super("HRunsInsourceRole" + idCounter);
        idCounter++;
    }
    public HRunsInsourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
