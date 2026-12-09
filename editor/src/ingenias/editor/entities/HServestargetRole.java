package ingenias.editor.entities;
import java.util.*;

public class HServestargetRole extends RoleEntity {
    static int idCounter = 0;

    public HServestargetRole() {
        super("HServestargetRole" + idCounter);
        idCounter++;
    }
    public HServestargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
