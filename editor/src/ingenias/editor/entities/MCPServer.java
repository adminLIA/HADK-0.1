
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

    public java.lang.String Location = "local";

    public java.lang.String Transport = "http";

    public java.lang.String Endpoint;

    public java.lang.String TrustLevel;

    public java.lang.String ProtocolVersion;

    public MCPServer(String id) {
        super(id);
        this.setHelpDesc("<br>An MCP server. Location local: it exposes operations of the environment of this node as MCP tools (HExposes) for engines outside the JVM, always through the policy gate (HADK 0.2). Location remote: it is the environment of another node; the Application it exposes (HExposes, with its Operations) is not a local artifact, and the agent runs its operations through the server (harness.remote) when an intelligence calls them, or in its own plans. Transport http: Endpoint is its URL; stdio: Endpoint is the command that starts it.<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getLocation() {
        return Location;
    }
    public void setLocation(java.lang.String Location) {
        this.Location = Location;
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

        if (ht.get("Location") instanceof String)
            this.setLocation(ht.get("Location").toString());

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

        if (this.getLocation() instanceof String)
            ht.put("Location", this.getLocation().toString());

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
