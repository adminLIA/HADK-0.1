/*
 *  Copyright (C) 2002 Jorge Gomez Sanz
 *  Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
 *  This file is part of INGENIAS IDE, a support tool for the INGENIAS
 *  methodology, availabe at http://grasia.fdi.ucm.es/ingenias or
 *  http://ingenias.sourceforge.net
 *  INGENIAS IDE is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 2 of the License, or
 *  (at your option) any later version.
 *  INGENIAS IDE is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *  You should have received a copy of the GNU General Public License
 *  along with INGENIAS IDE; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 */
package ingenias.editor.editiondialog;

import ingenias.editor.Editor;
import ingenias.editor.entities.Entity;
import ingenias.editor.entities.FrameFact;
import ingenias.editor.entities.ModelEntity;
import ingenias.editor.entities.NAryEdgeEntity;
import ingenias.editor.entities.RoleEntity;
import ingenias.editor.widget.CustomJTextField;
import ingenias.editor.widget.Editable;
import ingenias.editor.widget.EntityWidgetPreferences;
import ingenias.generator.browser.Browser;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.text.JTextComponent;

/**
 *  Description of the Class
 *
 * @author     developer
 * @created    15 de enero de 2004
 */
public class GeneralEditionPanel
    extends javax.swing.JPanel
    implements java.io.Serializable {
    private Vector<ActionListener> undo = new Vector<ActionListener>();
    private Vector<ActionListener> confirm = new Vector<ActionListener>();
    private Entity entity;
    private Hashtable ht;
    private Editor editor;
    private Border border1;
    private TitledBorder titledBorder1;
    private JScrollPane jScrollPane1 = new JScrollPane();
    Vector<ActionListener> actionsForUpdatingEntities = new Vector<ActionListener>();
    private Frame parentFrame = null;

    private ingenias.editor.ObjectManager om = null;
    private ingenias.editor.GraphManager gm = null;
//  private Browser browser;
    public static Image delImage;
    static {
        try {
            delImage =
                Toolkit.getDefaultToolkit().createImage("images/delete.png");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private class CloseIconTitledBorder
        extends TitledBorder {
        Point location = new Point(0, 0);
        Dimension size = new Dimension(0, 0);

        public CloseIconTitledBorder(Border b, String title) {
            super(b, title);
        }

        public Point getLocation() {
            return location;
        }

        public Dimension getSize() {
            return size;
        }

        public void paintBorder(Component comp, Graphics g, int x1, int y1, int x2,
                                int y2) {
            super.paintBorder(comp, g, x1, y1, x2, y2);
            int desp = 20;
            int orig = x2 - GeneralEditionPanel.delImage.getWidth(null) - desp;
            int fin = x2 - desp;
            g.setColor(Color.white);
            g.fillRect(orig - 2, 3,
                       GeneralEditionPanel.delImage.getWidth(null) + 1,
                       GeneralEditionPanel.delImage.getHeight(null) + 1);
            g.setColor(Color.black);
            g.drawRect(orig - 2, 3,
                       GeneralEditionPanel.delImage.getWidth(null) + 1,
                       GeneralEditionPanel.delImage.getHeight(null) + 1);
            g.drawImage(GeneralEditionPanel.delImage,
                        orig - 1, 4, null);
            location = new Point(orig - 2, 3);
            size = new Dimension(GeneralEditionPanel.delImage.getWidth(null) + 1,
                                 GeneralEditionPanel.delImage.getHeight(null) + 1);

        }

    }

    /**
     *Constructor for the GeneralEditionPanel object
     *
     * @param  ed   Description of the Parameter
     * @param  om   Description of the Parameter
     * @param  ent  Description of the Parameter
     */
    public GeneralEditionPanel(Editor ed, Frame f, ingenias.editor.ObjectManager om, ingenias.editor.GraphManager gm,
                               Entity ent) {
        super(new GridLayout(1, 1));
        this.editor = ed;
        this.om = om;
        this.gm = gm;
        this.parentFrame = f;
        if (om == null)
            throw new RuntimeException("OM is null");
        Box main = Box.createVerticalBox();
        this.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.add(main);

        // the help of the type of the element (or diagram) edited, in the corporate blue
        javax.swing.JButton help = ingenias.editor.help.MetamodelHelp.helpButton(
                                       ingenias.editor.help.MetamodelHelp.typeOf(ent));
        if (help != null) {
            JPanel row = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 4, 3));
            row.add(help);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, help.getPreferredSize().height + 6));
            main.add(row);
        }

        /*
         *  BoxLayout bl=new BoxLayout(this,BoxLayout.Y_AXIS);
         *  this.setLayout(bl);
         */
        //  this.add(Box.createRigidArea(new Dimension(0,20)));

        if (ModelEntity.class.isAssignableFrom(ent.getClass())) {
            JPanel subpanel = null;
            subpanel = this.createModelPanel((ModelEntity) ent);
            if (subpanel != null) {
                subpanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                main.add(subpanel);
            }
        } else {

            entity = ent;
            Class entc = entity.getClass();
            Field[] fs = entc.getFields();
            try {
                String[] preferredOrder = this.getPreferredOrder();
                for (int k = 0; k < preferredOrder.length - 1; k++) {

                    final Field cf = entc.getField(preferredOrder[k]);
                    // an attribute the active profile does not use (its value is kept)
                    ingenias.editor.filters.DiagramFilter profile = ingenias.editor.ProfileManager.getActiveFilter();
                    if (profile != null && profile.isHiddenAttribute(entc, cf.getName()))
                        continue;
                    try {
                        JPanel subpanel = null;
                        if (!(
                                    (RoleEntity.class.isAssignableFrom(entc) ||
                                     NAryEdgeEntity.class.isAssignableFrom(entc)) &&
                                    cf.getName().equalsIgnoreCase("id"))) {

                            if (cf.getType().isAssignableFrom("".getClass())) {
                                subpanel = this.createSimplePanel(cf, entc);
                            } else {
                                Border border1;
                                TitledBorder border;
                                border1 = BorderFactory.createLineBorder(Color.black, 2);
                                border = new TitledBorder(border1, cf.getName());
                                if (this.isOperationsOfAgentRelationship(cf)) {
                                    subpanel = this.createOperationsPanel(cf);
                                } else if (this.isEventsOfAgentRelationship(cf)) {
                                    subpanel = this.createEventsPanel(cf);
                                } else if (this.isSatisfactionBeliefs(cf)) {
                                    subpanel = this.createSatisfactionBeliefsPanel(cf);
                                } else if (!this.isCollectionType(cf)) {
                                    this.getValue(entity.getClass(), cf);
                                    subpanel = this.createSinglePanel(cf);
                                } else {
                                    subpanel = this.createCollectionPanel(cf);
                                }
                                if (subpanel != null) {
                                    subpanel.setBorder(border);
                                }
                            }
                            if (subpanel != null) {
                                subpanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                                main.add(subpanel);
                            }
                        }
                    } catch (NoSuchMethodException nsm) {
                        nsm.printStackTrace();
                    } catch (Exception nsme) {
                        nsme.printStackTrace();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            linkPlanLabel();
        }
    }

    /**
     *  Description of the Method
     *
     * @param  type  Description of the Parameter
     * @param  cf    Description of the Parameter
     * @return       Description of the Return Value
     */
    private JPanel createSubPanel(Entity ent) {

        GeneralEditionPanel gep = new GeneralEditionPanel(editor, parentFrame, om, gm, (Entity) ent);

        gep.setAlignmentX(Component.LEFT_ALIGNMENT);
        return gep;
    }

    /**
     *  Description of the Method
     *
     * @param  entType  Description of the Parameter
     * @return          Description of the Return Value
     */
    private Entity createEntity(Class entType) {

        try {
            Class[] conscf = {
                String.class
            };
            int index = entType.getName().lastIndexOf(".");
            String type = entType.getName().substring(index + 1,
                          entType.getName().length());
            Object[] paracf = {
                "" + ingenias.editor.Editor.getNewId(om, gm)
            };

            String methodName = "create" +
                                type.substring(0, 1).toUpperCase() +
                                type.substring(1, type.length());
            java.lang.reflect.Method m = ingenias.editor.ObjectManager.class.
                                         getMethod(methodName, conscf);
            final Entity result = (Entity) m.invoke(om, paracf);
            this.undo.add(new ActionListener() {

                public void actionPerformed(ActionEvent e) {
                    om.removeEntity(result);
                    //System.err.println("removing "+result);

                }

            });
            return result;

        } catch (NoSuchMethodException nsme) {
            nsme.printStackTrace();
        } catch (java.lang.reflect.InvocationTargetException ite) {
            ite.printStackTrace();
        } catch (IllegalAccessException iae) {
            iae.printStackTrace();
        }

        return null;
    }

    /**
     *  Description of the Method
     *
     * @param  entType  Description of the Parameter
     * @return          Description of the Return Value
     */
    private Entity createModelEntity(Class entType) {
        Entity result = null;
        try {
            Class[] conscf = {
                String.class
            };
            Object[] paracf = {
                "" + ingenias.editor.Editor.getNewId(om, gm)
            };
            return (Entity) entType.getConstructor(conscf).newInstance(paracf);
        } catch (InstantiationException ie) {
            ie.printStackTrace();
        } catch (NoSuchMethodException nsme) {
            nsme.printStackTrace();
        } catch (java.lang.reflect.InvocationTargetException ite) {
            ite.printStackTrace();
        } catch (IllegalAccessException iae) {
            iae.printStackTrace();
        }

        return result;
    }

    /**
     *  Description of the Method
     *
     * @param  cf1                         Description of the Parameter
     * @param  entc                        Description of the Parameter
     * @return                             Description of the Return Value
     * @exception  NoSuchMethodException   Description of the Exception
     * @exception  ClassNotFoundException  Description of the Exception
     * @exception  IllegalAccessException  Description of the Exception
     * @exception  InstantiationException  Description of the Exception
     */
    private JPanel createSimplePanel(Field cf1, Class entc) throws
        NoSuchMethodException,
        ClassNotFoundException, IllegalAccessException, InstantiationException {
        final Field cf = cf1;
        JPanel np = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        JLabel jl = new JLabel(cf.getName());
        jl.setAlignmentX(Component.LEFT_ALIGNMENT);
        Object value = this.getValue(entc, cf);
        if (value == null) {
            value = "";
        }
        final ingenias.editor.widget.Editable jt = this.profileWidget(this.entity.getClass(), cf1.getName(),
            value.toString());
        if (jt instanceof ingenias.editor.widget.ScrolledTArea) {
            BoxLayout bl = new javax.swing.BoxLayout(np, javax.swing.BoxLayout.Y_AXIS);
            ((Component) jt).setSize(200, 100);
            np.setLayout(bl);
        }
        if (jt instanceof ingenias.editor.widget.ModelChoiceWidget)
            ((ingenias.editor.widget.ModelChoiceWidget) jt).setObjectManager(om);
        simpleWidgets.put(cf.getName(), jt);
        jt.setText(value.toString());
        jt.setAlignmentX(Component.LEFT_ALIGNMENT);
        np.add(jl);
        np.add((java.awt.Component) jt);
        this.add(np);
        np.setMinimumSize(new Dimension(cf.getName().length() * 10 + 30 * 10, 20));

        setValueFromTextField(jt, cf1);

        /*      jt.addFocusListener(
                new java.awt.event.FocusListener() {
                    public void focusLost(java.awt.event.FocusEvent fe) {
                        if (fe.getID() == fe.FOCUS_LOST ) {
                            JTextComponent jt = (JTextComponent) fe.getComponent();
                            setValue(jt.getText(), cf);
                        }
                    }

                    public void focusGained(java.awt.event.FocusEvent fe) {
                    }

                });
        jt.addKeyListener(
                new java.awt.event.KeyListener() {

                    public void keyReleased(java.awt.event.KeyEvent ke) {

                    }

                    public void keyPressed(java.awt.event.KeyEvent ke) {

                    }

                    public void keyTyped(java.awt.event.KeyEvent ke) {
                        if (ke.getKeyCode() == ke.VK_ENTER) {
                            JTextComponent jt = (JTextComponent) ke.getComponent();
                            setValue(jt.getText(), cf);
                        }
                    }
                });*/

        return np;
    }

    /**
     *  Description of the Method
     *
     * @param  text  Description of the Parameter
     * @return       Description of the Return Value
     */
    public String getutf16Text(String text) {
        try {
            java.io.ByteArrayOutputStream ba = new java.io.ByteArrayOutputStream();
            OutputStreamWriter osw = new OutputStreamWriter(ba, "UTF16");
            osw.write(text);
            osw.close();
            //          System.err.println(new String(ba.toByteArray()));
            return new String(ba.toByteArray());
        } catch (Exception uee) {
            uee.printStackTrace();
        }
        return "";
    }

    /**
     *  Description of the Method
     *
     * @param  me  Description of the Parameter
     * @return     Description of the Return Value
     */
    private JPanel createModelPanel(ModelEntity me) {
        final ModelEntity cent = me;
        JPanel np = new JPanel(new BorderLayout());
        np.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel top = new JPanel();
        JLabel value = null;
        if (cent.getModelID() == null) {
            value = new JLabel("NONE");
        } else {
            value = new JLabel(cent.getModelID());
        }
        final JLabel finalValue = value;
        top.add(new JLabel("Current value:"));
        top.add(value);
        JPanel middle = new JPanel(new BorderLayout());
        Vector instancesName = this.getModelInstancesNames("ingenias.editor." +
                               cent.getModelType());
        final Vector instances = gm.getInstances("ingenias.editor." + cent.getModelType());
        final javax.swing.JComboBox jcb = new javax.swing.JComboBox(instancesName);
        middle.add(jcb, BorderLayout.CENTER);
        JButton selectValue = new JButton("Select one model");
        JButton selectModel = new JButton("Show selected");
        JPanel middleButtons = new JPanel();
        middleButtons.add(selectValue);
        middleButtons.add(selectModel);
        middle.add(middleButtons, BorderLayout.SOUTH);

        selectValue.addActionListener(
        new java.awt.event.ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                int index = jcb.getSelectedIndex();
                if (index >= 0) {
                    String selected = instances.elementAt(index).toString();
                    cent.setModelID(selected);
                    finalValue.setText(selected);
                }
            }
        });
        selectModel.addActionListener(
        new java.awt.event.ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                if (cent.getModelID() != null && !cent.getModelID().equalsIgnoreCase("")) {
                    ingenias.editor.ModelJGraph mjg =
                        gm.getModel(cent.
                                    getModelID());
                    editor.changeGraph(mjg);
                    //updateButtonBars();
                }
            }
        });

        np.add(top, BorderLayout.NORTH);
        np.add(middle, BorderLayout.CENTER);
        return np;
    }

    /**
     *  Description of the Method
     *
     * @param  cf                             Description of the Parameter
     * @return                                Description of the Return Value
     * @exception  NoSuchMethodException      Description of the Exception
     * @exception  InvocationTargetException  Description of the Exception
     * @exception  IllegalAccessException     Description of the Exception
     * @exception  InstantiationException     Description of the Exception
     */
    private JPanel createModelPanel(Field cf) throws NoSuchMethodException,
        InvocationTargetException, IllegalAccessException, InstantiationException {
        ModelEntity cent1 = (ModelEntity)this.getValue(this.entity.getClass(), cf);
        if (cent1 == null) {
            Class[] paramt = {
                String.class
            };
            Object[] objects = {
                "" + ingenias.editor.Editor.getNewId(om, gm)
            };
            cent1 = (ModelEntity) cf.getType().getConstructor(paramt).newInstance(
                        objects);
            this.setValue(cent1, cf);
        }

        final ModelEntity cent = cent1;

        JPanel np = new JPanel(new BorderLayout());
        np.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel top = new JPanel();
        JLabel value = null;
        if (cent.getModelID() == null) {
            value = new JLabel("NONE");
        } else {
            value = new JLabel(cent.getModelID());
        }
        final JLabel finalValue = value;
        top.add(new JLabel("Current value:"));
        top.add(value);
        JPanel middle = new JPanel(new BorderLayout());
        Vector instancesName = this.getModelInstancesNames("ingenias.editor." +
                               cent.getModelType());
        final Vector instances = gm.getInstances("ingenias.editor." + cent.getModelType());
        final javax.swing.JComboBox jcb = new javax.swing.JComboBox(instancesName);
        middle.add(jcb, BorderLayout.CENTER);
        JButton selectValue = new JButton("Select one model");
        JButton selectModel = new JButton("Show selected");
        JPanel middleButtons = new JPanel();
        middleButtons.add(selectValue);
        middleButtons.add(selectModel);
        middle.add(middleButtons, BorderLayout.SOUTH);

        selectValue.addActionListener(
        new java.awt.event.ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                int index = jcb.getSelectedIndex();
                if (index >= 0) {
                    String selected = instances.elementAt(index).toString();
                    cent.setModelID(selected);
                    finalValue.setText(selected);
                }
            }
        });
        selectModel.addActionListener(
        new java.awt.event.ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                if (cent.getModelID() != null && !cent.getModelID().equalsIgnoreCase("")) {
                    ingenias.editor.ModelJGraph mjg =
                        gm.getModel(cent.
                                    getModelID());
                    editor.changeGraph(mjg);
                    //   updateButtonBars();
                }
            }
        });

        np.add(top, BorderLayout.NORTH);
        np.add(middle, BorderLayout.CENTER);

        return np;
    }

    /**
     *  Gets the modelInstancesNames attribute of the GeneralEditionPanel object
     *
     * @param  type  Description of the Parameter
     * @return       The modelInstancesNames value
     */
    private Vector getModelInstancesNames(String type) {

        Vector instances = gm.getInstances(
                               type);
        Vector instanceIDS = new Vector();
        Enumeration enumeration = instances.elements();

        while (enumeration.hasMoreElements()) {
            String name = enumeration.nextElement().toString();
            instanceIDS.add(type + ":" + name);
        }

        return instanceIDS;
    }

    private void createReferencePanelToEntity(final JPanel np,
            final Entity ent, final Field field) {
        JButton open = new JButton("Edit");
        JButton delete = new JButton("Unlink");
        final JLabel jl = new JLabel(ent.toString() + ":" + ent.getType());
        JPanel jp = new JPanel();
        jp.add(jl);
        jp.add(open);
        jp.add(delete);
        final Component[] oldComponents = np.getComponents();
        delete.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent arg0) {
                int result = JOptionPane.showConfirmDialog(parentFrame, "Do you really want to Unlink?", "Unlink",
                             JOptionPane.YES_NO_OPTION,
                             JOptionPane.QUESTION_MESSAGE);
                if (result == JOptionPane.OK_OPTION) {
                    setValue(null, field);
                    np.removeAll();
                    JPanel npanel = createSelectionPanel(field);
                    np.add(npanel, BorderLayout.CENTER);
                    np.validate();
                }
            }
        });
        open.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent arg0) {
                GeneralEditionFrame ndialog = new GeneralEditionFrame(editor, om, gm, parentFrame, ent.getId() + ":" + ent.getType(), ent);
                ndialog.pack();
                ndialog.setModal(true);
                ndialog.setVisible(true);
                jl.setText(ent.toString() + ":" + ent.getType());
            }
        });
        //JPanel jp = createSubPanel(ent);
        np.removeAll();
        np.add(jp, BorderLayout.CENTER);
        np.validate();
    }

    /**
     *  Description of the Method
     *
     * @param  cf  Description of the Parameter
     * @return     Description of the Return Value
     */
    private JPanel createSelectionPanel(final Field cf) {
        final Field cf1 = cf;
        final Vector subclasses = this.getSubclasses(cf.getType());
        sortClasses(subclasses);
        final JPanel np = new JPanel(new BorderLayout());
        np.setAlignmentX(Component.LEFT_ALIGNMENT);

        final JScrollPane jsp = new JScrollPane();
        JPanel jp1 = new JPanel();
        final JList jl = new JList(subclasses);
        jp1.add(jl);
        jsp.getViewport().add(jl, null);
        JButton cnew = new JButton("Create new");
        JButton sexisting = new JButton("Select existing");
        np.add(jsp, BorderLayout.CENTER);
        final JPanel psouth = new JPanel();
        psouth.add(cnew);
        psouth.add(sexisting);
        JPanel npanel = new JPanel(new BorderLayout());
        npanel.add(jsp, BorderLayout.CENTER);
        npanel.add(psouth, BorderLayout.SOUTH);
        np.add(npanel, BorderLayout.CENTER);

        final GeneralEditionPanel self = this;

        cnew.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                if (jl.getSelectedIndex() >= 0) {
                    Class type = ((Class) subclasses.elementAt(jl.getSelectedIndex()));
                    Entity ent = createEntity(type);
                    setValue(ent, cf1);
                    createReferencePanelToEntity(np, ent, cf);
                }
            }

        });

        sexisting.addActionListener(
        new ActionListener() {
            public void actionPerformed(ActionEvent ae) {
                if (jl.getSelectedIndex() >= 0) {
                    String type = ((Class) subclasses.elementAt(jl.getSelectedIndex())).
                                  getName();
                    Vector instances = om.getInstances(type);
                    Vector instanceIDS = new Vector();
                    Enumeration enumeration = instances.elements();
                    Hashtable<String, Object> instanceIndex = new Hashtable<String, Object>();

                    while (enumeration.hasMoreElements()) {
                        Entity o = (Entity) enumeration.nextElement();
                        String etype = o.getClass().getName();
                        int index = etype.lastIndexOf(".");
                        String className = etype.substring(index + 1, etype.length());
                        instanceIDS.add(className + ":" + o.toString());
                        instanceIndex.put(className + ":" + o.toString(), o);
                    }
                    Collections.sort(instanceIDS);
                    if (instances.size() > 0) {
                        javax.swing.JComboBox options = new javax.swing.JComboBox(
                            instanceIDS);
                        int result = JOptionPane.showConfirmDialog(parentFrame, options,
                                     "Select one", JOptionPane.NO_OPTION,
                                     JOptionPane.QUESTION_MESSAGE);
                        if (result == JOptionPane.OK_OPTION &&
                                options.getSelectedIndex() >= 0) {
                            Entity ent = (Entity) instanceIndex.get(
                                             options.getSelectedItem());
                            setValue(ent, cf1);

                            createReferencePanelToEntity(np, ent, cf);

                            /*JPanel jp = new GeneralEditionPanel(editor, parentFrame, om, ent);
                            np.removeAll();
                            np.add(jp, BorderLayout.CENTER);
                            CloseIconTitledBorder border;
                            border1 = BorderFactory.createLineBorder(Color.black, 2);
                            border = new CloseIconTitledBorder(border1, cf1.getName());
                            np.setBorder(border);
                            np.validate();*/
                        }
                    } else {
                        JOptionPane.showMessageDialog(parentFrame,
                                                      "There are no instances of " + type,
                                                      "Warning",
                                                      JOptionPane.WARNING_MESSAGE);
                    }

                }
            }
        });

        return np;
    }

    /**
     *  Description of the Method
     *
     * @param  jl1  Description of the Parameter
     * @param  lm1  Description of the Parameter
     * @param  cf1  Description of the Parameter
     * @return      Description of the Return Value
     */
    private JPopupMenu createCollectionPopupmenu(JList jl1,
            javax.swing.DefaultListModel lm1,
            Field cf1) {
        JPopupMenu menu = new JPopupMenu();
        final Field cf = cf1;
        final javax.swing.DefaultListModel lm = lm1;
        final JList jl = jl1;

        // Edit
        menu.add(
        new AbstractAction("Add new element") {
            public void actionPerformed(ActionEvent e) {
                Runnable action = new Runnable() {
                    public void run() {
                        try {
                            String type = cf.getType().getName();
                            Vector instClasses = om.getValidEntitiesClasses();
                            //sortClasses(instClasses);
                            Vector classesIDS = new Vector();
                            Vector validClasses = new Vector();
                            Enumeration enumeration = instClasses.elements();
                            Hashtable<String, Object> instanceIndex = new Hashtable<String, Object>();
                            while (enumeration.hasMoreElements()) {
                                Class o = (Class) enumeration.nextElement();
                                if (getCollectionType(cf).isAssignableFrom(o)) {
                                    String etype = o.getName();
                                    int index = etype.lastIndexOf(".");
                                    String className = etype.substring(index + 1, etype.length());
                                    classesIDS.add(className);
                                    validClasses.add(o);
                                    instanceIndex.put(className, o);
                                }
                            }
                            Collections.sort(classesIDS);

                            if (classesIDS.size() > 0) {
                                javax.swing.JComboBox options = new javax.swing.JComboBox(
                                    classesIDS);
                                int result = JOptionPane.showConfirmDialog(parentFrame, options,
                                             "Select one", JOptionPane.NO_OPTION,
                                             JOptionPane.QUESTION_MESSAGE);
                                if (result == JOptionPane.OK_OPTION &&
                                        options.getSelectedIndex() >= 0) {
                                    Class sclass = (Class) instanceIndex.get(
                                                       options.getSelectedItem());
                                    Entity ent = null;
                                    if (ModelEntity.class.isAssignableFrom(sclass)) {
                                        ent = createModelEntity(sclass);
                                    } else {
                                        ent = createEntity(sclass);
                                    }

                                    GeneralEditionFrame gef = new GeneralEditionFrame(editor, om, gm, parentFrame,
                                        "Editing", ent);
                                    gef.pack();
                                    gef.setVisible(true);
                                    final Entity ent1 = ent;
                                    switch (gef.getStatus()) {
                                        case GeneralEditionFrame.ACCEPTED:
                                            addValue(ent, cf);
                                            SwingUtilities.invokeLater(new Runnable() {
                                                public void run() {
                                                    lm.addElement(ent1);
                                                    refreshList(jl);
                                                    System.out.println("Refreshed with " + ent1.toString());

                                                }
                                            });

                                            break;
                                        case GeneralEditionFrame.CANCELLED:
                                            break;

                                    }

                                }
                            } else {
                                JOptionPane.showMessageDialog(parentFrame,
                                                              "There are no valid classes assignable to " + type, "Warning",
                                                              JOptionPane.WARNING_MESSAGE);
                            }

                        } catch (Exception e1) {
                            e1.printStackTrace();
                        }
                    }
                };
                SwingUtilities.invokeLater(action);
                //new Thread(action).start();

            }
        });
        menu.add(
        new AbstractAction("Add existing element") {
            public void actionPerformed(ActionEvent e) {
                Runnable action = new Runnable() {
                    public void run() {
                        try {
                            String type = getCollectionType(cf).getName();
                            Vector instances = om.getInstances(type);
                            Vector instanceIDS = new Vector();
                            Enumeration enumeration = instances.elements();
                            Hashtable<String, Object> instanceIndex = new Hashtable<String, Object>();
                            while (enumeration.hasMoreElements()) {
                                Entity o = (Entity) enumeration.nextElement();
                                String etype = o.getClass().getName();
                                int index = etype.lastIndexOf(".");
                                String className = etype.substring(index + 1, etype.length());
                                instanceIDS.add(className + ":" + o.toString());
                                instanceIndex.put(className + ":" + o.toString(), o);
                            }

                            Collections.sort(instanceIDS);

                            if (instances.size() > 0) {
                                javax.swing.JComboBox options = new javax.swing.JComboBox(
                                    instanceIDS);
                                int result = JOptionPane.showConfirmDialog(parentFrame, options,
                                             "Select one", JOptionPane.NO_OPTION,
                                             JOptionPane.QUESTION_MESSAGE);
                                if (result == JOptionPane.OK_OPTION &&
                                        options.getSelectedIndex() >= 0) {
                                    Entity ent = (Entity) instanceIndex.get(
                                                     options.getSelectedItem());
                                    addValue(ent, cf);
                                    final Entity ent1 = ent;
                                    SwingUtilities.invokeLater(new Runnable() {
                                        public void run() {
                                            lm.addElement(ent1);
                                            System.out.println("Refreshed with " + ent1.toString());
                                        }
                                    });
                                    refreshList(jl);

                                }
                            } else {
                                JOptionPane.showMessageDialog(parentFrame,
                                                              "There are no instances of " + type,
                                                              "Warning",
                                                              JOptionPane.WARNING_MESSAGE);
                            }

                        } catch (Exception e1) {
                            e1.printStackTrace();
                        }
                    }
                };
                new Thread(action).start();

            }
        });

        menu.add(
        new AbstractAction("Remove selected element") {
            public void actionPerformed(ActionEvent e) {
                Runnable action = new Runnable() {
                    public void run() {
                        Object[] selectedValues = jl.getSelectedValuesList().toArray();

                        for (Object objectToDelete : selectedValues) {

                            try {
                                Class type = getCollectionType(cf);
                                Enumeration enumeration = getCollection(cf);
                                boolean found = false;
                                while (enumeration.hasMoreElements() && !found) {
                                    final Object currentObject = enumeration.nextElement();
                                    if (currentObject.equals(objectToDelete)) {
                                        SwingUtilities.invokeLater(new Runnable() {
                                            public void run() {
                                                lm.removeElement(currentObject);
                                            }
                                        });
                                        if (type.equals(java.lang.String.class)) {
                                            removeValue(currentObject.toString(), cf);
                                        } else {
                                            ingenias.editor.entities.Entity en = (ingenias.editor.entities.
                                                                                  Entity) currentObject;
                                            removeValue(en.getId(), cf);
                                            refreshList(jl);

                                        }
                                    }

                                }

                            } catch (Exception e1) {
                                e1.printStackTrace();
                            }

                        }

                    }

                };
                new Thread(action).start();

            }
        }
        );

        menu.add(
        new AbstractAction("Open selected element") {
            public void actionPerformed(ActionEvent e) {
                Runnable action = new Runnable() {
                    public void run() {
                        int index = jl.getSelectedIndex();
                        if (index > -1) {
                            Entity ent = (Entity) lm.get(index);
                            //                                  System.err.println(ent.getClass());
                            JDialog jf = new GeneralEditionFrame(editor, om, gm, parentFrame, "Edition", ent);
                            jf.pack();
                            jf.setVisible(true);
                        }
                    }
                };
                new Thread(action).start();
            }
        }
        );

        return menu;
    }

    private void refreshList(final JList jl) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                for (int k = 0; k < jl.getModel().getSize(); k++)
                    System.err.println(k + ":" + jl.getModel().getElementAt(k));
                jl.invalidate();
                jl.repaint();
                parentFrame.repaint();
            }
        });
    }

    protected static void sortClasses(Vector instClasses) {
        for (int k = 0; k < instClasses.size(); k++) {
            Class a = (Class)instClasses.elementAt(k);
            for (int j = k; j < instClasses.size(); j++) {
                Class b = (Class)instClasses.elementAt(j);
                if (a.getName().compareTo(b.getName()) > 0) {
                    instClasses.setElementAt(b, k);
                    instClasses.setElementAt(a, j);
                    a = b;
                }
            }
        }

    }

    protected void sort(Vector instances) {

        Collections.sort(instances);

    }

    /**
     *  Description of the Method
     *
     * @param  cf                         Description of the Parameter
     * @return                            Description of the Return Value
     * @exception  NoSuchMethodException  Description of the Exception
     */
    private JPanel createCollectionPanel(final Field cf) throws NoSuchMethodException {
        JPanel main = new JPanel(new GridLayout());
        main.setAlignmentX(Component.LEFT_ALIGNMENT);
        JScrollPane collection = new JScrollPane();
        collection.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        collection.setAlignmentX(Component.LEFT_ALIGNMENT);
        main.add(collection, null);
        collection.setAlignmentX(Component.LEFT_ALIGNMENT);
        final javax.swing.DefaultListModel dlm = new javax.swing.DefaultListModel();
        Enumeration enumeration = this.getCollection(cf);
        while (enumeration.hasMoreElements()) {
            dlm.addElement(enumeration.nextElement());
        }
        final JList jl = new JList(dlm);
        jl.setName("valueList" + cf.getName());
        jl.setAutoscrolls(true);
        jl.setAlignmentX(Component.LEFT_ALIGNMENT);
        //      jl.setPreferredSize(new Dimension(300, 100));
        //      main.add(jl,null);
        collection.getViewport().add(jl, null);
        collection.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        final Field cf1 = cf;
        jl.addMouseListener(
        new java.awt.event.MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    JPopupMenu menu = createCollectionPopupmenu(jl, dlm, cf1);
                    menu.setName("listMenu" + cf.getName());
                    menu.show(e.getComponent(), e.getX(), e.getY());
                }
            }
        });
        return main;
    }

    /**
     *  Description of the Method
     *
     * @param  cf                             Description of the Parameter
     * @return                                Description of the Return Value
     * @exception  NoSuchMethodException      Description of the Exception
     * @exception  InstantiationException     Description of the Exception
     * @exception  IllegalAccessException     Description of the Exception
     * @exception  InvocationTargetException  Description of the Exception
     */
    private JPanel createSinglePanel(Field cf) throws NoSuchMethodException,
        InstantiationException, IllegalAccessException, InvocationTargetException {
        JPanel subpanel = null;
        if (ingenias.editor.entities.ModelEntity.class.isAssignableFrom(cf.getType())) {
            subpanel = this.createModelPanel(cf);

            this.add(subpanel);
        } else if (ingenias.editor.entities.Entity.class.isAssignableFrom(cf.getType())) {
            if (this.getValue(this.entity.getClass(), cf) == null) {
                // select an existing one
                subpanel = this.createSelectionPanel(cf);
                // create a new one
            } else {
                Entity subentity = (Entity)this.getValue(this.entity.getClass(), cf);
                subpanel = new JPanel(new BorderLayout());
                if (subentity != null) {
                    createReferencePanelToEntity(subpanel, subentity, cf);
                } else {
                    JPanel npanel = new GeneralEditionPanel(editor, parentFrame, om, gm,
                                                            (Entity)this.getValue(this.entity.
                                                                getClass(), cf));
                    subpanel.add(npanel, BorderLayout.CENTER);
                }
            }
        }
        return subpanel;
    }

    /**
     *  Description of the Method
     *
     * @param  e           Description of the Parameter
     * @param  subclasses  Description of the Parameter
     */
    private void mouseClickedOnSelection(java.awt.event.MouseEvent e,
                                         Vector subclasses) {
        JList jl = (JList) e.getComponent();
        int index = jl.getSelectedIndex();
        if (index >= 0) {
            Class selected = (Class) subclasses.get(index);
        }
    }

    /**
     *  Gets the subclasses attribute of the GeneralEditionPanel object
     *
     * @param  c  Description of the Parameter
     * @return    The subclasses value
     */
    private Vector getSubclasses(Class c) {
        Vector result = new Vector();
        final Vector validClasses =
            ingenias.editor.ObjectManager.getValidEntitiesClasses();
        Enumeration enumeration = validClasses.elements();
        while (enumeration.hasMoreElements()) {
            Class current = (Class) enumeration.nextElement();
            if (c.isAssignableFrom(current)) {
                result.add(current);
            }
        }
        //      Package.getPackage("ingenias.editor.entities").;
        return result;
    }

    /**
     *  Gets the value attribute of the GeneralEditionPanel object
     *
     * @param  ent                        Description of the Parameter
     * @param  cf                         Description of the Parameter
     * @return                            The value value
     * @exception  NoSuchMethodException  Description of the Exception
     */
    private Object getValue(Class ent, Field cf) throws NoSuchMethodException {
        try {
            Class params[] = {};
            Object paramVal[] = {};
            java.lang.reflect.Method m = ent.getMethod("get" +
                                         cf.getName().substring(0, 1).
                                         toUpperCase() +
                                         cf.getName().substring(1,
                                             cf.getName().length()), params);
            return m.invoke(entity, paramVal);
        } catch (NoSuchMethodException nsm) {
            throw nsm;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private void setValueFromTextField(final Editable jt, final Field cf) {
        try {

            Class params[] = {
                cf.getType()
            };

            String mname = "set" +
                           cf.getName().substring(0, 1).toUpperCase() +
                           cf.getName().substring(1, cf.getName().length());
            java.lang.reflect.Method[] mms = entity.getClass().getMethods();
            for (int k = 0; k < mms.length; k++) {
                Class[] c = mms[k].getParameterTypes();
            }

            final java.lang.reflect.Method m = entity.getClass().getMethod(mname, params);

            final java.lang.reflect.Method undo = m;
            final Object oldvalue = getValue(entity.getClass(), cf);
            this.confirm.add(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    try {
                        String text = jt.getText();
                        if (jt instanceof javax.swing.JTextField)
                            text = oneLine(text);
                        boolean isId = cf.getName().equalsIgnoreCase("id");
                        if (isId && text.isEmpty()) {
                            JOptionPane.showMessageDialog(parentFrame,
                                                          "The id cannot be empty. The id is not changed.", "Error", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        Vector<Entity> objectsWithSameID = om.findUserObject(text);
                        if (
                            (isId &&
                             (objectsWithSameID.size() == 0 ||
                              (objectsWithSameID.size() == 1
                               &&  objectsWithSameID.contains(entity))))
                            || !isId) {
                            m.invoke(entity, new Object[] {text});

                            System.out.println("setting value " + text + " to field " + cf.getName() + " from setValueFromTextField");
                        } else {
                            JOptionPane.showMessageDialog(parentFrame,
                                                          "There is another entity with that ID. Operation cancelled.", "Error", JOptionPane.WARNING_MESSAGE);
                        }
                        //System.err.println("setting old value "+getValue(entity.getClass(),cf));
                    } catch (IllegalArgumentException e1) {
                        // TODO Auto-generated catch block
                        e1.printStackTrace();
                    } catch (IllegalAccessException e1) {} catch (InvocationTargetException e2) {
                        // TODO Auto-generated catch block
                        e2.printStackTrace();
                    } ;
                }
            });

        } catch (Exception iae) {
            iae.printStackTrace();
        }
    }

    /**
     *  Sets the value attribute of the GeneralEditionPanel object
     *
     * @param  value  The new value value
     * @param  cf     The new value value
     */
    private void setValue(final Object value, final Field cf) {
        try {

            Class params[] = {
                cf.getType()
            };
            final Object paramVal[] = {
                value
            };
            String mname = "set" +
                           cf.getName().substring(0, 1).toUpperCase() +
                           cf.getName().substring(1, cf.getName().length());
            java.lang.reflect.Method[] mms = entity.getClass().getMethods();
            for (int k = 0; k < mms.length; k++) {
                Class[] c = mms[k].getParameterTypes();
            }

            final java.lang.reflect.Method m = entity.getClass().getMethod(mname, params);

            final java.lang.reflect.Method undo = m;
            final Object oldvalue = getValue(entity.getClass(), cf);

            if (!value.equals(oldvalue)) {
                if ((cf.getName().equalsIgnoreCase("id") &&
                        this.om.findUserObject(value.toString()).size() == 0)
                        || !cf.getName().equalsIgnoreCase("id")) {
                    this.confirm.add(new ActionListener() {
                        public void actionPerformed(ActionEvent e) {
                            try {
                                m.invoke(entity, paramVal);
                                System.out.println("setting value " + value + " to field " + cf.getName() + " from setValue");
                                //System.err.println("setting old value "+getValue(entity.getClass(),cf));
                            } catch (IllegalArgumentException e1) {
                                // TODO Auto-generated catch block
                                e1.printStackTrace();
                            } catch (IllegalAccessException e1) {} catch (InvocationTargetException e2) {
                                // TODO Auto-generated catch block
                                e2.printStackTrace();
                            } ;
                        }
                    });

                    this.undo.add(new ActionListener() {
                        public void actionPerformed(ActionEvent e) {
                            try {
                                if (!value.equals(oldvalue))
                                    undo.invoke(entity, new Object[] {oldvalue});
                                //System.err.println("setting old value "+getValue(entity.getClass(),cf));
                            } catch (IllegalArgumentException e1) {
                                e1.printStackTrace();
                            } catch (IllegalAccessException e1) {
                                e1.printStackTrace();
                            } catch (InvocationTargetException e1) {
                                e1.printStackTrace();
                            }
                        }
                    });
                } else {
                    JOptionPane.showMessageDialog(parentFrame,
                                                  "There is another entity with that ID. Operation cancelled.", "Error", JOptionPane.WARNING_MESSAGE);
                }
            }

        } catch (Exception iae) {
            iae.printStackTrace();
        }
    }

    /**
     *  Adds a feature to the Value attribute of the GeneralEditionPanel object
     *
     * @param  value  The feature to be added to the Value attribute
     * @param  cf     The feature to be added to the Value attribute
     */
    private void addValue(final Object value, Field cf) {
        try {

            final Object paramVal[] = {
                value
            };
            String mname = "add" +
                           cf.getName().substring(0, 1).toUpperCase() +
                           cf.getName().substring(1, cf.getName().length());
            String mnameremove = "remove" +
                                 cf.getName().substring(0, 1).toUpperCase() +
                                 cf.getName().substring(1, cf.getName().length()) + "Element";
            /*
             *  java.lang.reflect.Method[] mms = entity.getClass().getMethods();
             *  for (int k = 0; k < mms.length; k++) {
             *  Class[] c = mms[k].getParameterTypes();
             *  }
             */
            java.lang.reflect.Method m = null;
            java.lang.reflect.Method rev = null;
            Class vclass = value.getClass();
            Class params[] = null;
            while (m == null && !vclass.equals(Object.class)) {
                try {
                    params = new Class[] {vclass};
                    m = this.entity.getClass().getMethod(mname,
                                                         params);
                    rev = this.entity.getClass().getMethod(mnameremove,
                                                           new Class[] {String.class});
                } catch (NoSuchMethodException nsme) {
                    vclass = vclass.getSuperclass();
                }
            }

            final java.lang.reflect.Method fm = m;

            this.confirm.add(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    try {
                        fm.invoke(entity, paramVal);
                    } catch (IllegalArgumentException e1) {
                        e1.printStackTrace();
                    } catch (IllegalAccessException e1) {
                        e1.printStackTrace();
                    } catch (InvocationTargetException e1) {
                        e1.printStackTrace();
                    }
                }
            });

            final java.lang.reflect.Method undo = rev;
            this.undo.add(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    try {
                        if (value instanceof Entity)
                            undo.invoke(entity, new Object[] {((Entity)value).getId()});
                        else
                            undo.invoke(entity, new Object[] {value.toString()});
                        //System.err.println("undoing adding "+value);
                    } catch (IllegalArgumentException e1) {
                        // TODO Auto-generated catch block
                        e1.printStackTrace();
                    } catch (IllegalAccessException e1) {
                        // TODO Auto-generated catch block
                        e1.printStackTrace();
                    } catch (InvocationTargetException e1) {
                        // TODO Auto-generated catch block
                        e1.printStackTrace();
                    }
                }
            });

        } catch (Exception iae) {
            iae.printStackTrace();
        }
    }

    /**
     *  Description of the Method
     *
     * @param  id  Description of the Parameter
     * @param  cf  Description of the Parameter
     */
    private void removeValue(final String id, Field cf) {
        try {

            Class params[] = {
                "".getClass()
            };
            final Object paramVal[] = {
                id
            };
            String mname = "remove" +
                           cf.getName().substring(0, 1).toUpperCase() +
                           cf.getName().substring(1, cf.getName().length()) + "Element";
            FrameFact e;

            /*
             *  java.lang.reflect.Method[] mms = entity.getClass().getMethods();
             *  for (int k = 0; k < mms.length; k++) {
             *  Class[] c = mms[k].getParameterTypes();
             *  }
             */
            final java.lang.reflect.Method m = this.entity.getClass().getMethod(mname,
                                               params);

            this.confirm.add(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    try {
                        m.invoke(entity, paramVal);
                        //System.err.println("removing "+id);
                    } catch (IllegalArgumentException e1) {
                        e1.printStackTrace();
                    } catch (IllegalAccessException e1) {
                        e1.printStackTrace();
                    } catch (InvocationTargetException e1) {
                        e1.printStackTrace();
                    }
                }
            });

            // No need of undo here, since the undo consists in leaving it as it is now and not executing the remove action

        } catch (Exception iae) {
            iae.printStackTrace();
        }
    }

    /**
     *  Gets the collection attribute of the GeneralEditionPanel object
     *
     * @param  cf  Description of the Parameter
     * @return     The collection value
     */
    private Enumeration getCollection(Field cf) {
        try {

            Class params[] = {};
            Object paramVal[] = {};
            String mname = "get" +
                           cf.getName().substring(0, 1).toUpperCase() +
                           cf.getName().substring(1, cf.getName().length()) + "Elements";
            java.lang.reflect.Method[] mms = entity.getClass().getMethods();

            java.lang.reflect.Method m = this.entity.getClass().getMethod(mname,
                                         params);

            return (Enumeration) m.invoke(entity, paramVal);
        } catch (Exception iae) {
            iae.printStackTrace();
            return null;
        }
    }

    /**
     *  Gets the collectionType attribute of the GeneralEditionPanel object
     *
     * @param  cf  Description of the Parameter
     * @return     The collectionType value
     */
    /**
     * The Operations of a relationship of an agent with an application
     * (EPerceives*): the Methods of the application it uses, chosen among them.
     */
    private boolean isOperationsOfAgentRelationship(Field cf) {
        return cf.getName().equals("Operations") && entity instanceof NAryEdgeEntity && this.isCollectionType(cf);
    }

    /**
     * The Events of a relationship of an agent with an application
     * (EPerceives*): the ApplicationEventSlots (perceptions and signals) that
     * trigger rules of the agent, several.
     */
    private boolean isEventsOfAgentRelationship(Field cf) {
        return cf.getName().equals("Events") && entity instanceof NAryEdgeEntity && this.isCollectionType(cf);
    }

    /**
     * Check boxes with the ApplicationEventSlots of the specification: the ones
     * checked are the perceptions or signals of the application that trigger
     * rules of the agent. A new one can be created; Cancel restores the ones
     * it had and removes the ones created.
     */
    private JPanel createEventsPanel(final Field cf) throws IllegalAccessException {
        final ingenias.editor.TypedVector selected = (ingenias.editor.TypedVector) cf.get(entity);
        final java.util.List<Object> original = new java.util.ArrayList<>();
        Enumeration current = selected.elements();
        while (current.hasMoreElements())
            original.add(current.nextElement());
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        String type = ((Entity) entity).getType();
        panel.add(new JLabel(type.equals("EPerceivesPolling")
                             ? "Observable properties of the application the agent perceives (triggers of its rules):"
                             : type.equals("EPerceivesNotification")
                             ? "Signals of the application the agent receives (triggers of its rules):"
                             : "Observable properties and signals of the application (triggers of rules of the agent):"));
        final JPanel boxes = new JPanel();
        boxes.setLayout(new BoxLayout(boxes, BoxLayout.Y_AXIS));
        java.util.List<ingenias.editor.entities.ApplicationEventSlots> events = new java.util.ArrayList<>();
        for (Object o : om.getAllObjects())
            if (o instanceof ingenias.editor.entities.ApplicationEventSlots && !events.contains(o))
                events.add((ingenias.editor.entities.ApplicationEventSlots) o);
        for (Object o : original)
            if (o instanceof ingenias.editor.entities.ApplicationEventSlots && !events.contains(o))
                events.add((ingenias.editor.entities.ApplicationEventSlots) o);
        events.sort(java.util.Comparator.comparing(e -> e.getId().toLowerCase()));
        for (ingenias.editor.entities.ApplicationEventSlots e : events)
            boxes.add(checkBox(selected, e, e.getId()));
        panel.add(boxes);
        final java.util.List<ingenias.editor.entities.ApplicationEventSlots> created = new java.util.ArrayList<>();
        JButton create = new JButton("New ApplicationEventSlots...");
        create.setName("newEvent");
        create.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent ev) {
                String id = JOptionPane.showInputDialog(panel, "Id of the new ApplicationEventSlots (for an observable "
                                                        + "property, begin it with its name: count_changed for count):");
                if (id == null || id.isBlank())
                    return;
                id = id.trim();
                if (!om.findUserObject(id).isEmpty()) {
                    JOptionPane.showMessageDialog(panel, "There is another entity with that ID.", "Error",
                                                  JOptionPane.WARNING_MESSAGE);
                    return;
                }
                ingenias.editor.entities.ApplicationEventSlots e = om.createApplicationEventSlots(id);
                created.add(e);
                selected.add(e);
                boxes.add(checkBox(selected, e, id));
                boxes.revalidate();
                java.awt.Window w = SwingUtilities.getWindowAncestor(panel);
                if (w != null)
                    w.pack();
            }
        });
        panel.add(create);
        this.undo.add(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                selected.removeAllElements();
                for (Object o : original)
                    selected.add(o);
                for (ingenias.editor.entities.ApplicationEventSlots c : created)
                    om.removeEntity(c);
            }
        });
        return panel;
    }

    /**
     * The SatisfactionBeliefs of a GTSatisfies (AgentSpeak profile): the
     * condition of a task for the goal, the beliefs of its agent that must hold
     * for its rule to run.
     */
    private boolean isSatisfactionBeliefs(Field cf) {
        return cf.getName().equals("SatisfactionBeliefs") && entity instanceof NAryEdgeEntity && this.isCollectionType(cf);
    }

    /**
     * Check boxes with the beliefs (FrameFacts of the MentalState) of the agent
     * of the task that satisfies the goal (WFResponsable, of the task itself or
     * of the plan that contains it): the ones checked are the condition of the
     * task for the goal, all of them, the context of its rule. Without agent,
     * all the FrameFacts. A plan satisfies its goals without conditions: only
     * the beliefs checked before can be unchecked. Nothing for the goals of a
     * scheme or mission (Moise). Cancel restores the ones it had.
     */
    private JPanel createSatisfactionBeliefsPanel(final Field cf) throws IllegalAccessException {
        final NAryEdgeEntity rel = (NAryEdgeEntity) entity;
        java.util.List<Entity> plans = new java.util.ArrayList<>();
        boolean plan = false;
        for (Entity e : ends(rel, "source"))
            if (e.getType().equals("Task"))
                plans.add(e);
            else if (e.getType().equals("Plan"))
                plan = true;
        if (plans.isEmpty() && !plan)
            return null;
        final ingenias.editor.TypedVector selected = (ingenias.editor.TypedVector) cf.get(entity);
        final java.util.List<Object> original = new java.util.ArrayList<>();
        Enumeration current = selected.elements();
        while (current.hasMoreElements())
            original.add(current.nextElement());
        if (plans.isEmpty()) {
            if (original.isEmpty())
                return null;
            // a previous version of the profile: the beliefs checked can only be unchecked
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.add(new JLabel("A plan satisfies its goals without conditions: these beliefs are ignored."));
            panel.add(new JLabel("Uncheck them and give the condition to the GTSatisfies of a task of the plan:"));
            for (Object o : original)
                if (o instanceof FrameFact)
                    panel.add(checkBox(selected, (FrameFact) o, beliefLabel((FrameFact) o)));
            this.undo.add(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    selected.removeAllElements();
                    for (Object o : original)
                        selected.add(o);
                }
            });
            return panel;
        }
        java.util.List<NAryEdgeEntity> rels = allRelationships();
        java.util.List<Entity> agents = agentsOf(plans, rels);
        java.util.List<FrameFact> beliefs = beliefsOf(agents, rels);
        java.util.List<String> names = new java.util.ArrayList<>();
        for (Entity a : agents)
            names.add(a.getId());
        java.util.List<String> playerNames = new java.util.ArrayList<>();
        for (Entity p : players(agents, rels))
            if (!agents.contains(p))
                playerNames.add(p.getId());
        if (!playerNames.isEmpty())
            names.set(names.size() - 1, names.get(names.size() - 1) + " (played by " + String.join(", ", playerNames) + ")");
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        if (agents.isEmpty()) {
            panel.add(new JLabel("The task has no agent (WFResponsable): FrameFacts of the specification."));
            panel.add(new JLabel("Condition of the task (context of its rule): the ones checked must all hold:"));
            for (Object o : om.getAllObjects())
                if (o instanceof FrameFact && !beliefs.contains(o))
                    beliefs.add((FrameFact) o);
            beliefs.sort(java.util.Comparator.comparing(b -> b.getId().toLowerCase()));
        } else if (beliefs.isEmpty())
            panel.add(new JLabel("The agent " + String.join(", ", names) + " has no beliefs: add FrameFacts to its "
                                 + "MentalState (AHasMS, AContainsME, Agent Model)."));
        else
            panel.add(new JLabel("Condition of the task (context of its rule): beliefs of " + String.join(", ", names)
                                 + " that must all hold:"));
        java.util.List<FrameFact> own = new java.util.ArrayList<>(beliefs);
        // beliefs chosen before that the agent no longer has: they can be unchecked
        for (Object o : original)
            if (o instanceof FrameFact && !beliefs.contains(o))
                beliefs.add((FrameFact) o);
        for (FrameFact b : beliefs)
            panel.add(checkBox(selected, b, beliefLabel(b) + (own.contains(b) ? "" : "  (not a belief of the agent)")));
        this.undo.add(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                selected.removeAllElements();
                for (Object o : original)
                    selected.add(o);
            }
        });
        return panel;
    }

    /**
     * A belief as the condition generated for it: count(3) with the values of
     * its slots, count(_) for a slot without value.
     */
    private static String beliefLabel(FrameFact b) {
        java.util.List<String> args = new java.util.ArrayList<>();
        Enumeration slots = b.getSlotsElements();
        while (slots.hasMoreElements()) {
            Object o = slots.nextElement();
            if (o instanceof ingenias.editor.entities.Slot) {
                String v = ((ingenias.editor.entities.Slot) o).getValue();
                args.add(v == null || v.isBlank() ? "_" : v.trim());
            }
        }
        return args.isEmpty() ? b.getId() : b.getId() + "   " + b.getId() + "(" + String.join(", ", args) + ")";
    }

    /** The relationships of all the diagrams. */
    private java.util.List<NAryEdgeEntity> allRelationships() {
        java.util.List<NAryEdgeEntity> result = new java.util.ArrayList<>();
        if (gm == null)
            return result;
        java.util.Set<NAryEdgeEntity> seen = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for (ingenias.editor.ModelJGraph graph : gm.getUOModels())
            for (int i = 0; i < graph.getModel().getRootCount(); i++) {
                Object cell = graph.getModel().getRootAt(i);
                if (cell instanceof ingenias.editor.cell.NAryEdge
                        && ((ingenias.editor.cell.NAryEdge) cell).getUserObject() instanceof NAryEdgeEntity) {
                    NAryEdgeEntity r = (NAryEdgeEntity) ((ingenias.editor.cell.NAryEdge) cell).getUserObject();
                    if (seen.add(r))
                        result.add(r);
                }
            }
        return result;
    }

    /** The entities at an end ("source" or "target", or null for any) of a relationship. */
    private static java.util.List<Entity> ends(NAryEdgeEntity rel, String end) {
        java.util.List<Entity> result = new java.util.ArrayList<>();
        for (String id : rel.getIds()) {
            try {
                String role = rel.getRole(id);
                Entity e = rel.getEntity(id);
                if (e != null && (end == null || (role != null && role.endsWith(end))) && !result.contains(e))
                    result.add(e);
            } catch (ingenias.exception.NotFound ex) {
                // a role without player
            }
        }
        return result;
    }

    /**
     * The agents (or roles) responsible (WFResponsable) for some plans or
     * tasks, for the plans that contain them (WFContainsTask) or for those
     * they are a subplan of (WFDecomposes).
     */
    private static java.util.List<Entity> agentsOf(java.util.List<Entity> plans, java.util.List<NAryEdgeEntity> rels) {
        java.util.List<Entity> elements = new java.util.ArrayList<>(plans);
        for (int i = 0; i < elements.size(); i++)
            for (NAryEdgeEntity r : rels)
                if ((r.getType().equals("WFContainsTask") || r.getType().equals("WFDecomposes"))
                        && ends(r, "target").contains(elements.get(i)))
                    for (Entity e : ends(r, "source"))
                        if ((e.getType().equals("Plan") || e.getType().equals("Task")) && !elements.contains(e))
                            elements.add(e);
        java.util.List<Entity> agents = new java.util.ArrayList<>();
        for (Entity element : elements)
            for (NAryEdgeEntity r : rels)
                if (r.getType().equals("WFResponsable") && ends(r, null).contains(element))
                    for (Entity e : ends(r, null))
                        if ((e.getType().equals("Agent") || e.getType().equals("Role")) && !agents.contains(e))
                            agents.add(e);
        return agents;
    }

    /**
     * The agents that play the roles among some agents and roles, or a role
     * that extends one of them (ARoleInheritance, directly or through others):
     * the agents that run the rules of those roles, as the AgentSpeak
     * generator puts them in their .asl.
     */
    private static java.util.List<Entity> players(java.util.List<Entity> agents, java.util.List<NAryEdgeEntity> rels) {
        java.util.List<Entity> roles = new java.util.ArrayList<>();
        for (Entity e : agents)
            if (e.getType().equals("Role"))
                roles.add(e);
        for (int i = 0; i < roles.size(); i++)
            for (NAryEdgeEntity r : rels)
                if (r.getType().equals("ARoleInheritance") && ends(r, "target").contains(roles.get(i)))
                    for (Entity e : ends(r, "source"))
                        if (e.getType().equals("Role") && !roles.contains(e))
                            roles.add(e);
        java.util.List<Entity> result = new java.util.ArrayList<>();
        for (NAryEdgeEntity r : rels)
            if (r.getType().equals("WFPlays") && ends(r, null).stream().anyMatch(roles::contains))
                for (Entity e : ends(r, null))
                    if (e.getType().equals("Agent") && !result.contains(e))
                        result.add(e);
        return result;
    }

    /**
     * The beliefs of some agents and roles, and of the agents that play those
     * roles (or roles that extend them): the FrameFacts of their MentalState
     * (AHasMS, AContainsME) and of those of the roles they play (WFPlays) and
     * the roles these extend (ARoleInheritance); the observable properties of
     * the applications they perceive (EPerceives*, EHasObservableProperty);
     * and the ones the rules of their plans and tasks (WFResponsable, with the
     * tasks they contain and their subtasks) add, change, remove or consult
     * (GTCreates, GTModifies, GTDestroys, WFConsumes).
     */
    private static java.util.List<FrameFact> beliefsOf(java.util.List<Entity> agents, java.util.List<NAryEdgeEntity> rels) {
        java.util.List<Entity> owners = new java.util.ArrayList<>(agents);
        // the rules of a role are run by the agents that play it, or a role that extends it: they have
        // the beliefs of their own MentalState and of all the roles they play too
        for (Entity player : players(agents, rels))
            if (!owners.contains(player))
                owners.add(player);
        for (int i = 0; i < owners.size(); i++)
            for (NAryEdgeEntity r : rels) {
                boolean plays = r.getType().equals("WFPlays") && ends(r, null).contains(owners.get(i));
                boolean extend = r.getType().equals("ARoleInheritance") && ends(r, "source").contains(owners.get(i));
                if (plays || extend)
                    for (Entity e : ends(r, plays ? null : "target"))
                        if (e.getType().equals("Role") && !owners.contains(e))
                            owners.add(e);
            }
        java.util.List<Entity> states = new java.util.ArrayList<>();
        for (Entity owner : owners)
            for (NAryEdgeEntity r : rels)
                if (r.getType().equals("AHasMS") && ends(r, null).contains(owner))
                    for (Entity e : ends(r, null))
                        if (e.getType().equals("MentalState") && !states.contains(e))
                            states.add(e);
        java.util.List<FrameFact> result = new java.util.ArrayList<>();
        for (Entity ms : states)
            for (NAryEdgeEntity r : rels)
                if (r.getType().equals("AContainsME") && ends(r, null).contains(ms))
                    for (Entity e : ends(r, null))
                        if (e instanceof FrameFact && !result.contains(e))
                            result.add((FrameFact) e);
        java.util.List<Entity> apps = new java.util.ArrayList<>();
        java.util.List<Entity> elements = new java.util.ArrayList<>();
        for (Entity owner : owners)
            for (NAryEdgeEntity r : rels) {
                if (r.getType().startsWith("EPerceives") && ends(r, "source").contains(owner))
                    for (Entity e : ends(r, "target"))
                        if (e instanceof ingenias.editor.entities.Application && !apps.contains(e))
                            apps.add(e);
                if (r.getType().equals("WFResponsable") && ends(r, null).contains(owner))
                    for (Entity e : ends(r, null))
                        if ((e.getType().equals("Plan") || e.getType().equals("Task")) && !elements.contains(e))
                            elements.add(e);
            }
        for (int i = 0; i < elements.size(); i++)
            for (NAryEdgeEntity r : rels)
                if ((r.getType().equals("WFContainsTask") || r.getType().equals("WFDecomposes"))
                        && ends(r, "source").contains(elements.get(i)))
                    for (Entity e : ends(r, "target"))
                        if ((e.getType().equals("Plan") || e.getType().equals("Task")) && !elements.contains(e))
                            elements.add(e);
        // the beliefs its rules add (WFProduces) or remove (WFConsumes); GTCreates, GTModifies and
        // GTDestroys, of specifications made with a previous version of the profile
        java.util.List<String> changes = java.util.List.of("WFProduces", "WFConsumes", "GTCreates", "GTModifies", "GTDestroys");
        for (NAryEdgeEntity r : rels) {
            boolean property = r.getType().equals("EHasObservableProperty")
                               && ends(r, "source").stream().anyMatch(apps::contains);
            boolean rule = changes.contains(r.getType()) && ends(r, "source").stream().anyMatch(elements::contains);
            if (property || rule)
                for (Entity e : ends(r, "target"))
                    if (e instanceof FrameFact && !result.contains(e))
                        result.add((FrameFact) e);
        }
        return result;
    }

    /** A check box that adds the element to the collection when checked and removes it when not. */
    private static javax.swing.JCheckBox checkBox(final ingenias.editor.TypedVector selected, final Object element,
                                                  String text) {
        final javax.swing.JCheckBox box = new javax.swing.JCheckBox(text, selected.indexOf(element) >= 0);
        box.setName("check" + text);
        box.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (box.isSelected() && selected.indexOf(element) < 0)
                    selected.add(element);
                else if (!box.isSelected() && selected.indexOf(element) >= 0)
                    selected.remove(element);
            }
        });
        return box;
    }

    /** The Methods of the applications at the target end of a relationship. */
    private java.util.List<ingenias.editor.entities.Method> targetMethods(NAryEdgeEntity rel) {
        java.util.List<ingenias.editor.entities.Method> result = new java.util.ArrayList<>();
        for (String id : rel.getIds()) {
            try {
                String role = rel.getRole(id);
                Entity e = rel.getEntity(id);
                if (role == null || !role.endsWith("target") || !(e instanceof ingenias.editor.entities.Application))
                    continue;
                Enumeration methods = ((ingenias.editor.entities.Application) e).getMethodsElements();
                while (methods.hasMoreElements()) {
                    Object m = methods.nextElement();
                    if (m instanceof ingenias.editor.entities.Method && !result.contains(m))
                        result.add((ingenias.editor.entities.Method) m);
                }
            } catch (ingenias.exception.NotFound ex) {
                // a role without player
            }
        }
        return result;
    }

    /** name(p1, p2): an operation as the agent calls it. */
    private static String operationLabel(ingenias.editor.entities.Method m) {
        String name = m.getName() == null || m.getName().isBlank() ? m.getId() : m.getName();
        java.util.List<String> params = new java.util.ArrayList<>();
        Enumeration ps = m.getParameterElements();
        while (ps.hasMoreElements()) {
            Object p = ps.nextElement();
            if (p instanceof ingenias.editor.entities.MethodParameter) {
                ingenias.editor.entities.MethodParameter mp = (ingenias.editor.entities.MethodParameter) p;
                params.add(mp.getName() == null || mp.getName().isBlank() ? mp.getId() : mp.getName());
            }
        }
        String result = m.getResult() == null || m.getResult().isBlank() || m.getResult().equals("void")
                        ? "" : " : " + m.getResult();
        return name + "(" + String.join(", ", params) + ")" + result;
    }

    /**
     * Check boxes with the operations (Methods) of the application the agent
     * is related with: the ones checked are the operations it uses. Cancel
     * restores the ones it had.
     */
    private JPanel createOperationsPanel(final Field cf) throws IllegalAccessException {
        final NAryEdgeEntity rel = (NAryEdgeEntity) entity;
        final ingenias.editor.TypedVector selected = (ingenias.editor.TypedVector) cf.get(entity);
        // a relationship of a rule with a role, group, mission or scheme (WFUses) has no operations
        if (selected.size() == 0 && ends(rel, "target").stream()
                .noneMatch(e -> e instanceof ingenias.editor.entities.Application))
            return null;
        final java.util.List<Object> original = new java.util.ArrayList<>();
        Enumeration current = selected.elements();
        while (current.hasMoreElements())
            original.add(current.nextElement());
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        java.util.List<ingenias.editor.entities.Method> methods = targetMethods(rel);
        // operations chosen before that the application no longer has: they can be unchecked
        for (Object o : original)
            if (o instanceof ingenias.editor.entities.Method && !methods.contains(o))
                methods.add((ingenias.editor.entities.Method) o);
        if (methods.isEmpty())
            panel.add(new JLabel("The application has no operations: add them to its Methods."));
        else
            panel.add(new JLabel(rel instanceof ingenias.editor.entities.WFUses
                                 ? "Operations (Methods) of the application that the rule calls:"
                                 : "Operations (Methods) of the application that the agent uses:"));
        for (final ingenias.editor.entities.Method m : methods) {
            boolean other = !targetMethods(rel).contains(m);
            final javax.swing.JCheckBox box = new javax.swing.JCheckBox(
                operationLabel(m) + (other ? "  (not an operation of the application)" : ""), selected.indexOf(m) >= 0);
            box.setName("operation" + m.getId());
            box.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    if (box.isSelected() && selected.indexOf(m) < 0)
                        selected.add(m);
                    else if (!box.isSelected() && selected.indexOf(m) >= 0)
                        selected.remove(m);
                }
            });
            panel.add(box);
        }
        this.undo.add(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                java.util.List<Object> now = new java.util.ArrayList<>();
                Enumeration en = selected.elements();
                while (en.hasMoreElements())
                    now.add(en.nextElement());
                for (Object o : now)
                    selected.remove(o);
                for (Object o : original)
                    selected.add(o);
            }
        });
        return panel;
    }

    private boolean isCollectionType(Field cf) {
        return cf.getType().equals(ingenias.editor.TypedVector.class);
    }

    /**
     *  Gets the collectionType attribute of the GeneralEditionPanel object
     *
     * @param  cf             Description of the Parameter
     * @return                The collectionType value
     * @exception  Exception  Description of the Exception
     */
    private Class getCollectionType(Field cf) throws Exception {

        Class params[] = {};
        Object paramVal[] = {};
        String mname = "get" +
                       cf.getName().substring(0, 1).toUpperCase() +
                       cf.getName().substring(1, cf.getName().length()) + "Type";
        java.lang.reflect.Method[] mms = entity.getClass().getMethods();

        java.lang.reflect.Method m = this.entity.getClass().getMethod(mname, params);

        return (Class) m.invoke(entity, paramVal);
    }


    /**
     *  Description of the Method
     *
     * @param  object  Description of the Parameter
     * @param  name    Description of the Parameter
     * @param  params  Description of the Parameter
     * @return         Description of the Return Value
     */
    private java.lang.reflect.Method findAppropriateMethod(Class object,
            String name, Class[] params) {
        java.lang.reflect.Method[] ms = object.getDeclaredMethods();
        boolean found = false;
        java.lang.reflect.Method current = null;
        for (int k = 0; k < ms.length && !found; k++) {
            current = ms[k];
            if (current.getName().equals(name) &&
                    current.getParameterTypes().length == params.length) {
                Class[] cparams = current.getParameterTypes();
                boolean correct = true;
                for (int j = 0; j < cparams.length && correct; j++) {
                    correct = correct && cparams[j].isAssignableFrom(params[j]);
                }
                found = correct;
            }
        }
        if (found) {
            return current;
        } else {
            return null;
        }
    }

    /**
     *  Gets the preferredWidget attribute of the GeneralEditionPanel object
     *
     * @param  c                           Description of the Parameter
     * @param  field                       Description of the Parameter
     * @return                             The preferredWidget value
     * @exception  IllegalAccessException  Description of the Exception
     * @exception  InstantiationException  Description of the Exception
     */
    /** The widgets of the attributes with a single value (a String), by attribute. */
    private final java.util.Map<String, ingenias.editor.widget.Editable> simpleWidgets = new java.util.HashMap<>();

    /**
     * The widget of an attribute: the one of its WidgetPreferences or, when the
     * active profile gives the values of the attribute (attributeValues of its
     * filter: the performatives of its platform), a list with them. A value
     * modelled with another profile is shown as its equivalent in this one
     * (inform as tell); one without it is kept at the end of the list.
     */
    private ingenias.editor.widget.Editable profileWidget(Class c, String field, String value) throws
        IllegalAccessException, InstantiationException {
        ingenias.editor.filters.DiagramFilter profile = ingenias.editor.ProfileManager.getActiveFilter();
        java.util.List<String> values = profile == null ? null : profile.attributeValues(c, field);
        if (values == null || values.isEmpty())
            return this.getPreferredWidget(c, field);
        Vector<String> choices = new Vector<>(values);
        String shown = ingenias.editor.Performatives.equivalent(value, values);
        if (shown == null && value != null && !value.isBlank())
            choices.add(value.trim());
        ingenias.editor.widget.ChoiceComboBox combo = new ingenias.editor.widget.ChoiceComboBox() {
            @Override
            public void setText(String text) {
                String eq = ingenias.editor.Performatives.equivalent(text, values);
                super.setText(eq != null ? eq : text);
            }
        };
        combo.setDefaultValues(choices);
        combo.setName(field);
        return combo;
    }

    /**
     * The task of a message (PlanLabel) is only chosen for the performatives
     * that need it (tellHow and untellHow): it is disabled for the others.
     */
    private void linkPlanLabel() {
        ingenias.editor.widget.Editable act = simpleWidgets.get("SpeechAct");
        ingenias.editor.widget.Editable label = simpleWidgets.get("PlanLabel");
        if (!(act instanceof javax.swing.JComboBox) || !(label instanceof Component))
            return;
        Runnable update = () -> ((Component) label).setEnabled(
            ingenias.editor.Performatives.needsPlanLabel(act.getText()));
        ((javax.swing.JComboBox<?>) act).addActionListener(e -> update.run());
        update.run();
    }

    private ingenias.editor.widget.Editable getPreferredWidget(Class c,
            String field) throws
        IllegalAccessException, InstantiationException {
        try {
            String className = "ingenias.editor.widget." +
                               c.getName().substring(c.getName().lastIndexOf(".") + 1,
                                   c.getName().length()) + "WidgetPreferences";
            Class[] cparams = {};
            Object[] cval = {};

            EntityWidgetPreferences ep = (EntityWidgetPreferences) Class.forName(
                                             className).getDeclaredConstructor().newInstance();
            Object widget = ep.getWidget(field);
            if (widget == null) {
                CustomJTextField widget1 = new CustomJTextField();
                widget1.setName(field);
                return widget1;
            }
            ingenias.editor.widget.Editable edit = (ingenias.editor.widget.Editable)
                                                   widget;
            edit.setName(field);
            //((ConfigurableWidget)edit).setDefaultValues();
            return edit;
            //cparams).newInstance(cval);
        } catch (ClassNotFoundException cnf) {
            cnf.printStackTrace();

            return new CustomJTextField();
        } catch (Exception e) {
            e.printStackTrace();

            //          e.printStackTrace();
            return new CustomJTextField();
        }

    }

    public boolean isModified() {
        boolean ismodified = false;
        Component[] comps = this.getComponents();
        for (int k = 0; k < comps.length && !ismodified; k++) {
            if (comps[k] instanceof GeneralEditionPanel) {
                ismodified = ismodified || ((GeneralEditionPanel)comps[k]).isModified();
            }
        }
        return ismodified || undo.size() > 0;
    }

    /**
     * The value of a one-line field: a line break (pasted text; the field turns
     * it into a space) is a space, and the spaces at the ends are removed, so
     * that "Agent\n" or " Agent" is the id "Agent".
     */
    static String oneLine(String text) {
        return text == null ? "" : text.replaceAll("[\\r\\n]+", " ").trim();
    }

    /**
     * Enter in a one-line field of the panel (the id, the name...) accepts the
     * changes, as the Accept button, in the pop-up window and in the tab of the
     * messages panel. In a text area (the description) Enter is a new line.
     */
    public void acceptOnEnter(final javax.swing.AbstractButton accept) {
        for (Editable widget : simpleWidgets.values())
            if (widget instanceof CustomJTextField)
                ((CustomJTextField) widget).addActionListener(new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        if (accept.isShowing() && accept.isEnabled())
                            accept.doClick();
                    }
                });
    }

    /**
     * When the window is shown, its first text field (the id) gets the focus
     * with all its text selected, so that what is typed replaces it.
     */
    public void focusFirstFieldWhenShown(java.awt.Window window) {
        window.addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent e) {
                final JTextComponent field = firstTextField(GeneralEditionPanel.this);
                if (field == null)
                    return;
                field.requestFocusInWindow();
                // after the focus has moved (the look and feel may set the caret when it gets it)
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        field.selectAll();
                    }
                });
            }
        });
    }

    /** The first text field (the id) gets the focus with all its text selected. */
    public void focusFirstField() {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                final JTextComponent field = firstTextField(GeneralEditionPanel.this);
                if (field == null)
                    return;
                field.requestFocusInWindow();
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        field.selectAll();
                    }
                });
            }
        });
    }

    private static JTextComponent firstTextField(java.awt.Container c) {
        for (Component k : c.getComponents()) {
            if (k instanceof javax.swing.JTextField && ((JTextComponent) k).isEditable() && k.isShowing())
                return (JTextComponent) k;
            if (k instanceof java.awt.Container) {
                JTextComponent f = firstTextField((java.awt.Container) k);
                if (f != null)
                    return f;
            }
        }
        return null;
    }

    public void undo() {
        //System.err.println(""+undo.size()+" actions to undo");
        /*Component[] comps=this.getComponents();
        for (int k=0;k<comps.length;k++){
            if (comps[k] instanceof GeneralEditionPanel){
                ((GeneralEditionPanel)comps[k]).undo();
            }
        }*/
        while (!undo.isEmpty()) {
            ActionListener al = (ActionListener)undo.lastElement();
            al.actionPerformed(null);
            undo.removeElementAt(undo.size() - 1);
        }
        undo.clear();
        confirm.clear();
    }

    public void confirmActions() {
        /*Component[] comps=this.getComponents();
        for (int k=0;k<comps.length;k++){
            if (comps[k] instanceof GeneralEditionPanel){
                ((GeneralEditionPanel)comps[k]).confirmActions();
            }
        }*/
        for (ActionListener al : confirm) {
            al.actionPerformed(null);
        }
        undo.clear();
        confirm.clear();
    }

    /**
     *  Gets the preferredOrder attribute of the GeneralEditionPanel object
     *
     * @return                             The preferredOrder value
     * @exception  IllegalAccessException  Description of the Exception
     * @exception  InstantiationException  Description of the Exception
     */
    private String[] getPreferredOrder() throws
        IllegalAccessException, InstantiationException {
        String[] defaultResult = {};
        try {
            Class c = this.entity.getClass();
            String className = "ingenias.editor.widget." +
                               c.getName().substring(c.getName().lastIndexOf(".") + 1,
                                   c.getName().length()) + "WidgetPreferences";
            Class[] cparams = {};
            Object[] cval = {};

            EntityWidgetPreferences ep = (EntityWidgetPreferences) Class.forName(
                                             className).getDeclaredConstructor().newInstance();
            return ep.getPreferredOrder();
        } catch (ClassNotFoundException cnf) {
            cnf.printStackTrace();

            return defaultResult;
        } catch (Exception e) {
            e.printStackTrace();

            //          e.printStackTrace();
            return defaultResult;
        }

    }

    public void applyChanges() {

    }

}
