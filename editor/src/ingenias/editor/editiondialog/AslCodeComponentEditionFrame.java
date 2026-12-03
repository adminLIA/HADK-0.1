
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

package ingenias.editor.editiondialog;

import ingenias.editor.Editor;
import ingenias.editor.GraphManager;
import ingenias.editor.ObjectManager;
import ingenias.editor.entities.AslCodeComponent;
import ingenias.editor.widget.ScrolledTArea;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Editing dialog for AslCodeComponent. Adds a "Claude" tab alongside the
 * standard "Properties" tab so that code suggestions can be transferred
 * directly into the Code field.
 */
public class AslCodeComponentEditionFrame extends JDialog {

    public static final int CANCELLED   = GeneralEditionFrame.CANCELLED;
    public static final int ACCEPTED    = GeneralEditionFrame.ACCEPTED;
    public static final int PROGRESSING = GeneralEditionFrame.PROGRESSING;

    private int status = PROGRESSING;

    public AslCodeComponentEditionFrame(Editor editor, ObjectManager om, GraphManager gm,
                                        Frame dialogOwner, String title,
                                        AslCodeComponent entity) {
        super(dialogOwner, title, true);

        final GeneralEditionPanel gep = new GeneralEditionPanel(editor, dialogOwner, om, gm, entity);

        // ── Claude suggestion panel ──────────────────────────────────────────
        final JTextArea claudeArea = new JTextArea(15, 50);
        claudeArea.setLineWrap(true);
        claudeArea.setWrapStyleWord(true);
        claudeArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));

        final JTabbedPane tabs = new JTabbedPane();

        JButton transferBtn = new JButton("Transfer to Code ↓");
        transferBtn.setToolTipText("Copies the text of this area to the Code field of Properties");
        transferBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String suggestion = claudeArea.getText();
                // Set directly on the entity so it is always persisted
                entity.setCode(suggestion);
                // Also update the widget in the Properties tab so the confirm
                // listener reads the new value when the user clicks Accept
                Component codeWidget = findNamed(gep, "Code");
                if (codeWidget instanceof ScrolledTArea) {
                    ((ScrolledTArea) codeWidget).setText(suggestion);
                }
                tabs.setSelectedIndex(0);
            }
        });

        JPanel claudeTop = new JPanel(new BorderLayout(4, 4));
        claudeTop.setBorder(BorderFactory.createEmptyBorder(6, 6, 0, 6));
        claudeTop.add(new JLabel("Code suggestion for the Code field:"), BorderLayout.NORTH);
        claudeTop.add(new JScrollPane(claudeArea), BorderLayout.CENTER);
        claudeTop.add(transferBtn, BorderLayout.SOUTH);

        // ── Tabs ─────────────────────────────────────────────────────────────
        tabs.addTab("Properties", new JScrollPane(gep));
        tabs.addTab("Claude",      claudeTop);

        // ── Accept / Cancel ──────────────────────────────────────────────────
        final JDialog self = this;

        JButton accept = new JButton("Accept");
        accept.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                gep.confirmActions();
                self.setVisible(false);
                status = ACCEPTED;
            }
        });

        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                gep.undo();
                self.setVisible(false);
                status = CANCELLED;
            }
        });

        JPanel southButtons = new JPanel();
        southButtons.add(accept);
        southButtons.add(cancel);

        // ── Layout ───────────────────────────────────────────────────────────
        this.getContentPane().setLayout(new BorderLayout());
        this.getContentPane().add(tabs,         BorderLayout.CENTER);
        this.getContentPane().add(southButtons, BorderLayout.SOUTH);

        pack();
        setSize(Math.max(getWidth() + 30, 620), 520);

        if (dialogOwner != null) {
            setLocation(
                dialogOwner.getLocation().x + dialogOwner.getSize().width  / 2 - getWidth()  / 2,
                dialogOwner.getLocation().y + dialogOwner.getSize().height / 2 - getHeight() / 2
            );
        }

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (dialogOwner != null) dialogOwner.requestFocusInWindow();
            }
        });
    }

    /** Depth-first search for a component with the given name. */
    private static Component findNamed(Container root, String name) {
        for (Component c : root.getComponents()) {
            if (name.equals(c.getName())) return c;
            if (c instanceof Container) {
                Component found = findNamed((Container) c, name);
                if (found != null) return found;
            }
        }
        return null;
    }

    public int getStatus() {
        return status;
    }
}
