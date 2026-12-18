# HADK 0.1 — the harness metamodel

HADK extends IADK 1.0 with the proposal *Extensión del IADK: el agente BDI como
arnés de inteligencias agénticas y personas simuladas* (2026-11-26). A BDI agent
(JaCaMo or IAF) is the **outer harness** of agentic intelligences: it chooses
the intelligence, projects its context, limits its tools to the ones its role
allows, confirms the irreversible actions and verifies the result against the
goal. The engine of each intelligence is its **inner harness**.

Version 0.1 covers the metamodel in the editor, the well-formedness rules
R1–R11 (and R13, R14 of the deployment), the generation for the AgentSpeak
(JaCaMo) profile and the environment of other nodes through remote MCP
servers. The IAF generation, OpenHands and the MCP bridge that exposes the
environment of this node are left for 0.2.

## How the metamodel is extended

The editor has no definition file of its metamodel: every element is Java code
spread over many files. `editor/metamodel/extend_metamodel.py` writes that code
from `editor/metamodel/harness_spec.py` by copying the code of an element of the
same kind (the exemplar: `Workspace` for entities, `EJoinsWorkspace` for
relationships, `EnvironmentModel` for the new diagram). It is idempotent; run
it from `editor/` after changing the spec, then `metamodel/make_icons.py` for the
icons, and build.

Every diagram and element is described, in Spanish and English, in
`editor/help/metamodel-help.xml`, and the editor shows it in the language of the
tool (*Preferences > Language*, or the *Español* / *English* buttons of the help
window). It shows it with *Help* in the context menu of each element,
relationship and diagram (and of the project and entities views), with a right
click on a palette button, in the tooltips of the palette and in *Help >
Metamodel help*, which lists and searches them all; the edition dialog of an
element has a blue *Help* button for its type. An `<example profile="AgentSpeak|IAF|HTML"
file="...">` of an entry shows how it is reflected in the code (its texts in both
languages and a `<source>` with the code); `check_help.py` checks them too. The other texts of a new
element (its menu entries, messages) go in English in the sources and in Spanish
in `editor/i18n/es.txt`; `python3 editor/i18n/check_i18n.py` lists those
missing. It adds by itself what a relationship connects, the diagrams
where an element appears and the profiles that use it. After adding an element,
describe it there and run `python3 editor/metamodel/check_help.py`, which fails
if a diagram, palette element or type of the entities view has no description in
both languages.

## Names

The editor uses English identifiers, like the rest of the metamodel; the
relationships take the prefix `H` (harness), as the families `GT`, `WF`, `E`, `A`.

| Proposal | HADK | Diagrams |
| --- | --- | --- |
| AgenticCapability (Inteligencia) | `AgenticCapability` | Harness, Agent, Tasks and Goals, Deployment |
| Persona | `Persona` | Harness, Agent |
| LLMModel | `LLMModel` | Harness |
| Skill | `Skill` | Harness |
| Commission (Comisión) | `Commission` | Harness, Tasks and Goals |
| ConfirmationPolicy | `ConfirmationPolicy` | Harness |
| ContextProjection | `ContextProjection` | Harness |
| OutcomeSchema | `OutcomeSchema` | Harness, Tasks and Goals |
| Workspace (of the harness) | `Sandbox` | Deployment |
| MCPServer | `MCPServer` | Harness, Environment, Deployment |
| AgenteGobierna | `HGoverns` Agent → AgenticCapability | Harness, Agent |
| AgenteRepresenta | `HRepresents` Agent → Persona | Harness, Agent |
| CapacidadEncarna | `HEmbodies` AgenticCapability → Persona | Harness |
| CapacidadUsaModelo | `HUsesModel` AgenticCapability → LLMModel | Harness |
| CapacidadCargaSkill | `HLoadsSkill` AgenticCapability → Skill (Order) | Harness |
| CapacidadSeEjecutaEn | `HRunsIn` AgenticCapability → Sandbox | Deployment |
| CapacidadAlcanceMax | `HMaxScope` AgenticCapability → Application (Operations) | Harness |
| TareaEmiteComision | `HIssues` Task/Plan → Commission | Tasks and Goals |
| ComisionAsignaA | `HAssignedTo` Commission → AgenticCapability | Harness, Tasks and Goals |
| ComisionSirve | `HServes` Commission → Goal | Tasks and Goals |
| ComisionAlcance | `HScope` Commission → Application (Operations) | Harness |
| ComisionBajo | `HUnderPolicy` Commission → ConfirmationPolicy | Harness |
| ComisionProyecta | `HProjects` Commission → ContextProjection | Harness |
| ComisionProduce | `HProduces` Commission → OutcomeSchema | Harness |
| ComisionEscalaA | `HEscalatesTo` Commission → Commission (Order) | Tasks and Goals |
| ConfirmacionEscalaA | `HConfirmationEscalatesTo` ConfirmationPolicy → Role (Threshold) | Harness |
| ResultadoActualiza | `HOutcomeUpdates` OutcomeSchema → FrameFact (LiteralTemplate) | Tasks and Goals |
| ServidorExpone | `HExposes` MCPServer → Application (Operations, AllowedRoles) | Harness, Environment |

