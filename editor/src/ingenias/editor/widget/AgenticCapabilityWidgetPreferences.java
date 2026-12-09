
/*
    Copyright (C) 2002 Jorge Gomez Sanz, Ruben Fuentes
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

public class AgenticCapabilityWidgetPreferences extends INGENIASObjectWidgetPreferences {

    Hashtable preferredWidget = new Hashtable();
    Hashtable defaultValues = new Hashtable();

    public AgenticCapabilityWidgetPreferences() {
        super();
        String[] preferredOrder = {"id", "Description", "Kind", "Engine", "MaxIterations", "CostBudget", "Timeout", "NestedDelegation", ""};
        this.setPreferredOrder(preferredOrder);
        Vector result = null;

        preferredWidget.put("Kind", ingenias.editor.widget.ChoiceComboBox.class);
        result = new Vector();
        result.add("particular");
        result.add("generic");
        result.add("persona");
        defaultValues.put("Kind", result);
        preferredWidget.put("Engine", ingenias.editor.widget.ChoiceComboBox.class);
        result = new Vector();
        result.add("LangChain4j");
        result.add("OpenHands");
        result.add("ADK-Java");
        result.add("SpringAI");
        result.add("PydanticAI");
        defaultValues.put("Engine", result);
        preferredWidget.put("NestedDelegation", ingenias.editor.widget.ChoiceComboBox.class);
        result = new Vector();
        result.add("forbidden");
        result.add("visible");
        defaultValues.put("NestedDelegation", result);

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
    }

}
