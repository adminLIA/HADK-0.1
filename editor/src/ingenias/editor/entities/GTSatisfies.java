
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

public class GTSatisfies extends NAryEdgeEntity {

    public ingenias.editor.entities.MentalStatePattern SatisfactionCondition;

    /**
     * Beliefs (FrameFacts of the agent) that satisfy the goal when they all
     * hold (AgentSpeak profile): the condition of satisfaction of the goal.
     */
    public TypedVector SatisfactionBeliefs = new TypedVector(ingenias.editor.entities.FrameFact.class);

    public GTSatisfies(String id) {
        super(id);
        ModelEntity em = null;
    }

    public ingenias.editor.entities.MentalStatePattern getSatisfactionCondition() {
        return SatisfactionCondition;
    }
    public void setSatisfactionCondition(ingenias.editor.entities.MentalStatePattern
                                         SatisfactionCondition) {
        this.SatisfactionCondition = SatisfactionCondition;
    }

    public void setSatisfactionBeliefs(TypedVector tv) {
        this.SatisfactionBeliefs = tv;
    }

    public String getSatisfactionBeliefs() {
        return SatisfactionBeliefs.toString();
    }

    public Class getSatisfactionBeliefsType() {
        return SatisfactionBeliefs.getType();
    }

    public void addSatisfactionBeliefs(ingenias.editor.entities.FrameFact element) {
        this.SatisfactionBeliefs.add(element);
    }

    public void insertSatisfactionBeliefsAt(int pos, ingenias.editor.entities.FrameFact element) {
        this.SatisfactionBeliefs.insert(element, pos);
    }

    public int containsSatisfactionBeliefs(ingenias.editor.entities.FrameFact element) {
        return this.SatisfactionBeliefs.indexOf(element);
    }

    public Enumeration getSatisfactionBeliefsElements() {
        return this.SatisfactionBeliefs.elements();
    }

    public void removeSatisfactionBeliefsElement(String id) {
        Enumeration enumeration = this.getSatisfactionBeliefsElements();
        ingenias.editor.entities.Entity found = null;
        while (enumeration.hasMoreElements() && found == null) {
            ingenias.editor.entities.Entity ent = (ingenias.editor.entities.Entity)enumeration.nextElement();
            if (ent.getId().equalsIgnoreCase(id))
                found = ent;
        }
        if (found != null)
            this.SatisfactionBeliefs.remove(found);
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

    }
    public void toMap(Map ht) {
        super.toMap(ht);

    }

    public String toString() {
        return getId() + ":" + getType();
    }

}
