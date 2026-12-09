package ingenias.editor.entities;
import java.util.*;

public class HMaxScopesourceRole extends RoleEntity {
    static int idCounter = 0;

    public HMaxScopesourceRole() {
        super("HMaxScopesourceRole" + idCounter);
        idCounter++;
    }
    public HMaxScopesourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
