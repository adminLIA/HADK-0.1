package ingenias.editor.entities;
import java.util.*;

public class EProvidesOperationtargetRole extends RoleEntity {
    static int idCounter = 0;

    public EProvidesOperationtargetRole() {
        super("EProvidesOperationtargetRole" + idCounter);
        idCounter++;
    }
    public EProvidesOperationtargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
