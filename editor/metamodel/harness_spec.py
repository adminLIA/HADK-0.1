"""
The harness extension of the IADK metamodel (HADK): the BDI agent as the
harness of agentic intelligences and simulated personas.

Source: the proposal "Extensión del IADK: el agente BDI como arnés de
inteligencias agénticas y personas simuladas" (2026-11-26). The names of the
proposal (in Spanish, P2 concepts) are given beside each element; the editor
uses English identifiers, like the rest of the metamodel. See
doc/hadk/HADK-metamodel.md.

Every entity also has the Description of INGENIASObject. Attribute kinds:
"text" (one line), "area" (several lines) and a list of
values (a choice; the first one is the default).
"""

# ── entities ────────────────────────────────────────────────────────────────

ENTITIES = {
    "AgenticCapability": dict(
        proposal="AgenticCapability (Inteligencia)",
        help="An agentic intelligence that a BDI agent governs (HGoverns): the agent is its "
             "outer harness (it chooses it, projects its context, limits its tools to the "
             "ones its role allows, confirms the irreversible actions and verifies the result "
             "against the goal); the engine is its inner harness. Kind: generic (open tasks, "
             "escalation), particular (specialised with skills or a smaller scope) or persona "
             "(it gives voice and judgement to a simulated Persona).",
        attrs=[("Kind", ["particular", "generic", "persona"]),
               ("Engine", ["LangChain4j", "OpenHands", "ADK-Java", "SpringAI", "PydanticAI"]),
               ("MaxIterations", "text"),
               ("CostBudget", "text"),
               ("Timeout", "text"),
               ("NestedDelegation", ["forbidden", "visible"])],
        letter="AI", color=(37, 99, 235)),
    "Persona": dict(
        proposal="Persona",
        help="A simulated person in their professional or daily life. The BDI agent that "
             "represents it (HRepresents) holds its goals, routine, role and norms; an "
             "intelligence of kind persona (HEmbodies) gives it plausibility. Everything it "
             "produces is marked as simulated (Disclosure); a real person needs consent.",
        attrs=[("Profile", "area"), ("Traits", "text"), ("Values", "text"),
               ("DailyRoutine", "area"), ("Biography", "area"),
               ("Provenance", ["synthetic", "realPerson"]), ("Consent", "text"),
               ("Disclosure", ["yes"]), ("PlausibilityCriteria", "area")],
        letter="P", color=(219, 39, 119)),
    "LLMModel": dict(
        proposal="LLMModel (atributos de LLMCapability)",
        help="A language model that several intelligences can use (HUsesModel). The key is "
             "never written: ApiKeyVariable is the name of the environment variable that "
             "holds it.",
        attrs=[("Provider", ["anthropic", "openai", "ollama", "emulator"]), ("Model", "text"),
               ("BaseUrl", "text"), ("ApiKeyVariable", "text"), ("Temperature", "text")],
        letter="M", color=(124, 58, 237)),
    "Skill": dict(
        proposal="Skill",
        help="Instructions or knowledge that specialise a particular intelligence "
             "(HLoadsSkill). Content is a Markdown file of the project.",
        attrs=[("Name", "text"), ("Content", "text"), ("Triggers", "text")],
        letter="S", color=(5, 150, 105)),
    "Commission": dict(
        proposal="Commission (Comisión, Def. 4)",
        help="A bounded order of a task of the agent (HIssues) to an intelligence "
             "(HAssignedTo): the goal it serves (HServes), its context (HProjects), its scope "
             "of tools (HScope), what must be confirmed (HUnderPolicy), the shape of its "
             "outcome (HProduces) and its budget. If its verification fails, the next attempt "
             "is the commission it escalates to (HEscalatesTo). For a persona, each "
             "intervention (talking, deciding) is a commission.",
        attrs=[("Budget", "text"), ("Timeout", "text"), ("EscalationOrder", "text")],
        letter="C", color=(234, 88, 12)),
    "ConfirmationPolicy": dict(
        proposal="ConfirmationPolicy",
        help="Which internal actions of an intelligence are suspended and sent to the agent "
             "that issued the commission so that it deliberates. CoveredTools: operations "
             "(Application.operation, separated by commas) that need confirmation; the "
             "irreversible ones of the scope must be among them (R3).",
        attrs=[("RiskThreshold", ["medium", "low", "high"]), ("CoveredTools", "area"),
               ("DefaultResponse", ["reject"])],
        letter="!", color=(220, 38, 38)),
    "ContextProjection": dict(
        proposal="ContextProvider (ctx_c)",
        help="Which beliefs, resources and memories the intelligence sees, and which it does "
             "not. The memory of a persona is kept by the agent, not by the intelligence.",
        attrs=[("BeliefPatterns", "area"), ("Resources", "text"), ("Excluded", "text"),
               ("TokenBudget", "text"), ("PersonaMemory", "text")],
        letter="ctx", color=(2, 132, 199)),
    "OutcomeSchema": dict(
        proposal="Outcome",
        help="The structured outcome of a commission, turned into beliefs of the agent "
             "annotated with their source (HOutcomeUpdates).",
        attrs=[("Format", ["JavaType", "JSONSchema"]), ("Fields", "area"),
               ("LiteralTemplate", "text"),
               ("SourceAnnotation", ["source(capability)", "source(capability,commission)"])],
        letter="O", color=(77, 124, 15)),
    "Sandbox": dict(
        proposal="Workspace (del arnés)",
        help="Deployment: where the engine of an intelligence runs (HRunsIn, drawn in the "
             "Deployment diagram): in the JVM of the agent that governs it (inProcess), in "
             "another process of the same machine (local), in a container (docker, Image) or "
             "on another node (remote, ServerUrl). An intelligence without a Sandbox runs in "
             "process. (It is not a CArtAgO Workspace: the intelligence never enters the "
             "environment; the agent runs its tools.)",
        attrs=[("Kind", ["inProcess", "local", "docker", "remote"]), ("ServerUrl", "text"),
               ("Image", "text"), ("NetworkIsolation", ["yes", "no"])],
        letter="SB", color=(71, 85, 105)),
    "MCPServer": dict(
        proposal="MCPServer",
        help="An MCP server. Location local: it exposes operations of the environment of "
             "this node as MCP tools (HExposes) for engines outside the JVM, always through "
             "the policy gate (HADK 0.2). Location remote: it is the environment of another "
             "node; the Application it exposes (HExposes, with its Operations) is not a local "
             "artifact, and the agent runs its operations through the server (harness.remote) "
             "when an intelligence calls them, or in its own plans. Transport http: Endpoint "
             "is its URL; stdio: Endpoint is the command that starts it.",
        attrs=[("Location", ["local", "remote"]), ("Transport", ["http", "stdio"]),
               ("Endpoint", "text"), ("TrustLevel", "text"), ("ProtocolVersion", "text")],
        letter="MCP", color=(15, 118, 110)),
}

