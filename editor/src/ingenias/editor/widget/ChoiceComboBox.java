/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.widget;

import java.awt.event.FocusListener;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

/**
 * An attribute with a closed list of values (the type of a norm, the operator
 * of a goal decomposition...). The first value of the list is the default one:
 * it is the value of an attribute that has none, or a value that is not in the
 * list.
 */
public class ChoiceComboBox extends JComboBox<String> implements Editable, ConfigurableWidget, java.io.Serializable {

    private final DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();

    public ChoiceComboBox() {
        super();
        setEditable(false);
        setModel(model);
    }

    @Override
    public void setDefaultValues(Vector values) {
        model.removeAllElements();
        for (Object o : values)
            model.addElement(o.toString());
        if (model.getSize() > 0)
            setSelectedIndex(0);
    }

    @Override
    public void setText(String text) {
        String value = text == null ? "" : text.trim();
        if (model.getIndexOf(value) >= 0)
            setSelectedItem(value);
        else if (model.getSize() > 0)
            setSelectedIndex(0);
    }

    @Override
    public String getText() {
        Object selected = getSelectedItem();
        if (selected != null)
            return selected.toString();
        return model.getSize() > 0 ? model.getElementAt(0) : "";
    }

    @Override
    public void addFocusListener(FocusListener fl) {
        super.addFocusListener(fl);
    }
}
