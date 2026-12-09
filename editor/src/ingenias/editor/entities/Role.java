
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

package ingenias.editor.entities;

import java.util.*;
import ingenias.editor.TypedVector;

public class Role extends INGENIASObject {

    public java.lang.String AllowedTools;

    public Role(String id) {
        super(id);
        this.setHelpDesc("<br>A role is a self-contained grouping of functionalities. When an agent plays a role we<br>want to express that you have to to execute tasks associated to a role and participate<br>in the same interactions that role.<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getAllowedTools() {
        return AllowedTools;
    }
    public void setAllowedTools(java.lang.String AllowedTools) {
        this.AllowedTools = AllowedTools;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("AllowedTools") instanceof String)
            this.setAllowedTools(ht.get("AllowedTools").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getAllowedTools() instanceof String)
            ht.put("AllowedTools", this.getAllowedTools().toString());

    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }

}
