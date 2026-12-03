/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.extension;

/**
 * Optional interface for code generators that should only appear in the
 * Code Generator menu when a specific IDE profile is active.
 * Implement this alongside {@link BasicCodeGenerator} to gate visibility.
 */
public interface ProfileAware {
    /**
     * Returns the profile name required for this generator to be visible,
     * e.g. {@code ProfileManager.PROFILE_AGENTSPEAK}.
     */
    String getRequiredProfile();

    /**
     * Returns the profiles in which this generator is visible: any of them
     * makes it visible. By default only {@link #getRequiredProfile()}.
     */
    default String[] getRequiredProfiles() {
        return new String[] { getRequiredProfile() };
    }
}
