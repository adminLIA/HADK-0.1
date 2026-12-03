package ingenias.editor.entities;
import java.util.*;

public class AObservessourceRole extends RoleEntity {
    static int idCounter = 0;

    public AObservessourceRole() {
        super("AObservessourceRole" + idCounter);
        idCounter++;
    }
    public AObservessourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
