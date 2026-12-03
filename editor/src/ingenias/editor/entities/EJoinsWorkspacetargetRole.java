package ingenias.editor.entities;
import java.util.*;

public class EJoinsWorkspacetargetRole extends RoleEntity {
    static int idCounter = 0;

    public EJoinsWorkspacetargetRole() {
        super("EJoinsWorkspacetargetRole" + idCounter);
        idCounter++;
    }
    public EJoinsWorkspacetargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
