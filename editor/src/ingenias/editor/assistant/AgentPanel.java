/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.assistant;

import static ingenias.editor.i18n.Translator.tr;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.function.Supplier;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/** Chat tab of one configured agent. */
public class AgentPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Supplier<File> specFile;
    private final Runnable openSettings;
    private AgentConfig cfg;
    private AgentSession session;

    private final JTextArea  conversation = new JTextArea();
    private final JTextField input        = new JTextField();
    private final JButton    send         = new JButton("Send");
    private final JButton    stop         = new JButton("Stop");
    private final JButton    clear        = new JButton("Clear");
    private final JButton    settings     = new JButton("Configure…");
    private final JLabel     status       = new JLabel();
    private Timer            elapsed;
    /** session.describe(), computed off the event thread (it may look for the claude program). */
    private volatile String  description = "";

    public AgentPanel(AgentConfig cfg, Supplier<File> specFile, Runnable openSettings) {
        this.cfg = cfg;
        this.specFile = specFile;
        this.openSettings = openSettings;
        this.session = AgentSession.create(cfg, specFile);

        setLayout(new BorderLayout(0, 4));
        setBorder(new EmptyBorder(4, 4, 4, 4));

        conversation.setEditable(false);
        conversation.setLineWrap(true);
        conversation.setWrapStyleWord(true);
        conversation.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        conversation.setMargin(new java.awt.Insets(6, 8, 6, 8));
        input.putClientProperty("JTextField.placeholderText", tr("Write a request and press Enter"));
        ingenias.editor.i18n.Language.addListener(() -> {
            input.putClientProperty("JTextField.placeholderText", tr("Write a request and press Enter"));
            input.repaint();
        });
        // Enviar is the main action of the panel: it takes the accent colour
        send.putClientProperty("FlatLaf.style", "background: $Button.default.background; foreground: $Button.default.foreground; "
                             + "borderColor: $Button.default.borderColor; hoverBackground: $Button.default.hoverBackground; "
                             + "pressedBackground: $Button.default.pressedBackground; focusedBackground: $Button.default.focusedBackground");
        JScrollPane scroll = new JScrollPane(conversation);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        buttons.add(send);
        buttons.add(stop);
        buttons.add(clear);
        buttons.add(settings);
        JPanel row = new JPanel(new BorderLayout(4, 0));
        row.add(input, BorderLayout.CENTER);
        row.add(buttons, BorderLayout.EAST);
        status.setFont(status.getFont().deriveFont(Font.PLAIN, status.getFont().getSize2D() - 1));
        JPanel south = new JPanel(new BorderLayout(0, 2));
        south.add(row, BorderLayout.CENTER);
        south.add(status, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        ActionListener onSend = e -> sendMessage();
        send.addActionListener(onSend);
        input.addActionListener(onSend);
        stop.addActionListener(e -> session.cancel());
        clear.addActionListener(e -> {
            session.reset();
            conversation.setText("");
            appendSystem(tr("Conversation restarted."));
        });
        settings.addActionListener(e -> openSettings.run());
        stop.setEnabled(false);

        appendSystem(tr("Agent \"" + cfg.name + "\". Write your request and press Send (or Enter).")
                     + (cfg.includeSpec ? "\n" + tr("The open specification file is sent as context.") : ""));
        showIdleStatus();
    }

    public String getAgentId() {
        return cfg.id;
    }

    public AgentConfig getConfig() {
        return cfg;
    }

    /** Applies a new configuration; the conversation restarts if the agent itself changed. */
    public void setConfig(AgentConfig newCfg) {
        AgentConfig old = cfg;
        cfg = newCfg;
        java.util.Map<String, Object> a = old.toMap(), b = newCfg.toMap();
        a.remove("name");
        b.remove("name");
        if (!a.equals(b)) {
            session.cancel();
            session = AgentSession.create(newCfg, specFile);
            appendSystem(tr("Settings updated; the conversation starts again."));
        }
        if (send.isEnabled())
            showIdleStatus();
    }

    /** Stops any reply in progress (the tab is being closed). */
    public void dispose() {
        session.cancel();
        if (elapsed != null)
            elapsed.stop();
    }

    private void sendMessage() {
        String text = input.getText().trim();
        if (text.isEmpty() || !send.isEnabled())
            return;
        input.setText("");
        appendUser(text);
        conversation.append("[" + cfg.name + "]\n");
        setBusy(true);
        final AgentSession current = session;
        final long start = System.currentTimeMillis();
        elapsed = new Timer(1000, e -> status.setText("Replying… "
                + (System.currentTimeMillis() - start) / 1000 + " s   (" + description + ")"));
        elapsed.setInitialDelay(0);
        elapsed.start();

        Thread worker = new Thread(() -> {
            String error = null;
            try {
                current.send(text, piece -> SwingUtilities.invokeLater(() -> {
                    conversation.append(piece);
                    scrollToBottom();
                }));
            } catch (Exception ex) {
                error = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            }
            final String err = error;
            final long secs = (System.currentTimeMillis() - start) / 1000;
            SwingUtilities.invokeLater(() -> {
                conversation.append("\n\n");
                if (err != null)
                    appendSystem(tr("Error: " + err));
                elapsed.stop();
                setBusy(false);
                showIdleStatus(tr("   · last reply: " + secs + " s"));
                input.requestFocusInWindow();
            });
        }, "AgentPanel-" + cfg.name);
        worker.setDaemon(true);
        worker.start();
    }

    private void setBusy(boolean busy) {
        send.setEnabled(!busy);
        input.setEnabled(!busy);
        clear.setEnabled(!busy);
        stop.setEnabled(busy);
    }

    private void showIdleStatus() {
        showIdleStatus(null);
    }

    private void showIdleStatus(String suffix) {
        final AgentSession current = session;
        Thread t = new Thread(() -> {
            String d = current.describe();
            SwingUtilities.invokeLater(() -> {
                description = d;
                if (!send.isEnabled())
                    return; // a reply started meanwhile; the timer shows the status
                status.setText(d + (suffix == null ? "" : suffix));
                status.setForeground(d.contains(tr("NOT FOUND")) || d.contains(tr("NO API KEY"))
                                     ? ingenias.editor.IDKTheme.errorColor() : ingenias.editor.IDKTheme.okColor());
            });
        }, "AgentPanel-status");
        t.setDaemon(true);
        t.start();
    }

    private void appendSystem(String text) {
        conversation.append(tr("[System]") + "\n" + text + "\n\n");
        scrollToBottom();
    }

    private void appendUser(String text) {
        conversation.append(tr("[You]") + "\n" + text + "\n\n");
        scrollToBottom();
    }

    private void scrollToBottom() {
        conversation.setCaretPosition(conversation.getDocument().getLength());
    }
}
