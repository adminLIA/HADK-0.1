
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

/** HADK: Persona. */
public class Persona extends INGENIASObject {

    public java.lang.String Profile;

    public java.lang.String Traits;

    public java.lang.String Values;

    public java.lang.String DailyRoutine;

    public java.lang.String Biography;

    public java.lang.String Provenance = "synthetic";

    public java.lang.String Consent;

    public java.lang.String Disclosure = "yes";

    public java.lang.String PlausibilityCriteria;

    public Persona(String id) {
        super(id);
        this.setHelpDesc("<br>A simulated person in their professional or daily life. The BDI agent that represents it (HRepresents) holds its goals, routine, role and norms; an intelligence of kind persona (HEmbodies) gives it plausibility. Everything it produces is marked as simulated (Disclosure); a real person needs consent.<br>");
        this.setHelpRecom("");
    }

    public java.lang.String getProfile() {
        return Profile;
    }
    public void setProfile(java.lang.String Profile) {
        this.Profile = Profile;
    }

    public java.lang.String getTraits() {
        return Traits;
    }
    public void setTraits(java.lang.String Traits) {
        this.Traits = Traits;
    }

    public java.lang.String getValues() {
        return Values;
    }
    public void setValues(java.lang.String Values) {
        this.Values = Values;
    }

    public java.lang.String getDailyRoutine() {
        return DailyRoutine;
    }
    public void setDailyRoutine(java.lang.String DailyRoutine) {
        this.DailyRoutine = DailyRoutine;
    }

    public java.lang.String getBiography() {
        return Biography;
    }
    public void setBiography(java.lang.String Biography) {
        this.Biography = Biography;
    }

    public java.lang.String getProvenance() {
        return Provenance;
    }
    public void setProvenance(java.lang.String Provenance) {
        this.Provenance = Provenance;
    }

    public java.lang.String getConsent() {
        return Consent;
    }
    public void setConsent(java.lang.String Consent) {
        this.Consent = Consent;
    }

    public java.lang.String getDisclosure() {
        return Disclosure;
    }
    public void setDisclosure(java.lang.String Disclosure) {
        this.Disclosure = Disclosure;
    }

    public java.lang.String getPlausibilityCriteria() {
        return PlausibilityCriteria;
    }
    public void setPlausibilityCriteria(java.lang.String PlausibilityCriteria) {
        this.PlausibilityCriteria = PlausibilityCriteria;
    }

    public void fromMap(Map ht) {
        super.fromMap(ht);

        if (ht.get("Profile") instanceof String)
            this.setProfile(ht.get("Profile").toString());

        if (ht.get("Traits") instanceof String)
            this.setTraits(ht.get("Traits").toString());

        if (ht.get("Values") instanceof String)
            this.setValues(ht.get("Values").toString());

        if (ht.get("DailyRoutine") instanceof String)
            this.setDailyRoutine(ht.get("DailyRoutine").toString());

        if (ht.get("Biography") instanceof String)
            this.setBiography(ht.get("Biography").toString());

        if (ht.get("Provenance") instanceof String)
            this.setProvenance(ht.get("Provenance").toString());

        if (ht.get("Consent") instanceof String)
            this.setConsent(ht.get("Consent").toString());

        if (ht.get("Disclosure") instanceof String)
            this.setDisclosure(ht.get("Disclosure").toString());

        if (ht.get("PlausibilityCriteria") instanceof String)
            this.setPlausibilityCriteria(ht.get("PlausibilityCriteria").toString());

    }
    public void toMap(Map ht) {
        super.toMap(ht);

        if (this.getProfile() instanceof String)
            ht.put("Profile", this.getProfile().toString());

        if (this.getTraits() instanceof String)
            ht.put("Traits", this.getTraits().toString());

        if (this.getValues() instanceof String)
            ht.put("Values", this.getValues().toString());

        if (this.getDailyRoutine() instanceof String)
            ht.put("DailyRoutine", this.getDailyRoutine().toString());

        if (this.getBiography() instanceof String)
            ht.put("Biography", this.getBiography().toString());

        if (this.getProvenance() instanceof String)
            ht.put("Provenance", this.getProvenance().toString());

        if (this.getConsent() instanceof String)
            ht.put("Consent", this.getConsent().toString());

        if (this.getDisclosure() instanceof String)
            ht.put("Disclosure", this.getDisclosure().toString());

        if (this.getPlausibilityCriteria() instanceof String)
            ht.put("PlausibilityCriteria", this.getPlausibilityCriteria().toString());

    }

    public String toString() {
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }

}
