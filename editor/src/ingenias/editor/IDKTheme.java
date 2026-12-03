/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Insets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

/**
 * Look and feel of the editor: FlatLaf with the colours of the IDK logo
 * (editor/images/logo.png).
 *
 *   Blue  #1464C8  accent: selection, focus, default buttons, check boxes
 *   Amber #DC8C28  brand: underline of the selected tab, progress bars
 *   Navy  #1A2236  tool tips
 *
 * There is only a light mode: the icons of the entities and the diagrams are
 * black line drawings made for a white background.
 *
 * Without FlatLaf in the classpath, or with -Didk.theme=classic, the previous
 * Metal theme (IDKClassicTheme) is used.
 */
public final class IDKTheme {

    public static final Color BLUE = new Color(0x1464C8);
    public static final Color AMBER = new Color(0xDC8C28);
    public static final Color NAVY = new Color(0x1A2236);

    private static boolean modern;

    private IDKTheme() {}

    /** Installs the look and feel; called before any Swing component is created. */
    public static void apply() {
        if ("classic".equalsIgnoreCase(System.getProperty("idk.theme"))) {
            IDKClassicTheme.apply();
            return;
        }
        try {
            install();
            modern = true;
        } catch (Throwable t) { // LinkageError when lib/flatlaf-*.jar is missing
            System.err.println("IDKTheme: FlatLaf is not available (" + t + "), using the classic theme");
            IDKClassicTheme.apply();
        }
    }

    /** Whether the FlatLaf look is installed (false with the classic Metal theme). */
    public static boolean isModern() {
        return modern;
    }

    private static void install() {
        FlatLaf.setGlobalExtraDefaults(defaults());
        if (!FlatLightLaf.setup())
            throw new IllegalStateException("FlatLaf could not be installed");
    }

    /** FlatLaf properties (same syntax as its .properties files) with the IDK palette. */
    private static Map<String, String> defaults() {
        Map<String, String> d = new HashMap<>();
        d.put("@accentColor", "#1464C8");
        d.put("@background", "#F3F5F9");
        // rounded controls, menus, lists and trees
        d.put("Component.arc", "8");
        d.put("Button.arc", "8");
        d.put("TextComponent.arc", "6");
        d.put("CheckBox.arc", "4");
        d.put("ProgressBar.arc", "6");
        d.put("Popup.borderCornerRadius", "8");
        d.put("MenuItem.selectionInsets", "0,4,0,4");
        d.put("MenuItem.selectionArc", "6");
        d.put("ComboBox.selectionInsets", "0,4,0,4");
        d.put("ComboBox.selectionArc", "6");
        d.put("List.selectionInsets", "0,4,0,4");
        d.put("List.selectionArc", "6");
        d.put("Tree.selectionInsets", "0,4,0,4");
        d.put("Tree.selectionArc", "6");
        d.put("Tree.rowHeight", "20");
        d.put("Tree.showCellFocusIndicator", "false");
        // default buttons filled with the blue of the logo
        d.put("Button.default.background", "@accentColor");
        d.put("Button.default.foreground", "#FFFFFF");
        d.put("Button.default.focusedBackground", "@accentColor");
        d.put("Button.default.hoverBackground", "darken(@accentColor,5%)");
        d.put("Button.default.pressedBackground", "darken(@accentColor,10%)");
        d.put("Button.default.borderColor", "@accentColor");
        d.put("Button.default.hoverBorderColor", "darken(@accentColor,5%)");
        d.put("Button.default.focusedBorderColor", "@accentColor");
        d.put("Button.default.borderWidth", "1");
        // the trees of the side bar on the tinted background; diagrams and consoles stay white
        d.put("Tree.background", "@background");
        // thin scroll bars without arrows
        d.put("ScrollBar.width", "10");
        d.put("ScrollBar.thumbInsets", "2,2,2,2");
        d.put("ScrollBar.trackArc", "999");
        d.put("ScrollBar.thumbArc", "999");
        // tabs underlined with the amber of the logo
        d.put("TabbedPane.tabHeight", "30");
        d.put("TabbedPane.tabSelectionHeight", "3");
        d.put("TabbedPane.underlineColor", "#DC8C28");
        d.put("TabbedPane.inactiveUnderlineColor", "#E9B87A");
        d.put("TabbedPane.selectedBackground", "#FFFFFF");
        d.put("ProgressBar.foreground", "#DC8C28");
        d.put("ToolTip.background", "#1A2236");
        d.put("ToolTip.foreground", "#F2F5FA");
        d.put("SplitPaneDivider.style", "plain");
        return d;
    }

    // ── colours and pieces of the editor's own components ──────────────────

    /** Colour of the ERROR: lines of the Logs tab, as CSS. */
    public static String errorCss() {
        return modern ? "#D32F2F" : "rgb(255, 0, 0)";
    }

    /** Colour of the WARNING: lines of the Logs tab, as CSS. */
    public static String warningCss() {
        return modern ? "#2E7D32" : "rgb(0, 153, 0)";
    }

    public static Color errorColor() {
        return modern ? new Color(0xD32F2F) : Color.RED;
    }

    public static Color okColor() {
        return new Color(0x006E00);
    }

    /** Font of the consoles (Logs, Module Output). */
    public static Font consoleFont() {
        return new Font(Font.MONOSPACED, Font.PLAIN, modern ? 12 : 11);
    }

    /**
     * Side panel of the main window with a small heading over its content,
     * as in the side bars of current IDEs.
     */
    public static JPanel section(String title, JComponent content) {
        JLabel heading = new JLabel(title.toUpperCase(Locale.ROOT));
        heading.putClientProperty("FlatLaf.style", "font: -1 bold; foreground: $Label.disabledForeground");
        heading.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(heading, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        content.setBorder(BorderFactory.createEmptyBorder());
        return panel;
    }

    /** Border made of thin lines on the given sides, with the border colour of the look and feel. */
    public static Border line(int top, int left, int bottom, int right) {
        return new AbstractBorder() {
            private static final long serialVersionUID = 1L;

            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
                Color color = UIManager.getColor("Component.borderColor");
                g.setColor(color != null ? color : Color.LIGHT_GRAY);
                if (top > 0)
                    g.fillRect(x, y, w, top);
                if (left > 0)
                    g.fillRect(x, y, left, h);
                if (bottom > 0)
                    g.fillRect(x, y + h - bottom, w, bottom);
                if (right > 0)
                    g.fillRect(x + w - right, y, right, h);
            }

            @Override
            public Insets getBorderInsets(Component c, Insets insets) {
                insets.set(top, left, bottom, right);
                return insets;
            }
        };
    }
}
