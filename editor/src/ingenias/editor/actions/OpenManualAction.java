package ingenias.editor.actions;

import java.awt.Component;
import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;

import javax.swing.JOptionPane;

import ingenias.editor.GUIResources;
import ingenias.editor.IDEState;

/**
 * Help > Tool manual: opens the PDF guides of the doc folder of the
 * installation (the IADK manual and the guides of the profiles installed)
 * with the PDF viewer of the system.
 */
public class OpenManualAction {
    private IDEState ids;
    private GUIResources resources;

    public OpenManualAction(IDEState ids, GUIResources resources) {
        this.ids = ids;
        this.resources = resources;
    }

    public void manual_actionPerformed(ActionEvent e) {
        Component parent = resources == null ? null : resources.getMainFrame();
        File doc = docFolder();
        File[] pdfs = doc == null ? null : doc.listFiles((d, n) -> n.toLowerCase().endsWith(".pdf"));
        if (pdfs == null || pdfs.length == 0) {
            JOptionPane.showMessageDialog(parent, "There are no manuals (PDF files) in the doc folder of the installation"
                    + (doc == null ? "" : ":\n" + doc.getAbsolutePath()), "Tool manual", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // the manual of the IADK first, then the guides of the profiles
        Arrays.sort(pdfs, Comparator.comparing((File f) -> !f.getName().startsWith("IADK")).thenComparing(File::getName));
        File chosen = pdfs[0];
        if (pdfs.length > 1) {
            String[] names = Arrays.stream(pdfs).map(File::getName).toArray(String[]::new);
            Object selected = JOptionPane.showInputDialog(parent, "Manual to open:", "Tool manual",
                    JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
            if (selected == null)
                return;
            chosen = new File(doc, selected.toString());
        }
        try {
            if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN))
                throw new IOException("the system cannot open files from Java");
            Desktop.getDesktop().open(chosen);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(parent, "Cannot open " + chosen.getAbsolutePath() + " (" + ex.getMessage()
                    + ").\nOpen it with a PDF viewer.", "Tool manual", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** The doc folder of the installation: the editor runs in editor/, next to it. */
    static File docFolder() {
        for (String path : new String[] {"../doc", "doc"}) {
            File f = new File(path).getAbsoluteFile();
            if (f.isDirectory())
                return f;
        }
        return null;
    }
}
