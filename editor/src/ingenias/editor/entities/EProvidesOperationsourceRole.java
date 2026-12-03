package ingenias.editor.entities;
import java.util.*;

public class EProvidesOperationsourceRole extends RoleEntity {
    static int idCounter = 0;

    public EProvidesOperationsourceRole() {
        super("EProvidesOperationsourceRole" + idCounter);
        idCounter++;
    }
    public EProvidesOperationsourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
