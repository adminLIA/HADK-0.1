package ingenias.editor.entities;
import java.util.*;

public class HUsesModelsourceRole extends RoleEntity {
    static int idCounter = 0;

    public HUsesModelsourceRole() {
        super("HUsesModelsourceRole" + idCounter);
        idCounter++;
    }
    public HUsesModelsourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
