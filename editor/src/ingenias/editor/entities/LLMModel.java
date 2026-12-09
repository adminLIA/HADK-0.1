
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

/** HADK: LLMModel (atributos de LLMCapability). */
public class LLMModel extends INGENIASObject {

    public java.lang.String Provider = "anthropic";

    public java.lang.String Model;

    public java.lang.String BaseUrl;

    public java.lang.String ApiKeyVariable;

    public java.lang.String Temperature;

    public LLMModel(String id) {
        super(id);
        this.setHelpDesc("<br>A language model that several intelligences can use (HUsesModel). The key is never written: ApiKeyVariable is the name of the environment variable that holds it.<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getProvider() {
        return Provider;
    }
    public void setProvider(java.lang.String Provider) {
        this.Provider = Provider;
    }

    public java.lang.String getModel() {
        return Model;
    }
    public void setModel(java.lang.String Model) {
        this.Model = Model;
    }

    public java.lang.String getBaseUrl() {
        return BaseUrl;
    }
    public void setBaseUrl(java.lang.String BaseUrl) {
        this.BaseUrl = BaseUrl;
    }

    public java.lang.String getApiKeyVariable() {
        return ApiKeyVariable;
    }
    public void setApiKeyVariable(java.lang.String ApiKeyVariable) {
        this.ApiKeyVariable = ApiKeyVariable;
    }

    public java.lang.String getTemperature() {
        return Temperature;
    }
    public void setTemperature(java.lang.String Temperature) {
        this.Temperature = Temperature;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("Provider") instanceof String)
            this.setProvider(ht.get("Provider").toString());

        if (ht.get("Model") instanceof String)
            this.setModel(ht.get("Model").toString());

        if (ht.get("BaseUrl") instanceof String)
            this.setBaseUrl(ht.get("BaseUrl").toString());

        if (ht.get("ApiKeyVariable") instanceof String)
            this.setApiKeyVariable(ht.get("ApiKeyVariable").toString());

        if (ht.get("Temperature") instanceof String)
            this.setTemperature(ht.get("Temperature").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getProvider() instanceof String)
            ht.put("Provider", this.getProvider().toString());

        if (this.getModel() instanceof String)
            ht.put("Model", this.getModel().toString());

        if (this.getBaseUrl() instanceof String)
            ht.put("BaseUrl", this.getBaseUrl().toString());

        if (this.getApiKeyVariable() instanceof String)
            ht.put("ApiKeyVariable", this.getApiKeyVariable().toString());

        if (this.getTemperature() instanceof String)
            ht.put("Temperature", this.getTemperature().toString());

    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }

}
