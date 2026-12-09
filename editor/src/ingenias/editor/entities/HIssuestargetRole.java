package ingenias.editor.entities;
import java.util.*;

public class HIssuestargetRole extends RoleEntity {
    static int idCounter = 0;

    public HIssuestargetRole() {
        super("HIssuestargetRole" + idCounter);
        idCounter++;
    }
    public HIssuestargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
