package ingenias.editor.entities;
import java.util.*;

public class HRepresentssourceRole extends RoleEntity {
    static int idCounter = 0;

    public HRepresentssourceRole() {
        super("HRepresentssourceRole" + idCounter);
        idCounter++;
    }
    public HRepresentssourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
