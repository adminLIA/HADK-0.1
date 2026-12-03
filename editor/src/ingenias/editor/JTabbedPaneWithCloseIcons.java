package ingenias.editor;

// From Mr_Silly user. He can be found at http://forum.java.sun.com/profile.jsp?user=157799

import ingenias.editor.entities.Agent;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.net.MalformedURLException;
import java.net.URL;

import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;

public class JTabbedPaneWithCloseIcons extends JTabbedPane {

    public JTabbedPaneWithCloseIcons() {
        super();
//   addMouseListener(this);
//   this.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        // one row of tabs that scrolls, with a button listing the hidden ones
        if (IDKTheme.isModern())
            setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
    }

    public void addConventionalTab(Component component, String title) {
        super.addTab(title, component);
    }

    public void addTab(String title, Component component) {
        this.addTab(title, null, component);
        //  super.addTab(title,component);
        //this.setTabComponentAt(this.getTabCount()-1, new ButtonTabComponent((JTabbedPane)this,null));
    }

    public void addTab(String title, Icon icon, Component component) {
        super.addTab(title, component);
        this.setTabComponentAt(this.getTabCount() - 1, new ButtonTabComponent((JTabbedPane)this, icon));
    }

    protected static ImageIcon createImageIcon(String path) {
        java.net.URL imgURL = null;
        try {
            imgURL = new java.io.File(path).toURI().toURL();
        } catch (MalformedURLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        if (imgURL != null) {
            return new ImageIcon(imgURL);
        } else {
            System.err.println("Couldn't find file: " + path);
            return null;
        }
    }

    /*


      public void addTab(String title, Component component, Icon extraIcon) {
        super.addTab(title, new CloseTabIcon(extraIcon), component);
      }



      public void mouseClicked(MouseEvent e) {
        int tabNumber=getUI().tabForCoordinate(this, e.getX(), e.getY());
        if (tabNumber < 0) return;

        if (e.isPopupTrigger()){
          javax.swing.JPopupMenu jm=new JPopupMenu("hola");
          jm.setLocation(e.getPoint());
          jm.setVisible(true);

        } else {
            if ((CloseTabIcon) getIconAt(tabNumber)!=null){
          Rectangle rect = ( (CloseTabIcon) getIconAt(tabNumber)).getBounds();
          if (rect.contains(e.getX(), e.getY())) {
            //the tab is being closed
            this.removeTabAt(tabNumber);
          }
            }
        }

      }

      public void mouseEntered(MouseEvent e) {}
      public void mouseExited(MouseEvent e) {}
      public void mousePressed(MouseEvent e) {}
      public void mouseReleased(MouseEvent e) {}
    }


    class CloseTabIcon implements Icon {
      private int x_pos;
      private int y_pos;
      private int width;
      private int height;
      private Icon fileIcon;

      public CloseTabIcon(Icon fileIcon) {
        this.fileIcon=fileIcon;
        width=16;
        height=16;
      }

      public void paintIcon(Component c, Graphics g, int x, int y) {
        this.x_pos=x;
        this.y_pos=y;

        Color col=g.getColor();

        g.setColor(Color.black);
        int y_p=y+2;
        g.drawLine(x+1, y_p, x+12, y_p);
        g.drawLine(x+1, y_p+13, x+12, y_p+13);
        g.drawLine(x, y_p+1, x, y_p+12);
        g.drawLine(x+13, y_p+1, x+13, y_p+12);
        g.drawLine(x+3, y_p+3, x+10, y_p+10);
        g.drawLine(x+3, y_p+4, x+9, y_p+10);
        g.drawLine(x+4, y_p+3, x+10, y_p+9);
        g.drawLine(x+10, y_p+3, x+3, y_p+10);
        g.drawLine(x+10, y_p+4, x+4, y_p+10);
        g.drawLine(x+9, y_p+3, x+3, y_p+9);
        g.setColor(col);
        if (fileIcon != null) {
          fileIcon.paintIcon(c, g, x+width, y_p);
        }
      }

      public int getIconWidth() {
        return width + (fileIcon != null? fileIcon.getIconWidth() : 0);
      }

      public int getIconHeight() {
        return height;
      }

      public Rectangle getBounds() {
        return new Rectangle(x_pos, y_pos, width, height);
      }*/

}