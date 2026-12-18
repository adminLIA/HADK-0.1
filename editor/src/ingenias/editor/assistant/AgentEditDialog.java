/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.assistant;

import static ingenias.editor.i18n.Translator.tr;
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
    private final JCheckBox         strictMcp    = new JCheckBox("Do not load my MCP servers (starts faster)");
    private final JTextField        url          = new JTextField(30);
    private final JPasswordField    apiKey       = new JPasswordField(30);
    private final JTextField        apiKeyEnv    = new JTextField(30);
    private final JSpinner          maxTokens    = new JSpinner(new SpinnerNumberModel(8192, 256, 200_000, 256));
    private final JComboBox<AgentConfig.Context> context = new JComboBox<>(AgentConfig.Context.values());
    private final JCheckBox         includeSpec  = new JCheckBox("Send the open specification as context");
    private final JCheckBox         keepHistory  = new JCheckBox("Save the conversation and the history in the project (folder history/)");
    private final JCheckBox         gitHistory   = new JCheckBox("Also version the project with git (a commit per event)");
    private final JTextArea         instructions = new JTextArea(4, 30);
    private final JLabel            hint         = new JLabel();

    /** Rows: {label, field, types where shown}. */
    private final List<Object[]> rows = new ArrayList<>();
    private final AgentConfig result;
    private boolean accepted;

    private AgentEditDialog(Window owner, AgentConfig cfg) {
        super(owner, "AI agent", ModalityType.APPLICATION_MODAL);
        this.result = cfg.copy();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        Set<AgentConfig.Type> all = EnumSet.allOf(AgentConfig.Type.class);
        row(form, "Name (tab)", name, all);
        row(form, "Type", type, all);
        row(form, "Program", command, CLI_TYPES);
        row(form, "Arguments", args, CLI_TYPES);
        row(form, "Working folder", withBrowse(workingDir), CLI_TYPES);
        row(form, "Model", model, all);
        row(form, "Effort", effort, EnumSet.of(AgentConfig.Type.CLAUDE_CODE));
        row(form, "Tools", tools, EnumSet.of(AgentConfig.Type.CLAUDE_CODE));
        row(form, "", strictMcp, EnumSet.of(AgentConfig.Type.CLAUDE_CODE));
        row(form, "URL", url, API_TYPES);
        row(form, "API key", apiKey, API_TYPES);
        row(form, "Variable with the key", apiKeyEnv, API_TYPES);
        row(form, "Maximum tokens", maxTokens, EnumSet.of(AgentConfig.Type.ANTHROPIC));
        context.setToolTipText("<html>What the user works with, for the agent: the active profile of the editor"
                + "<br>(Automatic) or always INGENIAS, IAF (Java/JADE) or AgentSpeak (Jason/JaCaMo)</html>");
        row(form, "Context", context, all);
        row(form, "", includeSpec, all);
        keepHistory.setToolTipText("<html>In history/, next to spec/: the messages and replies of this agent, the changes"
                + "<br>proposed by the synchronizers (applied or not), the generations and a copy of the"
                + "<br>specification each time it is saved. It travels with the project if it is handed in or shared.</html>");
        row(form, "", keepHistory, all);
        gitHistory.setToolTipText("<html>Creates a git repository in the folder of the project (if it is not already inside another one)"
                + "<br>and commits the whole project with each message, save, generation and"
                + "<br>synchronization, instead of copying the specification in history/spec. It needs git installed.</html>");
        row(form, "", gitHistory, all);
        keepHistory.addActionListener(e -> gitHistory.setEnabled(keepHistory.isSelected()));
        instructions.setLineWrap(true);
        instructions.setWrapStyleWord(true);
        row(form, "Additional instructions", new JScrollPane(instructions), all);

        hint.setFont(hint.getFont().deriveFont(11f));
        hint.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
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
                hint("Program: empty = look for \"claude\" (PATH, ~/.local/bin, VS Code extension).",
                     "Model: alias (sonnet, opus, haiku…) or full name; empty = that of your account.",
                     "Tools: empty = none (it only talks), \"default\" = all, or names: Read,Glob,Grep,Edit…",
                     "Working folder: empty = folder of the project of the open specification.",
                     "The conversation is kept in Claude Code: only each new message is sent.");
                break;
            case CLI:
                hint("Any program that reads the request and writes the reply (codex exec, gemini, ollama run…).",
                     "Arguments: {prompt} is replaced by the whole request; if it does not appear, it is sent through the standard input.",
                     "Working folder: empty = folder of the project of the open specification.");
                break;
            case ANTHROPIC:
                hint("URL: empty = " + AgentConfig.DEFAULT_ANTHROPIC_URL,
                     "Model: empty = " + AgentSession.Anthropic.DEFAULT_MODEL,
                     "Key: better an environment variable (e.g. ANTHROPIC_API_KEY) than writing it here.");
                break;
            default:
                hint("URL: empty = " + AgentConfig.DEFAULT_OPENAI_URL,
                     "Ollama: http://localhost:11434/v1/chat/completions · LM Studio: http://localhost:1234/v1/chat/completions",
                     "Model: required (gpt-…, llama3.1, qwen2.5-coder…). Key: empty for local servers.");
        }
        pack();
    }

    private void hint(String... lines) {
        for (int i = 0; i < lines.length; i++)
            lines[i] = tr(lines[i]);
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
            JOptionPane.showMessageDialog(this, "Give a name for the tab of the agent.");
            return;
        }
        AgentConfig.Type t = (AgentConfig.Type) type.getSelectedItem();
        if (t == AgentConfig.Type.CLI && command.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Give the program that is run.");
            return;
        }
        if (t == AgentConfig.Type.OPENAI && model.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Give the model.");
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
