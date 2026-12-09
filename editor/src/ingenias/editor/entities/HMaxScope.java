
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

/** HADK: CapacidadAlcanceMax. The ceiling of tools (Operations of the application) of the intelligence, for any commission. */
public class HMaxScope extends NAryEdgeEntity {


    /** Operations (Methods of the target Application): the tools of this relationship. */
    public TypedVector Operations = new TypedVector(ingenias.editor.entities.Method.class);

    public void setOperations(TypedVector tv) {
        this.Operations = tv;
    }

    public String getOperations() {
        return Operations.toString();
    }

    public Class getOperationsType() {
        return Operations.getType();
    }

    public void addOperations(ingenias.editor.entities.Method element) {
        this.Operations.add(element);
    }

    public void insertOperationsAt(int pos, ingenias.editor.entities.Method element) {
        this.Operations.insert(element, pos);
    }

    public int containsOperations(ingenias.editor.entities.Method element) {
        return this.Operations.indexOf(element);
    }

    public Enumeration getOperationsElements() {
        return this.Operations.elements();
    }

    public void removeOperationsElement(String id) {
        Enumeration enumeration = this.getOperationsElements();
        ingenias.editor.entities.Entity found = null;
        while (enumeration.hasMoreElements() && found == null) {
            ingenias.editor.entities.Entity ent = (ingenias.editor.entities.Entity) enumeration.nextElement();
            if (ent.getId().equalsIgnoreCase(id))
                found = ent;
        }
        if (found != null)
            this.Operations.remove(found);
    }

    public HMaxScope(String id) {
        super(id);
        this.setHelpDesc("<br>The ceiling of tools (Operations of the application) of the intelligence, for any commission.<br>");
        this.setHelpRecom("");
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
