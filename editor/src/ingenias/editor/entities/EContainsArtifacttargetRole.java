package ingenias.editor.entities;
import java.util.*;

public class EContainsArtifacttargetRole extends RoleEntity {
    static int idCounter = 0;

    public EContainsArtifacttargetRole() {
        super("EContainsArtifacttargetRole" + idCounter);
        idCounter++;
    }
    public EContainsArtifacttargetRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
