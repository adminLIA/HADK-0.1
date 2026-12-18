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

package ingenias.editor.help;

import ingenias.editor.help.MetamodelHelp.Entry;
import ingenias.editor.help.MetamodelHelp.Kind;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Enumeration;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JToggleButton;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.HyperlinkEvent;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

/**
 * The help of the metamodel: every diagram, entity and relationship, with
 * its description in the language of the tool, English or Spanish (the
 * buttons on top of the page change it, as Preferences > Language does). The
 * names of other elements are links, and the search field filters the list by
 * name and text in both languages.
 */
public final class HelpBrowser extends JFrame {

    private static HelpBrowser instance;

    private final JTextField search = new JTextField();
    private final JTree tree = new JTree();
    private final JEditorPane page = page();
    private final JToggleButton esButton = new JToggleButton("Espa\u00f1ol");
    private final JToggleButton enButton = new JToggleButton("English");
    private final JLabel languageLabel = new JLabel();
    private final JButton back = new JButton("←");
    private final Deque<String> history = new ArrayDeque<>();
    private String current;
    private boolean selecting;

    /** Opens the help on an element or diagram (null: the list of diagrams). */
    public static void open(Component parent, String name) {
        SwingUtilities.invokeLater(() -> {
            if (instance == null)
                instance = new HelpBrowser();
            if (!instance.isVisible()) {
                Window w = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
                instance.setLocationRelativeTo(w != null ? w : parent);
            }
            instance.show(name == null ? MetamodelHelp.entries(Kind.DIAGRAM).get(0).name : name, true);
            instance.setVisible(true);
            instance.toFront();
        });
    }

