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
