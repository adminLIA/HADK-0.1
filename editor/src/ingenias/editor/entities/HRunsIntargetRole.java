package ingenias.editor.entities;
import java.util.*;

public class HRunsIntargetRole extends RoleEntity {
    static int idCounter = 0;

    public HRunsIntargetRole() {
        super("HRunsIntargetRole" + idCounter);
        idCounter++;
    }
    public HRunsIntargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
