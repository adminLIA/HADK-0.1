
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

/** HADK: Skill. */
public class Skill extends INGENIASObject {

    public java.lang.String Name;

    public java.lang.String Content;

    public java.lang.String Triggers;

    public Skill(String id) {
        super(id);
        this.setHelpDesc("<br>Instructions or knowledge that specialise a particular intelligence (HLoadsSkill). Content is a Markdown file of the project.<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getName() {
        return Name;
    }
    public void setName(java.lang.String Name) {
        this.Name = Name;
    }

    public java.lang.String getContent() {
        return Content;
    }
    public void setContent(java.lang.String Content) {
        this.Content = Content;
    }

    public java.lang.String getTriggers() {
        return Triggers;
    }
    public void setTriggers(java.lang.String Triggers) {
        this.Triggers = Triggers;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("Name") instanceof String)
            this.setName(ht.get("Name").toString());

        if (ht.get("Content") instanceof String)
            this.setContent(ht.get("Content").toString());

        if (ht.get("Triggers") instanceof String)
            this.setTriggers(ht.get("Triggers").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getName() instanceof String)
            ht.put("Name", this.getName().toString());

        if (this.getContent() instanceof String)
            ht.put("Content", this.getContent().toString());

        if (this.getTriggers() instanceof String)
            ht.put("Triggers", this.getTriggers().toString());

    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }

}
