/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.jacamo;

import ingenias.editor.Log;
import ingenias.editor.ProfileManager;
import ingenias.editor.ProjectProperty;
import ingenias.editor.extension.BasicToolImp;
import ingenias.editor.extension.ProfileAware;
import ingenias.generator.browser.Browser;

import java.awt.BorderLayout;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Creates a JaCaMo project for the AgentSpeak profile, as IAFProjectCreator
 * does for the IAF: the folder with its specification (spec/specification.xml,
 * empty or one of the Hello world examples), the generated code and the Gradle
 * wrapper, and opens the specification in the editor.
 */
public class JaCaMoProjectCreator extends BasicToolImp implements ProfileAware {

    /** What the new project starts from. */
    public enum Start {
        /** Hello world: an agent that greets and uses a counter artifact written in Java. */
        HELLO("examples/jacamo-hello.xml", "examples/jacamo-hello/Counter.java", "src/env/tools/Counter.java"),
        /** Hello world with Python: the counter artifact and an internal action written in Python. */
        HELLO_PYTHON("examples/jacamo-hello-python.xml",
                     "examples/jacamo-hello-python/counter.py", "src/python/counter.py",
                     "examples/jacamo-hello-python/mathlib.py", "src/python/mathlib.py"),
        /**
         * Interaction protocol: a buyer asks the sellers for their prices (askOne, answered by
         * Jason), teaches them a plan (tellHow) and orders from them (achieve).
         */
        INTERACTION("examples/jacamo-interaction.xml"),
        /** An empty specification. */
        EMPTY("examples/jacamo-empty.xml");

        final String spec;
        /** Pairs: resource of the module, file of the project. */
        final String[] files;

        Start(String spec, String... files) {
            this.spec = spec;
            this.files = files;
        }
    }

    public JaCaMoProjectCreator(Browser browser) {
        super(browser);
    }

    public JaCaMoProjectCreator(String file) throws Exception {
        super(file);
    }

    @Override
    public String getName() {
        return "JaCaMo project creator";
    }

    @Override
    public String getDescription() {
        return "Creates a JaCaMo project (AgentSpeak profile): its specification, empty or a Hello world "
               + "example (in Java or Python), and its code, ready to run with ./gradlew run";
    }

    @Override
    public String getRequiredProfile() {
        return ProfileManager.PROFILE_AGENTSPEAK;
    }

    @Override
    protected Vector<ProjectProperty> defaultProperties() {
        return new Vector<ProjectProperty>();
    }

    @Override
    public void run() {
        SwingUtilities.invokeLater(this::showDialog);
    }

    // ── dialog ───────────────────────────────────────────────────────────────

