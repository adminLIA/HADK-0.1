package ingenias.editor.entities;
import java.util.*;

public class HGovernstargetRole extends RoleEntity {
    static int idCounter = 0;

    public HGovernstargetRole() {
        super("HGovernstargetRole" + idCounter);
        idCounter++;
    }
    public HGovernstargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
