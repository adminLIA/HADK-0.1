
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

import java.util.Hashtable;
import java.util.Vector;

public class AslCodeComponentWidgetPreferences extends INGENIASObjectWidgetPreferences {

    private Hashtable preferredWidget = new Hashtable();
    private Hashtable defaultValues   = new Hashtable();

    public AslCodeComponentWidgetPreferences() {
        super();
        this.setPreferredOrder(new String[]{"id", "aslFile", "Language", "Code", ""});

        preferredWidget.put("Code", ScrolledTArea.class);
        defaultValues.put("Code", new Vector());

        // the code of an AslCodeComponent goes into a .asl file: AgentSpeak
        preferredWidget.put("Language", LanguageComboBox.class);
        defaultValues.put("Language", new Vector(ingenias.editor.CodeLanguage.OPTIONS));
    }

    @Override
    public Object getWidget(String attName) throws IllegalAccessException, InstantiationException {
        Class result = (Class) preferredWidget.get(attName);
        if (result == null)
            return super.getWidget(attName);
        ConfigurableWidget instance = (ConfigurableWidget) newWidget(result);
        instance.setDefaultValues((Vector) defaultValues.get(attName));
        return instance;
    }

    @Override
    public void configureWidget(ConfigurableWidget cw) {}
}
