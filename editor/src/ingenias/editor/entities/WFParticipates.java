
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

public class WFParticipates extends NAryEdgeEntity {

    // Moise norm (AgentSpeak profile): obligation or permission of the role for the mission
    public java.lang.String Deontic = "obligation";

    // Moise norm: condition under which the norm holds (empty: always)
    public java.lang.String Condition = "";

    // Moise norm: time to fulfil the obligation, e.g. "2 minutes" (empty: none)
    public java.lang.String TimeConstraint = "";

    public WFParticipates(String id) {
        super(id);
        ModelEntity em = null;
    }

    public java.lang.String getDeontic() {
        return Deontic;
    }
    public void setDeontic(java.lang.String Deontic) {
        this.Deontic = Deontic;
    }

    public java.lang.String getCondition() {
        return Condition;
    }
    public void setCondition(java.lang.String Condition) {
        this.Condition = Condition;
    }

    public java.lang.String getTimeConstraint() {
        return TimeConstraint;
    }
    public void setTimeConstraint(java.lang.String TimeConstraint) {
        this.TimeConstraint = TimeConstraint;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("Deontic") instanceof String)
            this.setDeontic(ht.get("Deontic").toString());

        if (ht.get("Condition") instanceof String)
            this.setCondition(ht.get("Condition").toString());

        if (ht.get("TimeConstraint") instanceof String)
            this.setTimeConstraint(ht.get("TimeConstraint").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getDeontic() instanceof String)
            ht.put("Deontic", encodeutf8Text(this.getDeontic().toString()));

        if (this.getCondition() instanceof String)
            ht.put("Condition", encodeutf8Text(this.getCondition().toString()));

        if (this.getTimeConstraint() instanceof String)
            ht.put("TimeConstraint", encodeutf8Text(this.getTimeConstraint().toString()));

    }

    public String toString() {
        return getId() + ":" + getType();
    }

}
