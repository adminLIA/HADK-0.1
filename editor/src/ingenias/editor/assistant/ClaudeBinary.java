/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.assistant;

import java.io.File;
import java.nio.charset.StandardCharsets;

/** Finds the Claude Code program (claude) for agents that do not give its path. */
final class ClaudeBinary {

    private ClaudeBinary() {}

    /**
     * Tries, in order: "claude" on the PATH, a login shell's `which claude`
     * (PATH set in ~/.zshrc etc.), and the usual install locations, including
     * the binary bundled with the VS Code extension. Returns null if none works.
     */
    static String find() {
        String found = tryClaude("claude");
        if (found != null)
            return found;

        for (String shell : new String[] {"/bin/zsh", "/bin/bash"}) {
            if (!new File(shell).canExecute())
                continue;
            try {
                ProcessBuilder pb = new ProcessBuilder(shell, "-l", "-c", "which claude");
                pb.redirectErrorStream(true);
                Process p = pb.start();
                String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
                p.waitFor();
                if (!out.isEmpty() && new File(out).canExecute() && (found = tryClaude(out)) != null)
                    return found;
            } catch (Exception ignored) {
                // try the next one
            }
        }

        String home = System.getProperty("user.home");
        String[] candidates = {
            home + "/.local/bin/claude",
            "/opt/homebrew/bin/claude",
            "/usr/local/bin/claude",
            home + "/.npm-global/bin/claude",
            home + "/.vscode/extensions",
        };
        for (String path : candidates) {
            File f = new File(path);
            if (f.isDirectory()) {
                // anthropic.claude-code-<version>/resources/native-binary/claude, newest first
                File[] exts = f.listFiles(c -> c.isDirectory() && c.getName().startsWith("anthropic.claude-code"));
                if (exts != null) {
                    java.util.Arrays.sort(exts, (a, b) -> b.getName().compareTo(a.getName()));
                    for (File ext : exts)
                        if ((found = tryClaude(new File(ext, "resources/native-binary/claude").getPath())) != null)
                            return found;
                }
            } else if ((found = tryClaude(path)) != null) {
                return found;
            }
        }
        return null;
    }

    /** Runs `binary --version`; returns the binary if it works. */
    private static String tryClaude(String binary) {
        try {
            ProcessBuilder pb = new ProcessBuilder(binary, "--version");
            pb.redirectErrorStream(true);
            Process p = pb.start();
            p.getInputStream().readAllBytes();
            return p.waitFor() == 0 ? binary : null;
        } catch (Exception e) {
            return null;
        }
    }
}
