/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.widget;

import java.awt.event.FocusListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

/**
 * The name of one of the tasks or plans of the specification (PlanLabel of a
 * message): its rules are labelled with it in the .asl of its agents, and
 * tellHow sends them (.plan_label) or untellHow removes them. The first value,
 * empty, is no task.
 */
public class TaskLabelComboBox extends JComboBox<String>
        implements Editable, ConfigurableWidget, ModelChoiceWidget, java.io.Serializable {

    private final DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();

    public TaskLabelComboBox() {
        super();
        setEditable(false);
        setModel(model);
        model.addElement("");
        setToolTipText("The task or plan whose rules tellHow sends (their label in the .asl) or untellHow removes");
    }

    @Override
    public void setDefaultValues(Vector values) {
        // the values are the tasks and plans of the specification (setObjectManager)
    }

    @Override
    public void setObjectManager(ingenias.editor.ObjectManager om) {
        List<String> names = new ArrayList<>();
        for (Object o : om.getAllObjects())
            if (o instanceof ingenias.editor.entities.Task)
                names.add(((ingenias.editor.entities.Task) o).getId());
        names.sort(String.CASE_INSENSITIVE_ORDER);
        Object selected = getSelectedItem();
        model.removeAllElements();
        model.addElement("");
        for (String n : names)
            if (model.getIndexOf(n) < 0)
                model.addElement(n);
        setText(selected == null ? "" : selected.toString());
    }

    @Override
    public void setText(String text) {
        String value = text == null ? "" : text.trim();
        // a task that is no longer in the specification is kept, so that it is not lost unnoticed
        if (model.getIndexOf(value) < 0)
            model.addElement(value);
        setSelectedItem(value);
    }

    @Override
    public String getText() {
        Object selected = getSelectedItem();
        return selected == null ? "" : selected.toString();
    }

    @Override
    public void addFocusListener(FocusListener fl) {
        super.addFocusListener(fl);
    }
}
