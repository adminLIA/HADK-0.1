/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.assistant;

import java.awt.Component;
import java.awt.Window;
import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/**
 * Keeps one tab per configured agent in a tabbed pane, after the tabs already
 * there. Tabs are added, renamed, reordered and removed whenever the agents of
 * the user change, without restarting the editor.
 */
public class AgentTabs {

    private final JTabbedPane pane;
    private final Supplier<File> specFile;
    private final Window owner;

    public AgentTabs(JTabbedPane pane, Supplier<File> specFile, Window owner) {
        this.pane = pane;
        this.specFile = specFile;
        this.owner = owner;
        sync();
        AgentStore.addListener(() -> SwingUtilities.invokeLater(this::sync));
    }

    /** Opens the agent manager (Preferences menu and "Configurar…" button of each tab). */
    public void openManager(String selectId) {
        AgentManagerDialog.open(owner, selectId);
    }

    private void sync() {
        List<AgentConfig> agents = AgentStore.getAgents();
        Set<String> ids = new HashSet<>();
        for (AgentConfig a : agents)
            ids.add(a.id);

        // remove the tabs of deleted agents
        for (int i = pane.getTabCount() - 1; i >= 0; i--) {
            Component c = pane.getComponentAt(i);
            if (c instanceof AgentPanel && !ids.contains(((AgentPanel) c).getAgentId())) {
                ((AgentPanel) c).dispose();
                pane.removeTabAt(i);
            }
        }

        // agent tabs go after the other tabs, in the order of the configuration
        int first = 0;
        while (first < pane.getTabCount() && !(pane.getComponentAt(first) instanceof AgentPanel))
            first++;
        for (int k = 0; k < agents.size(); k++) {
            AgentConfig a = agents.get(k);
            int pos = Math.min(first + k, pane.getTabCount());
            AgentPanel panel = findPanel(a.id);
            if (panel == null) {
                final String id = a.id;
                panel = new AgentPanel(a, specFile, () -> openManager(id));
                pane.insertTab(a.name, null, panel, a.type.label, pos);
            } else {
                panel.setConfig(a);
                int cur = pane.indexOfComponent(panel);
                if (cur != pos) {
                    pane.removeTabAt(cur);
                    pane.insertTab(a.name, null, panel, a.type.label, Math.min(pos, pane.getTabCount()));
                }
                int idx = pane.indexOfComponent(panel);
                pane.setTitleAt(idx, a.name);
                pane.setToolTipTextAt(idx, a.type.label);
            }
        }
    }

    private AgentPanel findPanel(String id) {
        for (int i = 0; i < pane.getTabCount(); i++) {
            Component c = pane.getComponentAt(i);
            if (c instanceof AgentPanel && ((AgentPanel) c).getAgentId().equals(id))
                return (AgentPanel) c;
        }
        return null;
    }
}
