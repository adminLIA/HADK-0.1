package ingenias.editor.entities;
import java.util.*;

public class HRepresentstargetRole extends RoleEntity {
    static int idCounter = 0;

    public HRepresentstargetRole() {
        super("HRepresentstargetRole" + idCounter);
        idCounter++;
    }
    public HRepresentstargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
