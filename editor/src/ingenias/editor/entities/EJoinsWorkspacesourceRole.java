package ingenias.editor.entities;
import java.util.*;

public class EJoinsWorkspacesourceRole extends RoleEntity {
    static int idCounter = 0;

    public EJoinsWorkspacesourceRole() {
        super("EJoinsWorkspacesourceRole" + idCounter);
        idCounter++;
    }
    public EJoinsWorkspacesourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
