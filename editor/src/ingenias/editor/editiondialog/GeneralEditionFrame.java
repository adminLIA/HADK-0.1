/*
    Copyright (C) 2002 Jorge Gomez Sanz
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

import ingenias.editor.GraphManager;
import ingenias.editor.entities.Entity;
import ingenias.editor.widget.DnDJTree;

import java.awt.BorderLayout;
import java.awt.Frame;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;

public class GeneralEditionFrame extends javax.swing.JDialog implements java.io.Serializable {
    private JScrollPane mainscroll = new JScrollPane();
    public static final int CANCELLED = 0;
    public static final int ACCEPTED = 1;
    public static final int PROGRESSING = 2;

    private int status = PROGRESSING;

    public GeneralEditionFrame(ingenias.editor.Editor editor, ingenias.editor.ObjectManager om, GraphManager gm, final Frame dialogOwner, String title, final Entity ent) {
        super(dialogOwner, title, true);

        final JPanel main = new JPanel();
        BorderLayout bl = new BorderLayout();
        main.setLayout(bl);
        this.getContentPane().add(main);
        main.addContainerListener(new java.awt.event.ContainerAdapter() {
            public void componentAdded(java.awt.event.ContainerEvent ce) {
                pack();
            }
        });

        final JDialog self = this;
        final GeneralEditionPanel gep = new GeneralEditionPanel(editor, dialogOwner, om, gm, ent);
        main.add(mainscroll, BorderLayout.CENTER);
        mainscroll.getViewport().add(gep, null);
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ae) {
                gep.undo();
                self.setVisible(false);
                status = CANCELLED;
            }
        });

        JButton accept = new JButton("Accept");
        accept.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ae) {
                gep.confirmActions();
                System.out.println("Changes applied " + ent);
                self.setVisible(false);
                status = ACCEPTED;

            }
        });

        JPanel southButtons = new JPanel();
        southButtons.add(accept);
        southButtons.add(cancel);
        main.add(southButtons, BorderLayout.SOUTH);
        // Enter in the id (or another one-line field) accepts
        gep.acceptOnEnter(accept);
        // the first field (the id) gets the focus, with its text selected, when it is shown
        gep.focusFirstFieldWhenShown(this);
        setLocation(dialogOwner.getLocation().x + getSize().width / 2, dialogOwner.getLocation().y +  getSize().height / 2);

    }

    public void pack() {
        super.pack();
        final JDialog jd = this;
        this.setSize(this.getSize().width + 30, 300);

    }


    public int getStatus() {
        return status;
    }
}