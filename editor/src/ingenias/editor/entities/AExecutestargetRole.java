package ingenias.editor.entities;
import java.util.*;

public class AExecutestargetRole extends RoleEntity {
    static int idCounter = 0;

    public AExecutestargetRole() {
        super("AExecutestargetRole" + idCounter);
        idCounter++;
    }
    public AExecutestargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
