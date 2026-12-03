package ingenias.editor.entities;
import java.util.*;

public class EJoinsWorkspace extends NAryEdgeEntity {

    public EJoinsWorkspace(String id) {
        super(id);
    }

    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }

    public String toString() { return getId() + ":" + getType(); }
}
