/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Singleton that tracks the active IDE modelling profile.
 * Profiles gate which code generators are visible in the Code Generator menu.
 */
public class ProfileManager {

    // names of the profiles defined in editor/configs/*.xml (<name> element)
    public static final String PROFILE_INGENIAS   = "Full INGENIAS";
    public static final String PROFILE_IAF        = "IAF";
    public static final String PROFILE_AGENTSPEAK = "AgentSpeak";

    private static String activeProfile = PROFILE_INGENIAS;
    /** Entities and relationships the active profile offers in each diagram type. */
    private static ingenias.editor.filters.DiagramFilter activeFilter;
    private static final List<Consumer<String>> listeners = new ArrayList<>();

    private ProfileManager() {}

    public static String getActiveProfile() {
        return activeProfile;
    }

    public static void setActiveProfile(String profile) {
        activeProfile = profile == null ? PROFILE_INGENIAS : profile;
        for (Consumer<String> l : listeners) {
            try { l.accept(activeProfile); } catch (Exception ignored) {}
        }
    }

    public static ingenias.editor.filters.DiagramFilter getActiveFilter() {
        return activeFilter;
    }

    public static void setActiveFilter(ingenias.editor.filters.DiagramFilter filter) {
        activeFilter = filter;
    }

    public static boolean isActive(String profile) {
        return activeProfile.equalsIgnoreCase(profile);
    }

    /** True if the active profile is any of the given ones. */
    public static boolean isAnyActive(String... profiles) {
        for (String profile : profiles) {
            if (isActive(profile))
                return true;
        }
        return false;
    }

    /** Register a callback that fires whenever the active profile changes. */
    public static void addListener(Consumer<String> listener) {
        listeners.add(listener);
    }
}
