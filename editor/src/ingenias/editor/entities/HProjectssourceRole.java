package ingenias.editor.entities;
import java.util.*;

public class HProjectssourceRole extends RoleEntity {
    static int idCounter = 0;

    public HProjectssourceRole() {
        super("HProjectssourceRole" + idCounter);
        idCounter++;
    }
    public HProjectssourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
