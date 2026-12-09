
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

/** HADK: MCPServer. */
public class MCPServer extends INGENIASObject {

    public java.lang.String Transport = "stdio";

    public java.lang.String Endpoint;

    public java.lang.String TrustLevel;

    public java.lang.String ProtocolVersion;

    public MCPServer(String id) {
        super(id);
        this.setHelpDesc("<br>Exposes operations of the environment as MCP tools (HExposes) for engines outside the JVM, always through the policy gate.<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getTransport() {
        return Transport;
    }
    public void setTransport(java.lang.String Transport) {
        this.Transport = Transport;
    }

    public java.lang.String getEndpoint() {
        return Endpoint;
    }
    public void setEndpoint(java.lang.String Endpoint) {
        this.Endpoint = Endpoint;
    }

    public java.lang.String getTrustLevel() {
        return TrustLevel;
    }
    public void setTrustLevel(java.lang.String TrustLevel) {
        this.TrustLevel = TrustLevel;
    }

    public java.lang.String getProtocolVersion() {
        return ProtocolVersion;
    }
    public void setProtocolVersion(java.lang.String ProtocolVersion) {
        this.ProtocolVersion = ProtocolVersion;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("Transport") instanceof String)
            this.setTransport(ht.get("Transport").toString());

        if (ht.get("Endpoint") instanceof String)
            this.setEndpoint(ht.get("Endpoint").toString());

        if (ht.get("TrustLevel") instanceof String)
            this.setTrustLevel(ht.get("TrustLevel").toString());

        if (ht.get("ProtocolVersion") instanceof String)
            this.setProtocolVersion(ht.get("ProtocolVersion").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getTransport() instanceof String)
            ht.put("Transport", this.getTransport().toString());

        if (this.getEndpoint() instanceof String)
            ht.put("Endpoint", this.getEndpoint().toString());

        if (this.getTrustLevel() instanceof String)
            ht.put("TrustLevel", this.getTrustLevel().toString());

        if (this.getProtocolVersion() instanceof String)
            ht.put("ProtocolVersion", this.getProtocolVersion().toString());

    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }

}
