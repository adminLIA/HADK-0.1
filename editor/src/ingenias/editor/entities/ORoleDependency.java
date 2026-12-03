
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

/**
 * Dependency of a role on another (Organization Model, AgentSpeak profile):
 * a Moise link from the source role to the target role, of a type
 * (acquaintance, communication or authority), with its scope, whether it holds
 * in the subgroups and whether it goes both ways.
 */
public class ORoleDependency extends NAryEdgeEntity {

    // Moise link from the source role to the target role (AgentSpeak profile): acquaintance, communication or authority
    public java.lang.String LinkType = "acquaintance";

    // Moise link: between players of the roles in the same group (intra-group) or in any groups (inter-group)
    public java.lang.String Scope = "intra-group";

    // Moise link: whether it also holds in the subgroups of the group
    public java.lang.String ExtendsSubgroups = "false";

    // Moise link: whether it also goes from the target role to the source role
    public java.lang.String BiDirectional = "false";

    public ORoleDependency(String id) {
        super(id);
        ModelEntity em = null;
    }

    public java.lang.String getLinkType() {
        return LinkType;
    }
    public void setLinkType(java.lang.String LinkType) {
        this.LinkType = LinkType;
    }

    public java.lang.String getScope() {
        return Scope;
    }
    public void setScope(java.lang.String Scope) {
        this.Scope = Scope;
    }

    public java.lang.String getExtendsSubgroups() {
        return ExtendsSubgroups;
    }
    public void setExtendsSubgroups(java.lang.String ExtendsSubgroups) {
        this.ExtendsSubgroups = ExtendsSubgroups;
    }

    public java.lang.String getBiDirectional() {
        return BiDirectional;
    }
    public void setBiDirectional(java.lang.String BiDirectional) {
        this.BiDirectional = BiDirectional;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("LinkType") instanceof String)
            this.setLinkType(ht.get("LinkType").toString());

        if (ht.get("Scope") instanceof String)
            this.setScope(ht.get("Scope").toString());

        if (ht.get("ExtendsSubgroups") instanceof String)
            this.setExtendsSubgroups(ht.get("ExtendsSubgroups").toString());

        if (ht.get("BiDirectional") instanceof String)
            this.setBiDirectional(ht.get("BiDirectional").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getLinkType() instanceof String)
            ht.put("LinkType", encodeutf8Text(this.getLinkType().toString()));

        if (this.getScope() instanceof String)
            ht.put("Scope", encodeutf8Text(this.getScope().toString()));

        if (this.getExtendsSubgroups() instanceof String)
            ht.put("ExtendsSubgroups", encodeutf8Text(this.getExtendsSubgroups().toString()));

        if (this.getBiDirectional() instanceof String)
            ht.put("BiDirectional", encodeutf8Text(this.getBiDirectional().toString()));

    }

    public String toString() {
        return getId() + ":" + getType();
    }

}
