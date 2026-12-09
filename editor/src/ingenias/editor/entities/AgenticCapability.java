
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

/** HADK: AgenticCapability (Inteligencia). */
public class AgenticCapability extends INGENIASObject {

    public java.lang.String Kind = "particular";

    public java.lang.String Engine = "LangChain4j";

    public java.lang.String MaxIterations;

    public java.lang.String CostBudget;

    public java.lang.String Timeout;

    public java.lang.String NestedDelegation = "forbidden";

    public AgenticCapability(String id) {
        super(id);
        this.setHelpDesc("<br>An agentic intelligence that a BDI agent governs (HGoverns): the agent is its outer harness (it chooses it, projects its context, limits its tools to the ones its role allows, confirms the irreversible actions and verifies the result against the goal); the engine is its inner harness. Kind: generic (open tasks, escalation), particular (specialised with skills or a smaller scope) or persona (it gives voice and judgement to a simulated Persona).<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getKind() {
        return Kind;
    }
    public void setKind(java.lang.String Kind) {
        this.Kind = Kind;
    }

    public java.lang.String getEngine() {
        return Engine;
    }
    public void setEngine(java.lang.String Engine) {
        this.Engine = Engine;
    }

    public java.lang.String getMaxIterations() {
        return MaxIterations;
    }
    public void setMaxIterations(java.lang.String MaxIterations) {
        this.MaxIterations = MaxIterations;
    }

    public java.lang.String getCostBudget() {
        return CostBudget;
    }
    public void setCostBudget(java.lang.String CostBudget) {
        this.CostBudget = CostBudget;
    }

    public java.lang.String getTimeout() {
        return Timeout;
    }
    public void setTimeout(java.lang.String Timeout) {
        this.Timeout = Timeout;
    }

    public java.lang.String getNestedDelegation() {
        return NestedDelegation;
    }
    public void setNestedDelegation(java.lang.String NestedDelegation) {
        this.NestedDelegation = NestedDelegation;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("Kind") instanceof String)
            this.setKind(ht.get("Kind").toString());

        if (ht.get("Engine") instanceof String)
            this.setEngine(ht.get("Engine").toString());

        if (ht.get("MaxIterations") instanceof String)
            this.setMaxIterations(ht.get("MaxIterations").toString());

        if (ht.get("CostBudget") instanceof String)
            this.setCostBudget(ht.get("CostBudget").toString());

        if (ht.get("Timeout") instanceof String)
            this.setTimeout(ht.get("Timeout").toString());

        if (ht.get("NestedDelegation") instanceof String)
            this.setNestedDelegation(ht.get("NestedDelegation").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getKind() instanceof String)
            ht.put("Kind", this.getKind().toString());

        if (this.getEngine() instanceof String)
            ht.put("Engine", this.getEngine().toString());

        if (this.getMaxIterations() instanceof String)
            ht.put("MaxIterations", this.getMaxIterations().toString());

        if (this.getCostBudget() instanceof String)
            ht.put("CostBudget", this.getCostBudget().toString());

        if (this.getTimeout() instanceof String)
            ht.put("Timeout", this.getTimeout().toString());

        if (this.getNestedDelegation() instanceof String)
            ht.put("NestedDelegation", this.getNestedDelegation().toString());

    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }

}
