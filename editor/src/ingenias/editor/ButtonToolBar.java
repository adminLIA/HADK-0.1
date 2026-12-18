/**
 *
 */
package ingenias.editor;

import ingenias.editor.widget.LineIcon;

import ingenias.editor.entities.Entity;
import ingenias.editor.events.*;
import ingenias.generator.browser.Browser;

import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToolBar;

import org.jgraph.JGraph;
import org.jgraph.graph.DefaultGraphCell;

public class ButtonToolBar extends JToolBar {
    /**
     *
     */
    private final Editor editor;
    JComboBox jc = new JComboBox(new Object[] {"automatic", "manual"});
    {
        // its values are kept in English (the code compares them); it shows them in the language of the tool
        jc.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList list, Object value, int index,
                    boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list, value instanceof String
                        ? ingenias.editor.i18n.Translator.tr((String) value) : value, index, selected, focus);
            }
        });
        // the width of the longest value in the language of the tool
        Runnable width = () -> {
            String a = ingenias.editor.i18n.Translator.tr("automatic"), m = ingenias.editor.i18n.Translator.tr("manual");
            jc.setPrototypeDisplayValue(a.length() >= m.length() ? a : m);
            jc.revalidate();
        };
        width.run();
        ingenias.editor.i18n.Language.addListener(width);
    }
    // Actions which Change State
    /**
     *  Description of the Field
     */
    protected Action undo, redo, remove, group, ungroup, tofront, toback,
              cut;
    protected EventRedirector copy;
    protected EventRedirectorPaste paste;
    private GraphManager gm;
    protected ObjectManager om;

    /** The outline icon with the modern look, the old image with the classic one. */
    private static Icon icon(String image, LineIcon modern) {
        return IDKTheme.isModern() ? modern : EntityIcons.forImage(image);
    }

    public ButtonToolBar(Editor editor, final GraphManager gm, final ObjectManager om) {
        this.editor = editor;
        this.setFloatable(false);
        this.gm = gm;
        this.om = om;
        JButton jb = null;
        // Toggle Connect Mode
        /*      Image img_connecton = ImageLoader.getImage("images/connecton.png");
         if (graph!=null)
         graph.setPortsVisible(true);
         ImageIcon connectIcon = new ImageIcon(img_connecton);
         jb=new JButton(
         new AbstractAction("", connectIcon) {
         public void actionPerformed(ActionEvent e) {
         if (graph!=null){
         graph.setPortsVisible(!graph.isPortsVisible());
         Image img_connect;
         if (graph.isPortsVisible()) {
         img_connect = ImageLoader.getImage("images/connecton.png");
         }
         else {
         img_connect = ImageLoader.getImage("images/connectoff.png");
         }
         ImageIcon connectIcon = new ImageIcon(img_connect);
         putValue(SMALL_ICON, connectIcon);
         }
         }
         });
         jb.setToolTipText("View connection ports");
         toolbar.add(jb);*/

        // Automatic layout

        JPanel jp = new JPanel();
        jp.setAlignmentX(JPanel.LEFT_ALIGNMENT);
        jp.add(new JLabel("Relationship Layout"));
        jp.add(jc);

        this.add(jp);

        this.addSeparator();
        JButton resize = new JButton(icon("images/arrow_inout.png", LineIcon.RESIZE));
        resize.setToolTipText("Resize");

        resize.addActionListener(new ActionListener() {

            public void actionPerformed(ActionEvent arg0) {
                if (ButtonToolBar.this.editor.getGraph() != null) {
                    new ingenias.editor.actions.ResizeCurrentDiagramAction(ButtonToolBar.this.editor).resizeCurrentDiagram(arg0);

                }

            }

        });
        this.add(resize);

        // Undo
        this.addSeparator();
        this.undo =
        new AbstractAction("", icon("images/undo.png", LineIcon.UNDO)) {

            public void actionPerformed(ActionEvent e) {
                ButtonToolBar.this.editor.undo();
            }
        };
        this.undo.setEnabled(false);
        jb = new JButton(this.undo);
        jb.setToolTipText("Undo an action");
        this.add(jb);
        // Redo
        redo =
        new AbstractAction("", icon("images/redo.png", LineIcon.REDO)) {

            public void actionPerformed(ActionEvent e) {
                if (ButtonToolBar.this.editor.getGraph() != null) {
                    ButtonToolBar.this.editor.redo();
                }
            }
        };
        redo.setEnabled(false);
        jb = new JButton(redo);
        jb.setToolTipText("Redo last action");
        this.add(jb);

        //
        // Edit Block
        //
        this.addSeparator();
        Action action;
        Image img;

        JGraph jg = new JGraph(); // fake graph to extract initial action handlers
        // Copy
        action = jg.getTransferHandler().getCopyAction();
        action.putValue(Action.SMALL_ICON, icon("images/page_copy.png", LineIcon.COPY));
        copy = new EventRedirector(this.editor, action, icon("images/page_copy.png", LineIcon.COPY));
        copy.putValue(Action.SHORT_DESCRIPTION, "Copy");
        this.add(copy);

        // Paste
        action = jg.getTransferHandler().getPasteAction();
        action.putValue(Action.SMALL_ICON, icon("images/page_paste.png", LineIcon.PASTE));
        paste = new EventRedirectorPaste(this.editor, action, icon("images/page_paste.png", LineIcon.PASTE));
        paste.putValue(Action.SHORT_DESCRIPTION, "Paste");
        this.add(paste);

        // Cut
        action = jg.getTransferHandler().getCopyAction(); // cut is simulated
        // with a copy and a delete when paste was performed.
        // it was required this solution to prevent deleting from
        // the ingenias model elements appearing only once.
        /* img = ImageLoader.getImage("images/cut.png");
             action.putValue(Action.SMALL_ICON, new ImageIcon(img));
             cut = new EventRedirectorCut(Editor.this,action);
             this.add(cut);*/

        // Remove
        remove =
        new AbstractAction("", icon("images/bin.png", LineIcon.DELETE)) {

            public void actionPerformed(ActionEvent e) {
                if (ButtonToolBar.this.editor.getGraph() != null) {
                    if (!ButtonToolBar.this.editor.getGraph().isSelectionEmpty()) {
                        Object[] cells =
                            ButtonToolBar.this.editor.getGraph().getSelectionCells();
                        Vector<Object> cellsToRemove = new Vector<Object>();
                        for (Object cell : cells) {
                            if (cell instanceof DefaultGraphCell) {
                                Entity ent = (Entity)((DefaultGraphCell)cell).getUserObject();
                                int rep = gm.repeatedInstanceInModels(ent.getId());
                                if (rep == 1) {
                                    int res = JOptionPane.showConfirmDialog(ButtonToolBar.this.editor.getGraph(),
                                                                            "Element " + ent.getId() +
                                                                            " of type " + ent.getType() + " is no longer used in other diagrams." +
                                                                            " Do you want to remove it from the objects database (y/n)?",
                                                                            "Remove?",
                                                                            JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
                                    if (res == JOptionPane.OK_OPTION) {
                                        om.removeEntity(ent);
                                        om.reload();
                                    }
                                    cellsToRemove.add(cell);

                                } else {
                                    cellsToRemove.add(cell);
                                }
                            } else {
                                cellsToRemove.add(cell);
                            }

                        }
                        //cells = ButtonToolBar.this.editor.graph.getDescendants(cells);
                        ButtonToolBar.this.editor.getGraph().getGraphLayoutCache().remove(cellsToRemove.toArray(), true, true);
                    }
                }
            }
        };

        remove.putValue(Action.SHORT_DESCRIPTION, "Delete the selection");
        this.add(remove);

        // Zoom Std
        this.addSeparator();
        this.add(
        new AbstractAction("", icon("images/zoom.png", LineIcon.ZOOM_RESET)) {
            {
                putValue(SHORT_DESCRIPTION, "Actual size");
            }
            /**
             *  Description of the Method
             *
             *@param  e  Description of Parameter
             */
            public void actionPerformed(ActionEvent e) {
                if (ButtonToolBar.this.editor.getGraph() != null) {
                    ButtonToolBar.this.editor.getGraph().setScale(1.0);
                }
            }
        });
        // Zoom In
        this.add(
        new AbstractAction("", icon("images/zoom_in.png", LineIcon.ZOOM_IN)) {
            {
                putValue(SHORT_DESCRIPTION, "Zoom in");
            }

            public void actionPerformed(ActionEvent e) {
                if (ButtonToolBar.this.editor.getGraph() != null) {
                    ButtonToolBar.this.editor.getGraph().setScale(2 * ButtonToolBar.this.editor.getGraph().getScale());
                }
            }
        });
        // Zoom Out
        this.add(
        new AbstractAction("", icon("images/zoom_out.png", LineIcon.ZOOM_OUT)) {
            {
                putValue(SHORT_DESCRIPTION, "Zoom out");
            }

            public void actionPerformed(ActionEvent e) {
                if (ButtonToolBar.this.editor.getGraph() != null) {
                    ButtonToolBar.this.editor.getGraph().setScale(ButtonToolBar.this.editor.getGraph().getScale() / 2);
                }
            }
        });

        // Group
        /* toolbar.addSeparator();
         Image img_group =
         ImageLoader.getImage("images/group.png");
         ImageIcon groupIcon = new ImageIcon(img_group);
         group =
         new AbstractAction("", groupIcon) {
         public void actionPerformed(ActionEvent e) {
         if (graph != null) {
         group(graph.getSelectionCells());
         }
         }
         };
         group.setEnabled(false);
         toolbar.add(group);
         // Ungroup
          Image img_ungroup =
          ImageLoader.getImage("images/ungroup.png");
          ImageIcon ungroupIcon = new ImageIcon(img_ungroup);
          ungroup =
          new AbstractAction("", ungroupIcon) {
          public void actionPerformed(ActionEvent e) {
          if (graph != null) {
          ungroup(graph.getSelectionCells());
          }
          }
          };
          ungroup.setEnabled(false);
          toolbar.add(ungroup);
          // To Front
           toolbar.addSeparator();
           Image img_tofront =
           ImageLoader.getImage("images/tofront.png");
           ImageIcon toFrontIcon = new ImageIcon(img_tofront);
           tofront =
           new AbstractAction("", toFrontIcon) {
           public void actionPerformed(ActionEvent e) {
           if (graph != null) {
           if (!graph.isSelectionEmpty()) {
           toFront(graph.getSelectionCells());
           }
           }
           }
           };
           tofront.setEnabled(false);
           toolbar.add(tofront);
           // To Back
            Image img_toback =
            ImageLoader.getImage("images/toback.png");
            ImageIcon toBackIcon = new ImageIcon(img_toback);
            toback =
            new AbstractAction("", toBackIcon) {
            public void actionPerformed(ActionEvent e) {
            if (graph != null) {
            if (!graph.isSelectionEmpty()) {
            toBack(graph.getSelectionCells());
            }
            }
            }
            };
            toback.setEnabled(false);
            toolbar.add(toback);
         */
    }

    public void updateActions(ModelJGraph graph) {
        copy.updateAction(graph.getTransferHandler().getCopyAction(), graph);
        paste.updateAction(graph.getTransferHandler().getPasteAction(), graph);
    }

    public Action getUndo() {
        return undo;
    }

    protected void setUndo(Action undo) {
        this.undo = undo;
    }

    protected Action getCopy() {
        return copy;
    }

    protected Action getCut() {
        return cut;
    }

    protected Action getGroup() {
        return group;
    }

    public JComboBox getJc() {
        return jc;
    }

    protected Action getPaste() {
        return paste;
    }

    public Action getRedo() {
        return redo;
    }

    protected Action getRemove() {
        return remove;
    }

    protected Action getToback() {
        return toback;
    }

    protected Action getTofront() {
        return tofront;
    }

    protected Action getUngroup() {
        return ungroup;
    }

}