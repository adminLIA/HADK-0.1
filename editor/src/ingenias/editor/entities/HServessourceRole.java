package ingenias.editor.entities;
import java.util.*;

public class HServessourceRole extends RoleEntity {
    static int idCounter = 0;

    public HServessourceRole() {
        super("HServessourceRole" + idCounter);
        idCounter++;
    }
    public HServessourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