Extensions of IADK entities: `Method` (an operation of an artifact) gains
`EffectClass` {readOnly, reversible, irreversible} and `ExposeMCP`; `Role` gains
`AllowedTools`; `Goal` gains `VerificationCriterion`; `DeploymentUnitByType`
gains `AgentServer` and `ModelPerEnvironment`.

## Decisions that differ from the proposal

- **Operations.** The proposal joins commissions and intelligences to an
  "Operación". In the editor, operations are the Methods of an Application,
  not nodes of a diagram, so `HMaxScope`, `HScope` and `HExposes` go to the
  application and choose its operations in their `Operations` attribute, as
  `WFUses` and `EPerceives` already do.
- **`Sandbox`.** The proposal calls it Workspace, but `Workspace` is the
  CArtAgO workspace, a part of the environment where agents use artifacts. A
  `Sandbox` is deployment: where the engine of an intelligence runs (`Kind`
  inProcess, local, docker or remote, with its `Image` or `ServerUrl`). It is
  not a kind of `Workspace`: the intelligence never enters the environment,
  the agent runs its tools. An intelligence without a Sandbox runs in the
  process of its agent.
- **Agent in the Harness Model.** `HGoverns` and `HRepresents` are also drawn
  there, so that the diagram shows who governs each intelligence.
- **Belief of `HOutcomeUpdates`.** A `FrameFact`: the satisfaction beliefs of
  the AgentSpeak profile are an attribute of `GTSatisfies`, not an entity.
- **Deployment.** `Sandbox` and `HRunsIn` are drawn in the Deployment
  diagram (with `AgenticCapability` and `MCPServer`), not in the Harness
  Model. `HConfirmationEscalatesTo` is only drawn in the Harness Model in 0.1.
- **The environment of another node** (not in the proposal). An `MCPServer`
  has a `Location`: local (it exposes the environment of this node to engines
  outside the JVM, 0.2) or remote (it is the environment of another node). The
  `Application` a remote server exposes (`HExposes`, with its `Operations`) is
  not a local artifact: when an intelligence calls one of its operations, the
  gate checks it as any other tool and the agent runs it through the server
  (`harness.remote`); the agent can also use it in its own plans.
- `Description` is the one every entity inherits from `INGENIASObject`.

## Profiles

The Harness Model, and the harness elements of the Deployment diagram, are in
the full profile (`configs/default.xml`) and in the AgentSpeak profile
(`configs/agentspeakFilter.xml`); the IAF profile gets them in 0.2.

## Rules R1–R11, R13 and R14

`ingenias.generator.harness.HarnessRules` checks them before any code is
written; an error stops the generation and every message links to its
element. Interpretations of the proposal:

- **R1** the tools a role allows are its `AllowedTools` or, if empty, the
  Operations of the `WFUses` of the tasks it is responsible for; the issuer is
  the agent responsible for the task (directly, through a role it plays or
  through the plan that contains the task).
- **R4** engines inside the JVM (LangChain4j, ADK-Java, Spring AI) get their
  tools as callbacks of the gate, so it always holds; an engine outside the
  JVM needs every tool of the scope exposed by an `MCPServer`.
- **R8** the sovereignty fallback of the last link: a generic intelligence or
  a confirmation raised to a human role; otherwise a warning.
- **R12** is about adopting an evolved inner harness and is not checked by
  the generator.

Two rules of the deployment that HADK adds:

- **R13 SandboxFitsEngine.** An intelligence runs in one Sandbox at most. An
  engine outside the JVM (OpenHands, PydanticAI) needs a Sandbox local, docker
  (with its Image) or remote (with its ServerUrl). An engine inside the JVM in
  a Sandbox that is not inProcess is a warning: 0.1 runs it in the process of
  the agent.
- **R14 RemoteEnvironment.** A remote `MCPServer` has an `Endpoint` and
  exposes some operations of each application; a commission can only use the
  operations of another node that its server exposes. An
  `EnvironmentApplication` exposed by a remote server is a warning (it would
  also be an artifact of this node: use an `Application`).

## Generation (AgentSpeak profile)

