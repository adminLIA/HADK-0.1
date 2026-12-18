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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.prefs.Preferences;

import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JMenu;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.SwingUtilities;

/**
 * The language of the tool: English (by default) or Spanish. The texts of the
 * sources are in English; when Spanish is chosen, {@link SwingTranslator}
 * shows them in Spanish (menus, buttons, labels, tooltips, titles, dialogs),
 * the log writes its messages in Spanish and the help of the metamodel shows
 * its Spanish descriptions. The choice is remembered (java.util.prefs) and
 * changes the open windows at once.
 */
public final class Language {

    public static final String EN = "en";
    public static final String ES = "es";

    private static final List<Runnable> LISTENERS = new ArrayList<>();
    private static String current;

    private Language() {
    }

    private static Preferences prefs() {
        return Preferences.userRoot().node("ingenias/editor");
    }

    /** The language chosen: "en" or "es". English unless Spanish was chosen. */
    public static synchronized String get() {
        if (current == null) {
            String l = System.getProperty("idk.language");
            if (l == null) {
                try {
                    l = prefs().get("language", EN);
                } catch (Exception e) {
                    l = EN;
                }
            }
            current = ES.equals(l) ? ES : EN;
        }
        return current;
    }

    public static boolean spanish() {
        return ES.equals(get());
    }

    /**
     * Sets the locale of Swing (the buttons of its dialogs, the file chooser)
     * to the language chosen. The default locale of the JVM is English in both
     * cases, so that the formats of numbers and dates, which the generators
     * write in the code, do not depend on the language of the tool.
     */
    public static void applyLocale() {
        Locale.setDefault(Locale.ENGLISH);
        Locale ui = spanish() ? new Locale("es") : Locale.ENGLISH;
        Locale.setDefault(Locale.Category.DISPLAY, ui);
        JComponent.setDefaultLocale(ui);
    }

    /** Chooses the language: the open windows, the log and the help change at once. */
    public static void set(String lang) {
        if (!EN.equals(lang) && !ES.equals(lang))
            return;
        boolean changed;
        synchronized (Language.class) {
            changed = !lang.equals(get());
            current = lang;
        }
        try {
            prefs().put("language", lang);
        } catch (Exception e) {
            // not remembered
        }
        if (!changed)
            return;
        Runnable refresh = () -> {
            applyLocale();
            SwingTranslator.refreshAll();
            for (Runnable l : new ArrayList<>(LISTENERS))
                l.run();
        };
        if (SwingUtilities.isEventDispatchThread())
            refresh.run();
        else
            SwingUtilities.invokeLater(refresh);
    }

    /** Called (in the event dispatch thread) when the language changes. */
    public static void addListener(Runnable l) {
        LISTENERS.add(l);
    }

    /**
     * The menu that chooses the language, "Language" ("Idioma" in Spanish), with
     * one entry per language, each named in its own language.
     */
    public static JMenu menu() {
        final JMenu menu = new JMenu("Language");
        menu.setToolTipText("The language of the tool: menus, dialogs, messages and help");
        ButtonGroup group = new ButtonGroup();
        final JRadioButtonMenuItem en = new JRadioButtonMenuItem("English");
        final JRadioButtonMenuItem es = new JRadioButtonMenuItem("Español");
        // the names of the languages are never translated
        en.putClientProperty(SwingTranslator.SKIP, Boolean.TRUE);
        es.putClientProperty(SwingTranslator.SKIP, Boolean.TRUE);
        group.add(en);
        group.add(es);
        en.addActionListener(e -> set(EN));
        es.addActionListener(e -> set(ES));
        Runnable sync = () -> {
            en.setSelected(!spanish());
            es.setSelected(spanish());
        };
        sync.run();
        addListener(sync);
        menu.add(en);
        menu.add(es);
        return menu;
    }
}
