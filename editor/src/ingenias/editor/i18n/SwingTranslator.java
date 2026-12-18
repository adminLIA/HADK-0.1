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

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.ContainerEvent;
import java.awt.event.HierarchyEvent;
import java.awt.event.WindowEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.TableColumn;

/**
 * Shows the windows of the tool in the language chosen without changing the
 * code that builds them: the code writes its texts in English and this class,
 * when a component is shown or its text changes, replaces it by its Spanish
 * text ({@link Translator}). It keeps the English text, so choosing English
 * again restores it. It translates the texts of buttons, menus and labels,
 * tooltips, the titles of windows, tabs, borders and table columns, and the
 * messages and options of dialogs (JOptionPane). It does not translate what
 * the user writes or the contents of text areas and trees (names of the
 * specification), nor a component (and what it contains) whose client
 * property {@link #SKIP} is true.
 */
public final class SwingTranslator {

    /** Client property: true if the texts of a component (and of what it contains) are not translated. */
    public static final String SKIP = "i18n.skip";
    /** Client property of a JTabbedPane: true if the titles of its tabs are names (of diagrams). */
    public static final String SKIP_TABS = "i18n.skipTabs";

    private static final String TEXT = "text";
    private static final String TIP = "ToolTipText";
    private static final String TITLE = "title";

    /** The English texts of each component, by property; a value is {English, text set by this class}. */
    private static final Map<Object, Map<String, String[]>> TEXTS = new WeakHashMap<>();
    private static boolean installed;
    private static boolean setting;

    private static final PropertyChangeListener CHANGED = new PropertyChangeListener() {
        @Override
        public void propertyChange(PropertyChangeEvent e) {
            if (setting || !(e.getNewValue() instanceof String) && e.getNewValue() != null)
                return;
            Object src = e.getSource();
            String p = e.getPropertyName();
            if (TEXT.equals(p) || TIP.equals(p) || TITLE.equals(p))
                update(src, p, (String) e.getNewValue());
        }
    };

    private SwingTranslator() {
    }

