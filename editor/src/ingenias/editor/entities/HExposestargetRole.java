package ingenias.editor.entities;
import java.util.*;

public class HExposestargetRole extends RoleEntity {
    static int idCounter = 0;

    public HExposestargetRole() {
        super("HExposestargetRole" + idCounter);
        idCounter++;
    }
    public HExposestargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
