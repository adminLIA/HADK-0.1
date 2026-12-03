// CArtAgO artifact of userApp (EnvironmentApplication): the window of each user,
// as in the IAF version (permsrc/.../UserAppAppImp.java). The window of a
// coordinator agent appears the first time the agent uses the artifact; its
// buttons leave their events in a queue, and an internal operation of the
// artifact signals them to the agent of the window:
//     signal(agent, "updateE", x, y);    signal(agent, "needHelpE", x, y);
//     signal(agent, "canHelpE", x, y);   signal(agent, "noneE", x, y);
package tools;

import cartago.*;
import java.awt.*;
import javax.swing.*;

public class UserApp extends Artifact {
    static final int LIM_X = 10, LIM_Y = 10;
    private static int xcolumn = 0, ycolumn = 0;
    private final java.util.Map<String, Window> windows = new java.util.HashMap<>();
    /** The events of the buttons: {agent, event, x, y}. */
    private final java.util.concurrent.ConcurrentLinkedQueue<Object[]> events = new java.util.concurrent.ConcurrentLinkedQueue<>();

    void init() {
        execInternalOp("deliver");
    }

    /** Signals the events of the buttons to the agents of their windows. */
    @INTERNAL_OPERATION
    void deliver() {
        while (true) {
            Object[] e = events.poll();
            if (e == null) {
                await_time(100);
                continue;
            }
            AgentId agent = (AgentId) e[0];
            int x = (Integer) e[2], y = (Integer) e[3];
            switch ((String) e[1]) {
                case "update": signal(agent, "updateE", x, y); break;
                case "needHelp": signal(agent, "needHelpE", x, y); break;
                case "canHelp": signal(agent, "canHelpE", x, y); break;
                default: signal(agent, "noneE", x, y);
            }
        }
    }

    @OPERATION
    void showLocation(int x, int y) {
        window(getCurrentOpAgentId()).location(x, y);
    }

    @OPERATION
    void showMsg(String msg) {
        window(getCurrentOpAgentId()).msg(msg);
    }

    private Window window(AgentId agent) {
        return windows.computeIfAbsent(agent.getAgentName(), n -> new Window(agent));
    }

    private static synchronized Point nextPoint() {
        Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
        Point p = new Point(xcolumn * (dim.width / 5), ycolumn * (dim.height / 3));
        if (xcolumn + 1 == 5)
            ycolumn = (ycolumn + 1) % 3;
        xcolumn = (xcolumn + 1) % 5;
        return p;
    }

    /** The window of a user: its location and the buttons of its state. */
    private class Window {
        final AgentId agent;
        final JFrame frame = new JFrame();
        final JTextField xT = new JTextField("0"), yT = new JTextField("0");
        final JLabel msgL = new JLabel("");

        Window(AgentId agent) {
            this.agent = agent;
            SwingUtilities.invokeLater(() -> {
                frame.setLocation(nextPoint());
                frame.setTitle(agent.getAgentName() + " - User GUI");
                Box box = Box.createVerticalBox();
                frame.getContentPane().add(box);
                box.add(new JLabel("agent: " + agent.getAgentName()));
                Box loc = Box.createHorizontalBox();
                loc.setMaximumSize(new Dimension(300, 20));
                loc.add(new JLabel("Location. X:"));
                loc.add(xT);
                loc.add(new JLabel("Y:"));
                loc.add(yT);
                box.add(loc);
                JButton updateB = new JButton("Update Location"), needHelpB = new JButton("Need Help"),
                        canHelpB = new JButton("Can Help "), noneB = new JButton("  None   ");
                box.add(updateB);
                box.add(needHelpB);
                box.add(canHelpB);
                box.add(noneB);
                box.add(msgL);
                updateB.addActionListener(e -> button("update"));
                needHelpB.addActionListener(e -> button("needHelp"));
                canHelpB.addActionListener(e -> button("canHelp"));
                noneB.addActionListener(e -> button("none"));
                frame.setSize(new Dimension(300, 300));
                frame.setVisible(true);
            });
        }

        /** A button: the event, with the location, to the agent of the window. */
        void button(String which) {
            int x, y;
            try {
                x = Integer.parseInt(xT.getText().trim());
                y = Integer.parseInt(yT.getText().trim());
            } catch (NumberFormatException e) {
                x = -1;
                y = -1;
            }
            if (x < 0 || x >= LIM_X || y < 0 || y >= LIM_Y) {
                msgL.setText("Not Valid Location");
                return;
            }
            msgL.setText("");
            events.add(new Object[] {agent, which, x, y});
        }

        void location(int x, int y) {
            SwingUtilities.invokeLater(() -> {
                xT.setText("" + x);
                yT.setText("" + y);
            });
        }

        void msg(String m) {
            SwingUtilities.invokeLater(() -> msgL.setText(m));
        }
    }
}
