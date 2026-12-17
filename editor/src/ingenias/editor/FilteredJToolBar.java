package ingenias.editor;

import java.util.Vector;

import ingenias.editor.filters.DiagramFilter;

import javax.swing.*;

public class FilteredJToolBar extends JToolBar {

    private DiagramFilter filter = null;
    Vector<JButton> originalButtons = new Vector<JButton>();
    private String diagramType;
    private Object lastFilter;

    public FilteredJToolBar(String diagramType) {
        super(JToolBar.VERTICAL);
        this.diagramType = diagramType;
    }

    public DiagramFilter getFilter() {
        return filter;
    }

    public void applyFilter(DiagramFilter filter) {
        if (originalButtons.isEmpty()) {
            int k = 0;
            while (this.getComponentAtIndex(k) != null) {
                if (this.getComponentAtIndex(k) instanceof JButton) {
                    JButton b = (JButton) this.getComponentAtIndex(k);
                    originalButtons.add(b);
                    describe(b);
                }
                k = k + 1;
            }
        }
        if (lastFilter == null || !lastFilter.equals(filter)) {
            lastFilter = filter;
            this.removeAll();
            for (JButton button : originalButtons) {
                if (filter.isValidEntity(diagramType, button.getName())) {
                    this.add(button);
                }
            }
            this.invalidate();
            this.validate();
            this.repaint();
        }
    }


    /** The tooltip of a palette button describes its element; a right click opens its help. */
    private static void describe(final JButton b) {
        final String type = b.getName();
        if (type == null || ingenias.editor.help.MetamodelHelp.get(type) == null)
            return;
        // in the language chosen for the help; it changes with it
        ingenias.editor.help.MetamodelHelp.describe(b, type, true);
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                if (javax.swing.SwingUtilities.isRightMouseButton(e) || e.isPopupTrigger())
                    ingenias.editor.help.HelpBrowser.open(b, type);
            }
        });
    }
}
