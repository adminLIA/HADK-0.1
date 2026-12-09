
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

public class Goal extends ControlMentalEntity {

    public java.lang.String VerificationCriterion;

    // Moise (AgentSpeak profile): how many of the agents committed to the goal have to achieve it; empty or "all": all of them
    public java.lang.String MinAgents = "";

    public Goal(String id) {
        super(id);
        this.setHelpDesc("<br>According to the BDI model, a goal is a desired state that an agent wants to reach. In<br>planning, a goal is represented by a world state. Here a goal is an entity by itself,<br>however can be related with a representation of the world state using satisfaction<br>relationships with tasks. This relationships contains references to descriptions of<br>mental states of agents, so they refer to the image of the world that agent have<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getMinAgents() {
        return MinAgents;
    }
    public void setMinAgents(java.lang.String MinAgents) {
        this.MinAgents = MinAgents;
    }

    public java.lang.String getVerificationCriterion() {
        return VerificationCriterion;
    }
    public void setVerificationCriterion(java.lang.String VerificationCriterion) {
        this.VerificationCriterion = VerificationCriterion;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("VerificationCriterion") instanceof String)
            this.setVerificationCriterion(ht.get("VerificationCriterion").toString());

        if (ht.get("MinAgents") instanceof String)
            this.setMinAgents(ht.get("MinAgents").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getVerificationCriterion() instanceof String)
            ht.put("VerificationCriterion", this.getVerificationCriterion().toString());

        if (this.getMinAgents() instanceof String)
            ht.put("MinAgents", encodeutf8Text(this.getMinAgents().toString()));

    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }

}
