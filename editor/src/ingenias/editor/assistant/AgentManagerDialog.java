/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.assistant;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * The agents of the current user: add, duplicate, edit, remove and reorder.
 * Saving updates the agent tabs of the editor at once.
 */
public class AgentManagerDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final DefaultListModel<AgentConfig> model = new DefaultListModel<>();
    private final JList<AgentConfig> list = new JList<>(model);

    private AgentManagerDialog(Window owner, String selectId) {
        super(owner, "Agentes de IA", ModalityType.APPLICATION_MODAL);
        for (AgentConfig a : AgentStore.getAgents()) {
            model.addElement(a);
            if (a.id.equals(selectId))
                list.setSelectedIndex(model.size() - 1);
        }
        if (list.getSelectedIndex() < 0 && !model.isEmpty())
            list.setSelectedIndex(0);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setVisibleRowCount(10);
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2)
                    edit();
            }
        });

        JButton add = new JButton("Añadir…");
        JButton defaults = new JButton("Predeterminados…");
        defaults.setToolTipText("Añade agentes predeterminados de esta instalación (uno para cada perfil...)");
        JButton duplicate = new JButton("Duplicar");
        JButton edit = new JButton("Editar…");
        JButton remove = new JButton("Eliminar");
        JButton up = new JButton("Subir");
        JButton down = new JButton("Bajar");
        add.addActionListener(e -> add());
        defaults.addActionListener(e -> addDefaults());
        duplicate.addActionListener(e -> duplicate());
        edit.addActionListener(e -> edit());
        remove.addActionListener(e -> remove());
        up.addActionListener(e -> move(-1));
        down.addActionListener(e -> move(1));
        JPanel side = new JPanel(new GridLayout(0, 1, 0, 4));
        for (JButton b : new JButton[] {add, defaults, duplicate, edit, remove, up, down})
            side.add(b);
        JPanel sideTop = new JPanel(new BorderLayout());
        sideTop.add(side, BorderLayout.NORTH);

        JLabel where = new JLabel("<html>Cada agente tiene su pestaña en el panel inferior del editor.<br>"
                + "Configuración de " + System.getProperty("user.name") + " en esta instalación: "
                + AgentStore.file().getPath() + "</html>");
        where.setFont(where.getFont().deriveFont(11f));

        JButton save = new JButton("Guardar");
        JButton cancel = new JButton("Cancelar");
        save.addActionListener(e -> save());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(save);
        buttons.add(cancel);

        JPanel center = new JPanel(new BorderLayout(8, 0));
        center.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        center.add(new JScrollPane(list), BorderLayout.CENTER);
        center.add(sideTop, BorderLayout.EAST);
        JPanel south = new JPanel(new BorderLayout());
        south.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        south.add(where, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        getContentPane().add(center, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);
        pack();
        setSize(Math.max(getWidth(), 640), Math.max(getHeight(), 340));
        setLocationRelativeTo(owner);
    }

    /** Opens the dialog with the given agent selected (it may be null). */
    public static void open(Window owner, String selectId) {
        new AgentManagerDialog(owner, selectId).setVisible(true);
    }

    private void add() {
        AgentConfig fresh = new AgentConfig();
        fresh.name = "Agente " + (model.size() + 1);
        fresh.type = AgentConfig.Type.CLAUDE_CODE;
        AgentConfig a = AgentEditDialog.edit(this, fresh);
        if (a != null) {
            model.addElement(a);
            list.setSelectedIndex(model.size() - 1);
        }
    }

    /**
     * Adds the installation defaults the user chooses (the agent of each
     * profile...): those of agents-default.json, which a user only gets by
     * themselves the first time they start the editor.
     */
    private void addDefaults() {
        List<AgentConfig> defaults = AgentStore.defaults();
        java.util.Set<String> names = new java.util.HashSet<>();
        for (int i = 0; i < model.size(); i++)
            names.add(model.get(i).name);
        JList<AgentConfig> choice = new JList<>(defaults.toArray(new AgentConfig[0]));
        choice.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        for (int i = 0; i < defaults.size(); i++)
            if (!names.contains(defaults.get(i).name))
                choice.addSelectionInterval(i, i);
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.add(new JLabel("<html>Agentes predeterminados de esta instalación (" + AgentStore.defaultsFile().getPath()
                + ").<br>Se añaden los seleccionados; los que ya tienes con el mismo nombre no están seleccionados.</html>"),
                BorderLayout.NORTH);
        panel.add(new JScrollPane(choice), BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(this, panel, "Agentes predeterminados", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION)
            return;
        for (AgentConfig a : choice.getSelectedValuesList()) {
            model.addElement(a);
            list.setSelectedIndex(model.size() - 1);
        }
    }

    private void duplicate() {
        AgentConfig sel = list.getSelectedValue();
        if (sel == null)
            return;
        AgentConfig copy = sel.copy();
        copy.id = UUID.randomUUID().toString();
        copy.name = sel.name + " (copia)";
        model.add(list.getSelectedIndex() + 1, copy);
        list.setSelectedIndex(list.getSelectedIndex() + 1);
    }

    private void edit() {
        int i = list.getSelectedIndex();
        if (i < 0)
            return;
        AgentConfig a = AgentEditDialog.edit(this, model.get(i));
        if (a != null)
            model.set(i, a);
    }

    private void remove() {
        int i = list.getSelectedIndex();
        if (i < 0)
            return;
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar el agente \"" + model.get(i).name + "\"?",
                "Agentes de IA", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        model.remove(i);
        if (!model.isEmpty())
            list.setSelectedIndex(Math.min(i, model.size() - 1));
    }

    private void move(int delta) {
        int i = list.getSelectedIndex();
        int j = i + delta;
        if (i < 0 || j < 0 || j >= model.size())
            return;
        AgentConfig a = model.get(i);
        model.set(i, model.get(j));
        model.set(j, a);
        list.setSelectedIndex(j);
    }

    private void save() {
        List<AgentConfig> agents = new ArrayList<>();
        for (int i = 0; i < model.size(); i++)
            agents.add(model.get(i));
        try {
            AgentStore.setAgents(agents);
            dispose();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar " + AgentStore.file() + ":\n" + e.getMessage(),
                    "Agentes de IA", JOptionPane.ERROR_MESSAGE);
        }
    }
}
