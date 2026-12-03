package ingenias.editor.entities;
import java.util.*;

public class EProvidesOperation extends NAryEdgeEntity {

    public EProvidesOperation(String id) {
        super(id);
    }

    public void fromMap(Map ht) { super.fromMap(ht); }
    public void toMap(Map ht)   { super.toMap(ht); }

    public String toString() { return getId() + ":" + getType(); }
}
