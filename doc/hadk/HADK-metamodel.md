# HADK 0.1 — the harness metamodel

HADK extends IADK 1.0 with the proposal *Extensión del IADK: el agente BDI como
arnés de inteligencias agénticas y personas simuladas* (2026-11-26). A BDI agent
(JaCaMo or IAF) is the **outer harness** of agentic intelligences: it chooses
the intelligence, projects its context, limits its tools to the ones its role
allows, confirms the irreversible actions and verifies the result against the
goal. The engine of each intelligence is its **inner harness**.

Version 0.1 covers the metamodel in the editor, the well-formedness rules
R1–R11 and the generation for the AgentSpeak (JaCaMo) profile. The IAF
generation, OpenHands and the MCP bridge are left for 0.2.

## How the metamodel is extended

The editor has no definition file of its metamodel: every element is Java code
spread over many files. `editor/metamodel/extend_metamodel.py` writes that code
from `editor/metamodel/harness_spec.py` by copying the code of an element of the
same kind (the exemplar: `Workspace` for entities, `EJoinsWorkspace` for
relationships, `EnvironmentModel` for the new diagram). It is idempotent; run
it from `editor/` after changing the spec, then `metamodel/make_icons.py` for the
icons, and build.

## Names

The editor uses English identifiers, like the rest of the metamodel; the
relationships take the prefix `H` (harness), as the families `GT`, `WF`, `E`, `A`.

| Proposal | HADK | Diagrams |
| --- | --- | --- |
| AgenticCapability (Inteligencia) | `AgenticCapability` | Harness, Agent, Tasks and Goals |
| Persona | `Persona` | Harness, Agent |
| LLMModel | `LLMModel` | Harness |
| Skill | `Skill` | Harness |
| Commission (Comisión) | `Commission` | Harness, Tasks and Goals |
| ConfirmationPolicy | `ConfirmationPolicy` | Harness |
| ContextProjection | `ContextProjection` | Harness |
| OutcomeSchema | `OutcomeSchema` | Harness, Tasks and Goals |
| Workspace | `ExecutionWorkspace` | Harness |
| MCPServer | `MCPServer` | Harness, Environment |
| AgenteGobierna | `HGoverns` Agent → AgenticCapability | Harness, Agent |
| AgenteRepresenta | `HRepresents` Agent → Persona | Harness, Agent |
| CapacidadEncarna | `HEmbodies` AgenticCapability → Persona | Harness |
| CapacidadUsaModelo | `HUsesModel` AgenticCapability → LLMModel | Harness |
| CapacidadCargaSkill | `HLoadsSkill` AgenticCapability → Skill (Order) | Harness |
| CapacidadSeEjecutaEn | `HRunsIn` AgenticCapability → ExecutionWorkspace | Harness |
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
- **`ExecutionWorkspace`.** `Workspace` is already the CArtAgO workspace.
- **Agent in the Harness Model.** `HGoverns` and `HRepresents` are also drawn
  there, so that the diagram shows who governs each intelligence.
- **Belief of `HOutcomeUpdates`.** A `FrameFact`: the satisfaction beliefs of
  the AgentSpeak profile are an attribute of `GTSatisfies`, not an entity.
- **Organization and Deploy views.** `HConfirmationEscalatesTo` and
  `HRunsIn` are only drawn in the Harness Model in 0.1.
- `Description` is the one every entity inherits from `INGENIASObject`.

## Profiles

The Harness Model is in the full profile (`configs/default.xml`) and in the
AgentSpeak profile (`configs/agentspeakFilter.xml`); the IAF profile gets it in
0.2.

## Rules R1–R11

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
  waits while the intelligence works, and it fails on error or Timeout.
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

## Example: GAMS-Fire

The UAV coordinator governs the intelligence `ScanAdvisor` (particular,
skill `FirefrontScanning`), to which the task `ScanFirefront` commissions
`ProposeScan` for the goal `MonitorFirefront`, with the tool
`proposeScanTarget` of `LlmAdvisor`. The coordinator keeps the decision:
it takes the proposal unless it was scanned in the last two ticks. See
`workspace/gamsfire/README.txt`.