    private HelpBrowser() {
        setDefaultCloseOperation(HIDE_ON_CLOSE);

        // the language of the page: one click changes it, here and in the rest of the editor
        ButtonGroup group = new ButtonGroup();
        group.add(esButton);
        group.add(enButton);
        esButton.addActionListener(e -> MetamodelHelp.setLanguage(MetamodelHelp.ES));
        enButton.addActionListener(e -> MetamodelHelp.setLanguage(MetamodelHelp.EN));
        ingenias.editor.i18n.Language.addListener(this::languageChanged);
        // this window shows its texts in the language of the tool by itself
        getRootPane().putClientProperty(ingenias.editor.i18n.SwingTranslator.SKIP, Boolean.TRUE);

        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);
        tree.setCellRenderer(new DefaultTreeCellRenderer() {
            @Override
            public Component getTreeCellRendererComponent(JTree t, Object value, boolean sel, boolean exp,
                    boolean leaf, int row, boolean focus) {
                Object o = ((DefaultMutableTreeNode) value).getUserObject();
                Component c = super.getTreeCellRendererComponent(t, o instanceof Entry
                              ? treeLabel((Entry) o) : o, sel, exp, leaf, row, focus);
                setIcon(null);
                return c;
            }
        });
        tree.addTreeSelectionListener(e -> {
            if (selecting || e.getPath() == null)
                return;
            Object o = ((DefaultMutableTreeNode) e.getPath().getLastPathComponent()).getUserObject();
            if (o instanceof Entry)
                show(((Entry) o).name, true);
        });

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { fillTree(search.getText()); }
            public void removeUpdate(DocumentEvent e) { fillTree(search.getText()); }
            public void changedUpdate(DocumentEvent e) { fillTree(search.getText()); }
        });

        back.setEnabled(false);
        back.addActionListener(e -> {
            if (!history.isEmpty())
                show(history.pop(), false);
            back.setEnabled(!history.isEmpty());
        });

        JPanel left = new JPanel(new BorderLayout(4, 4));
        JPanel top = new JPanel(new BorderLayout(4, 4));
        top.add(back, BorderLayout.WEST);
        top.add(search, BorderLayout.CENTER);
        left.add(top, BorderLayout.NORTH);
        left.add(new JScrollPane(tree), BorderLayout.CENTER);
        left.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 0));
        JPanel languages = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        languages.add(languageLabel);
        languages.add(esButton);
        languages.add(enButton);
        JPanel right = new JPanel(new BorderLayout(0, 4));
        right.add(languages, BorderLayout.NORTH);
        right.add(new JScrollPane(page), BorderLayout.CENTER);
        right.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 6));
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setDividerLocation(320);
        getContentPane().add(split, BorderLayout.CENTER);
        JLabel foot = new JLabel("  help/metamodel-help.xml");
        foot.setFont(foot.getFont().deriveFont(Font.PLAIN, foot.getFont().getSize2D() - 2f));
        foot.setEnabled(false);
        getContentPane().add(foot, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> setVisible(false), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                                             JComponent.WHEN_IN_FOCUSED_WINDOW);
        setSize(new Dimension(980, 640));
        languageChanged();
    }

    private String lang() {
        return MetamodelHelp.language();
    }

    /** Everything in the chosen language: the page, the list and the labels of the window. */
    private void languageChanged() {
        String l = lang();
        esButton.setSelected(MetamodelHelp.ES.equals(l));
        enButton.setSelected(MetamodelHelp.EN.equals(l));
        setTitle(MetamodelHelp.label("window", l));
        languageLabel.setText(MetamodelHelp.label("language", l));
        esButton.setToolTipText(MetamodelHelp.label("languageTip", l));
        enButton.setToolTipText(MetamodelHelp.label("languageTip", l));
        back.setToolTipText(MetamodelHelp.label("back", l));
        search.putClientProperty("JTextField.placeholderText", MetamodelHelp.label("search", l));
        search.setToolTipText(MetamodelHelp.label("search", l));
        search.repaint();
        fillTree(search.getText());
        if (current != null)
            render();
    }

    private String treeLabel(Entry e) {
        return e.kind == Kind.DIAGRAM ? MetamodelHelp.title(e.name, lang()) + "  (" + e.name + ")" : e.name;
    }

    private void fillTree(String filter) {
        String f = filter == null ? "" : filter.trim().toLowerCase(Locale.ROOT);
        DefaultMutableTreeNode root = new DefaultMutableTreeNode();
        String[] folders = MetamodelHelp.label("folders", lang()).split("\\|");
        for (int i = 0; i < folders.length; i++) {
            Kind kind = i == 0 ? Kind.DIAGRAM : i == 2 ? Kind.RELATIONSHIP : Kind.ENTITY;
            DefaultMutableTreeNode folder = new DefaultMutableTreeNode();
            int n = 0;
            for (Entry e : MetamodelHelp.entries(kind)) {
                if (i == 1 && !MetamodelHelp.inPalette(e.name) || i == 3 && MetamodelHelp.inPalette(e.name))
                    continue;
                if (f.isEmpty() || e.name.toLowerCase(Locale.ROOT).contains(f)
                    || e.text(MetamodelHelp.ES).toLowerCase(Locale.ROOT).contains(f)
                    || e.text(MetamodelHelp.EN).toLowerCase(Locale.ROOT).contains(f)) {
                    folder.add(new DefaultMutableTreeNode(e));
                    n++;
                }
            }
            folder.setUserObject(folders[i] + " (" + n + ")");
            if (n > 0)
                root.add(folder);
        }
        tree.setModel(new DefaultTreeModel(root));
        for (int i = 0; i < root.getChildCount(); i++)
            tree.expandPath(new TreePath(((DefaultMutableTreeNode) root.getChildAt(i)).getPath()));
        if (current != null)
            select(current);
    }

    private void show(String name, boolean remember) {
        if (remember && current != null && !current.equals(name)) {
            history.push(current);
            back.setEnabled(true);
        }
        current = name;
        render();
        select(name);
    }

    private void render() {
        page.setText(MetamodelHelp.html(current, lang()));
        page.setCaretPosition(0);
    }

    private void select(String name) {
        if (name == null)
            return;
        DefaultMutableTreeNode root = (DefaultMutableTreeNode) tree.getModel().getRoot();
        for (Enumeration<?> en = root.depthFirstEnumeration(); en.hasMoreElements();) {
            DefaultMutableTreeNode n = (DefaultMutableTreeNode) en.nextElement();
            if (n.getUserObject() instanceof Entry && ((Entry) n.getUserObject()).name.equals(name)) {
                TreePath p = new TreePath(n.getPath());
                selecting = true;
                try {
                    tree.setSelectionPath(p);
                    java.awt.Rectangle r = tree.getPathBounds(p);
                    if (r != null) // only vertically: the names of the folders stay visible
                        tree.scrollRectToVisible(new java.awt.Rectangle(0, r.y, 1, r.height));
                } finally {
                    selecting = false;
                }
                return;
            }
        }
        tree.clearSelection();
    }

    private JEditorPane page() {
        JEditorPane p = new JEditorPane();
        p.setEditable(false);
        HTMLEditorKit kit = new HTMLEditorKit();
        p.setEditorKit(kit);
        Font font = UIManager.getFont("Label.font");
        Color fg = UIManager.getColor("Label.foreground");
        Color dim = UIManager.getColor("Label.disabledForeground");
        Color link = UIManager.getColor("Component.linkColor");
        String family = font != null ? font.getFamily() : "SansSerif";
        int size = font != null ? font.getSize() : 13;
        kit.getStyleSheet().addRule("body { font-family: '" + family + "'; font-size: " + size + "pt; margin: 10px; "
                                    + (fg != null ? "color: " + hex(fg) + ";" : "") + " }");
        kit.getStyleSheet().addRule("h2 { font-size: " + (size + 5) + "pt; margin-bottom: 2px; }");
        kit.getStyleSheet().addRule("h3 { font-size: " + (size + 1) + "pt; margin-top: 12px; margin-bottom: 2px; }");
        kit.getStyleSheet().addRule("p { margin-top: 6px; }");
        kit.getStyleSheet().addRule("td { padding-right: 10px; vertical-align: top; }");
        // the examples of code: a monospaced block on a light background (IDK palette)
        kit.getStyleSheet().addRule("pre { font-family: Monospaced; font-size: " + (size - 1) + "pt; margin: 0; color: #1A2236; }");
        kit.getStyleSheet().addRule("table.code { border: 1px solid #D5DBE6; margin-top: 2px; margin-bottom: 8px; }");
        kit.getStyleSheet().addRule("p.ex { margin-top: 8px; margin-bottom: 4px; }");
        kit.getStyleSheet().addRule("code { font-family: Monospaced; }");
        kit.getStyleSheet().addRule(".kind { " + (dim != null ? "color: " + hex(dim) + ";" : "") + " }");
        if (link != null)
            kit.getStyleSheet().addRule("a { color: " + hex(link) + "; }");
        p.addHyperlinkListener(e -> {
            if (e.getEventType() == HyperlinkEvent.EventType.ACTIVATED && e.getDescription() != null
                && e.getDescription().startsWith("help:"))
                show(e.getDescription().substring(5), true);
        });
        return p;
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}
