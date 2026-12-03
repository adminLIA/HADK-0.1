package ingenias.editor;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.Color;
import java.awt.Font;

/**
 * Metal theme derived from the IDK logo colour palette: the previous look
 * of the editor, used only when FlatLaf is not available (see IDKTheme).
 *
 * Logo colours (extracted from editor/images/logo.png):
 *   Deep blue   #0050B4   used for active title bars and menu bar
 *   Medium blue #1464C8   used for scroll-bar thumbs and selected borders
 *   Bright blue #2878DC   used for highlighted controls
 *   Amber       #DC8C28   used for menu-item selection and focused buttons
 *   Off-white   #EEF4FF   used for panel and window backgrounds
 */
public class IDKClassicTheme extends DefaultMetalTheme {

    // ── Ambers (primary) ──────────────────────────────────────────────────────
    private static final ColorUIResource P1 = new ColorUIResource(0x6B3500); // very dark amber (borders)
    private static final ColorUIResource P2 = new ColorUIResource(0xDC8C28); // warm amber (scroll thumbs, borders)
    private static final ColorUIResource P3 = new ColorUIResource(0xF5DFA0); // pale gold (selection tint)

    // ── Blues (secondary) ─────────────────────────────────────────────────────
    private static final ColorUIResource S1 = new ColorUIResource(0x1A2236); // very dark navy (shadows)
    private static final ColorUIResource S2 = new ColorUIResource(0x5A7AB4); // medium blue (disabled)
    private static final ColorUIResource S3 = new ColorUIResource(0xFFF8F0); // warm off-white (backgrounds)

    // ── Accents ───────────────────────────────────────────────────────────────
    private static final ColorUIResource AMBER       = new ColorUIResource(0xDC8C28);
    private static final ColorUIResource DEEP_BLUE   = new ColorUIResource(0x0050B4);
    private static final ColorUIResource MID_BLUE    = new ColorUIResource(0x1464C8);
    private static final ColorUIResource PALE_BLUE   = new ColorUIResource(0xC5D9F5);
    private static final ColorUIResource WHITE        = new ColorUIResource(0xFFFFFF);
    private static final ColorUIResource NEAR_BLACK   = new ColorUIResource(0x1A2236);
    private static final ColorUIResource TITLE_TEXT   = new ColorUIResource(0xFFFFFF);

    @Override public String getName() { return "IDK"; }

    // ── Primary overrides ─────────────────────────────────────────────────────
    @Override protected ColorUIResource getPrimary1()   { return P1; }
    @Override protected ColorUIResource getPrimary2()   { return P2; }
    @Override protected ColorUIResource getPrimary3()   { return P3; }

    // ── Secondary overrides ───────────────────────────────────────────────────
    @Override protected ColorUIResource getSecondary1() { return S1; }
    @Override protected ColorUIResource getSecondary2() { return S2; }
    @Override protected ColorUIResource getSecondary3() { return S3; } // → panel backgrounds

    // ── Text ──────────────────────────────────────────────────────────────────
    @Override public ColorUIResource getControlTextColor()     { return NEAR_BLACK; }
    @Override public ColorUIResource getSystemTextColor()      { return NEAR_BLACK; }
    @Override public ColorUIResource getUserTextColor()        { return NEAR_BLACK; }
    @Override public ColorUIResource getMenuForeground()       { return WHITE; }

    // ── Menu bar (amber background, white text, deep-blue on hover) ───────────
    @Override public ColorUIResource getMenuBackground()          { return AMBER; }
    @Override public ColorUIResource getMenuSelectedBackground()  { return DEEP_BLUE; }
    @Override public ColorUIResource getMenuSelectedForeground()  { return WHITE; }
    @Override public ColorUIResource getMenuDisabledForeground()  { return S2; }
    @Override public ColorUIResource getAcceleratorForeground()   { return P3; }
    @Override public ColorUIResource getAcceleratorSelectedForeground() { return WHITE; }

    // ── Window title bars ─────────────────────────────────────────────────────
    @Override public ColorUIResource getWindowTitleBackground()         { return AMBER; }
    @Override public ColorUIResource getWindowTitleForeground()         { return TITLE_TEXT; }
    @Override public ColorUIResource getWindowTitleInactiveBackground() { return S2; }
    @Override public ColorUIResource getWindowTitleInactiveForeground() { return WHITE; }

