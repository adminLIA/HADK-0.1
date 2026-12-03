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

package ingenias.editor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class CellHelpWindow extends javax.swing.JFrame implements java.io.Serializable {
    private Box box1;
    private JPanel jPanel1 = new JPanel();
    private JPanel jPanel2 = new JPanel();
    private BorderLayout borderLayout1 = new BorderLayout();
    private JPanel jPanel3 = new JPanel();
    private JButton close = new JButton();
    private JLabel jLabel1 = new JLabel();
    private JLabel jLabel2 = new JLabel();
    private BorderLayout borderLayout2 = new BorderLayout();
    private BorderLayout borderLayout3 = new BorderLayout();
    private JScrollPane scp1 = new JScrollPane();
    JTextPane description = new JTextPane();
    JScrollPane scp2 = new JScrollPane();
    JTextPane recom = new JTextPane();

    public CellHelpWindow() {
        try {
            jbInit();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
    private void jbInit() throws Exception {
        box1 = Box.createVerticalBox();
        this.getContentPane().setLayout(borderLayout1);
        close.setText("Close");
        close.addActionListener(new CellHelpWindow_close_actionAdapter(this));
        jLabel1.setText("Recommendation");
        jLabel2.setText("Description");
        jPanel1.setLayout(borderLayout2);
        jPanel2.setLayout(borderLayout3);
        description.setText("jTextPane1");
        description.setContentType("text/html");
        scp1.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scp1.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scp1.setToolTipText("");
        recom.setText("");
        recom.setContentType("text/html");
        this.getContentPane().add(box1, BorderLayout.CENTER);
        box1.add(jPanel1, null);
        box1.add(jPanel2, null);
        this.getContentPane().add(jPanel3,  BorderLayout.SOUTH);
        jPanel3.add(close, null);
        jPanel2.add(jLabel1,  BorderLayout.NORTH);
        jPanel2.add(scp2, BorderLayout.CENTER);
        scp2.getViewport().add(recom, null);
        jPanel2.add(scp2,  BorderLayout.CENTER);
        jPanel1.add(jLabel2, BorderLayout.NORTH);
        jPanel1.add(scp1,  BorderLayout.CENTER);
        scp1.getViewport().add(description, null);

    }

    public void setDescription(String desc) {
        this.description.setText(desc);
        this.description.setCaretPosition(0);

        /*    scp1.getVerticalScrollBar().setValueIsAdjusting(true);
            scp1.getVerticalScrollBar().setValue(0);
            scp1.getViewport().toViewCoordinates(new Point(0,0));*/

    }

    public void setRec(String rec) {
        this.recom.setText(rec);
        this.recom.setCaretPosition(0);
        /*    scp2.getViewport().toViewCoordinates(new Point(0,0));
            scp2.getVerticalScrollBar().setValueIsAdjusting(true);
            this.scp2.getVerticalScrollBar().setValue(0);*/
    }

    void close_actionPerformed(ActionEvent e) {
        this.setVisible(false);

    }


}

class CellHelpWindow_close_actionAdapter implements java.awt.event.ActionListener, java.io.Serializable  {
    CellHelpWindow adaptee;

    CellHelpWindow_close_actionAdapter(CellHelpWindow adaptee) {
        this.adaptee = adaptee;
    }
    public void actionPerformed(ActionEvent e) {
        adaptee.close_actionPerformed(e);
    }
}