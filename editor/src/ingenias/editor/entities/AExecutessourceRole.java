package ingenias.editor.entities;
import java.util.*;

public class AExecutessourceRole extends RoleEntity {
    static int idCounter = 0;

    public AExecutessourceRole() {
        super("AExecutessourceRole" + idCounter);
        idCounter++;
    }
    public AExecutessourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
