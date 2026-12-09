package ingenias.editor.entities;
import java.util.*;

public class HProducestargetRole extends RoleEntity {
    static int idCounter = 0;

    public HProducestargetRole() {
        super("HProducestargetRole" + idCounter);
        idCounter++;
    }
    public HProducestargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
