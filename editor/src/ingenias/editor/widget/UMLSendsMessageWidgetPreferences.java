
/*
    Copyright (C) 2002 Jorge Gomez Sanz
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
import org.jgraph.graph.*;
import java.util.*;

public class UMLSendsMessageWidgetPreferences extends EntityWidgetPreferences {

    Hashtable preferredWidget = new Hashtable();
    Hashtable defaultValues = new Hashtable();

    public UMLSendsMessageWidgetPreferences() {
        super();
        String[] preferredOrder = {"Order", "SpeechAct", "PlanLabel", "Message", ""};
        this.setPreferredOrder(preferredOrder);
        Vector result = null;

        preferredWidget.put("Order", ingenias.editor.widget.CustomJTextField.class);
        result = new Vector();

        defaultValues.put("Order", result);

        // performative of the message in Jason (.send(receiver, performative, content))
        preferredWidget.put("SpeechAct", ingenias.editor.widget.ChoiceComboBox.class);
        result = new Vector();
        for (String p : new String[] {"tell", "untell", "achieve", "unachieve", "askOne", "askAll",
                                      "tellHow", "untellHow", "askHow"})
            result.add(p);
        defaultValues.put("SpeechAct", result);
        // the task or plan whose rules a tellHow sends or an untellHow removes
        preferredWidget.put("PlanLabel", ingenias.editor.widget.TaskLabelComboBox.class);
        defaultValues.put("PlanLabel", new Vector());
        preferredWidget.put("Message", ingenias.editor.widget.ScrolledTArea.class);
        result = new Vector();

        defaultValues.put("Message", result);

    };

    public Object getWidget(String attName)  throws IllegalAccessException, InstantiationException {
        Class result = null;
        ConfigurableWidget instance = null;
        if (preferredWidget.get(attName) != null)
            result = ((Class)preferredWidget.get(attName));
        else
            return (super.getWidget(attName));
        if (result != null) {
            instance = (ConfigurableWidget)newWidget(result);
            Vector values = (Vector)defaultValues.get(attName);
            instance.setDefaultValues(values);
        }
        return instance;
    }

    public void configureWidget(ConfigurableWidget cw) {

//   cw.setDefaultValues(result);
    }

}
