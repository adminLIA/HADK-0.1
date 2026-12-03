package ingenias.editor.entities;
import java.util.*;

public class EContainsArtifactsourceRole extends RoleEntity {
    static int idCounter = 0;

    public EContainsArtifactsourceRole() {
        super("EContainsArtifactsourceRole" + idCounter);
        idCounter++;
    }
    public EContainsArtifactsourceRole(String id) { super(id); }
    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }
}
