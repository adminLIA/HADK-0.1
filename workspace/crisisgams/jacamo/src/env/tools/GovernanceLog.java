// Written by hand (crisisgams, the HADK demonstration): the governance log of
// the demonstration. It shows, in a window beside the city map, the lines the
// run prints about governance, so that the audience sees what the gate does:
//
//   [harness]  the gate: commissions, tool calls, refusals and confirmations
//   [map]      the city map: dangers marked and public alerts sent
//   [director] the crisis director: what they are asked and what they answer
//   [script]   the script that presses the buttons of the users (CRISIS_SCRIPT)
//
// It only mirrors what already goes to the console: nothing of the system
// depends on it.
package tools;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

final class GovernanceLog {

    private static JTextArea area;

    private GovernanceLog() {
    }

    /** Opens the window and mirrors into it the lines of the governance of the run. */
    static synchronized void start() {
        if (area != null)
            return;
        area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Governance log");
            frame.getContentPane().setLayout(new BorderLayout());
            frame.getContentPane().add(new JScrollPane(area), BorderLayout.CENTER);
            Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
            frame.setSize(new Dimension(640, 500));
            frame.setLocation(Math.max(0, dim.width / 2 - 660), dim.height / 2);
            frame.setVisible(true);
        });
        PrintStream console = new PrintStream(new FileOutputStream(FileDescriptor.out), true);
        System.setOut(new PrintStream(console, true) {
            @Override
            public void println(String line) {
                super.println(line);
                show(line);
            }
        });
    }

    private static void show(String line) {
        if (line == null || !line.startsWith("["))
            return;
        String kind = line.substring(0, Math.min(line.length(), line.indexOf(']') + 1));
        if (!kind.equals("[harness]") && !kind.equals("[map]") && !kind.equals("[director]")
                && !kind.equals("[script]"))
            return;
        SwingUtilities.invokeLater(() -> {
            area.append(line + "\n");
            area.setCaretPosition(area.getDocument().getLength());
        });
    }
}
