/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.jacamo;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;

/** Lists the changes found; the user picks which ones to apply. */
class ChangesDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private boolean accepted;

    private ChangesDialog(Window owner, String title, List<Change> changes) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        long n = changes.stream().filter(c -> !c.isWarning()).count();
        JLabel intro = new JLabel("<html>The code differs from the model in " + n + " point(s). "
                + "Choose the changes to apply; warnings are only informative.<br>"
                + "Model changes are not saved until you save the specification.</html>");
        intro.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTable table = new JTable(new AbstractTableModel() {
            private static final long serialVersionUID = 1L;
            private final String[] cols = {"Apply", "Type", "Change"};

            public int getRowCount()                    { return changes.size(); }
            public int getColumnCount()                 { return 3; }
            @Override public String getColumnName(int c) { return cols[c]; }
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
            @Override public boolean isCellEditable(int r, int c) { return c == 0 && !changes.get(r).isWarning(); }

            public Object getValueAt(int r, int c) {
                Change ch = changes.get(r);
                switch (c) {
                    case 0:  return ch.selected;
                    case 1:  return ch.kind.label;
                    default: return ch.description;
                }
            }

            @Override
            public void setValueAt(Object v, int r, int c) {
                changes.get(r).selected = Boolean.TRUE.equals(v);
            }
        });
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setMaxWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);

        JButton apply = new JButton("Apply selected");
        JButton cancel = new JButton("Cancel");
        apply.addActionListener(e -> { accepted = true; dispose(); });
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(apply);
        buttons.add(cancel);
        apply.setEnabled(n > 0);

        getContentPane().add(intro, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(table), BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        setSize(900, 480);
        setLocationRelativeTo(owner);
    }

    /** Shows the changes; returns true if the user wants to apply the selected ones. */
    static boolean confirm(Window owner, String title, List<Change> changes) {
        ChangesDialog d = new ChangesDialog(owner, title, changes);
        d.setVisible(true);
        return d.accepted;
    }
}
