crisisgams: a governed LLM intelligence in the INGENIAS crisis example
======================================================================

The crisis example of the IDK (workspace/crisis) with a harness added with
HADK 0.1: the information agent no longer marks the danger itself, it
commissions the work to an agentic intelligence, AlertAdvisor, which marks the
danger on the city map and proposes a public alert. The gate refuses a tool
outside the scope of the commission and suspends the irreversible alert until
the crisis director, a person, approves it. Everything is logged.

It is the demonstration of the EMAS paper "A Governed LLM Intelligence in the
INGENIAS Crisis Example with HADK".

What the harness adds to the crisis model
-----------------------------------------
Two diagrams, "Crisis harness" (Harness Model) and "Alert commission" (Tasks
and Goals Model):

  AgenticCapability  AlertAdvisor, governed by the information agent
                     (HGoverns); Claude Haiku through LangChain4j; skill
                     crisis alerting
  Commission         AssessDanger, issued by NIIDangerT, the task that handles
                     a reported danger; serves the goal WarnCitizensG
  Scope (HScope)     showDangerAt (reversible) and issuePublicAlert
                     (irreversible) of the city map
  ConfirmationPolicy DirectorApproval covers issuePublicAlert and escalates to
                     the role CrisisDirectorR, which is a person
  ContextProjection  DangerOnly: the intelligence only sees danger(X, Y)
  OutcomeSchema      AlertProposal(level, text), which becomes the belief
                     alert_proposal(Level, Text) annotated with its source

The map also has clearMap, irreversible and in the scope of no commission: the
gate refuses it. HADK checks R1-R14 on the model before generating; the model
passes all of them.

Generating the code
-------------------
Open spec/specification.xml in the editor (IADK.command, IADK.bat or
scripts/run-editor) with the AgentSpeak profile and use Modules > Code
Generator > Jason/JaCaMo AgentSpeak generator > Generate. It writes the JaCaMo
project in jacamo/.

Running it
----------
  cd jacamo && ./gradlew run

Without ANTHROPIC_API_KEY the emulator follows the script of the commission
(src/resources/harness/emulator/assessDanger.txt), so the demonstration runs
offline; with the key set, Claude Haiku does the same work through LangChain4j,
under the same gate. Two environment variables support unattended runs:

  CRISIS_SCRIPT=demo              presses the buttons of the four users
  CRISIS_DIRECTOR=accept|reject   answers for the director after four seconds

  cd jacamo && CRISIS_SCRIPT=demo CRISIS_DIRECTOR=accept ./gradlew run

What is seen
------------
The four users' windows, the city map, the window of the crisis director and
the governance log. With the script:

  1. a citizen declares that they can help and another that they are poisoned;
     the network sends the doctor and warns the others, as in the original
     example;
  2. the information agent commissions AssessDanger, and the intelligence marks
     the danger: the call is in the scope and reversible, so the gate lets the
     agent run it;
  3. the intelligence tries to clear the whole map, and the gate REFUSES it;
  4. the intelligence asks for the public alert: it is irreversible, so the gate
     suspends it and the agent asks the crisis director;
  5. if the director approves, the alert appears on the map; if they reject it,
     or do not answer in two minutes, it is not sent. Either way the outcome is
     verified against the goal and becomes a belief with its source.

What is written by hand
-----------------------
Only the artifacts (jacamo/src/env/tools), the skill (skills/), the emulator
script and, in the model, the code component of the agent that asks the
director (+!harness_confirm) and the code of the task that issues the
commission. Everything else is generated.

  generated, rewritten on every generation   364 lines (agents, organisation,
                                             .jcm) + 1084 of harness runtime
  generated once, yours to change             58 lines (the properties of the
                                             commission and the intelligence,
                                             the emulator script)
  written by hand for this example            216 lines (107 of the map, 32 of
                                             the users' windows, 54 of the
                                             governance log, 23 of the skill)
