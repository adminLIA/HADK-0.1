
License
-------

The IDK and its different modules (the INGENIAS Agent Framework, the AppLinker,
the HTMLDoc, the reflections module, and the ATAI) have been developed and
distributed under the GPL license. A copy of this license can be found in the
licenses folder.


QUICK GUIDE
-----------

1. Install JDK 17 or higher (tested with JDK 17, 21, 23 and 25).
   Set JAVA_HOME to point to your JDK installation.

2. Build the IDE and all modules from the root IDK folder (the Gradle wrapper
   downloads Gradle if needed):

        ./gradlew compile

3. Launch the visual editor:

        ./gradlew runide      (or scripts/run-editor; on Windows
                               scripts\run-editor.bat or a double click on
                               IADK.bat; on macOS a double click on IADK.command)

   The editor uses the FlatLaf look and feel (editor/lib/flatlaf-*.jar) with
   the colours of the IDK logo; java -Didk.theme=classic keeps the previous
   Metal look.

4. Compile and run a workspace project. Projects with a build.gradle use the
   Gradle wrapper of the root folder (or their own ./gradlew):

        cd workspace/<project>
        ../../gradlew compile
        ../../gradlew runjade      (starts the JADE platform)
        ../../gradlew run          (starts the application)

   Older projects that only have an Ant build.xml need Apache Ant
   (https://ant.apache.org) and use the same target names:

        ant compile / ant runjade / ant run


IAg Development Kit (IDK)
------------------------------

Folder structure:

  editor/     Visual IDE for INGENIAS specifications. Contains the editor source,
              modules (code generators, doc generators, etc.), and configuration
              files.

  iaf/        INGENIAS Agent Framework. Contains the JADE-based code generator,
              templates, runtime library (modiaf.jar), and tests.

  workspace/  Example and user projects. An IAF project has:
                spec/     INGENIAS model specification (.xml)
                gensrc/   Code generated from the model (do not edit by hand)
                permsrc/  User-editable source code (task bodies, tests, etc.)
                src/      Auxiliary sources and launchers
                lib/      Project-local jars (modiaf.jar, jade.jar, etc.)
                build.gradle  Gradle build (build.xml in older, Ant-based projects)
              The examples common to the profiles (carpark, gamsfire,
              hospital, cinema and crisis) have spec/, an IAF project in iaf/
              and a JaCaMo project in jacamo/, with only the code written by
              hand: the rest is made when their code is generated.

  scripts/    Helper scripts for project creation and deployment.
  licenses/   GPL license text and the licenses of the bundled libraries.
  doc/        Documentation, in English and in Spanish (-es): IADKmanual-1.0
              (the IADK and its editor), IAFDevelopmentGuide (IAF profile) and
              AgentSpeakDevelopmentGuide (AgentSpeak profile); the three have
              the chapter on the AI agents of the editor. CommonExampleGuide
              explains the example common to the profiles (workspace/carpark):
              the code each model generates on each platform and how each
              language conditions the model. Help > Tool manual
              in the editor opens them. doc/presentaciones has slides in
              Spanish to explain the tool in class (PowerPoint, with speaker
              notes, and PDF): IADK, IAF, AgentSpeak and AI agents. Their
              sources are in doc/src (see DOCUMENTATION below).


Available demo projects in workspace/:

  interaction2026      Minimal two-agent request/response interaction.
                       Illustrates the interaction code generation pipeline.
                       Run: ant compile && ant runjade  (then ant run in another console)

  hello2026            Single HelloWorld agent that greets on startup.
                       Run: ant compile && ant runjade && ant run

  HelloWorld           Classic HelloWorld MAS, useful as a starting template.

  crisis               Crisis management scenario with coordinator and informer
                       agents, for the IAF (iaf/, with JUnit tests: ./gradlew
                       alljunit) and JaCaMo (jacamo/). See its README.txt.

  crisisVigo           Extended crisis management scenario with two types of
                       coordinator agents. Includes two JUnit test suites:
                         GeneralTest      - verifies basic help-request protocol
                         OnlyOneComesTest - verifies mutual exclusion in help dispatch

  cinema               Buyer-seller interaction: the buyer asks the cinemas one
                       after the other and buys a ticket at a good price, for
                       the IAF (iaf/) and JaCaMo (jacamo/). See its README.txt.

  carpark              The example common to the profiles: one specification
                       (spec/) generated for the IAF (iaf/) and for JaCaMo
                       (jacamo/). Drivers ask an attendant for a spot in a car
                       park. See its README.txt and doc/CommonExampleGuide.pdf.

  gamsfire             Night wildfire response (GAMS-Fire case study), for the
                       IAF (iaf/) and JaCaMo (jacamo/). See its README.txt.

  hospital             Robots that deliver material orders in a hospital, with
                       a contract net, for the IAF (iaf/) and JaCaMo (jacamo/).
                       See its README.txt.

  The five examples common to the profiles only have the code written by hand:
  open their spec/specification.xml in the editor and generate the code before
  running them (doc/CommonExampleGuide.pdf, chapter 5).

  newInteractionProject Skeleton project generated by the IDK project wizard.


KEEPING THE MODEL UP TO DATE WITH THE CODE
------------------------------------------

Modules > Tools > "Code synchronizer" updates the model of an IAF project from
changes made directly on its code (the code is the reference). It lists the
differences first; only the ones left selected are applied:

  - Task code: every //#start_node ... //#end_node block of gensrc/ goes to the
    Code of its INGENIASCodeComponent.
  - Applications: the public methods of permsrc/.../<App>AppImp.java become the
    Methods of the application (result and parameters); the abstract methods
    and the superclass of <App>App.java are rewritten to match, since the IAF
    only generates that file once.
  - Facts: the fields of gensrc/ingenias/jade/mental/<Fact>.java become the
    Slots of the FrameFact.
  - Task inputs and outputs: what a task class reads (getFirstInputOfType,
    getAllInputsOfType) or produces in its default output is connected to the
    task with WFConsumes / WFProduces in one of its diagrams.
  - Applications and facts that only exist in the code are created in the
    diagrams "Applications from code" and "Facts from code".

What is in the model but no longer in the code is reported; it is removed only
if the module property removeMissing is "yes". Save the specification
afterwards and regenerate the code with the IAF. From the command line (in the
editor folder): java -cp "ext/modcodesync.jar:lib/ingeniaseditor.jar:lib/*"
ingenias.module.codesync.CodeSynchronizer <spec.xml> [--save]


JASON/JACAMO PROJECTS (AGENTSPEAK PROFILE)
------------------------------------------

With the AgentSpeak profile (Profiles menu) the editor works with JaCaMo
projects as it does with IAF projects. Its edition dialogs only show the
attributes that the AgentSpeak generator and the JaCaMo modules use: the
<hiddenAttribute> list of editor/configs/agentspeakFilter.xml leaves out the
IAF and INGENIAS ones (Conditions of the relationships of the tasks,
Timeouts, cardinalities Jason and Moise do not have...); their values are
kept, and the Full INGENIAS profile shows them.
A message between agents (UMLSendsMessage, Interaction Model) is a .send of
its sender, with its SpeechAct (tell, achieve, askOne...) and its Message as
content.

  Modules > Tools > JaCaMo project creator
      creates a project folder with its specification (Hello world example,
      Hello world with Python, or empty), generates its code and opens it.
  Modules > Code Generator > Jason/JaCaMo AgentSpeak generator
      writes the project next to the specification (the parent of spec/):
        <name>.jcm                     application (rewritten)
        src/agt/<agent>.asl            AgentSpeak code (rewritten)
        src/env/tools/<Artifact>.java  CArtAgO artifacts (written once)
        src/agt/<package>/<op>.java    internal actions (written once)
        src/org/<organisation>.xml     Moise organisations (rewritten)
        build.gradle, gradlew...       (written once)
      Run it with ./gradlew run in the project folder (JaCaMo 1.3.0, downloaded
      by Gradle the first time).
  Modules > Tools > CodeUploader (AgentSpeak)
      uploads the rules edited in the .asl to the model.
  Modules > Tools > AppLinker (AgentSpeak)
      updates the EnvironmentApplications and InternalApplications with the
      operations and observable properties of the artifacts and internal
      actions, in Java or in the Python modules of src/python; creates the
      ones that only exist in the code.
  Modules > Tools > Code synchronizer (AgentSpeak)
      both things. The three show the changes and apply only the selected ones.

How the AgentSpeak profile models plans: in the Agent Model an agent (or a
role, for the agents that play it) is responsible for its Plans
(WFResponsable), each one declared to satisfy a Goal (GTSatisfies); Task is
not used there. In the Tasks and Goals Model the rules of a Plan are its Tasks
(WFContainsTask : Plan -> Task): a Task is a rule "+!goal : context <- body."
for the goal of its plan (or the one it satisfies itself, GTSatisfies, whose
SatisfactionBeliefs are its condition, the context), refined with WFConsumes
(a belief it consults, or the perception or signal that triggers it),
GTCreates / GTDestroys / GTModifies (beliefs added, removed or updated),
GTCreates / WFCancels with a Conversation (messages) and WFDecomposes (a
subtask, which it calls with !subtask; the agent has its rules too). The code
component of the Plan gives one more rule, after those of its Tasks; a Plan
without Tasks is a single rule. Every agent responsible for a Plan has all its
rules in its .asl. A Plan or Task of an agent that satisfies no goal and
consumes no event is an initial intention (!plan), if its rules are triggered
by it.

Environment and organisation actions of a rule (Tasks and Goals Model): a
Task can also be joined to these entities, and the generator writes the
actions in the body of its rule when the task has no code component (after a
TODO message), and warns when its code does not do them:

  GTCreates  Task -> Workspace          createWorkspace("lab"); joinWorkspace("lab", _);
                                        makeArtifact for each of its artifacts
                                        (EContainsArtifact) and focus on the ones the
                                        agent perceives. A workspace a rule creates is
                                        not in the .jcm (nor its artifacts)
  WFUses     Task -> EnvironmentApplication / InternalApplication
                                        calls the operations checked in its Operations
                                        (several Methods): inc, util.show(X); the
                                        agent must focus on the artifact (EPerceives*)
  WFUses     Task -> Role               adoptRole(worker)[artifact_name(team), wsp(shop)]
                                        in the group the task uses, or the one that has
                                        the role (OHasMember)
  WFUses     Task -> OrganizationGroup  the group where it adopts its roles; it focuses
                                        on it (lookupArtifact, focus)
  WFUses     Task -> Scheme             focuses on the scheme
  WFUses     Task -> Mission            commitMission(m)[artifact_name(scheme), wsp(org)]
  WFCancels  Task -> Role / Mission     leaveRole / leaveMission
  WFCancels  Task -> OrganizationGroup  leaves all its roles in the group
  GTDestroys Task -> OrganizationGroup  destroy[artifact_name(team), wsp(shop)]
  WFDecomposes Task -> Task             !subtask

The agent joins in the .jcm the workspace of the organisations it uses (the
organisation id). Moise checks its norms: an agent cannot leave a mission
whose goals are not achieved, nor a role the group needs for the schemes it is
responsible for.

Condition of a task: the SatisfactionBeliefs of the GTSatisfies from a task to
a goal are beliefs (FrameFacts) of its agent, checked in its edition dialog:
those of its MentalState (and of its roles), the observable properties of the
artifacts it perceives and the ones its rules add, change, remove or consult.
The task satisfies the goal only when all of them hold: they are the context of
its rule (a FrameFact is the term of its slots, count(3), with _ for a slot
without value):

  @stop
  +!reach_target : enough <- .print("Target reached").

Jason runs the first rule whose context holds: the rules of the tasks with a
condition go before the others, and the generator warns about a rule that
never runs behind a rule without condition for the same goal. A plan satisfies
its goals without conditions: its GTSatisfies offers no SatisfactionBeliefs,
and those a previous version gave it are ignored, with a warning.

The code of the plans, tasks and agents lives in code components
(AslCodeComponent, joined with CDUsesCode in a Component Diagram), as the code
of the IAF tasks. A component holds complete rules ("+!start : true <- ...")
or only the body of its rule, which the generator completes with the goal the
task or plan satisfies (GTSatisfies), or that of its plan, and labels with the
task: "@helloWorldTask +!greetWorld : true <- body." (without goals, the name
of the plan or task is the trigger).

Operations of the artifacts: they are the Methods of the
EnvironmentApplication (or of the InternalApplication, its internal actions),
with their Parameters and Result (a Result other than void is an output
parameter). The agent uses the ones checked in the Operations of its
relationship with the application (EPerceives, EPerceivesNotification or
EPerceivesPolling, Environment Model): its edition dialog lists the Methods of
the application, and several can be checked.

Triggers of the rules (ApplicationEventSlots): in the AgentSpeak profile an
ApplicationEventSlots is only the trigger of rules of the agents, a perception
or a signal, and it is only used in the Agent, Tasks and Goals and Component
diagrams. The relationship of the agent with the artifact lists them in its
Events (several ApplicationEventSlots can be checked, or created, in its
edition dialog: an operation of CArtAgO may change several observable
properties and emit several signals), and says which ones they are:
  EPerceivesPolling       perceptions of observable properties of the
                          artifact (the one whose name begins the id of the
                          event, count for count_changed, or its only one):
                          "+count(Value)", the values of the property;
  EPerceivesNotification  signals the artifact emits with signal("tick", n):
                          "+tick(N)", their slots being the arguments;
  EPerceives              perceptions, the events whose id begins with the
                          name of an observable property, and signals, the
                          others.
In the Agent Model the relationship of an agent (or role) with an
ApplicationEventSlots (AExecutes) is a composition, drawn with a filled diamond
on the agent: the trigger and its rules are part of the code of the agent.
The task of the agent that consumes the event (WFConsumes, Tasks and Goals
Model) is triggered by it: "@onTick +tick(N) : true <- body."; the event can
also have its own code component (CDUsesCode -> AslCodeComponent, Component
Diagram), whose rules are generated for the agents that perceive it or react
to it (AExecutes, or the event in their MentalState, Agent Model).
A specification of the previous version of the profile, where the operations
were ApplicationEventSlots (EProvidesOperation, AExecutes), is converted when it
is loaded with the AgentSpeak profile: the operations become Methods, checked
in the Operations of the EPerceives of the agents that used them (created if
needed), the Event of a perception becomes one of its Events, and the events
leave the Environment Models; the Logs pane says what
changed. Save the specification to keep it.
The .asl lists the perceptions and signals of the agent and the task that handles each one,
the Java skeleton of a new artifact lists the signals it has to emit, and the
generator warns about the signals no task handles and those the code of the
artifact (Java class or Python module) never emits. In the .asl each component is
between //#start_node and //#end_node marks: rules written outside them are
lost when the code is generated again. The .asl file of an agent is
src/agt/<agent>.asl, or the one named in the aslFile attribute of the
AslCodeComponent of the agent ("greeter" -> src/agt/greeter.asl); the .jcm
and the CodeUploader use the same file. There is one .asl for each Agent of the
model (not for each diagram); it has the plans of the agent and those of the
roles it plays. The .asl generated before for an agent that was removed or
renamed is removed when all its rules are in the model, and kept with a
warning otherwise (the Code synchronizer can upload them); a role responsible
for plans that no agent plays is reported.

The Moise organisation is modelled in the Organization Model:
  structural   Role (ARoleInheritance : Role -> Role, the role it extends;
               ORoleDependency : Role -> Role, a Moise link: acquaintance,
               communication or authority, with its scope, whether it holds in
               the subgroups and whether it goes both ways; it goes in the
               groups that have the roles);
               Organization (the root group) with its groups (OHasGroup),
               and its own roles and agents (OHasMember : Organization ->
               Role / Agent, the roles with their cardinality);
               OrganizationGroup with its roles (OHasMember), each with the
               cardinality of its role (1, 0..1, 1..*, 2..5...).
  functional   Scheme of the Organization (OHasWF); its Missions
               (WFDecomposesWF : Scheme -> Mission, with the cardinality of the
               mission). Scheme and Mission are Workflows with icons of their
               own (a tree of goals, a pennant with a goal); a plain Workflow
               is refined into one of them with the Full INGENIAS profile
               (right button, Refinement). The goals of the scheme and missions
               (MinAgents of a Goal: how many committed agents have to
               achieve it, all by default)
               (GTSatisfies) and their plans (GTDecomposesAND: subgoals in
               sequence or in parallel, in the order the relationships were
               created; GTDecomposesOR: choice).
  normative    WFParticipates : Role -> Mission = norm (obligation or
               permission, with its condition and time constraint).
Each Organization is generated as src/org/<organisation>.xml with its block of
the .jcm (groups, the groups responsible for the schemes and the schemes); an
agent plays its roles (WFPlays) in the groups that have them (the root group,
for the roles of the Organization), or only in the groups it is a member of
(OHasMember : group -> agent; a member of the Organization plays them in the
root group and in all its groups), and if they have norms
it includes the obedient plans of Moise: it commits to the missions it is
obliged to and achieves their goals with its plans for them (GTSatisfies). In
the entities tree, the entities of the organisation can be expanded to see
these relationships (group, role, extends, scheme, mission, obligation...).
With this profile the folders of the entities tree follow the organisation:
the model folder is MASMODEL (INGENIASObject in the other profiles), and its
first nodes are the organizations, each one with its roles, groups (with
their roles), member agents and schemes (with their missions and goals);
under a role of an organization or group, the agents that play it there.
The organizations, and the groups, roles, schemes and missions that are in
one, are no longer in the folders of their types, which keep the rest (the
agents, their plans and goals, the roles of no group...). Searching an
entity, or locating it from a diagram, selects it in the organisation.

The Language of a code component (Java, Python, AgentSpeak or Other) decides
where its code can go: only AgentSpeak code is included in a .asl file, and
only Java code in the Java classes generated by the IAF. The code of a
component in another language is not generated, with an error in the Logs tab.
The Java code of the artifacts and internal actions is written in their
classes (src/env, src/agt), not in code components.

Artifacts and internal actions written in Python
  An INGENIASComponent with Language Python that realizes (UMLRealizes,
  Component Diagram) an EnvironmentApplication or an InternalApplication says
  that its operations are functions of a Python module of src/python: the File
  given for it in the Files of the component (a FileSpecMapping), or
  <component>.py. The generator then writes:
    src/python/<module>.py          a function for each operation (written once)
    src/env/tools/<Artifact>.java   the artifact as a gateway to the module
    src/agt/<package>/<op>.java     each internal action as a call to it
    src/java/pygateway, src/python/jacamo_gateway.py, jacamo_api.py
                                    the runtime of the gateways
  (the gateways and the runtime are rewritten every time; a class written by
  hand is never replaced: the generator says so in the Logs tab).
  - Each operation is a function with its input parameters (the Parameters of
    its Method); a parameter with Type out, or its Result, is an output, whose
    value is what the function returns (a tuple if there are several). A
    Python exception makes the operation or internal action fail.
  - Each artifact runs its own Python process, so the module variables are the
    state of the artifact; jacamo_api.update(name, *values) updates (or
    defines) its observable properties and jacamo_api.signal(name, *values)
    signals the agents that focus on it. The internal actions of a library
    share a process.
  - The agents can also call any function of the module, modelled or not:
    pycall("f", [Args], Result) on the artifact, <package>.pycall(...) as an
    internal action. Lists, numbers, strings and booleans go both ways; a
    dict arrives as a list of pairs [[key, value], ...].
  - The AppLinker and the Code synchronizer (AgentSpeak) read the modules: new
    functions become operations and the properties updated with
    jacamo_api.update become observable properties. A module of src/python
    that implements nothing yet is given to the application with its name, or
    to a new EnvironmentApplication.
  - Python 3 must be installed: python3 (python on Windows), or the command
    in the environment variable JACAMO_PYTHON. What the module prints appears
    in the console of the application.


LANGUAGE OF THE TOOL
--------------------

The editor is in English by default. Preferences > Language > Español shows it
in Spanish (and Preferences > Idioma > English in English again): its menus,
buttons, dialogs, tooltips, the messages of the Logs tab and of the code
generators, the help of the metamodel and the replies of the AI agents. The
change is immediate and the choice is remembered for the next sessions. The
names of the metamodel (Agent, WFResponsable, HarnessModel...), of the profiles
and those written in the specification are never translated.

The Spanish texts are in editor/i18n/es.txt, one per line: the English text, a
tab and the Spanish text, where {} stands for any part of the English text (a
name, a number) and {1}, {2}... for those parts. After adding or changing a text
in the sources, python3 editor/i18n/check_i18n.py lists the texts that have no
Spanish translation (with --missing, as lines of es.txt).


AI AGENTS IN THE EDITOR
-----------------------

Each user can add one or more AI agents to the editor; every agent gets its own
tab next to Logs / Module Output / Search. Preferences > "AI agents..." (or
the "Configure..." button of an agent tab) adds, edits, duplicates, reorders
and removes agents; the tabs change at once, without restarting the editor.

The agents are stored per user and per installation in

    editor/config/users/<user>/agents.json      (readable only by its owner)

The first time a user starts the editor, the file is created from the
installation defaults, editor/config/agents-default.json, which can be edited
before deploying the IDK (without it: one agent, "Claude", that uses Claude
Code). When Claude Code is not installed but ANTHROPIC_API_KEY is set, the
Claude Code agents use the Anthropic API instead, as the old Claude panel did.

The Context of an agent says what it is told the user works with: the
active profile of the editor (Automatic, read on every message), or always
INGENIAS, IAF (Java/JADE, gensrc/permsrc) or AgentSpeak (Jason/JaCaMo: .asl,
CArtAgO artifacts, Moise organisations, .jcm). The installation defaults are
"Claude" (Automatic), "Asistente JaCaMo" and "Asistente IAF"; the user
decides which tab to use, and the "Defaults..." button of the agent
manager adds the defaults to the agents a user already has. The distribution
of a profile only has the default agents with no context and those of its
profile.
See editor/config/README.txt for the format, examples and the permissions of a
shared installation.

To deploy the IDK on other machines, create the distribution zips; there is
one for each profile, which keeps the base profile (Full INGENIAS), and one
with every profile:

    ./gradlew distAgentSpeak  ->  build/distributions/<folder>-AgentSpeak-<yyyymmdd>.zip
    ./gradlew distIAF         ->  build/distributions/<folder>-IAF-<yyyymmdd>.zip
    ./gradlew dist            ->  build/distributions/<folder>-<yyyymmdd>.zip

They rebuild everything first and leave out the agents of the users who used
this copy (editor/config/users/<user>/, which may hold API keys), IDE
settings, build output and the compiled classes, logs and JADE runtime files
of the projects. The distribution of a profile also leaves out what only the
other profile uses: its profile (editor/configs), its subproject (iaf/ or
agentspeak/), its modules (editor/ext and their sources), JADE, its scripts
and guides, and its example projects; of workspace/ both include the
examples common to the profiles (carpark, cinema, crisis, gamsfire and
hospital), with the project of their platform (the JaCaMo project creator
has the other AgentSpeak examples). What each profile uses is the
list distProfiles of build.gradle. Unzip it and run scripts/run-editor (JDK
17 or later).

    ./gradlew distribucion  ->  Distribucion/AgentSpeak/<folder>-AgentSpeak-<yyyymmdd>.zip
                                Distribucion/IAF/<folder>-IAF-<yyyymmdd>.zip
                                Distribucion/<folder>-<yyyymmdd>.zip   (every profile)

does the same and puts each zip, with the installation guide in Spanish
written for its profile (INSTALAR.txt, also inside the zip), in the
Distribucion folder. By default it makes the three; -Pperfiles=AgentSpeak,IAF,All
chooses the distributions (All is the one with every profile, in Distribucion/). INSTALAR.txt has
blocks for each distribution: the lines between [[IAF, All]] and
[[/IAF, All]] only go in the guides of IAF and All.
Agent types:

  Claude Code (CLI)         The claude program (found on the PATH, in
                            ~/.local/bin or in the VS Code extension, or the
                            path given). Model, effort, allowed tools
                            (empty = none, "default" = all, or names such as
                            Read,Glob,Grep) and whether to load the user's MCP
                            servers. The conversation is kept by Claude Code.
  Agente de línea de órdenes Any program (codex exec, gemini, ollama run...):
                            {prompt} in its arguments is replaced by the
                            request, otherwise the request goes to its stdin.
  API de Anthropic          Messages API; key in the file or, better, in an
                            environment variable (e.g. ANTHROPIC_API_KEY).
  API compatible con OpenAI OpenAI, or local servers such as Ollama
                            (http://localhost:11434/v1/chat/completions) or
                            LM Studio; the model is required.

All of them can receive the open specification as context and extra
instructions. Replies appear as they are generated and can be stopped.


DOCUMENTATION
-------------

The PDF guides of doc/ are built from the text sources of doc/src (a simple
markup described at the beginning of doc/src/build_docs.py) and the images of
doc/src/img, most of them screenshots of the editor:

    python3 doc/src/build_docs.py              (all the guides)
    python3 doc/src/build_docs.py agentspeak   (the AgentSpeak guides)
    python3 doc/src/build_docs.py es           (the Spanish guides: the sources
                                                <name>.es.txt)

The chapter on the AI agents is written once (ai-agents.txt and
ai-agents.es.txt) and included in the three guides; its !only blocks hold
what depends on the distribution (the default agents of each profile).
It needs Python 3 with reportlab (pip install reportlab), and uses the Arial
and Courier New fonts when they are installed. The distributions include the
PDF files, not doc/src: the IADK manual goes in all of them, and the guides of
each profile in the distributions that have the profile.

The presentations of doc/presentaciones summarise the manuals in Spanish. Their
content is in doc/src/slides_es.py (one function per deck: the kind of each
slide, its texts and its speaker notes), and doc/src/build_slides.py lays them
out and writes each deck as an editable PowerPoint file and as a PDF file with
the same slides:

    python3 doc/src/build_slides.py            (all the presentations)
    python3 doc/src/build_slides.py IAF        (the IAF presentation)

It needs Python 3 with reportlab and python-pptx (pip install reportlab
python-pptx). The IADK and AI agents presentations go in all the
distributions, and those of IAF and AgentSpeak in the distributions of their
profiles.


RUNNING THE GENERATED CODE
--------------------------

The IDK follows a three-step workflow: model in the editor -> code generation ->
compile and run. The sections below use the Ant targets of the demo projects;
projects with a build.gradle have Gradle tasks with the same names
(./gradlew compile, runjade, run, runProdStandAlone, alljunit, ...).

Every code generation rewrites build.gradle, and also build.xml when the
project already has one (Ant-based projects), with the targets of the
deployments of the model. A deployment package named <node> gets the targets
run<node>, run<node>ProdStandAlone, runjade<node>, runfederatedjade<node> and
debug<node>. Generation also adds the Gradle wrapper (gradlew), the
libraries (lib/) and config/Properties.prop to projects that lack them. For example, for a deployment named myDeployment:

    cd workspace/<your-project>
    ./gradlew runmyDeploymentProdStandAlone     (or: ant runmyDeploymentProdStandAlone)

or, from the NewIDK root folder:

    ./gradlew -p workspace/<your-project> runmyDeploymentProdStandAlone

"./gradlew tasks --all" or "ant -p" list the available targets.


Step 1 — Edit and generate code from the IDE
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

1. Open the editor:

       ./gradlew runide

2. Inside the editor, open or create an INGENIAS model (File > Open, or use an
   existing project from workspace/).

3. Once the model is ready, trigger code generation:
   - From the menu bar, choose the JADE module (usually labelled "IAF" or
     "JADE Code Generator").
   - Click "Generate" (or the equivalent button in the module panel).
   - The editor writes generated Java source files into the project's gensrc/
     directory and any user-editable stubs into permsrc/ (only on first
     generation — existing permsrc/ files are never overwritten).

   Alternatively, generate from the command line without opening the editor:

       cd workspace/<your-project>
       ../../gradlew generate                      (uses spec/specification.xml)
       ../../gradlew generate -Pspecfile=<path>    (any other model file)

   crisisVigo keeps its model in spec/s-4-NewTasksAndFF.xml, so it needs
   -Pspecfile=spec/s-4-NewTasksAndFF.xml. Ant-based projects use instead:

       ant -f generate.xml -Dspecfile=spec/specification.xml generate

   This invokes IAFGenerator directly on the model file and produces the same
   gensrc/ output.


Step 2 — Compile the generated project
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

From the project folder:

    cd workspace/<your-project>
    ant compile

This compiles gensrc/, permsrc/, and src/ together into tmp/ using all jars
found in lib/. The lib/ directory must contain at least:

    modiaf.jar          IAF runtime (copy from iaf/modiaf.jar if missing)
    jade.jar            JADE 3.7 agent platform
    ingeniaseditor.jar  Editor entity classes used at runtime
    xstream-1.4.21.jar  Required if the project uses inter-agent communications


Step 3 — Run the multi-agent system
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

Running a MAS requires two separate processes: the JADE platform and the
application itself. Open two terminal windows in the project folder.

  Terminal 1 — start the JADE platform:

      ant runjade

  This boots JADE on port 60000, enables the GUI (the JADE main container
  window appears), and loads the JADE configuration from jade/.

  Terminal 2 — start the application (agents):

      ant run

  This launches the IAF main class (ingenias.jade.Main) which connects to the
  running JADE platform, reads config/Properties.prop, and creates all agents
  described in the deployment diagram.

  For headless/production deployments (no JADE GUI, agents only):

      ant runProdStandAlone

  This is equivalent to running both platform and application in a single
  process without the JADE administration GUI.

Available run targets per project
  Most projects expose the following Ant targets:

    compile              Compiles all sources.
    runjade              Starts only the JADE platform (with GUI).
    run                  Starts the application against a running JADE platform.
    runProdStandAlone    Starts platform + application in one process, no JADE GUI.
    rundebug             Starts in debug mode (JDWP on port 60005, suspend=n).
    alljunit             Runs all JUnit test suites defined in gensrc/ingenias/testing/.
    runfederatedjade     Starts JADE with federation support (DFFederatorAgent).

  Projects with multiple deployment configurations (e.g. crisis, crisisVigo)
  expose versioned targets for each configuration:

    runjadeSimple / runSimple / runSimpleProdStandAlone
    runjadeSerious / runSerious / runSeriousProdStandAlone
    runjadeSeveralDoctors / runSeveralDoctors / runSeveralDoctorsProdStandAlone
    runjadeComplex / runComplex / runComplexProdStandAlone

  Each configuration corresponds to a different deployment diagram in the model
  and loads a different set of agents and initial mental states.


Step 4 — Run the JUnit tests (optional)
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

Projects that include test definitions expose the alljunit target:

    ant alljunit

This runs all test launchers found in gensrc/ingenias/testing/ via JUnit.
Each test launcher starts a dedicated JADE platform internally, boots the
agents, executes the assertions, and shuts down. No separate ant runjade is
needed — the test infrastructure handles the full lifecycle.

Individual test suites can be run with their specific targets, for example:

    ant junitTestingGeneral        (crisis, crisisVigo)
    ant junitTestingOnlyOneComes   (crisisVigo)

Test results (XML + brief console output) are written to output/tests/.


Creating a new project
~~~~~~~~~~~~~~~~~~~~~~~

From the root IDK folder:

    ./gradlew create -PmainP=workspace/MyProject
    (or: scripts/create-iaf-project workspace/MyProject)

This creates the same skeleton as the editor's project wizard: spec/ (with an
empty specification.xml), gensrc/, permsrc/, src/, bin/, config/, jade/, lib/
with the runtime jars, build.gradle, settings.gradle, gradle.properties and the
Gradle wrapper. Then open the editor, create your INGENIAS model, save it to
MyProject/spec/specification.xml, and run ./gradlew generate and
./gradlew compile in the project folder.


Recompiling from source
-----------------------

To recompile the full toolchain (editor + IAF) with your local JDK:

    ./gradlew compile

To recompile only the IAF runtime (modiaf.jar):

    ./gradlew iaf:buildModiafJar

./gradlew iaf:deployModiaf copies it to editor/ext/. The lib/ folder of each
workspace project must be updated manually (copy iaf/modiaf.jar).

To check the whole IAF pipeline, generate and compile the three examples of
iaf/examples (output in iaf/build/examples/):

    ./gradlew test-iaf-all


Troubleshooting
---------------

JDK compatibility
  This distribution requires JDK 17 or later (tested with JDK 17, 21, 23 and
  25) and Gradle 8.x or 9.x (the bundled wrapper uses Gradle 9.2.0). All modules
  are compiled with --release 17, so the JARs built with any of those JDKs
  run on JDK 17 or later. The following issues were fixed to support JDK 23+:

  - URI parsing is stricter in JDK 23+. The bundled jade.jar MANIFEST.MF
    contained a Windows-style backslash in the Class-Path entry, which caused
    a URISyntaxException at startup. The manifest has been corrected to use
    forward slashes.

  - Several uses of deprecated or removed reflection APIs (sun.reflect.*,
    SecurityManager, Thread.stop()) in the editor source were updated to their
    modern equivalents.

  - The new URI(String).toURL() pattern replaces deprecated new URL(String)
    calls throughout the editor and IAF source.

Gradle task names
  The editor project uses custom task names. The plain "build" target is
  ambiguous. Use:
    ./gradlew editor:buildEditorJar   to compile and package the editor
    ./gradlew iaf:buildModiafJar      to compile and package modiaf.jar

Stale gensrc code
  The gensrc/ directories contain code generated from the INGENIAS model. If a
  project was generated with an older IDK version, the gensrc/ code may be
  outdated. Regenerate it by opening the project in the IDE and running the
  corresponding code generator, or by running ./gradlew generate in the
  project folder (ant -f generate.xml generate in Ant-based projects).

Slot type names
  In older IDK models, slot types were specified as "Java.String", "Java.Integer",
  etc. The current generator maps these automatically to valid Java types
  (String, Integer, ...). If you encounter "package Java does not exist" errors
  in old gensrc/ files, either regenerate the project or replace "Java.X" with
  the corresponding Java type directly in the affected gensrc/ file.

XStream dependency
  Projects that use inter-agent communications require xstream-1.4.21.jar in
  their lib/ directory. This jar is included in iaf/lib/ and is copied
  automatically into newly created projects. If missing in an existing project,
  copy it manually from iaf/lib/xstream-1.4.21.jar.

JADE platform on macOS
  On macOS with JDK 17+ and Retina displays, the JADE GUI may appear small.
  Add -Dsun.java2d.uiScale=2.0 to the JVM arguments in the ant run target if
  needed.
