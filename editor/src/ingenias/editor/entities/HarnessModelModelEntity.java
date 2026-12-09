
package ingenias.editor.entities;
import java.util.*;

public class HarnessModelModelEntity extends ModelEntity {

    public HarnessModelModelEntity(String id) {
        super(id);
        this.setModelType("HarnessModel");
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);
    }

    public void toMap(Map ht) {
        super.toMap(ht);
    }

    public String toString() {
        if (getModelID() == null)
            return "";
        else
            return getModelID();
    }

}
