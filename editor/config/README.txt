AI agents of the editor
=======================

agents-default.json
    Agents that each user of this installation gets the first time they start
    the editor. Edit it before deploying the IDK to change them (same format
    as the files of users/; leave "id" out so that each user gets new ids).
    If it is missing, users start with one Claude Code agent.
    The defaults are three Claude Code agents: "Claude", which follows the
    active profile, and "Asistente JaCaMo" and "Asistente IAF", which always
    speak of their profile; each user decides which ones to use (and can
    remove the others). The distribution of a profile only has the agents
    with no context and those of its profile (see dist in build.gradle).
    Users who already have agents add the defaults with the
    "Predeterminados..." button of Preferences > "Agentes de IA...".

"context" of an agent
    What the agent is told the user works with (its system prompt, and the
    folders of the project it is given): "" follows the active profile of the
    editor (read on every message), "ingenias" Full INGENIAS, "iaf" the IAF
    (Java/JADE: gensrc, permsrc), "agentspeak" Jason/JaCaMo (.asl, CArtAgO
    artifacts, Moise organisations, .jcm). It is the "Contexto" of the agent
    in the editor.

"keepHistory" of an agent
    true (the default) keeps its conversations in the folder history/ of the
    project (next to spec/), and, while some agent has it, the history of
    the project: saves, generations and changes of the synchronizers, with a
    copy of each specification saved. It is "Guardar la conversación y el
    historial en el proyecto" in the editor. The history goes with the
    project when it is shared: deploy with false to leave it off.

"gitHistory" of an agent
    With keepHistory, true makes each project a git repository with a commit
    after each event (git init the first time, unless it is inside another
    repository). False by default; it needs git. It is "Versionar además el
    proyecto con git" in the editor.

users/<user>/agents.json
    Agents of each user, created on their first start and changed from
    Preferences > "Agentes de IA..." in the editor. Readable only by their
    owner (they may hold API keys). To deploy the IDK, use "./gradlew dist"
    in the root folder: its zip leaves these folders out.

Users need write permission on users/ to keep their own agents (on a shared
installation: chmod 1777 editor/config/users, so that each user can create
only their own folder). Without it they get the default agents, but changes
cannot be saved.

The "claude-code" agents use the claude program (Claude Code). When it is not
installed and ANTHROPIC_API_KEY is set, they use the Anthropic API instead.

Examples of other agents (inside the "agents" list):

    { "name": "Ollama", "type": "openai", "model": "llama3.1",
      "url": "http://localhost:11434/v1/chat/completions" }

    { "name": "Claude API", "type": "anthropic", "model": "claude-sonnet-5",
      "apiKeyEnv": "ANTHROPIC_API_KEY" }

    { "name": "Codex", "type": "cli", "command": "codex", "args": "exec {prompt}" }
