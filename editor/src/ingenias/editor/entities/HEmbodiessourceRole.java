package ingenias.editor.entities;
import java.util.*;

public class HEmbodiessourceRole extends RoleEntity {
    static int idCounter = 0;

    public HEmbodiessourceRole() {
        super("HEmbodiessourceRole" + idCounter);
        idCounter++;
    }
    public HEmbodiessourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
