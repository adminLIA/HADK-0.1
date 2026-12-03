package ingenias.editor.entities;
import java.util.*;

public class EHasObservablePropertysourceRole extends RoleEntity {
    static int idCounter = 0;

    public EHasObservablePropertysourceRole() {
        super("EHasObservablePropertysourceRole" + idCounter);
        idCounter++;
    }
    public EHasObservablePropertysourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
