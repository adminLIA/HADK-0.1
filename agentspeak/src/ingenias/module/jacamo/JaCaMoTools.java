/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.jacamo;

import ingenias.editor.GUIResources;
import ingenias.editor.Log;
import ingenias.editor.ProjectProperty;
import ingenias.generator.browser.Browser;

import ingenias.editor.assistant.ProjectHistory;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import javax.swing.SwingUtilities;

/** What the AgentSpeak synchronizers share: finding the project, asking and applying. */
final class JaCaMoTools {

    /** Key of the project folder in the properties of the AgentSpeak generator. */
    static final String PROJECT_PROPERTY = "Jason/JaCaMo AgentSpeak generator:asproject";

    private JaCaMoTools() {}

    /** The JaCaMo project of the specification (see JaCaMoNames.projectFolder). */
    static File project(Browser browser, Properties properties) {
        Object pp = properties.get(PROJECT_PROPERTY);
        String configured = pp instanceof ProjectProperty ? ((ProjectProperty) pp).value : null;
        return JaCaMoNames.projectFolder(browser, configured);
    }

    /** The changes proposed, applied or not, in the history of the project. */
    private static void record(Browser browser, String module, File project, List<Change> changes,
                               boolean accepted, String report) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Change c : changes)
            list.add(ProjectHistory.change(c.kind.label, c.description, c.selected));
        ProjectHistory.sync(browser.getProjectFilePath(), module, project, list, accepted, report);
    }

    /** Analyses, asks the user (in the editor) and applies the selected changes. */
    static void run(String module, JaCaMoSync.Scope scope, Browser browser, Properties properties,
                    GUIResources resources) {
        try {
            File project = project(browser, properties);
            if (project == null) {
                Log.getInstance().logERROR(module + ": the specification has not been saved yet, so its JaCaMo "
                        + "project (next to it) is unknown. Save it and generate the code first");
                return;
            }
            JaCaMoSync sync = new JaCaMoSync(browser, project, resources);
            List<Change> changes = sync.analyse(scope);
            if (changes.isEmpty()) {
                Log.getInstance().log(module + ": the model is up to date with the code of " + project);
                return;
            }
            if (resources != null) {
                boolean[] ok = new boolean[1];
                SwingUtilities.invokeAndWait(() ->
                        ok[0] = ChangesDialog.confirm(resources.getMainFrame(), module, changes));
                if (!ok[0]) {
                    Log.getInstance().log(module + ": cancelled, nothing was changed");
                    record(browser, module, project, changes, false, null);
                    return;
                }
                String[] report = new String[1];
                SwingUtilities.invokeAndWait(() -> Log.getInstance().log(report[0] = sync.apply(changes, module, resources)));
                record(browser, module, project, changes, true, report[0]);
            } else {
                String report = sync.apply(changes, module, null);
                Log.getInstance().log(report);
                record(browser, module, project, changes, true, report);
            }
        } catch (Exception e) {
            Log.getInstance().logERROR(module + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
