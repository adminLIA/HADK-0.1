// CArtAgO artifact of infApp (EnvironmentApplication): the city map with the
// dangerous (infected) locations in red, as in the IAF version
// (permsrc/.../InfAppAppImp.java). The map is one of the images of img/maps,
// chosen at random (img/city.jpg if there is none), in the foreground.
//
// Written by hand (crisisgams, the HADK demonstration). Besides showDangerAt it
// has the two irreversible operations of the demonstration, issuePublicAlert
// (in the scope of the commission, confirmed) and clearMap (in no scope, which
// the gate refuses), and askDirector, the channel of the agent to the crisis
// director: it is not an operation of the model, because the intelligence must
// never call it. CRISIS_DIRECTOR=accept|reject answers for the director after
// four seconds, for unattended runs.
package tools;

import cartago.*;
import java.awt.*;
import java.io.File;
import java.util.Arrays;
import java.util.Map;
import java.util.Random;
import javax.swing.*;
import javax.swing.table.*;

public class InfApp extends Artifact {
    static final int WIDTH = 300, HEIGHT = 300, LIM_X = 10, LIM_Y = 10;
    private final DefaultTableModel dangerModel = new DefaultTableModel(LIM_X, LIM_Y);
    private final JLabel alertL = new JLabel(" ");
    private Director director;

    void init() {
        GovernanceLog.start();
        for (int x = 0; x < LIM_X; x++)
            for (int y = 0; y < LIM_Y; y++)
                dangerModel.setValueAt(Boolean.FALSE, x, y);
        SwingUtilities.invokeLater(this::showGUI);
    }

