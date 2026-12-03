package ingenias.editor.entities;
import java.util.*;

public class AObservestargetRole extends RoleEntity {
    static int idCounter = 0;

    public AObservestargetRole() {
        super("AObservestargetRole" + idCounter);
        idCounter++;
    }
    public AObservestargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