# ── attributes added to entities of the IADK ────────────────────────────────

EXTENSIONS = {
    # operation of an artifact (AgentSpeak) / method of an Application (IAF): a tool
    "Method": [("EffectClass", ["readOnly", "reversible", "irreversible"]),
               ("ExposeMCP", ["no", "yes"])],
    # the ceiling of what an intelligence governed by the role may touch
    "Role": [("AllowedTools", "area")],
    # a goal served by a commission must be checkable, not only believed
    "Goal": [("VerificationCriterion", "area")],
    # the same model deployed with or without a real LLM
    "DeploymentUnitByType": [("AgentServer", "text"), ("ModelPerEnvironment", "text")],
}

# ── relationships ───────────────────────────────────────────────────────────

APP = ["EnvironmentApplication", "Application"]
N = 2147483647

RELATIONSHIPS = {
    "HGoverns": dict(proposal="AgenteGobierna", src=["Agent"], tgt=["AgenticCapability"],
                     help="The agent is the outer harness of the intelligence."),
    "HRepresents": dict(proposal="AgenteRepresenta", src=["Agent"], tgt=["Persona"],
                        help="The BDI agent is the simulated persona: its goals, its routine as "
                             "plans, its role and its norms."),
    "HEmbodies": dict(proposal="CapacidadEncarna", src=["AgenticCapability"], tgt=["Persona"],
                      help="The intelligence of kind persona gives voice and judgement to the persona."),
    "HUsesModel": dict(proposal="CapacidadUsaModelo", src=["AgenticCapability"], tgt=["LLMModel"],
                       help="The model that runs the intelligence."),
    "HLoadsSkill": dict(proposal="CapacidadCargaSkill", src=["AgenticCapability"], tgt=["Skill"],
                        attrs=[("Order", "text")],
                        help="A skill that specialises a particular intelligence."),
    "HRunsIn": dict(proposal="CapacidadSeEjecutaEn", src=["AgenticCapability"], tgt=["Sandbox"],
                    help="Deployment: where the engine of the intelligence runs."),
    "HMaxScope": dict(proposal="CapacidadAlcanceMax", src=["AgenticCapability"], tgt=APP, operations=True,
                      help="The ceiling of tools (Operations of the application) of the intelligence, "
                           "for any commission."),
    "HIssues": dict(proposal="TareaEmiteComision", src=["Task", "Plan"], tgt=["Commission"],
                    help="The plan of the task commissions the work instead of doing it."),
    "HAssignedTo": dict(proposal="ComisionAsignaA", src=["Commission"], tgt=["AgenticCapability"],
                        help="The intelligence that carries out the commission."),
    "HServes": dict(proposal="ComisionSirve", src=["Commission"], tgt=["Goal"],
                    help="The goal the commission must achieve (like GTSatisfies)."),
    "HScope": dict(proposal="ComisionAlcance", src=["Commission"], tgt=APP, operations=True,
                   help="The tools (Operations of the application) of this commission (U_c)."),
    "HUnderPolicy": dict(proposal="ComisionBajo", src=["Commission"], tgt=["ConfirmationPolicy"],
                         help="Which actions are submitted to the agent."),
    "HProjects": dict(proposal="ComisionProyecta", src=["Commission"], tgt=["ContextProjection"],
                      help="The context the commission receives (ctx_c), memories of a persona included."),
    "HProduces": dict(proposal="ComisionProduce", src=["Commission"], tgt=["OutcomeSchema"],
                      help="The shape of the outcome."),
    "HEscalatesTo": dict(proposal="ComisionEscalaA", src=["Commission"], tgt=["Commission"],
                         attrs=[("Order", "text")],
                         help="The next attempt if the verification fails (from particular to generic)."),
    "HConfirmationEscalatesTo": dict(proposal="ConfirmacionEscalaA", src=["ConfirmationPolicy"], tgt=["Role"],
                                     attrs=[("Threshold", ["high", "medium", "low"])],
                                     help="The human role the agent raises a confirmation to."),
    "HOutcomeUpdates": dict(proposal="ResultadoActualiza", src=["OutcomeSchema"], tgt=["FrameFact"],
                            attrs=[("LiteralTemplate", "text")],
                            help="How the outcome becomes beliefs annotated with their source "
                                 "[source(intelligence)]."),
    "HExposes": dict(proposal="ServidorExpone", src=["MCPServer"], tgt=APP, operations=True,
                     attrs=[("AllowedRoles", "text")],
                     help="The operations (Operations) of the application that the MCP server offers as "
                          "tools: of this node to engines outside the JVM (local server), or of another "
                          "node to the agents of this one (remote server)."),
}