    private void showDialog() {
        JDialog dialog = new JDialog(editorResources == null ? null : editorResources.getMainFrame(),
                                     getName(), true);
        JTextField folder = new JTextField(new File(System.getProperty("user.home"), "myjacamo").getPath(), 32);
        JButton browse = new JButton("Browse...");
        browse.addActionListener(e -> {
            File chosen = chooseFolder(dialog);
            if (chosen != null)
                folder.setText(chosen.getPath());
        });
        JRadioButton hello = new JRadioButton("Hello world: an agent that greets and uses a counter artifact", true);
        JRadioButton helloPython = new JRadioButton("Hello world with Python: the counter artifact and an internal "
                                                    + "action are written in Python (src/python)");
        JRadioButton interaction = new JRadioButton("Interaction protocol: a buyer asks the sellers for their "
                                                    + "prices, teaches them a plan (tellHow) and orders from them");
        JRadioButton empty = new JRadioButton("Empty specification");
        ButtonGroup group = new ButtonGroup();
        group.add(hello);
        group.add(helloPython);
        group.add(interaction);
        group.add(empty);

        JPanel where = new JPanel(new BorderLayout(6, 0));
        where.add(new JLabel("Project folder:"), BorderLayout.WEST);
        where.add(folder, BorderLayout.CENTER);
        where.add(browse, BorderLayout.EAST);
        JPanel kind = new JPanel(new GridLayout(0, 1));
        kind.setBorder(BorderFactory.createTitledBorder("Start from"));
        kind.add(hello);
        kind.add(helloPython);
        kind.add(interaction);
        kind.add(empty);
        JButton create = new JButton("Create");
        JButton cancel = new JButton("Cancel");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(create);
        buttons.add(cancel);
        JPanel main = new JPanel(new BorderLayout(0, 10));
        main.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        main.add(where, BorderLayout.NORTH);
        main.add(kind, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(main);
        dialog.getRootPane().setDefaultButton(create);

        cancel.addActionListener(e -> dialog.dispose());
        create.addActionListener(e -> {
            File project = new File(folder.getText().trim()).getAbsoluteFile();
            if (folder.getText().isBlank()) {
                JOptionPane.showMessageDialog(dialog, "Choose the folder of the project", getName(),
                                              JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (new File(project, "spec/specification.xml").exists()) {
                JOptionPane.showMessageDialog(dialog, project + " already has a specification (spec/specification.xml).\n"
                        + "Choose another folder: the creator does not replace a project.", getName(),
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            dialog.dispose();
            Start start = hello.isSelected() ? Start.HELLO : helloPython.isSelected() ? Start.HELLO_PYTHON
                          : interaction.isSelected() ? Start.INTERACTION : Start.EMPTY;
            new Thread(() -> createAndOpen(project, start), "JaCaMo project creator").start();
        });
        dialog.pack();
        dialog.setLocationRelativeTo(dialog.getOwner());
        dialog.setVisible(true);
    }

    private File chooseFolder(JDialog owner) {
        if (System.getProperty("os.name", "").toLowerCase().contains("mac")) {
            System.setProperty("apple.awt.fileDialogForDirectories", "true");
            try {
                FileDialog fd = new FileDialog(owner, "Folder of the JaCaMo project", FileDialog.LOAD);
                fd.setDirectory(System.getProperty("user.home"));
                fd.setVisible(true);
                return fd.getFile() == null ? null : new File(fd.getDirectory(), fd.getFile());
            } finally {
                System.setProperty("apple.awt.fileDialogForDirectories", "false");
            }
        }
        JFileChooser chooser = new JFileChooser(System.getProperty("user.home"));
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        return chooser.showDialog(owner, "Choose") == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null;
    }

    private void createAndOpen(File project, Start start) {
        try {
            File spec = createProject(project, start, moduleJar());
            Log.getInstance().logSYS("JaCaMo project created in " + project + ": open a terminal there and run "
                                     + "./gradlew run");
            if (editorResources != null && editorUpdater != null)
                SwingUtilities.invokeLater(() -> new ingenias.editor.actions.LoadFileSwingTask(spec, editorUpdater,
                        getBrowser().getState(), editorResources).execute());
        } catch (Exception e) {
            e.printStackTrace();
            Log.getInstance().logERROR(getName() + ": the project could not be created in " + project + " ("
                                       + e.getMessage() + ")");
        }
    }

    // ── creation (also usable outside the editor) ───────────────────────────

    /**
     * Creates the project: folders, specification and, for the example, the
     * code of its artifact; then generates its code in another Java process
     * (the generator would replace the specification open in the editor).
     * Returns the specification file.
     */
    public static File createProject(File project, Start start, File moduleJar) throws Exception {
        for (String dir : new String[] {"spec", "src/agt", "src/env", "src/org"})
            new File(project, dir).mkdirs();
        File spec = new File(project, "spec/specification.xml");
        copyResource(start.spec, spec);
        for (int i = 0; i + 1 < start.files.length; i += 2)
            copyResource(start.files[i], new File(project, start.files[i + 1]));
        generate(spec, moduleJar);
        return spec;
    }

    /** The Hello world example (in Java) or an empty specification. */
    public static File createProject(File project, boolean withExample, File moduleJar) throws Exception {
        return createProject(project, withExample ? Start.HELLO : Start.EMPTY, moduleJar);
    }

    private static void generate(File spec, File moduleJar) throws IOException, InterruptedException {
        String java = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
        // the editor runs from its folder: lib/ has ingeniaseditor.jar and the libraries
        String cp = String.join(File.pathSeparator, "lib/ingeniaseditor.jar", "lib/*", moduleJar.getAbsolutePath());
        List<String> cmd = new ArrayList<>(List.of(java, "--enable-native-access=ALL-UNNAMED", "-cp", cp,
                "ingenias.codeproc.AgentSpeakGenerator", spec.getAbsolutePath()));
        ProcessBuilder pb = new ProcessBuilder(cmd).redirectErrorStream(true);
        Process p = pb.start();
        String output = new String(p.getInputStream().readAllBytes());
        if (p.waitFor() != 0)
            throw new IOException("the code could not be generated: " + output.trim());
    }

    /** The jar of this module (the editor loads a copy of it). */
    private File moduleJar() throws Exception {
        return new File(getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
    }

    private static void copyResource(String name, File target) throws IOException {
        try (InputStream in = JaCaMoProjectCreator.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null)
                throw new IOException(name + " is not in the AgentSpeak module (modagentspeak.jar)");
            target.getParentFile().mkdirs();
            Files.copy(in, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
