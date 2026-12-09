package ingenias.editor.entities;
import java.util.*;

public class HProducessourceRole extends RoleEntity {
    static int idCounter = 0;

    public HProducessourceRole() {
        super("HProducessourceRole" + idCounter);
        idCounter++;
    }
    public HProducessourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
