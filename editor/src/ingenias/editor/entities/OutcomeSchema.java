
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

/** HADK: Outcome. */
public class OutcomeSchema extends INGENIASObject {

    public java.lang.String Format = "JavaType";

    public java.lang.String Fields;

    public java.lang.String LiteralTemplate;

    public java.lang.String SourceAnnotation = "source(capability)";

    public OutcomeSchema(String id) {
        super(id);
        this.setHelpDesc("<br>The structured outcome of a commission, turned into beliefs of the agent annotated with their source (HOutcomeUpdates).<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getFormat() {
        return Format;
    }
    public void setFormat(java.lang.String Format) {
        this.Format = Format;
    }

    public java.lang.String getFields() {
        return Fields;
    }
    public void setFields(java.lang.String Fields) {
        this.Fields = Fields;
    }

    public java.lang.String getLiteralTemplate() {
        return LiteralTemplate;
    }
    public void setLiteralTemplate(java.lang.String LiteralTemplate) {
        this.LiteralTemplate = LiteralTemplate;
    }

    public java.lang.String getSourceAnnotation() {
        return SourceAnnotation;
    }
    public void setSourceAnnotation(java.lang.String SourceAnnotation) {
        this.SourceAnnotation = SourceAnnotation;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("Format") instanceof String)
            this.setFormat(ht.get("Format").toString());

        if (ht.get("Fields") instanceof String)
            this.setFields(ht.get("Fields").toString());

        if (ht.get("LiteralTemplate") instanceof String)
            this.setLiteralTemplate(ht.get("LiteralTemplate").toString());

        if (ht.get("SourceAnnotation") instanceof String)
            this.setSourceAnnotation(ht.get("SourceAnnotation").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getFormat() instanceof String)
            ht.put("Format", this.getFormat().toString());

        if (this.getFields() instanceof String)
            ht.put("Fields", this.getFields().toString());

        if (this.getLiteralTemplate() instanceof String)
            ht.put("LiteralTemplate", this.getLiteralTemplate().toString());

        if (this.getSourceAnnotation() instanceof String)
            ht.put("SourceAnnotation", this.getSourceAnnotation().toString());

    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }

}
