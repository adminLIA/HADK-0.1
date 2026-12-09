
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

/** HADK: ConfirmacionEscalaA. The human role the agent raises a confirmation to. */
public class HConfirmationEscalatesTo extends NAryEdgeEntity {

    public java.lang.String Threshold = "high";


    public HConfirmationEscalatesTo(String id) {
        super(id);
        this.setHelpDesc("<br>The human role the agent raises a confirmation to.<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getThreshold() {
        return Threshold;
    }
    public void setThreshold(java.lang.String Threshold) {
        this.Threshold = Threshold;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("Threshold") instanceof String)
            this.setThreshold(ht.get("Threshold").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getThreshold() instanceof String)
            ht.put("Threshold", this.getThreshold().toString());

    }

    public String toString() {
        return getId() + ":" + getType();
    }
}
