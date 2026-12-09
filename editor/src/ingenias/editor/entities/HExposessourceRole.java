package ingenias.editor.entities;
import java.util.*;

public class HExposessourceRole extends RoleEntity {
    static int idCounter = 0;

    public HExposessourceRole() {
        super("HExposessourceRole" + idCounter);
        idCounter++;
    }
    public HExposessourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
