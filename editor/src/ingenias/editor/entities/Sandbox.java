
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

/** HADK: Workspace (del arnés). */
public class Sandbox extends INGENIASObject {

    public java.lang.String Kind = "inProcess";

    public java.lang.String ServerUrl;

    public java.lang.String Image;

    public java.lang.String NetworkIsolation = "yes";

    public Sandbox(String id) {
        super(id);
        this.setHelpDesc("<br>Deployment: where the engine of an intelligence runs (HRunsIn, drawn in the Deployment diagram): in the JVM of the agent that governs it (inProcess), in another process of the same machine (local), in a container (docker, Image) or on another node (remote, ServerUrl). An intelligence without a Sandbox runs in process. (It is not a CArtAgO Workspace: the intelligence never enters the environment; the agent runs its tools.)<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getKind() {
        return Kind;
    }
    public void setKind(java.lang.String Kind) {
        this.Kind = Kind;
    }

    public java.lang.String getServerUrl() {
        return ServerUrl;
    }
    public void setServerUrl(java.lang.String ServerUrl) {
        this.ServerUrl = ServerUrl;
    }

    public java.lang.String getImage() {
        return Image;
    }
    public void setImage(java.lang.String Image) {
        this.Image = Image;
    }

    public java.lang.String getNetworkIsolation() {
        return NetworkIsolation;
    }
    public void setNetworkIsolation(java.lang.String NetworkIsolation) {
        this.NetworkIsolation = NetworkIsolation;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("Kind") instanceof String)
            this.setKind(ht.get("Kind").toString());

        if (ht.get("ServerUrl") instanceof String)
            this.setServerUrl(ht.get("ServerUrl").toString());

        if (ht.get("Image") instanceof String)
            this.setImage(ht.get("Image").toString());

        if (ht.get("NetworkIsolation") instanceof String)
            this.setNetworkIsolation(ht.get("NetworkIsolation").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getKind() instanceof String)
            ht.put("Kind", this.getKind().toString());

        if (this.getServerUrl() instanceof String)
            ht.put("ServerUrl", this.getServerUrl().toString());

        if (this.getImage() instanceof String)
            ht.put("Image", this.getImage().toString());

        if (this.getNetworkIsolation() instanceof String)
            ht.put("NetworkIsolation", this.getNetworkIsolation().toString());

    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }

}
