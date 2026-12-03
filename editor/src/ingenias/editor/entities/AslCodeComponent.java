
/*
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

/**
 * Represents an AgentSpeak (.asl) source file produced for a Jason agent or role.
 * Used in the ComponentDiagram to link Plans and Tasks to their concrete
 * realization inside the .asl file generated for the agent or role.
 *
 * Inherits Code and Language from INGENIASCodeComponent (Language defaults to
 * "AgentSpeak": only AgentSpeak code is included in a .asl file). The aslFile attribute names the .asl file explicitly when the
 * default (id + ".asl") is not desired.
 */
public class AslCodeComponent extends INGENIASCodeComponent {

    /** Name of the .asl file (without path; e.g. "bob.asl"). Defaults to id + ".asl". */
    public java.lang.String aslFile;

    public AslCodeComponent(String id) {
        super(id);
        this.setHelpDesc("<br>Represents a Jason/AgentSpeak .asl source file " +
                "generated for an agent or role. Connect Plans and Tasks to this " +
                "element via CDUsesCode to document which plan rules are implemented " +
                "in this file.<br>");
        this.setHelpRecom("");
        this.setLanguage(ingenias.editor.CodeLanguage.AGENTSPEAK);
    }

    public java.lang.String getAslFile() {
        return aslFile;
    }

    public void setAslFile(java.lang.String aslFile) {
        this.aslFile = aslFile;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);
        if (ht.get("aslFile") instanceof String)
            this.setAslFile(ht.get("aslFile").toString());
    }

    public void toMap(Map ht) {
        super.toMap(ht);
        if (this.getAslFile() instanceof String)
            ht.put("aslFile", this.getAslFile().toString());
    }

    public String toString() {
        if (this.getId() == null || this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        return this.getId().toString();
    }
}
