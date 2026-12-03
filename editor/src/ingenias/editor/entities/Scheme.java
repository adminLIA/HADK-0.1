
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

/** A Moise scheme: a Workflow of the Organization Model in the AgentSpeak profile. */
public class Scheme extends Workflow {

    public Scheme(String id) {
        super(id);
        this.setHelpDesc("<br>A Moise scheme (AgentSpeak profile): the plan of an organisation to achieve its goals. Its goals are the ones it satisfies (GTSatisfies), decomposed into subgoals (GTDecomposesAND, GTDecomposesOR); its missions are the Missions it decomposes into (WFDecomposesWF); it belongs to an Organization (OHasWF).<br>");
        this.setHelpRecom("Join it to its Organization with OHasWF and to its Missions with WFDecomposesWF.");
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);
    }

    public void toMap(Map ht) {
        super.toMap(ht);
    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }
}