| Model | Generated in the JaCaMo project |
| --- | --- |
| Task or Plan `HIssues` Commission | `!commission_c` in the body of its rule (a warning if its code lacks it) |
| Commission | `+!commission_c <- harness.commission(c, [Ctx,] Outcome); !verify_c(Outcome).` and `-!commission_c <- !escalate_c.` |
| `HServes` Goal + `VerificationCriterion` | `+!verify_c(Outcome) : Outcome = schema(F1, …) & (criterion) <- …` |
| `HOutcomeUpdates` | `+template[source(intelligence)]` (and `simulated` for a persona) |
| `HEscalatesTo` | `+!escalate_c <- !commission_next.`; the last link keeps the decision |
| ContextProjection | `harness_ctx(c, Ctx) :- .findall(…) & …` with its BeliefPatterns and PersonaMemory |
| Tools of the scopes | `+!harness_call(Call, op, [Args]) <- op(Args, Result); harness.reply(Call, Result).` |
| Tools of another node (remote `MCPServer`) | `+!harness_call(Call, op, [Args]) <- harness.remote(server, op, [Args], Result); harness.reply(Call, Result).` and `src/resources/harness/mcp/<server>.properties` (rewritten) |
| `HRunsIn` Sandbox | `sandbox.*` in the properties of the intelligence |
| ConfirmationPolicy | `+!harness_confirm(Call, Commission, Op, Args, Risk)` with its DefaultResponse |
| AgenticCapability, Persona | beliefs `intelligence/4`, `persona/3`, `simulated/1`, `routine/2` |
| Everything | `src/resources/harness/{commissions,capabilities}/*.properties` (rewritten), `src/resources/harness/emulator/*.txt` and the skill files (generated once), the LangChain4j dependencies |

A rule written in the code of the agent with the same trigger is used before
the generated one (for example a `+!harness_confirm` that deliberates).

## Runtime (`src/java/harness`, copied into the project)

- **Gate**: the outer harness of each agent. A tool outside the scope of the
  commission is refused; one the ConfirmationPolicy covers, or as risky as its
  threshold (readOnly low, reversible medium, irreversible high), is submitted
  to the agent; every tool is run by the agent itself (`+!harness_call`), so
  it goes through its role, norms and artifacts. Everything is printed as
  `[harness] agent: …`.
- **harness.commission**: a `ConcurrentInternalAction`; only that intention
  waits while the intelligence works, and it fails on error or Timeout. The
  work that waits (commissions, remote operations) runs in virtual threads of
  its own, not in the few threads of the Jason scheduler that all the agents
  share: a commission waiting for its agent never holds back the rest.
- **harness.remote(Server, Operation, [Arguments], Result)**: the agent runs an
  operation of another node through its remote MCP server (LangChain4j MCP
  client 1.24.1-beta34, transports http and stdio). Only the operations the
  server exposes in the model can be called; the positional arguments become
  the named parameters of the operation; a result `{"result": v}` (the
  structured output of an MCP tool) becomes `v`.
- **Engines**: LangChain4j 1.24.1 (Anthropic, OpenAI, Ollama) with the tools
  as dynamic tool specifications whose executors call the gate, and the
  outcome asked as JSON; the **emulator** follows the script of the
  commission. The emulator is used when the provider is `emulator`, when
  `HADK_MODEL=emulator` (ModelPerEnvironment), or when the key variable of
  the model is not set (with a warning), so the examples run in class
  without keys or network.

The proposal suggests a typed Java service interface per commission; 0.1
uses one generic engine with dynamic tools instead, so that no Java is
generated per commission.

## Trying the environment of another node

`doc/hadk/citynode.py` is a small MCP server (official MCP SDK for Python,
2.x) with the operations `freeSpots(zone)` and `closeZone(zone)`:

    python -m venv venv && venv/bin/pip install mcp
    venv/bin/python doc/hadk/citynode.py 8765            # http://127.0.0.1:8765/mcp
    venv/bin/python doc/hadk/citynode.py stdio           # for Transport stdio

Model an `Application` CityParking with the method `freeSpots` (parameter
`zone`, result `int`), an `MCPServer` CityNode with Location remote, Transport
http and Endpoint `http://127.0.0.1:8765/mcp` (or Transport stdio and, as
Endpoint, the command line of the second form), `HExposes` CityNode →
CityParking with the operation `freeSpots`, and add it to the `HScope` of a
commission and the `HMaxScope` of its intelligence (and to the AllowedTools of
the role of the agent, R1). An agent can also call it in its plans:

    harness.remote(cityNode, freeSpots, ["south"], N)

`closeZone` is not exposed in the model, so `harness.remote(cityNode,
closeZone, …)` fails without reaching the server.

## Example: GAMS-Fire

The UAV coordinator governs the intelligence `ScanAdvisor` (particular,
skill `FirefrontScanning`), to which the task `ScanFirefront` commissions
`ProposeScan` for the goal `MonitorFirefront`, with the tool
`proposeScanTarget` of `LlmAdvisor` and `getWeather` of `WeatherService`, the
regional weather service on another node (remote MCP server `WeatherNode`,
`workspace/gamsfire/node/weather_node.py`). The coordinator keeps the decision:
it takes the proposal unless it was scanned in the last two ticks. See
`workspace/gamsfire/README.txt`.
