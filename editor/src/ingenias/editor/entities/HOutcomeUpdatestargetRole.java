package ingenias.editor.entities;
import java.util.*;

public class HOutcomeUpdatestargetRole extends RoleEntity {
    static int idCounter = 0;

    public HOutcomeUpdatestargetRole() {
        super("HOutcomeUpdatestargetRole" + idCounter);
        idCounter++;
    }
    public HOutcomeUpdatestargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
