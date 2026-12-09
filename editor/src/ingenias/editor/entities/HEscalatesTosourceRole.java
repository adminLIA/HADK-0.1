package ingenias.editor.entities;
import java.util.*;

public class HEscalatesTosourceRole extends RoleEntity {
    static int idCounter = 0;

    public HEscalatesTosourceRole() {
        super("HEscalatesTosourceRole" + idCounter);
        idCounter++;
    }
    public HEscalatesTosourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
