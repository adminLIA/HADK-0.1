/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.assistant;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Edits one agent; only the fields of its type are shown. */
class AgentEditDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private static final Set<AgentConfig.Type> CLI_TYPES = EnumSet.of(AgentConfig.Type.CLAUDE_CODE, AgentConfig.Type.CLI);
    private static final Set<AgentConfig.Type> API_TYPES = EnumSet.of(AgentConfig.Type.ANTHROPIC, AgentConfig.Type.OPENAI);

    private final JTextField        name         = new JTextField(30);
    private final JComboBox<AgentConfig.Type>   type         = new JComboBox<>(AgentConfig.Type.values());
    private final JTextField        command      = new JTextField(30);
    private final JTextField        args         = new JTextField(30);
    private final JTextField        workingDir   = new JTextField(30);
    private final JTextField        model        = new JTextField(30);
    private final JComboBox<String> effort       = new JComboBox<>(new String[] {"", "low", "medium", "high", "xhigh", "max"});
    private final JTextField        tools        = new JTextField(30);
    private final JCheckBox         strictMcp    = new JCheckBox("No cargar mis servidores MCP (arranca más rápido)");
    private final JTextField        url          = new JTextField(30);
    private final JPasswordField    apiKey       = new JPasswordField(30);
    private final JTextField        apiKeyEnv    = new JTextField(30);
    private final JSpinner          maxTokens    = new JSpinner(new SpinnerNumberModel(8192, 256, 200_000, 256));
    private final JComboBox<AgentConfig.Context> context = new JComboBox<>(AgentConfig.Context.values());
    private final JCheckBox         includeSpec  = new JCheckBox("Enviar como contexto la especificación abierta");
    private final JCheckBox         keepHistory  = new JCheckBox("Guardar la conversación y el historial en el proyecto (carpeta history/)");
    private final JCheckBox         gitHistory   = new JCheckBox("Versionar además el proyecto con git (un commit por evento)");
    private final JTextArea         instructions = new JTextArea(4, 30);
    private final JLabel            hint         = new JLabel();

    /** Rows: {label, field, types where shown}. */
    private final List<Object[]> rows = new ArrayList<>();
    private final AgentConfig result;
    private boolean accepted;

    private AgentEditDialog(Window owner, AgentConfig cfg) {
        super(owner, "Agente de IA", ModalityType.APPLICATION_MODAL);
        this.result = cfg.copy();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        Set<AgentConfig.Type> all = EnumSet.allOf(AgentConfig.Type.class);
        row(form, "Nombre (pestaña)", name, all);
        row(form, "Tipo", type, all);
        row(form, "Programa", command, CLI_TYPES);
        row(form, "Argumentos", args, CLI_TYPES);
        row(form, "Carpeta de trabajo", withBrowse(workingDir), CLI_TYPES);
        row(form, "Modelo", model, all);
        row(form, "Esfuerzo", effort, EnumSet.of(AgentConfig.Type.CLAUDE_CODE));
        row(form, "Herramientas", tools, EnumSet.of(AgentConfig.Type.CLAUDE_CODE));
        row(form, "", strictMcp, EnumSet.of(AgentConfig.Type.CLAUDE_CODE));
        row(form, "URL", url, API_TYPES);
        row(form, "Clave API", apiKey, API_TYPES);
        row(form, "Variable con la clave", apiKeyEnv, API_TYPES);
        row(form, "Máximo de tokens", maxTokens, EnumSet.of(AgentConfig.Type.ANTHROPIC));
        context.setToolTipText("<html>Con qué trabaja el usuario, según el agente: el perfil activo del editor"
                + "<br>(Automático) o siempre INGENIAS, IAF (Java/JADE) o AgentSpeak (Jason/JaCaMo)</html>");
        row(form, "Contexto", context, all);
        row(form, "", includeSpec, all);
        keepHistory.setToolTipText("<html>En history/, junto a spec/: los mensajes y respuestas de este agente, los cambios"
                + "<br>propuestos por los sincronizadores (aplicados o no), las generaciones y una copia de la"
                + "<br>especificación cada vez que se guarda. Viaja con el proyecto si se entrega o se comparte.</html>");
        row(form, "", keepHistory, all);
        gitHistory.setToolTipText("<html>Crea un repositorio git en la carpeta del proyecto (si no está ya dentro de otro)"
                + "<br>y hace un commit de todo el proyecto con cada mensaje, guardado, generación y"
                + "<br>sincronización, en lugar de copiar la especificación en history/spec. Necesita git instalado.</html>");
        row(form, "", gitHistory, all);
        keepHistory.addActionListener(e -> gitHistory.setEnabled(keepHistory.isSelected()));
        instructions.setLineWrap(true);
        instructions.setWrapStyleWord(true);
        row(form, "Instrucciones adicionales", new JScrollPane(instructions), all);

        hint.setFont(hint.getFont().deriveFont(11f));
        hint.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JButton ok = new JButton("Aceptar");
        JButton cancel = new JButton("Cancelar");
        ok.addActionListener(e -> accept());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(ok);
        buttons.add(cancel);
        getRootPane().setDefaultButton(ok);

        JPanel south = new JPanel(new BorderLayout());
        south.add(hint, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);

        load(cfg);
        type.addActionListener(e -> updateType());
        updateType();
        pack();
        setLocationRelativeTo(owner);
    }

    /** Shows the dialog; returns the edited agent, or null if cancelled. */
    static AgentConfig edit(Window owner, AgentConfig cfg) {
        AgentEditDialog d = new AgentEditDialog(owner, cfg);
        d.setVisible(true);
        return d.accepted ? d.result : null;
    }

    private void row(JPanel form, String label, JComponent field, Set<AgentConfig.Type> types) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = rows.size();
        c.insets = new Insets(2, 2, 2, 6);
        c.anchor = GridBagConstraints.NORTHWEST;
        JLabel l = new JLabel(label);
        form.add(l, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, c);
        rows.add(new Object[] {l, field, types});
    }

    private JComponent withBrowse(JTextField field) {
        JPanel p = new JPanel(new BorderLayout(4, 0));
        JButton browse = new JButton("…");
        browse.addActionListener(e -> {
            JFileChooser fc = new JFileChooser(field.getText().isBlank() ? null : field.getText());
            fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
                field.setText(fc.getSelectedFile().getAbsolutePath());
        });
        p.add(field, BorderLayout.CENTER);
        p.add(browse, BorderLayout.EAST);
        return p;
    }

    @SuppressWarnings("unchecked")
    private void updateType() {
        AgentConfig.Type t = (AgentConfig.Type) type.getSelectedItem();
        for (Object[] r : rows) {
            boolean show = ((Set<AgentConfig.Type>) r[2]).contains(t);
            ((Component) r[0]).setVisible(show);
            ((Component) r[1]).setVisible(show);
        }
        switch (t) {
            case CLAUDE_CODE:
                hint("Programa: vacío = buscar \"claude\" (PATH, ~/.local/bin, extensión de VS Code).",
                     "Modelo: alias (sonnet, opus, haiku…) o nombre completo; vacío = el de tu cuenta.",
                     "Herramientas: vacío = ninguna (solo conversa), \"default\" = todas, o nombres: Read,Glob,Grep,Edit…",
                     "Carpeta de trabajo: vacío = carpeta del proyecto de la especificación abierta.",
                     "La conversación se mantiene en Claude Code: solo se envía cada mensaje nuevo.");
                break;
            case CLI:
                hint("Cualquier programa que lea la petición y escriba la respuesta (codex exec, gemini, ollama run…).",
                     "Argumentos: {prompt} se sustituye por la petición completa; si no aparece, se envía por la entrada estándar.",
                     "Carpeta de trabajo: vacío = carpeta del proyecto de la especificación abierta.");
                break;
            case ANTHROPIC:
                hint("URL: vacío = " + AgentConfig.DEFAULT_ANTHROPIC_URL,
                     "Modelo: vacío = " + AgentSession.Anthropic.DEFAULT_MODEL,
                     "Clave: mejor una variable de entorno (p. ej. ANTHROPIC_API_KEY) que escribirla aquí.");
                break;
            default:
                hint("URL: vacío = " + AgentConfig.DEFAULT_OPENAI_URL,
                     "Ollama: http://localhost:11434/v1/chat/completions · LM Studio: http://localhost:1234/v1/chat/completions",
                     "Modelo: obligatorio (gpt-…, llama3.1, qwen2.5-coder…). Clave: vacía para servidores locales.");
        }
        pack();
    }

    private void hint(String... lines) {
        hint.setText("<html>" + String.join("<br>", lines) + "</html>");
    }

    private void load(AgentConfig c) {
        name.setText(c.name);
        type.setSelectedItem(c.type);
        command.setText(c.command);
        args.setText(c.args);
        workingDir.setText(c.workingDir);
        model.setText(c.model);
        effort.setEditable(true);
        effort.setSelectedItem(c.effort);
        tools.setText(c.tools);
        strictMcp.setSelected(c.strictMcp);
        url.setText(c.url);
        apiKey.setText(c.apiKey);
        apiKeyEnv.setText(c.apiKeyEnv);
        maxTokens.setValue(c.maxTokens);
        includeSpec.setSelected(c.includeSpec);
        keepHistory.setSelected(c.keepHistory);
        gitHistory.setSelected(c.gitHistory);
        gitHistory.setEnabled(c.keepHistory);
        context.setSelectedItem(c.context);
        instructions.setText(c.instructions);
    }

    private void accept() {
        if (name.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Indica un nombre para la pestaña del agente.");
            return;
        }
        AgentConfig.Type t = (AgentConfig.Type) type.getSelectedItem();
        if (t == AgentConfig.Type.CLI && command.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Indica el programa que se ejecuta.");
            return;
        }
        if (t == AgentConfig.Type.OPENAI && model.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Indica el modelo.");
            return;
        }
        result.name = name.getText().trim();
        result.type = t;
        result.command = command.getText().trim();
        result.args = args.getText().trim();
        result.workingDir = workingDir.getText().trim();
        result.model = model.getText().trim();
        result.effort = effort.getSelectedItem() == null ? "" : effort.getSelectedItem().toString().trim();
        result.tools = tools.getText().trim();
        result.strictMcp = strictMcp.isSelected();
        result.url = url.getText().trim();
        result.apiKey = new String(apiKey.getPassword()).trim();
        result.apiKeyEnv = apiKeyEnv.getText().trim();
        result.maxTokens = ((Number) maxTokens.getValue()).intValue();
        result.includeSpec = includeSpec.isSelected();
        result.keepHistory = keepHistory.isSelected();
        result.gitHistory = gitHistory.isSelected();
        result.context = (AgentConfig.Context) context.getSelectedItem();
        result.instructions = instructions.getText().trim();
        accepted = true;
        dispose();
    }
}
