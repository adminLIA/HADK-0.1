/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.module.jacamo;

import ingenias.editor.ProfileManager;
import ingenias.editor.ProjectProperty;
import ingenias.editor.extension.BasicToolImp;
import ingenias.editor.extension.ProfileAware;
import ingenias.generator.browser.Browser;

import java.util.Vector;

/** Code synchronizer (AgentSpeak): Updates the model from the code of the JaCaMo project: the rules of the .asl (code components of plans, tasks and agents) and the operations and observable properties of the artifacts and internal actions, in Java or in the Python modules of src/python. */
public class JaCaMoCodeSynchronizer extends BasicToolImp implements ProfileAware {

    public JaCaMoCodeSynchronizer(Browser browser) {
        super(browser);
    }

    public JaCaMoCodeSynchronizer(String file) throws Exception {
        super(file);
    }

    @Override
    public String getName() {
        return "Code synchronizer (AgentSpeak)";
    }

    @Override
    public String getDescription() {
        return "Updates the model from the code of the JaCaMo project: the rules of the .asl (code components of plans, tasks and agents) and the operations and observable properties of the artifacts and internal actions, in Java or in the Python modules of src/python";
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
        JaCaMoTools.run(getName(), JaCaMoSync.Scope.ALL, getBrowser(), getProperties(), editorResources);
    }
}
