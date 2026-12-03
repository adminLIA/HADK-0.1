/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.codesync;

/** Comparison of the types written in the model and in the code. */
final class Types {

    private Types() {}

    /**
     * Normalized form of a type: without spaces, without java.lang. and with
     * the legacy model names (Java.String...) translated as IAFGenerator does.
     * Empty means void.
     */
    static String normalize(String type) {
        if (type == null)
            return "void";
        String t = type.replaceAll("\\s+", "");
        if (t.isEmpty())
            return "void";
        if (t.startsWith("Java."))
            t = t.substring(5).equals("Char") ? "Character" : t.substring(5);
        return t.replace("java.lang.", "");
    }

    static boolean same(String a, String b) {
        return normalize(a).equals(normalize(b));
    }

    /** Same transformation as ingenias.codeproc.Utils.replaceBadChars (ids to Java names). */
    static String javaName(String id) {
        return id.replace(' ', '_').replace(',', '_').replace('.', '_').replace('-', '_');
    }
}
