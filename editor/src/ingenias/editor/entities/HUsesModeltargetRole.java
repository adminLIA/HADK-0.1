package ingenias.editor.entities;
import java.util.*;

public class HUsesModeltargetRole extends RoleEntity {
    static int idCounter = 0;

    public HUsesModeltargetRole() {
        super("HUsesModeltargetRole" + idCounter);
        idCounter++;
    }
    public HUsesModeltargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
