package ingenias.editor.entities;
import java.util.*;

public class HOutcomeUpdatessourceRole extends RoleEntity {
    static int idCounter = 0;

    public HOutcomeUpdatessourceRole() {
        super("HOutcomeUpdatessourceRole" + idCounter);
        idCounter++;
    }
    public HOutcomeUpdatessourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
