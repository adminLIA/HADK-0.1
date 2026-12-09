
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

/** HADK: Commission (Comisión, Def. 4). */
public class Commission extends INGENIASObject {

    public java.lang.String Budget;

    public java.lang.String Timeout;

    public java.lang.String EscalationOrder;

    public Commission(String id) {
        super(id);
        this.setHelpDesc("<br>A bounded order of a task of the agent (HIssues) to an intelligence (HAssignedTo): the goal it serves (HServes), its context (HProjects), its scope of tools (HScope), what must be confirmed (HUnderPolicy), the shape of its outcome (HProduces) and its budget. If its verification fails, the next attempt is the commission it escalates to (HEscalatesTo). For a persona, each intervention (talking, deciding) is a commission.<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getBudget() {
        return Budget;
    }
    public void setBudget(java.lang.String Budget) {
        this.Budget = Budget;
    }

    public java.lang.String getTimeout() {
        return Timeout;
    }
    public void setTimeout(java.lang.String Timeout) {
        this.Timeout = Timeout;
    }

    public java.lang.String getEscalationOrder() {
        return EscalationOrder;
    }
    public void setEscalationOrder(java.lang.String EscalationOrder) {
        this.EscalationOrder = EscalationOrder;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("Budget") instanceof String)
            this.setBudget(ht.get("Budget").toString());

        if (ht.get("Timeout") instanceof String)
            this.setTimeout(ht.get("Timeout").toString());

        if (ht.get("EscalationOrder") instanceof String)
            this.setEscalationOrder(ht.get("EscalationOrder").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getBudget() instanceof String)
            ht.put("Budget", this.getBudget().toString());

        if (this.getTimeout() instanceof String)
            ht.put("Timeout", this.getTimeout().toString());

        if (this.getEscalationOrder() instanceof String)
            ht.put("EscalationOrder", this.getEscalationOrder().toString());

    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }

}
