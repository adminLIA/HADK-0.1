package ingenias.editor.entities;
import java.util.*;

public class HConfirmationEscalatesTosourceRole extends RoleEntity {
    static int idCounter = 0;

    public HConfirmationEscalatesTosourceRole() {
        super("HConfirmationEscalatesTosourceRole" + idCounter);
        idCounter++;
    }
    public HConfirmationEscalatesTosourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
