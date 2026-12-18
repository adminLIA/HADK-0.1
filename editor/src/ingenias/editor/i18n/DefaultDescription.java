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

package ingenias.editor.i18n;

import java.lang.reflect.Method;

/**
 * The Description of a modelling element or diagram the user creates: a
 * quoted text, in the language of the tool, that asks for a description. The
 * elements read from a specification keep theirs.
 */
public final class DefaultDescription {

    /** The English text; the Spanish one is in i18n/es.txt. */
    public static final String TEXT = "It is recommended to write a description of the modelling element created";

    private DefaultDescription() {
    }

    /** The default description, quoted, in the language of the tool. */
    public static String text() {
        return "\"" + Translator.tr(TEXT) + "\"";
    }

    /** Whether a description is still the default one, in any language (it was not written). */
    public static boolean isDefault(String description) {
        if (description == null)
            return false;
        String d = description.trim();
        return d.equals("\"" + TEXT + "\"") || d.equals("\"" + Translator.spanish(TEXT) + "\"");
    }

    /** While a specification is read, the elements it creates are not new: they keep their description. */
    private static final ThreadLocal<int[]> SUSPENDED = ThreadLocal.withInitial(() -> new int[1]);

    public static void suspend() {
        SUSPENDED.get()[0]++;
    }

    public static void resume() {
        SUSPENDED.get()[0]--;
    }

    /** Gives the default description to a new element (or diagram) that has a Description and no text in it. */
    public static <T> T set(T element) {
        if (element == null || SUSPENDED.get()[0] > 0)
            return element;
        try {
            Method get = element.getClass().getMethod("getDescription");
            Object d = get.invoke(element);
            if (d == null || d.toString().isBlank())
                element.getClass().getMethod("setDescription", String.class).invoke(element, text());
        } catch (NoSuchMethodException e) {
            // it has no description
        } catch (Exception e) {
            System.err.println("DefaultDescription: " + e);
        }
        return element;
    }
}
