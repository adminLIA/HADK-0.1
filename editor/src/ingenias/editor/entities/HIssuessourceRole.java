package ingenias.editor.entities;
import java.util.*;

public class HIssuessourceRole extends RoleEntity {
    static int idCounter = 0;

    public HIssuessourceRole() {
        super("HIssuessourceRole" + idCounter);
        idCounter++;
    }
    public HIssuessourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
