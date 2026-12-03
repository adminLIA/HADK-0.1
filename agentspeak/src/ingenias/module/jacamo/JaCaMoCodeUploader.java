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

/** CodeUploader (AgentSpeak): Uploads to the model the rules written in the .asl of the JaCaMo project: they become the code components (CDUsesCode) of their plans, tasks and agents. */
public class JaCaMoCodeUploader extends BasicToolImp implements ProfileAware {

    public JaCaMoCodeUploader(Browser browser) {
        super(browser);
    }

    public JaCaMoCodeUploader(String file) throws Exception {
        super(file);
    }

    @Override
    public String getName() {
        return "CodeUploader (AgentSpeak)";
    }

    @Override
    public String getDescription() {
        return "Uploads to the model the rules written in the .asl of the JaCaMo project: they become the code components (CDUsesCode) of their plans, tasks and agents";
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
        JaCaMoTools.run(getName(), JaCaMoSync.Scope.CODE, getBrowser(), getProperties(), editorResources);
    }
}
