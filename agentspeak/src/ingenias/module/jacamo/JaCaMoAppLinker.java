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

/** AppLinker (AgentSpeak): Updates the EnvironmentApplications and InternalApplications with the operations and observable properties of the artifacts and internal actions of the JaCaMo project, in Java or in the Python modules of src/python (a module not linked yet gets an INGENIASComponent in Python). */
public class JaCaMoAppLinker extends BasicToolImp implements ProfileAware {

    public JaCaMoAppLinker(Browser browser) {
        super(browser);
    }

    public JaCaMoAppLinker(String file) throws Exception {
        super(file);
    }

    @Override
    public String getName() {
        return "AppLinker (AgentSpeak)";
    }

    @Override
    public String getDescription() {
        return "Updates the EnvironmentApplications and InternalApplications with the operations and observable properties of the artifacts and internal actions of the JaCaMo project, in Java or in the Python modules of src/python (a module not linked yet gets an INGENIASComponent in Python)";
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
        JaCaMoTools.run(getName(), JaCaMoSync.Scope.ENVIRONMENT, getBrowser(), getProperties(), editorResources);
    }
}
