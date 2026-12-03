/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.widget;

import java.awt.Color;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Cardinality of the role of a relationship: one of the usual ones of the
 * list, or one written in it with numbers instead of *: a number ("3"), a
 * range ("2..5", "0..1") or a range without upper bound ("1..*"), or "*". It
 * is 1 when it has none, or when the field is emptied. While what is written
 * is not a cardinality the field is shown in red and keeps the last valid
 * one, which is the one it gives.
 */
public class CardinalityComboBox extends CustomJComboBox {

    /** The cardinality of a role that has none. */
    public static final String DEFAULT = "1";

    private static final Pattern CARDINALITY = Pattern.compile("(\\d+)(\\.\\.(\\d+|\\*))?|\\*");

    private static final String HELP = "Cardinality: a number (1, 3), a range (0..1, 2..5) "
                                       + "or a range without upper bound (0..*, 1..*)";

    private String valid = DEFAULT;

    public CardinalityComboBox() {
        super();
        setToolTipText(HELP);
        editor().setToolTipText(HELP);
        editor().getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { check(); }
            public void removeUpdate(DocumentEvent e) { check(); }
            public void changedUpdate(DocumentEvent e) { check(); }
        });
    }

    private JTextField editor() {
        return (JTextField) getEditor().getEditorComponent();
    }

    /** The cardinality written, without spaces, or null if it is not one (or its range is reversed). */
    public static String normalize(String text) {
        String s = text == null ? "" : text.replaceAll("\\s+", "");
        Matcher m = CARDINALITY.matcher(s);
        if (!m.matches())
            return null;
        if (m.group(3) != null && !m.group(3).equals("*")
                && Long.parseLong(m.group(1)) > Long.parseLong(m.group(3)))
            return null;
        return s;
    }

    private void check() {
        String c = normalize(editor().getText());
        if (c != null)
            valid = c;
        else if (editor().getText().isBlank())
            valid = DEFAULT;
        editor().setForeground(c != null || editor().getText().isBlank()
                               ? UIManager.getColor("TextField.foreground") : Color.RED);
        editor().setToolTipText(c != null ? HELP : "Not a cardinality: " + HELP + ". It keeps " + valid);
    }

    @Override
    public void setText(String text) {
        String c = normalize(text);
        valid = c != null ? c : DEFAULT;
        setSelectedItem(valid);
        super.setText(valid);
    }

    @Override
    public String getText() {
        return valid;
    }
}
