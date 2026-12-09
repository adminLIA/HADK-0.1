package ingenias.editor.entities;
import java.util.*;

public class HEmbodiestargetRole extends RoleEntity {
    static int idCounter = 0;

    public HEmbodiestargetRole() {
        super("HEmbodiestargetRole" + idCounter);
        idCounter++;
    }
    public HEmbodiestargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
