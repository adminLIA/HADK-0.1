// CArtAgO artifact of infApp (EnvironmentApplication): the city map with the
// dangerous (infected) locations in red, as in the IAF version
// (permsrc/.../InfAppAppImp.java). The map is one of the images of img/maps,
// chosen at random (img/city.jpg if there is none), in the foreground.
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

    void init() {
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
        SwingUtilities.invokeLater(() -> dangerModel.setValueAt(Boolean.TRUE, x, y));
    }
}
