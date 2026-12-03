/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.widget;

/**
 * A widget whose values are elements of the specification (the tasks and
 * plans of TaskLabelComboBox): the edition dialog gives it the objects of the
 * specification before showing the value of the attribute.
 */
public interface ModelChoiceWidget {

    void setObjectManager(ingenias.editor.ObjectManager om);
}