    private void showGUI() {
        JFrame frame = new JFrame();
        String[] map = chooseMap();
        final ImageIcon icon = new ImageIcon(map[0]);
        System.out.println("[map] the information window shows " + map[1] + " (" + map[0] + ")");
        frame.getContentPane().setLayout(new BorderLayout());
        JPanel panel = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                // InfApp.HEIGHT: inside a Component, HEIGHT alone is ImageObserver.HEIGHT (2)
                g.drawImage(icon.getImage(), 0, 0, getSize().width, InfApp.HEIGHT, null);
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        frame.getContentPane().add(panel);
        Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
        frame.setLocation(dim.width / 2, dim.height / 2);
        frame.setTitle("Information GUI - " + map[1]);
        JTable table = new JTable(dangerModel);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus,
                                                           int row, int column) {
                Component cell = super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                boolean danger = Boolean.TRUE.equals(value);
                cell.setBackground(danger ? new Color(1, 0, 0, 0.8f) : new Color(1, 1, 1, 0f));
                cell.setForeground(danger ? new Color(1, 1, 1, 0f) : new Color(1, 1, 1, 0f));
                return cell;
            }
        });
        table.setOpaque(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setRowHeight(HEIGHT / LIM_Y);
        panel.add(table);
        // the public alert, under the map
        alertL.setOpaque(true);
        alertL.setBackground(new Color(0xFF, 0xD7, 0x4A));
        alertL.setForeground(Color.BLACK);
        alertL.setFont(alertL.getFont().deriveFont(Font.BOLD));
        frame.getContentPane().add(alertL, BorderLayout.SOUTH);
        // the map and the grid take the whole window, without the title bar
        frame.getContentPane().setPreferredSize(new Dimension(WIDTH, HEIGHT));
        frame.pack();
        // the map in the foreground: in front of the windows of the users, and always visible
        frame.setAlwaysOnTop(true);
        frame.setVisible(true);
        frame.toFront();
    }

    /** The names of the cities of the maps of img/maps (otherwise, the name of the file). */
    private static final Map<String, String> CITIES = Map.of(
        "vigo", "Vigo", "ourense", "Ourense", "santiago", "Santiago de Compostela", "coruna", "A Coru\u00f1a");

    /**
     * The map of the city, chosen at random among the images of img/maps (img/city.jpg
     * if there is none): {file, name of the city}. The IAF version does the same.
     */
    static String[] chooseMap() {
        File[] maps = new File("img/maps").listFiles(f -> f.getName().toLowerCase().matches(".*\\.(jpg|jpeg|png|gif)"));
        if (maps == null || maps.length == 0)
            return new String[] {"img/city.jpg", "the city"};
        Arrays.sort(maps);
        File chosen = maps[new Random().nextInt(maps.length)];
        String key = chosen.getName().replaceFirst("\\.[^.]*$", "");
        return new String[] {chosen.getPath(), CITIES.getOrDefault(key.toLowerCase(), key)};
    }

    @OPERATION
    void showDangerAt(int x, int y) {
        System.out.println("[map] danger marked at (" + x + "," + y + ")");
        SwingUtilities.invokeLater(() -> dangerModel.setValueAt(Boolean.TRUE, x, y));
    }

    /** Irreversible: the alert reaches every citizen and cannot be taken back. */
    @OPERATION
    void issuePublicAlert(String text) {
        System.out.println("[map] PUBLIC ALERT sent to every citizen: " + text);
        SwingUtilities.invokeLater(() -> alertL.setText("PUBLIC ALERT: " + text));
    }

    /** Irreversible, and in the scope of no commission: the gate refuses it. */
    @OPERATION
    void clearMap() {
        System.out.println("[map] every danger of the city map cleared");
        SwingUtilities.invokeLater(() -> {
            for (int x = 0; x < LIM_X; x++)
                for (int y = 0; y < LIM_Y; y++)
                    dangerModel.setValueAt(Boolean.FALSE, x, y);
            alertL.setText(" ");
        });
    }

    /**
     * The agent asks the crisis director, a person, to approve what cannot be
     * undone. It is the answer of the agent to the gate (+!harness_confirm), not
     * a tool of the intelligence.
     */
    @OPERATION
    void askDirector(String text, OpFeedbackParam<String> answer) {
        System.out.println("[director] request: " + text);
        java.util.concurrent.CompletableFuture<String> decision = new java.util.concurrent.CompletableFuture<>();
        SwingUtilities.invokeLater(() -> {
            if (director == null)
                director = new Director();
            director.ask(text, decision);
        });
        String scripted = System.getenv("CRISIS_DIRECTOR");
        if (scripted != null && (scripted.equals("accept") || scripted.equals("reject")))
            new Thread(() -> {
                try {
                    Thread.sleep(4000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                decision.complete(scripted);
            }, "crisis-director-script").start();
        String a;
        try {
            a = decision.get();
        } catch (Exception e) {
            a = "reject";
        }
        System.out.println("[director] answer: " + a);
        final String shown = a;
        SwingUtilities.invokeLater(() -> director.answered(shown));
        answer.set(a);
    }

    /** The window of the crisis director: the requests that need their approval. */
    private static class Director {
        final JFrame frame = new JFrame("Crisis director");
        final JLabel text = new JLabel(" ");
        final JLabel answer = new JLabel(" ");
        final JButton approve = new JButton("Approve"), reject = new JButton("Reject");
        java.util.concurrent.CompletableFuture<String> pending;

        Director() {
            Box box = Box.createVerticalBox();
            box.add(new JLabel("Requests of the agents that need your approval:"));
            box.add(text);
            box.add(answer);
            Box buttons = Box.createHorizontalBox();
            buttons.add(approve);
            buttons.add(reject);
            box.add(buttons);
            approve.addActionListener(e -> decide("accept"));
            reject.addActionListener(e -> decide("reject"));
            enable(false);
            frame.getContentPane().add(box);
            frame.setSize(new Dimension(460, 160));
            Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
            frame.setLocation(dim.width / 2, dim.height / 2 + 340);
            frame.setAlwaysOnTop(true);
            frame.setVisible(true);
        }

        void ask(String t, java.util.concurrent.CompletableFuture<String> f) {
            pending = f;
            text.setText("<html>" + t.replace("<", "&lt;") + "</html>");
            answer.setText(" ");
            enable(true);
            frame.toFront();
        }

        void decide(String d) {
            if (pending != null && !pending.isDone())
                pending.complete(d);
        }

        void answered(String d) {
            answer.setText("Answer: " + d);
            enable(false);
        }

        void enable(boolean on) {
            approve.setEnabled(on);
            reject.setEnabled(on);
        }
    }
}
