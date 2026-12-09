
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

/** HADK: ConfirmationPolicy. */
public class ConfirmationPolicy extends INGENIASObject {

    public java.lang.String RiskThreshold = "medium";

    public java.lang.String CoveredTools;

    public java.lang.String DefaultResponse = "reject";

    public ConfirmationPolicy(String id) {
        super(id);
        this.setHelpDesc("<br>Which internal actions of an intelligence are suspended and sent to the agent that issued the commission so that it deliberates. CoveredTools: operations (Application.operation, separated by commas) that need confirmation; the irreversible ones of the scope must be among them (R3).<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getRiskThreshold() {
        return RiskThreshold;
    }
    public void setRiskThreshold(java.lang.String RiskThreshold) {
        this.RiskThreshold = RiskThreshold;
    }

    public java.lang.String getCoveredTools() {
        return CoveredTools;
    }
    public void setCoveredTools(java.lang.String CoveredTools) {
        this.CoveredTools = CoveredTools;
    }

    public java.lang.String getDefaultResponse() {
        return DefaultResponse;
    }
    public void setDefaultResponse(java.lang.String DefaultResponse) {
        this.DefaultResponse = DefaultResponse;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("RiskThreshold") instanceof String)
            this.setRiskThreshold(ht.get("RiskThreshold").toString());

        if (ht.get("CoveredTools") instanceof String)
            this.setCoveredTools(ht.get("CoveredTools").toString());

        if (ht.get("DefaultResponse") instanceof String)
            this.setDefaultResponse(ht.get("DefaultResponse").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getRiskThreshold() instanceof String)
            ht.put("RiskThreshold", this.getRiskThreshold().toString());

        if (this.getCoveredTools() instanceof String)
            ht.put("CoveredTools", this.getCoveredTools().toString());

        if (this.getDefaultResponse() instanceof String)
            ht.put("DefaultResponse", this.getDefaultResponse().toString());

    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }

}
