/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic

    This file is part of INGENIAS IDE, a support tool for the INGENIAS
    methodology, availabe at http://grasia.fdi.ucm.es/ingenias or
    http://ingenias.sourceforge.net

    INGENIAS IDE is free software; you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation; either version 2 of the License, or
    (at your option) any later version.

    INGENIAS IDE is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with INGENIAS IDE; if not, write to the Free Software
    Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA

*/

package ingenias.editor.widget;

import ingenias.editor.CodeLanguage;

import java.awt.event.FocusListener;
import java.util.Vector;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

/**
 * Language of a code component: a closed list (Java, Python, AgentSpeak,
 * Other), since the code generators decide with it in which files the code
 * can be included. A value of a previous version is shown as its equivalent
 * (Jason as AgentSpeak, C++ as Other...); an empty one is shown with nothing
 * selected and kept empty unless a language is chosen.
 */
public class LanguageComboBox extends JComboBox<String> implements Editable, ConfigurableWidget, java.io.Serializable {

    private final DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();

    public LanguageComboBox() {
        super();
        setEditable(false);
        setModel(model);
        setToolTipText("<html>Language of the code. The generators include it only in files of that language:<br>"
                       + "Java in the Java classes of the IAF, AgentSpeak in the .asl files of Jason/JaCaMo agents.<br>"
                       + "An INGENIASComponent in Python implements in Python the artifacts and internal actions it "
                       + "realizes</html>");
    }

    @Override
    public void setDefaultValues(Vector values) {
        model.removeAllElements();
        for (Object o : values)
            model.addElement(o.toString());
        setSelectedIndex(-1);
    }

    @Override
    public void setText(String text) {
        String language = CodeLanguage.normalize(text);
        if (language.isEmpty() || model.getIndexOf(language) < 0)
            setSelectedIndex(-1);
        else
            setSelectedItem(language);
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
