/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.codesync;

/** One update found by the synchronizer, applied only if the user accepts it. */
public class Change {

    public enum Kind {
        MODEL("Model"), DIAGRAM("Diagram"), CODE("Code"), NEW_ENTITY("New entity"), REMOVAL("Removal"),
        WARNING("Warning");

        final String label;

        Kind(String label) {
            this.label = label;
        }
    }

    /** The update itself; it may throw anything, which is reported. */
    public interface Action {
        void run() throws Exception;
    }

    public final Kind kind;
    public final String description;
    public final Action action;
    /** Whether it is applied; the user can change it in the dialog. */
    public boolean selected;

    public Change(Kind kind, String description, Action action) {
        this.kind = kind;
        this.description = description;
        this.action = action;
        this.selected = action != null;
    }

    public static Change warning(String description) {
        return new Change(Kind.WARNING, description, null);
    }

    public boolean isWarning() {
        return action == null;
    }
}
