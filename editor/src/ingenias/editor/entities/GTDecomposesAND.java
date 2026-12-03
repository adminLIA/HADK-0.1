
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

public class GTDecomposesAND extends NAryEdgeEntity {

    // Moise plan of the goal (AgentSpeak profile): its subgoals are achieved in sequence or in parallel
    public java.lang.String Operator = "sequence";

    public GTDecomposesAND(String id) {
        super(id);
        ModelEntity em = null;
    }

    public java.lang.String getOperator() {
        return Operator;
    }
    public void setOperator(java.lang.String Operator) {
        this.Operator = Operator;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("Operator") instanceof String)
            this.setOperator(ht.get("Operator").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getOperator() instanceof String)
            ht.put("Operator", encodeutf8Text(this.getOperator().toString()));

    }

    public String toString() {
        return getId() + ":" + getType();
    }

}