# ── diagrams ────────────────────────────────────────────────────────────────

NEW_ENTITIES = list(ENTITIES)
NEW_RELATIONSHIPS = list(RELATIONSHIPS)

# the new diagram, cloned from the EnvironmentModel
HARNESS = dict(
    name="HarnessModel",
    entities=[e for e in NEW_ENTITIES if e != "Sandbox"] + ["Agent", "Role", "EnvironmentApplication", "Application",
                             "TextNote", "UMLComment"],
    relationships=["HGoverns", "HRepresents", "HEmbodies", "HUsesModel", "HLoadsSkill",
                   "HMaxScope", "HAssignedTo", "HScope", "HUnderPolicy", "HProjects", "HProduces",
                   "HConfirmationEscalatesTo", "HExposes", "UMLAnnotatedElement"],
)

# new elements in the views of the IADK; ex_* = element of that diagram whose
# code is the template of the new ones
EXISTING_DIAGRAMS = {
    "AgentModel": dict(ex_entity="AgentWS", ex_rel="AContainsME",
                       entities=["AgenticCapability", "Persona"],
                       relationships=["HGoverns", "HRepresents"]),
    "TasksAndGoalsModel": dict(ex_entity="ApplicationWS", ex_rel="ContributePositively",
                               entities=["Commission", "AgenticCapability", "OutcomeSchema"],
                               relationships=["HIssues", "HAssignedTo", "HServes", "HEscalatesTo",
                                              "HOutcomeUpdates"]),
    "EnvironmentModel": dict(ex_entity="ApplicationWS", ex_rel="EContainsArtifact",
                             entities=["MCPServer"], relationships=["HExposes"]),
    # deployment: where each intelligence runs, and the MCP servers of other nodes
    "DeployDiagram": dict(ex_entity="DeploymentPackage", ex_rel="DefinesDeployment",
                          entities=["Sandbox", "AgenticCapability", "MCPServer"],
                          relationships=["HRunsIn"]),
}
