package ingenias.editor.entities;
import java.util.*;

public class HScopesourceRole extends RoleEntity {
    static int idCounter = 0;

    public HScopesourceRole() {
        super("HScopesourceRole" + idCounter);
        idCounter++;
    }
    public HScopesourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