    /** Starts translating the windows that are shown from now on (call it before creating them). */
    public static synchronized void install() {
        if (installed)
            return;
        installed = true;
        Language.applyLocale();
        AWTEventListener l = e -> {
            try {
                if (e instanceof HierarchyEvent) {
                    HierarchyEvent h = (HierarchyEvent) e;
                    if ((h.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && h.getComponent().isShowing())
                        component(h.getComponent());
                } else if (e instanceof ContainerEvent && e.getID() == ContainerEvent.COMPONENT_ADDED) {
                    ContainerEvent c = (ContainerEvent) e;
                    if (c.getChild() instanceof JOptionPane)
                        optionPane((JOptionPane) c.getChild());
                    if (c.getContainer() instanceof JTabbedPane)
                        tabs((JTabbedPane) c.getContainer());
                } else if (e instanceof WindowEvent && e.getID() == WindowEvent.WINDOW_OPENED) {
                    tree(((WindowEvent) e).getWindow());
                }
            } catch (RuntimeException ex) {
                System.err.println("SwingTranslator: " + ex);
            }
        };
        Toolkit.getDefaultToolkit().addAWTEventListener(l, AWTEvent.HIERARCHY_EVENT_MASK
                | AWTEvent.CONTAINER_EVENT_MASK | AWTEvent.WINDOW_EVENT_MASK);
    }

    /** Shows the open windows in the language chosen (after a change of language). */
    public static void refreshAll() {
        for (Window w : Window.getWindows()) {
            tree(w);
            w.validate();
        }
    }

    /** A component and everything it contains, including the items of its menus. */
    public static void tree(Component c) {
        if (skipped(c))
            return;
        component(c);
        if (c instanceof JMenu)
            for (Component m : ((JMenu) c).getMenuComponents())
                tree(m);
        if (c instanceof Container)
            for (Component child : ((Container) c).getComponents())
                tree(child);
        if (c instanceof Window)
            for (Window w : ((Window) c).getOwnedWindows())
                tree(w);
    }

    private static void component(Component c) {
        if (!installed || skipped(c))
            return;
        if (c instanceof Frame)
            property(c, TITLE, ((Frame) c).getTitle());
        else if (c instanceof Dialog)
            property(c, TITLE, ((Dialog) c).getTitle());
        if (c instanceof AbstractButton)
            property(c, TEXT, ((AbstractButton) c).getText());
        else if (c instanceof JLabel)
            property(c, TEXT, ((JLabel) c).getText());
        if (c instanceof JComponent) {
            JComponent j = (JComponent) c;
            property(c, TIP, j.getToolTipText());
            border(j.getBorder());
        }
        if (c instanceof JTabbedPane)
            tabs((JTabbedPane) c);
        // a tree may show labels of the tool (its root, see ProjectTreeRenderer): its rows are measured again
        if (c instanceof javax.swing.JTree && ((javax.swing.JTree) c).getModel() instanceof javax.swing.tree.DefaultTreeModel) {
            javax.swing.tree.DefaultTreeModel m = (javax.swing.tree.DefaultTreeModel) ((javax.swing.JTree) c).getModel();
            if (m.getRoot() instanceof javax.swing.tree.TreeNode)
                m.nodeChanged((javax.swing.tree.TreeNode) m.getRoot());
        }
        if (c instanceof JTable)
            for (java.util.Enumeration<TableColumn> e = ((JTable) c).getColumnModel().getColumns(); e.hasMoreElements();) {
                TableColumn col = e.nextElement();
                if (col.getHeaderValue() instanceof String)
                    property(col, TEXT, (String) col.getHeaderValue());
            }
    }

    private static boolean skipped(Component c) {
        for (Component p = c; p != null; p = p.getParent())
            if (p instanceof JComponent && Boolean.TRUE.equals(((JComponent) p).getClientProperty(SKIP)))
                return true;
        return false;
    }

    /**
     * Records the English text of a property the first time it is seen (and
     * listens to its changes) and shows it in the language chosen.
     */
    private static void property(Object o, String name, String value) {
        Map<String, String[]> m = TEXTS.get(o);
        if (m == null) {
            m = new HashMap<>();
            TEXTS.put(o, m);
            if (o instanceof Component)
                ((Component) o).addPropertyChangeListener(CHANGED);
        }
        String[] t = m.get(name);
        if (t == null || value != null && !value.equals(t[1]) && !value.equals(t[0])) {
            // a text the code has just set: it is the English one
            t = new String[] {value, null};
            m.put(name, t);
        }
        show(o, name, t);
    }

    private static void update(Object o, String name, String value) {
        Map<String, String[]> m = TEXTS.get(o);
        if (m == null)
            return;
        String[] t = m.get(name);
        if (t != null && value != null && value.equals(t[1]))
            return;
        t = new String[] {value, null};
        m.put(name, t);
        if (SwingUtilities.isEventDispatchThread())
            show(o, name, t);
        else {
            final String[] tt = t;
            SwingUtilities.invokeLater(() -> show(o, name, tt));
        }
    }

    private static void show(Object o, String name, String[] t) {
        if (t[0] == null)
            return;
        String shown = Translator.tr(t[0]);
        t[1] = shown;
        String now = current(o, name);
        if (shown.equals(now))
            return;
        setting = true;
        try {
            set(o, name, shown);
        } finally {
            setting = false;
        }
    }

    private static String current(Object o, String name) {
        if (o instanceof TableColumn)
            return String.valueOf(((TableColumn) o).getHeaderValue());
        if (o instanceof TabTitle)
            return ((TabTitle) o).get();
        if (o instanceof TitledBorder)
            return ((TitledBorder) o).getTitle();
        if (TITLE.equals(name))
            return o instanceof Frame ? ((Frame) o).getTitle() : ((Dialog) o).getTitle();
        if (TIP.equals(name))
            return ((JComponent) o).getToolTipText();
        return o instanceof AbstractButton ? ((AbstractButton) o).getText() : ((JLabel) o).getText();
    }

    private static void set(Object o, String name, String text) {
        if (o instanceof TableColumn) {
            ((TableColumn) o).setHeaderValue(text);
        } else if (o instanceof TabTitle) {
            ((TabTitle) o).set(text);
        } else if (o instanceof TitledBorder) {
            ((TitledBorder) o).setTitle(text);
        } else if (TITLE.equals(name)) {
            if (o instanceof Frame)
                ((Frame) o).setTitle(text);
            else
                ((Dialog) o).setTitle(text);
        } else if (TIP.equals(name)) {
            ((JComponent) o).setToolTipText(text);
        } else if (o instanceof AbstractButton) {
            ((AbstractButton) o).setText(text);
        } else if (o instanceof JLabel) {
            ((JLabel) o).setText(text);
        }
    }

    private static void border(Border b) {
        if (b instanceof TitledBorder)
            property(b, TEXT, ((TitledBorder) b).getTitle());
        else if (b instanceof CompoundBorder) {
            border(((CompoundBorder) b).getOutsideBorder());
            border(((CompoundBorder) b).getInsideBorder());
        }
    }

    // ── tabs ────────────────────────────────────────────────────────────────

    /** A tab: its title is kept apart, as the tabs of a JTabbedPane are not components. */
    private static final class TabTitle {
        final JTabbedPane pane;
        final Component content;

        TabTitle(JTabbedPane pane, Component content) {
            this.pane = pane;
            this.content = content;
        }

        String get() {
            int i = pane.indexOfComponent(content);
            return i < 0 ? null : pane.getTitleAt(i);
        }

        void set(String s) {
            int i = pane.indexOfComponent(content);
            if (i >= 0)
                pane.setTitleAt(i, s);
        }
    }

    private static final Map<Component, TabTitle> TAB_TITLES = new WeakHashMap<>();

    private static void tabs(JTabbedPane p) {
        if (Boolean.TRUE.equals(p.getClientProperty(SKIP_TABS)) || skipped(p))
            return;
        for (int i = 0; i < p.getTabCount(); i++) {
            Component content = p.getComponentAt(i);
            if (content == null || p.getTabComponentAt(i) != null)
                continue;
            TabTitle t = TAB_TITLES.computeIfAbsent(content, k -> new TabTitle(p, k));
            property(t, TEXT, p.getTitleAt(i));
        }
    }

    // ── dialogs ─────────────────────────────────────────────────────────────

    /**
     * The message of a dialog, as a whole (JOptionPane shows each of its lines
     * in a label), before it is shown. Its options are not changed, as
     * showOptionDialog answers with the index of the one chosen among those it
     * was given: the texts of their buttons are translated when they are shown.
     */
    private static void optionPane(JOptionPane p) {
        if (!Language.spanish() || skipped(p))
            return;
        Object msg = p.getMessage();
        if (msg instanceof String) {
            String t = Translator.tr((String) msg);
            if (!t.equals(msg))
                p.setMessage(t);
        }
    }
}