    // ── Focus highlight ───────────────────────────────────────────────────────
    @Override public ColorUIResource getFocusColor() { return DEEP_BLUE; }

    // ── Desktop (MDI) background ──────────────────────────────────────────────
    @Override public ColorUIResource getDesktopColor() { return new ColorUIResource(0xD8E8F8); }

    // ── Fonts ─────────────────────────────────────────────────────────────────
    @Override public FontUIResource getControlTextFont()  {
        return new FontUIResource("SansSerif", Font.PLAIN, 12);
    }
    @Override public FontUIResource getMenuTextFont() {
        return new FontUIResource("SansSerif", Font.PLAIN, 12);
    }
    @Override public FontUIResource getWindowTitleFont() {
        return new FontUIResource("SansSerif", Font.BOLD, 13);
    }

    // ── Apply: installs this theme + extra UIManager overrides ───────────────

    /**
     * Applies the IDK theme (Metal L&F with amber-first IDK palette).
     * File dialogs on macOS use java.awt.FileDialog instead of JFileChooser
     * so the native Cocoa picker is always used regardless of L&F.
     */
    public static void apply() {
        try {
            MetalLookAndFeel.setCurrentTheme(new IDKClassicTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            System.err.println("IDKClassicTheme: could not apply Metal L&F: " + e.getMessage());
            return;
        }
        applyExtras();
    }

    /**
     * Fine-grained UIManager overrides for properties Metal theme
     * does not expose via DefaultMetalTheme methods.
     */
    private static void applyExtras() {
        Color amber     = new Color(0xDC8C28);
        Color amberDark = new Color(0x6B3500);
        Color amberPale = new Color(0xF5DFA0);
        Color deepBlue  = new Color(0x0050B4);
        Color midBlue   = new Color(0x1464C8);
        Color paleBlue  = new Color(0xC5D9F5);
        Color bg        = new Color(0xFFF8F0); // warm off-white
        Color white     = Color.WHITE;
        Color nearBlack = new Color(0x1A2236);

        // ── Tabbed pane ──────────────────────────────────────────────────────
        UIManager.put("TabbedPane.selected",            new ColorUIResource(deepBlue));
        UIManager.put("TabbedPane.selectHighlight",     new ColorUIResource(midBlue));
        UIManager.put("TabbedPane.tabAreaBackground",   new ColorUIResource(amber));
        UIManager.put("TabbedPane.background",          new ColorUIResource(bg));
        UIManager.put("TabbedPane.foreground",          new ColorUIResource(new Color(0x404040)));
        UIManager.put("TabbedPane.selectedForeground",  new ColorUIResource(new Color(0xE8E8E8)));
        UIManager.put("TabbedPane.light",               new ColorUIResource(amberPale));
        UIManager.put("TabbedPane.shadow",              new ColorUIResource(amberDark));
        UIManager.put("TabbedPane.darkShadow",          new ColorUIResource(amberDark));
        UIManager.put("TabbedPane.focus",               new ColorUIResource(deepBlue));
        UIManager.put("TabbedPane.contentAreaColor",    new ColorUIResource(bg));

        // ── Button ───────────────────────────────────────────────────────────
        UIManager.put("Button.select",                  new ColorUIResource(deepBlue));
        UIManager.put("ToggleButton.select",            new ColorUIResource(deepBlue));
        UIManager.put("Button.focus",                   new ColorUIResource(deepBlue));

        // ── Menu / popup ─────────────────────────────────────────────────────
        UIManager.put("PopupMenu.background",           new ColorUIResource(amber));
        UIManager.put("PopupMenu.foreground",           new ColorUIResource(white));
        UIManager.put("MenuItem.background",            new ColorUIResource(amber));
        UIManager.put("MenuItem.foreground",            new ColorUIResource(white));
        UIManager.put("MenuItem.selectionBackground",   new ColorUIResource(deepBlue));
        UIManager.put("MenuItem.selectionForeground",   new ColorUIResource(white));
        UIManager.put("CheckBoxMenuItem.background",    new ColorUIResource(amber));
        UIManager.put("CheckBoxMenuItem.foreground",    new ColorUIResource(white));
        UIManager.put("CheckBoxMenuItem.selectionBackground", new ColorUIResource(deepBlue));
        UIManager.put("CheckBoxMenuItem.selectionForeground", new ColorUIResource(white));
        UIManager.put("RadioButtonMenuItem.background", new ColorUIResource(amber));
        UIManager.put("RadioButtonMenuItem.foreground", new ColorUIResource(white));
        UIManager.put("RadioButtonMenuItem.selectionBackground", new ColorUIResource(deepBlue));
        UIManager.put("RadioButtonMenuItem.selectionForeground", new ColorUIResource(white));
        UIManager.put("Menu.background",                new ColorUIResource(amber));
        UIManager.put("Menu.foreground",                new ColorUIResource(white));
        UIManager.put("Menu.selectionBackground",       new ColorUIResource(deepBlue));
        UIManager.put("Menu.selectionForeground",       new ColorUIResource(white));
        UIManager.put("MenuBar.background",             new ColorUIResource(amber));
        UIManager.put("MenuBar.foreground",             new ColorUIResource(white));
        UIManager.put("Separator.foreground",           new ColorUIResource(amberPale));
        UIManager.put("Separator.background",           new ColorUIResource(amber));

        // ── Toolbar ───────────────────────────────────────────────────────────
        UIManager.put("ToolBar.background",             new ColorUIResource(amber));
        UIManager.put("ToolBar.foreground",             new ColorUIResource(white));
        UIManager.put("ToolBar.dockingBackground",      new ColorUIResource(deepBlue));
        UIManager.put("ToolBar.floatingBackground",     new ColorUIResource(bg));

        // ── List / Tree / Table ───────────────────────────────────────────────
        UIManager.put("List.selectionBackground",       new ColorUIResource(paleBlue));
        UIManager.put("List.selectionForeground",       new ColorUIResource(nearBlack));
        UIManager.put("Tree.selectionBackground",       new ColorUIResource(paleBlue));
        UIManager.put("Tree.selectionForeground",       new ColorUIResource(nearBlack));
        UIManager.put("Tree.selectionBorderColor",      new ColorUIResource(midBlue));
        UIManager.put("Table.selectionBackground",      new ColorUIResource(paleBlue));
        UIManager.put("Table.selectionForeground",      new ColorUIResource(nearBlack));
        UIManager.put("Table.focusCellHighlightBorder",
                      new javax.swing.border.LineBorder(midBlue, 1));

        // ── Text components ───────────────────────────────────────────────────
        UIManager.put("TextField.selectionBackground",  new ColorUIResource(paleBlue));
        UIManager.put("TextArea.selectionBackground",   new ColorUIResource(paleBlue));
        UIManager.put("TextPane.selectionBackground",   new ColorUIResource(paleBlue));
        UIManager.put("EditorPane.selectionBackground", new ColorUIResource(paleBlue));
        UIManager.put("TextField.caretForeground",      new ColorUIResource(amber));
        UIManager.put("TextArea.caretForeground",       new ColorUIResource(amber));

        // ── Scroll bar ────────────────────────────────────────────────────────
        UIManager.put("ScrollBar.thumb",                new ColorUIResource(amber));
        UIManager.put("ScrollBar.thumbShadow",          new ColorUIResource(amberDark));
        UIManager.put("ScrollBar.thumbHighlight",       new ColorUIResource(amberPale));
        UIManager.put("ScrollBar.track",                new ColorUIResource(bg));
        UIManager.put("ScrollBar.trackHighlight",       new ColorUIResource(amberPale));

        // ── Progress / Slider ─────────────────────────────────────────────────
        UIManager.put("ProgressBar.foreground",         new ColorUIResource(amber));
        UIManager.put("ProgressBar.background",         new ColorUIResource(bg));
        UIManager.put("ProgressBar.selectionForeground", new ColorUIResource(white));
        UIManager.put("ProgressBar.selectionBackground", new ColorUIResource(amberDark));
        UIManager.put("Slider.focus",                   new ColorUIResource(deepBlue));

        // ── Tool tip ──────────────────────────────────────────────────────────
        UIManager.put("ToolTip.background",             new ColorUIResource(amberDark));
        UIManager.put("ToolTip.foreground",             new ColorUIResource(white));

        // ── Internal frame title (MDI diagrams) ───────────────────────────────
        UIManager.put("InternalFrame.activeTitleBackground",   new ColorUIResource(amber));
        UIManager.put("InternalFrame.activeTitleForeground",   new ColorUIResource(white));
        UIManager.put("InternalFrame.inactiveTitleBackground", new ColorUIResource(new Color(0x8F6030)));
        UIManager.put("InternalFrame.inactiveTitleForeground", new ColorUIResource(white));
    }
}
