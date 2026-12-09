package ingenias.editor.entities;
import java.util.*;

public class HGovernssourceRole extends RoleEntity {
    static int idCounter = 0;

    public HGovernssourceRole() {
        super("HGovernssourceRole" + idCounter);
        idCounter++;
    }
    public HGovernssourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
