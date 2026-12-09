package ingenias.editor.entities;
import java.util.*;

public class HLoadsSkillsourceRole extends RoleEntity {
    static int idCounter = 0;

    public HLoadsSkillsourceRole() {
        super("HLoadsSkillsourceRole" + idCounter);
        idCounter++;
    }
    public HLoadsSkillsourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
