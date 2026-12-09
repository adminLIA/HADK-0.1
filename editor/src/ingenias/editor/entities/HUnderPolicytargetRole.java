package ingenias.editor.entities;
import java.util.*;

public class HUnderPolicytargetRole extends RoleEntity {
    static int idCounter = 0;

    public HUnderPolicytargetRole() {
        super("HUnderPolicytargetRole" + idCounter);
        idCounter++;
    }
    public HUnderPolicytargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
