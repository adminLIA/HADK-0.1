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

public class About extends JDialog  implements java.io.Serializable {
    JLabel splash = new JLabel();
    BorderLayout borderLayout1 = new BorderLayout();
    JPanel jPanel1 = new JPanel();
    JTextPane jTextPane1 = new JTextPane();
    BorderLayout borderLayout2 = new BorderLayout();
    JButton close = new JButton();

    public About() {
        super((Frame)null, "ABOUT", true);

        /* javax.swing.ImageIcon ii=new ImageIcon("images/splash.png");
         splash.setIcon(ii);*/
        try {
            jbInit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void jbInit() throws Exception {
        this.getContentPane().setLayout(borderLayout1);
        jTextPane1.setContentType("text/html");
        jTextPane1.setBackground(IDKTheme.BLUE);
        jTextPane1.setFont(new java.awt.Font("Dialog", 1, 10));
        jTextPane1.setForeground(Color.WHITE);
        jTextPane1.setBorder(BorderFactory.createEtchedBorder());
        jTextPane1.setEditable(false);
        String row = "<tr><td width=\"50%%\">%s</td><td width=\"50%%\">%s</td></tr>";
        jTextPane1.setText("<html><body style=\"color:#FFFFFF; font-weight:bold; width:375px\">" +
                           "<center><font color=\"" + toHex(IDKTheme.AMBER) + "\">IAg Development Kit</font></center><br>" +
                           "Version 1.0 (Release Arenteiro) Developed by:" +
                           "<blockquote>" +
                            "Juan Carlos Gonz&aacute;lez Moreno, Iv&aacute;n Luis (jcmoreno,ivan.luis@uvigo.gal)<br>" +
                            "Lorena Otero, Francisco J. Rodr&iacute;guez (locerdeira,franjrm@uvigo.gal)<br>" +
                            "with the help of Claude (Anthropic)" +
                           "</blockquote>" +
                           "Based on the INGENIAS Development Kit (IDK) Version 2.8 (Release Aranjuez), developed by:" +
                           "<blockquote>" +
                           "Jorge G&oacute;mez Sanz (jjgomez@sip.ucm.es), Rub&eacute;n Fuentes (ruben@sip.ucm.es)<br>" +
                           "Juan Pav&oacute;n (jpavon@sip.ucm.es)" +
                           "</blockquote>" +
                           "<p> <br> </p>" +
                           "</body></html>");
        jPanel1.setLayout(borderLayout2);
        close.setText("Close");
        close.addActionListener(new About_close_actionAdapter(this));
        this.getContentPane().add(splash, BorderLayout.CENTER);
        this.getContentPane().add(jPanel1,  BorderLayout.SOUTH);
        jPanel1.add(jTextPane1, BorderLayout.CENTER);
        jPanel1.add(close, BorderLayout.SOUTH);
        this.setResizable(false);
    }

    private static String toHex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    void close_actionPerformed(ActionEvent e) {
        this.setVisible(false);
    }
}

class About_close_actionAdapter implements java.awt.event.ActionListener,  java.io.Serializable  {
    About adaptee;

    About_close_actionAdapter(About adaptee) {
        this.adaptee = adaptee;
    }
    public void actionPerformed(ActionEvent e) {
        adaptee.close_actionPerformed(e);
    }
}
