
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

/** HADK: ContextProvider (ctx_c). */
public class ContextProjection extends INGENIASObject {

    public java.lang.String BeliefPatterns;

    public java.lang.String Resources;

    public java.lang.String Excluded;

    public java.lang.String TokenBudget;

    public java.lang.String PersonaMemory;

    public ContextProjection(String id) {
        super(id);
        this.setHelpDesc("<br>Which beliefs, resources and memories the intelligence sees, and which it does not. The memory of a persona is kept by the agent, not by the intelligence.<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getBeliefPatterns() {
        return BeliefPatterns;
    }
    public void setBeliefPatterns(java.lang.String BeliefPatterns) {
        this.BeliefPatterns = BeliefPatterns;
    }

    public java.lang.String getResources() {
        return Resources;
    }
    public void setResources(java.lang.String Resources) {
        this.Resources = Resources;
    }

    public java.lang.String getExcluded() {
        return Excluded;
    }
    public void setExcluded(java.lang.String Excluded) {
        this.Excluded = Excluded;
    }

    public java.lang.String getTokenBudget() {
        return TokenBudget;
    }
    public void setTokenBudget(java.lang.String TokenBudget) {
        this.TokenBudget = TokenBudget;
    }

    public java.lang.String getPersonaMemory() {
        return PersonaMemory;
    }
    public void setPersonaMemory(java.lang.String PersonaMemory) {
        this.PersonaMemory = PersonaMemory;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("BeliefPatterns") instanceof String)
            this.setBeliefPatterns(ht.get("BeliefPatterns").toString());

        if (ht.get("Resources") instanceof String)
            this.setResources(ht.get("Resources").toString());

        if (ht.get("Excluded") instanceof String)
            this.setExcluded(ht.get("Excluded").toString());

        if (ht.get("TokenBudget") instanceof String)
            this.setTokenBudget(ht.get("TokenBudget").toString());

        if (ht.get("PersonaMemory") instanceof String)
            this.setPersonaMemory(ht.get("PersonaMemory").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getBeliefPatterns() instanceof String)
            ht.put("BeliefPatterns", this.getBeliefPatterns().toString());

        if (this.getResources() instanceof String)
            ht.put("Resources", this.getResources().toString());

        if (this.getExcluded() instanceof String)
            ht.put("Excluded", this.getExcluded().toString());

        if (this.getTokenBudget() instanceof String)
            ht.put("TokenBudget", this.getTokenBudget().toString());

        if (this.getPersonaMemory() instanceof String)
            ht.put("PersonaMemory", this.getPersonaMemory().toString());

    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }

}
