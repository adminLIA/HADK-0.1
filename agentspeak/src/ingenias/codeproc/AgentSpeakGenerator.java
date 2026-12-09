/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic

    This file is part of INGENIAS IDE, a support tool for the INGENIAS
    methodology, availabe at http://grasia.fdi.ucm.es/ingenias or
    http://ingenias.sourceforge.net

    INGENIAS IDE is free software; you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation; either version 2 of the License, or
    (at your option) any later version.

    INGENIAS IDE is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with INGENIAS IDE; if not, write to the Free Software
    Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
*/

package ingenias.codeproc;

import ingenias.editor.CodeLanguage;
import ingenias.editor.Log;
import ingenias.editor.ProjectProperty;
import ingenias.editor.ProfileManager;
import ingenias.editor.extension.BasicCodeGeneratorImp;
import ingenias.editor.extension.ProfileAware;
import ingenias.editor.filters.DiagramFilter;
import ingenias.exception.NullEntity;
import ingenias.generator.browser.Browser;
import ingenias.generator.browser.GraphCollection;
import ingenias.generator.browser.GraphEntity;
import ingenias.generator.browser.GraphRelationship;
import ingenias.generator.browser.GraphRole;
import ingenias.generator.datatemplate.Repeat;
import ingenias.generator.datatemplate.Sequences;
import ingenias.generator.datatemplate.Var;
import ingenias.module.jacamo.AslCode;
import ingenias.module.jacamo.JaCaMoMessages;
import ingenias.module.jacamo.JaCaMoNames;
import ingenias.module.jacamo.PythonBindings;
import ingenias.module.jacamo.PythonModule;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

/**
 * IDK code generator for the AgentSpeak profile (Jason/JaCaMo).
 *
 * Produces a JaCaMo project (see JaCaMoNames) in the folder of the
 * specification, or in the one given in the property asproject:
 *   &lt;name&gt;.jcm                    JaCaMo application (rewritten)
 *   src/agt/&lt;Agent&gt;.asl            AgentSpeak code of each agent (rewritten)
 *   src/env/tools/&lt;Class&gt;.java     artifacts (generated once)
 *   src/agt/&lt;package&gt;/&lt;op&gt;.java   internal actions (generated once)
 *   build.gradle, settings.gradle, logging.properties, gradlew (once)
 *
 * The code of the plans, tasks and agents comes from their code components
 * (INGENIASCodeComponent / AslCodeComponent joined with CDUsesCode), written
 * in the .asl between //#start_node and //#end_node marks (see AslCode).
 *
 * Agent dimension (AgentModel, TasksAndGoalsModel):
 *   Agent                → Jason agent (.asl file)
 *   MentalState          → mental state of an agent or role (AHasMS); its
 *                          FrameFacts (AContainsME) are initial beliefs, its
 *                          Goals initial goals and its ApplicationEventSlots
 *                          triggers the agent reacts to (also AExecutes)
 *   ApplicationEventSlots → trigger of rules of the agents: the perception of
 *                          an observable property (in the Events of an
 *                          EPerceivesPolling, +count(Value)) or a signal (in the
 *                          Events of an EPerceivesNotification, +tick(N); in an
 *                          EPerceives, by its id); the tasks
 *                          that consume it (WFConsumes) are triggered by it, and
 *                          its own code component (CDUsesCode → AslCodeComponent,
 *                          Component Diagram) gives rules for it too
 *   Plan                 → AgentSpeak plan of an agent (WFResponsable, Agent
 *                          Model; of a Role, of the agents that play it),
 *                          declared for the goal it satisfies (GTSatisfies); its
 *                          rules are the Tasks it contains (WFContainsTask, Tasks
 *                          and Goals Model), one block each, and its own code
 *                          (a block after them); every agent responsible for
 *                          the plan has all of them
 *   Task                 → one plan rule (+!goal : context &lt;- body), labelled with
 *                          the task (@task); its goal is the one it satisfies
 *                          (GTSatisfies), or that of its plan, or else the plan or
 *                          the task itself
 *   Environment and organisation actions of a Task (body of a rule without
 *   code, checked in its code; see ruleActions): GTCreates → Workspace
 *   (createWorkspace, joinWorkspace, makeArtifact: not in the .jcm), WFUses →
 *   EnvironmentApplication / InternalApplication (its Operations), Role
 *   (adoptRole), OrganizationGroup, Scheme (focus), Mission (commitMission);
 *   WFCancels → Role, OrganizationGroup, Mission (leave); GTDestroys →
 *   OrganizationGroup (destroy); WFDecomposes → Task (!subtask)
 *   Beliefs and goals of a Task (body of a rule without code, checked in its
 *   code): WFProduces or GTCreates → FrameFact (+b, the values of its slots
 *   or their variables), WFConsumes → FrameFact (-b, _ for a slot without
 *   value; with WFProduces too, it is updated), GTCreates → Goal (!goal: the
 *   agent needs a rule for it, or it is warned). GTDestroys to a FrameFact,
 *   of a previous version of the profile, is ignored with a warning
 *   SatisfactionBeliefs of the GTSatisfies of a Task → its condition for the
 *                          goal: the context of its rule, +!goal : b1 &amp; b2 &lt;-
 *                          body. (the rules with a condition go before those
 *                          without it). A Plan satisfies its goals without
 *                          conditions: those of its GTSatisfies are ignored
 *   A Plan or Task of an agent (WFResponsable) that satisfies no goal and
 *   consumes no event is an initial goal, if its rules are triggered by it
 *   WFDecomposes : Task → Task  subtask: the agent of the task has its rules
 *                          too (the task calls it with !subtask in its body); a
 *                          subtask is not an initial goal
 *
 * Organisation dimension (OrganizationModel):
 *   GTPursues : Agent → Goal   in AgentModel/TasksAndGoalsModel: initial goal
 *   WFPlays   : Agent → Role   the agent gets the MentalState and the goals of
 *                              the role
 *   GTPursues : Role → Goal    organisational goal of the role
 *   ARoleInheritance : Role → Role  the source role extends the target role:
 *                              the agents that play it also get the
 *                              MentalState and the goals of the role it extends
 *   Moise organisation (src/org/<organisation>.xml and its block of the .jcm,
 *   see MoiseOrganisation): Organization (root group), OHasGroup (groups),
 *   OHasMember (roles and agents of the Organization and of a group), OHasWF
 *   (its Schemes), WFDecomposesWF (Missions),
 *   GTSatisfies (goals), GTDecomposesAND/OR (plans), WFParticipates (norms);
 *   the agents play their roles in the groups that have them (roles: of the
 *   .jcm), and the ones with norms include the obedient plans of Moise
 *   IInitiates / IColaborates : Interaction → Agent
 *
 * Environment dimension (EnvironmentModel):
 *   EnvironmentApplication → CArtAgO artifact of the workspace
 *   InternalApplication    → library of Jason internal actions
 *   EHasObservableProperty : EnvironmentApplication → FrameFact (observable property)
 *   Methods                : the operations of an EnvironmentApplication or
 *                            InternalApplication (Name, Parameter, Result: a
 *                            Result other than void is an output parameter)
 *   EPerceives*            : Agent → EnvironmentApplication (focus); its
 *                            Operations are the Methods the agent uses (also of
 *                            an InternalApplication)
 *   EPerceivesNotification : besides, the agent receives the signal of its Event
 *                            (an ApplicationEventSlots tick with slots N: the
 *                            artifact calls signal("tick", n)); the task of the
 *                            agent that consumes the event (WFConsumes, Tasks and
 *                            Goals Model) is triggered by it: @task +tick(N) &lt;- ...
 *   EPerceivesPolling      : its Event stands for an observable property of the
 *                            artifact (the one whose name begins its id, or its
 *                            only one): the task that consumes it is triggered by
 *                            +count(Value)
 *   Workspace              → CArtAgO workspace of the .jcm
 *   EContainsArtifact      : Workspace → EnvironmentApplication (the artifact is
 *                            created in the workspace; an artifact in no
 *                            workspace goes to the default one, env)
 *   EJoinsWorkspace        : Agent → Workspace (join); the agents also join the
 *                            workspaces of the artifacts they perceive or use
 *
 * Deployment (DeployDiagram), as in the IAF:
 *   DeploymentPackage      → the agents of the .jcm are those of its deployment
 *                            units (AgentsDeployed, or DefinesDeployment), instead
 *                            of one of each type; with several packages, those of
 *                            all of them
 *   DeploymentUnitByType*  → agent of the .jcm of type AgentTypeDeployed with
 *                            NumberInstances instances (instances:) and the
 *                            initial state of the unit as beliefs (beliefs:) and
 *                            goals (goals:): the MentalInstanceSpecifications of
 *                            InitialState (…EnumInitMS) or the elements of its
 *                            MentalState (…MSEntity)
 *
 * Python (see PythonBindings): an INGENIASComponent with Language Python that
 * realizes (UMLRealizes, ComponentDiagram) an EnvironmentApplication or an
 * InternalApplication implements its operations in a module of src/python
 * (the File of its FileSpecMapping in Files, or &lt;component&gt;.py):
 *   src/env/tools/&lt;Class&gt;.java     gateway artifact that calls the module (rewritten)
 *   src/agt/&lt;package&gt;/&lt;op&gt;.java   internal actions that call the module (rewritten)
 *   src/python/&lt;module&gt;.py        the module, with a function per operation (once)
 *   src/java/pygateway, src/python/jacamo_*.py   runtime of the gateways (rewritten)
 * A slot of an operation with Type out (or OpFeedbackParam) is an output
 * parameter: its value is what the function returns.
 *
 * Interactions (InteractionModel, see JaCaMoMessages): each InteractionUnit is
 * a message with a performative of Jason (SpeechAct), sent (UIInitiates) and
 * received (UIColaborates) by agents or roles. Each sender has a rule
 * +!message with the .send (to the players of a role, play/3 of its group);
 * the task that sends it (UIExecutes of the UIInitiates) has !message in its
 * body, and the task that receives it (UIExecutes of the UIColaborates) is
 * triggered when it arrives. A tellHow sends the rules of the task or plan of
 * its PlanLabel (.plan_label), an untellHow removes them by their label. A
 * UMLSendsMessage between two agents is a message whose content is its Message.
 *
 * Specifications made with the previous version of the profile (Resource as
 * artifact, FrameFacts connected directly to agents, goals of agents and
 * AExecutes in the OrganizationModel) are still generated, with a warning that
 * says where to model each element now. The operations modelled as
 * ApplicationEventSlots (EProvidesOperation, AExecutes) are converted into
 * Methods by the editor when the specification is loaded with the AgentSpeak
 * profile (see ingenias.editor.AgentSpeakMigration).
 */
public class AgentSpeakGenerator
        extends BasicCodeGeneratorImp
        implements ProfileAware {

    // ── Constructors ──────────────────────────────────────────────────────────

    public AgentSpeakGenerator(Browser browser) throws java.io.FileNotFoundException {
        super(browser);
        addTemplates();
    }

    public AgentSpeakGenerator(String file)
            throws ingenias.exception.UnknowFormat,
                   ingenias.exception.DamagedFormat,
                   ingenias.exception.CannotLoad,
                   java.io.FileNotFoundException {
        super(file);
        addTemplates();
    }

    private void addTemplates() throws java.io.FileNotFoundException {
        addTemplate("templates/jasonagent.xml");
        addTemplate("templates/jacamoproject.xml");
        addTemplate("templates/artifact.xml");
        addTemplate("templates/projectfiles.xml");
        addTemplate("templates/python.xml");
    }

    /** Generates the JaCaMo project of a specification: AgentSpeakGenerator &lt;spec.xml&gt;. */
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Usage: java ingenias.codeproc.AgentSpeakGenerator <specification.xml>");
            System.exit(2);
        }
        if (!Log.isInstantiated())
            Log.initInstance(new java.io.PrintWriter(System.out, true), new java.io.PrintWriter(System.err, true));
        AgentSpeakGenerator generator = new AgentSpeakGenerator(args[0]);
        generator.run();
        System.exit(generator.isError() ? 1 : 0);
    }

    // ── Metadata ──────────────────────────────────────────────────────────────

    @Override public String getName()        { return "Jason/JaCaMo AgentSpeak generator"; }
    @Override public String getDescription() {
        return "Generates a JaCaMo project (.jcm, .asl agents, CArtAgO artifacts and internal actions) "
             + "from the AgentSpeak profile diagrams.";
    }
    @Override public String getRequiredProfile() { return ProfileManager.PROFILE_AGENTSPEAK; }

    @Override
    public Vector<ProjectProperty> defaultProperties() {
        Vector<ProjectProperty> pp = new Vector<>();
        pp.add(new ProjectProperty(getName(), "asproject", "JaCaMo project folder",
                "", "Folder of the JaCaMo project; empty: the folder of the specification (the parent of spec/)"));
        pp.add(new ProjectProperty(getName(), "projectname", "JaCaMo application name",
                "", "Name of the .jcm; empty: the name of the project folder"));
        pp.add(new ProjectProperty(getName(), "asdeployment", "JaCaMo deployment",
                "", "DeploymentPackage whose agents the .jcm starts; empty: those of all the DeploymentPackages"));
        return pp;
    }

    // ── generate() ────────────────────────────────────────────────────────────

    /** HADK: the harness of the specification (null if it has none). */
    private HarnessGeneration harness;

    /** Warnings already given in this generation. */
    private final Set<String> warned = new HashSet<>();

    /** The Moise organisations of the specification (Organization Model). */
    private MoiseOrganisation moise;

    /** The default CArtAgO workspace, for the artifacts that are in no Workspace. */
    private static final String DEFAULT_WORKSPACE = "env";

    /** The workspace blocks of the .jcm, by name, in the order they are generated. */
    private final Map<String, Repeat> workspaces = new java.util.LinkedHashMap<>();

    /** The workspaces each agent type joins, and the artifacts ({workspace, artifact}) it focuses on. */
    private final Map<String, List<String>> agentJoins = new java.util.HashMap<>();
    private final Map<String, List<String[]>> agentFocuses = new java.util.HashMap<>();

    /** The agent type whose relationships are being read. */
    private String currentAgent;

    /** The messages of the model (InteractionUnits and UMLSendsMessage, Interaction Model). */
    private List<JaCaMoMessages.Message> messages = List.of();

    /** The messages the current agent sends: those of the agents and roles that send them, and of its tasks. */
    private final Map<String, JaCaMoMessages.Message> agentSends = new java.util.LinkedHashMap<>();

    /** The goals that trigger rules of the current agent (+!goal). */
    private final Set<String> agentGoals = new HashSet<>();
    /** The goals the rules of the current agent create (GTCreates : Task → Goal): {goal, what, element id}. */
    private final List<String[]> createdGoals = new ArrayList<>();

    /** The signals the current agent perceives ({event, artifact}) and the tasks that handle them, by event id. */
    private final List<GraphEntity[]> agentSignals = new ArrayList<>();
    private final Map<String, String> handledSignals = new java.util.HashMap<>();
    /** The triggers of the agent (ApplicationEventSlots of its MentalState or of AExecutes). */
    private final List<GraphEntity> agentTriggers = new ArrayList<>();
    /** The conditions of the tasks of the current agent (SatisfactionBeliefs of their GTSatisfies). */
    private final List<Condition> conditions = new ArrayList<>();
    /** The first rule without condition of the current agent for each goal: the rules after it never run. */
    private final Map<String, String> unconditioned = new java.util.HashMap<>();
    /** The workspaces (atoms) that a rule creates (GTCreates : Task → Workspace): not in the .jcm. */
    private final Set<String> dynamicWorkspaces = new HashSet<>();
    /** The dynamic workspaces the current agent creates in its rules. */
    private final Set<String> createdWorkspaces = new HashSet<>();
    /** What the current agent joins or focuses on in a dynamic workspace: {workspace, what, element}. */
    private final List<String[]> dynamicUses = new ArrayList<>();

    /** The rules of each plan, task and agent block written in the .asl files, by element id. */
    private final Map<String, String> generatedBlocks = new java.util.HashMap<>();
    /** The roles some agent plays (WFPlays, or a role they extend). */
    private final Set<String> playedRoles = new HashSet<>();

    /** The condition of a task for a goal: the beliefs of the GTSatisfies it comes from. */
    private record Condition(String goal, List<GraphEntity> beliefs, GraphRelationship rel, String element) {}

    @Override
    protected Sequences generate() {
        warned.clear();
        generatedBlocks.clear();
        beliefRules.clear();
        playedRoles.clear();
        triggers.clear();
        workspaces.clear();
        agentJoins.clear();
        agentFocuses.clear();
        Sequences p = new Sequences();
        try {
            File project = JaCaMoNames.projectFolder(getBrowser(), prop("asproject", ""));
            if (project == null) {
                Log.getInstance().logERROR("The JaCaMo project is created next to the specification, which has not "
                        + "been saved yet. Save the specification (or give the folder in the property asproject "
                        + "of this module) and generate again");
                fatalError();
                return p;
            }
            // ── HADK: the rules of the harness (R1–R11, R13, R14), before writing any code ──
            if (!harnessRulesHold())
                return p;
            String projName = JaCaMoNames.projectName(project, prop("projectname", ""));
            project.mkdirs();
            copyGradleWrapper(project);
            // ── HADK: the runtime of the harness and what each commission is ──
            harness = HarnessGeneration.of(getBrowser());
            if (harness != null) {
                harness.writeFiles(project);
                Repeat deps = new Repeat("harnessdeps");
                p.addRepeat(deps);
                deps.add(new Var("langchain4j", HarnessGeneration.LANGCHAIN4J));
                    deps.add(new Var("langchain4jmcp", HarnessGeneration.LANGCHAIN4J_MCP));
            }
            p.addVar(new Var("projectfolder", project.getAbsolutePath().replace('\\', '/')));
            p.addVar(new Var("projectname", projName));

            // ── Python: artifacts and internal actions implemented in Python ──
            PythonBindings python = PythonBindings.of(getBrowser());
            for (PythonBindings.Problem pr : python.problems)
                problem(pr.error(), pr.message(), pr.element());

            // ── Environment: CArtAgO workspaces (Workspace) ───────────────────
            // the workspaces a rule creates (GTCreates) are not in the .jcm
            dynamicWorkspaces.clear();
            for (GraphEntity ws : allOfType("Workspace"))
                if (!creators(ws).isEmpty())
                    dynamicWorkspaces.add(JaCaMoNames.atom(ws.getID()));
            for (GraphEntity ws : allOfType("Workspace"))
                if (!dynamicWorkspaces.contains(JaCaMoNames.atom(ws.getID())))
                    workspace(p, JaCaMoNames.atom(ws.getID()));

            // ── Environment: CArtAgO artifacts (EnvironmentApplication) ─────────
            for (GraphEntity app : allOfType("EnvironmentApplication")) {
                // the artifacts of a workspace a rule creates are made by that rule
                if (!dynamicWorkspaces.contains(workspaceOf(app)))
                    jcmArtifact(p, app);
                PythonBindings.Binding binding = python.get(app);
                Repeat rr = binding != null ? pythonArtifact(p, app, binding, project) : javaArtifact(p, app, project);
                if (rr == null)
                    continue;
                // the signals the agents perceive (EPerceivesNotification): listed in the Java
                // skeleton, and checked in the code already written
                if (binding != null)
                    addArtifactSignals(null, app, new File(project, binding.path()));
                else
                    addArtifactSignals(rr, app, new File(project, "src/env/"
                                       + JaCaMoNames.artifactClass(app).replace('.', '/') + ".java"));
                for (GraphEntity prop : related(app, "EHasObservableProperty")) {
                    Repeat r = new Repeat("obsproperties");
                    rr.add(r);
                    r.add(new Var("propertyid",   JaCaMoNames.atom(prop.getID())));
                    r.add(new Var("propertyargs", slotList(prop)));
                    r.add(new Var("propertyinit", initialValues(prop)));
                }
                if (binding == null)
                    addOperations(rr, app);
            }

            // ── Previous version of the profile: Resource as artifact ─────────
            for (GraphEntity resource : allOfType("Resource")) {
                legacy(resource, resource.getID(), "Resource " + q(resource.getID()) + " is generated as a CArtAgO "
                       + "artifact, but in the AgentSpeak profile the artifacts are EnvironmentApplications. "
                       + "Model it as an EnvironmentApplication in the Environment Model");
                jcmArtifact(p, resource);
                artifact(p, resource);
            }

            // a project without workspaces or artifacts still has the default workspace
            if (workspaces.isEmpty())
                workspace(p, DEFAULT_WORKSPACE);

            // ── Environment: libraries of internal actions (InternalApplication) ─
            for (GraphEntity lib : allOfType("InternalApplication")) {
                Repeat jr = new Repeat("jcmlibraries");
                p.addRepeat(jr);
                jr.add(new Var("libraryid", lib.getID()));
                jr.add(new Var("packagepath", JaCaMoNames.internalPackage(lib).replace('.', '/')));
                PythonBindings.Binding binding = python.get(lib);
                if (binding != null) {
                    pythonLibrary(p, lib, binding, project);
                    continue;
                }
                Repeat rr = new Repeat("internalactions");
                p.addRepeat(rr);
                rr.add(new Var("libraryid", lib.getID()));
                rr.add(new Var("package",   JaCaMoNames.internalPackage(lib)));
                rr.add(new Var("packagepath", JaCaMoNames.internalPackage(lib).replace('.', '/')));
                addOperations(rr, lib);
                for (GraphEntity op : operations(lib))
                    staleGateway(new File(project, "src/agt/" + JaCaMoNames.internalPackage(lib).replace('.', '/') + "/"
                                          + opName(op) + ".java"), lib, project);
            }

            // ── Python modules and the runtime of the gateways ────────────────
            pythonModules(p, python, project);

            // ── Organisation: Moise specifications (Organization Model) ───────
            GraphEntity[] agents = allOfType("Agent");
            moise = new MoiseOrganisation(new MoiseOrganisation.Context() {
                public GraphRelationship[] relationships(GraphEntity e) { return allRelationships(e); }
                public void problem(boolean error, String message, String element) {
                    AgentSpeakGenerator.this.problem(error, message, element);
                }
            }, projName);
            moise.build(List.of(allOfType("Organization")), List.of(allOfType("OrganizationGroup")),
                        List.of(allOfType("Scheme")), List.of(allOfType("Mission")), List.of(allOfType("Role")),
                        List.of(agents));
            for (MoiseOrganisation.Organisation org : moise.organisations()) {
                // written here and not with a template, which would decode the
                // entities of the values (a condition with < or ")
                File spec = new File(project, "src/org/" + org.file);
                try {
                    spec.getParentFile().mkdirs();
                    java.nio.file.Files.writeString(spec.toPath(), org.xml.toString(),
                                                    java.nio.charset.StandardCharsets.UTF_8);
                    Log.getInstance().logSYS("writing to " + spec.getAbsolutePath());
                } catch (java.io.IOException e) {
                    Log.getInstance().logERROR("Could not write the Moise organisation " + spec + ": " + e.getMessage());
                    fatalError();
                }
                Repeat jr = new Repeat("organisations");
                p.addRepeat(jr);
                jr.add(new Var("orgblock", org.jcm.toString()));
            }

            // ── Interactions: the messages of the model ──────────────────────
            messages = JaCaMoMessages.all(getBrowser());
            checkMessages();

            // ── Agents ────────────────────────────────────────────────────────
            Map<String, String> aslOwners = new java.util.HashMap<>();
            for (GraphEntity agent : agents) {
                Repeat ar = new Repeat("jasonagents");
                p.addRepeat(ar);

                // the .asl of the agent: the aslFile of its AslCodeComponent, or its name
                String asl = JaCaMoNames.aslFile(agent);
                String owner = aslOwners.putIfAbsent(asl, agent.getID());
                if (owner != null)
                    problem(true, "Agents " + q(owner) + " and " + q(agent.getID()) + " are both generated in "
                            + "src/agt/" + asl + " (the aslFile of their AslCodeComponents), so one of them overwrites "
                            + "the other. Give each agent its own aslFile", agent.getID());
                ar.add(new Var("agentid", JaCaMoNames.atom(agent.getID())));
                ar.add(new Var("aslfile", asl));
                // the other rules of the agent: its own code components
                ar.add(new Var("agentnode", agent.getID()));
                ar.add(new Var("agentcode", code(agent)));
                ar.add(new Var("harnessrules", harness == null ? "" : harness.rules(agent)));
                generatedBlocks.put(agent.getID(), code(agent));
                // an agent that plays a role with norms fulfils its obligations (Moise)
                if (moise.isObedient(agent.getID()))
                    ar.add(new Repeat("orgobedient"));

                currentAgent = agent.getID();
                agentSignals.clear();
                handledSignals.clear();
                agentTriggers.clear();
                conditions.clear();
                unconditioned.clear();
                createdWorkspaces.clear();
                dynamicUses.clear();
                agentSends.clear();
                agentGoals.clear();
                createdGoals.clear();
                Set<String> seen = populateAgent(ar, agent);
                addMessages(ar, agent, seen);
                checkDynamicWorkspaces(agent);
                addSignalHandlers(ar, agent);
                addConditionRules(ar, seen);
                checkConditions(agent, seen);
                checkCreatedGoals(agent, seen);
            }
            currentAgent = null;

            checkUnusedBeliefRules();

            // ── Agents of the .jcm: one of each type, or those of the deployments ─
            jcmAgents(p, agents);

            // ── Roles with plans that no agent plays, and .asl files of no agent ─
            checkUnplayedRoles();
            removeStaleAsl(project, aslOwners.keySet());

            // ── Code components whose code is not included in any file ──────
            checkUnusedCode();

        } catch (Exception ex) {
            Log.getInstance().logERROR("Internal error of the AgentSpeak generator (" + ex
                    + "), so the generated files are incomplete. The details are in the standard error of the editor");
            ex.printStackTrace();
            fatalError();
        }
        return p;
    }

    /**
     * Warns about the goals a rule of the agent creates (GTCreates) that no
     * rule of the agent is triggered by (+!goal): the !goal of its body fails.
     */
    private void checkCreatedGoals(GraphEntity agent, Set<String> seen) {
        Set<String> warned = new HashSet<>();
        for (String[] c : createdGoals)
            if (!agentGoals.contains(c[0]) && !taught(c[0], agent, seen) && warned.add(c[0] + c[2]))
                problem(false, c[1] + " creates goal " + q(c[0]) + " (GTCreates), so its rule calls !" + c[0]
                        + ", but agent " + q(agent.getID()) + " has no rule for +!" + c[0] + " and the call fails: give "
                        + "the agent (or a role it plays) a task or plan that satisfies " + q(c[0]) + " (GTSatisfies)",
                        c[2]);
    }

    // ── Agent data population ─────────────────────────────────────────────────

    private Set<String> populateAgent(Repeat ar, GraphEntity agent) {
        Set<String> seen = new HashSet<>();
        try {
            GraphRelationship[] rels = allRelationships(agent);
            for (GraphRelationship rel : rels) {
                GraphRole[] roles = rel.getRoles();
                for (GraphRole role : roles) {
                    GraphEntity other;
                    try { other = role.getPlayer(); } catch (NullEntity e) { continue; }
                    if (other == null || other.getID().equals(agent.getID())) continue;
                    String relType = rel.getType();

                    switch (other.getType()) {
                        case "MentalState" -> {
                            if ("AHasMS".equals(relType))
                                populateMentalState(ar, other, seen);
                        }
                        case "Role" -> {
                            if ("WFPlays".equals(relType))
                                for (GraphEntity r : withAscendants(other)) {
                                    playedRoles.add(r.getID());
                                    if (seen.add("role:" + r.getID())) {
                                        addRole(ar, r);
                                        populateRole(ar, r, seen);
                                    }
                                }
                        }
                        case "Plan", "Task" -> addResponsibility(ar, other, relType, seen);
                        case "Goal"      -> {
                            // goals of the agent belong to the agent diagrams
                            if (!inDiagram(rel, "AgentModel") && !inDiagram(rel, "TasksAndGoalsModel"))
                                legacy(rel, other.getID(), "Goal " + q(other.getID()) + " is connected to agent "
                                       + q(agent.getID()) + " with " + relType + " outside the agent diagrams; it is "
                                       + "generated as an initial goal of the agent. The goals of an agent belong to it: "
                                       + "put it in the MentalState of the agent (Agent Model) or give it to a role it plays");
                            addGoal(ar, other, seen);
                        }
                        case "FrameFact" -> {
                            legacy(rel, other.getID(), "FrameFact " + q(other.getID()) + " is connected directly to agent "
                                   + q(agent.getID()) + " with " + relType + "; it is generated as an initial belief. "
                                   + "A belief goes in the MentalState of the agent (Agent Model); a perception is an "
                                   + "observable property of an artifact (EHasObservableProperty, Environment Model)");
                            addBelief(ar, other, seen);
                        }
                        case "ApplicationEventSlots" -> {
                            if ("AExecutes".equals(relType)) {
                                List<GraphEntity> providers = related(other, "EProvidesOperation");
                                if (providers.isEmpty()) {
                                    // a trigger (perception or signal) the agent reacts to
                                    addPerAgentAction(ar, other, seen);
                                    agentTriggers.add(other);
                                } else {
                                    // previous version of the profile: an operation the agent uses
                                    legacy(rel, other.getID(), "Agent " + q(agent.getID()) + " uses operation "
                                           + q(other.getID()) + " with AExecutes, but in the AgentSpeak profile the "
                                           + "operations are the Methods of the application, checked in the Operations "
                                           + "of the relationship of the agent with it (EPerceives*, Environment Model). "
                                           + "Load the specification with the AgentSpeak profile active (the editor "
                                           + "converts it) and save it");
                                    for (GraphEntity provider : providers)
                                        addOperationUse(ar, other, provider, seen);
                                }
                            }
                        }
                        case "EnvironmentApplication" -> {
                            if (relType.startsWith("EPerceives")) {
                                addPerceivedArtifact(ar, other, seen);
                                addUsedOperations(ar, rel, other, seen);
                            }
                            if (relType.startsWith("EPerceives"))
                                addTriggers(rel, agent, other, seen);
                        }
                        case "InternalApplication" -> {
                            // a library of internal actions: only the operations the agent uses
                            if (relType.startsWith("EPerceives"))
                                addUsedOperations(ar, rel, other, seen);
                        }
                        case "Interaction" -> {
                            if (("IInitiates".equals(relType) || "IColaborates".equals(relType))
                                    && seen.add("interaction:" + other.getID()))
                                addInteraction(ar, other);
                        }
                        case "Workspace" -> {
                            if ("EJoinsWorkspace".equals(relType))
                                joinWorkspace(ar, JaCaMoNames.atom(other.getID()), seen);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            Log.getInstance().logERROR("Error processing agent " + agent.getID()
                    + ": " + ex.getMessage());
            ex.printStackTrace();
            fatalError();
        }
        return seen;
    }

    /**
     * A role and the roles it extends (ARoleInheritance, from the role that
     * extends to the role extended), directly or through others, in this order.
     */
    private List<GraphEntity> withAscendants(GraphEntity role) {
        List<GraphEntity> result = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        result.add(role);
        ids.add(role.getID());
        for (int i = 0; i < result.size(); i++)
            for (GraphRelationship rel : allRelationships(result.get(i))) {
                if (!"ARoleInheritance".equals(rel.getType()) || !playsEnd(rel, result.get(i), "source"))
                    continue;
                for (GraphRole r : rel.getRoles()) {
                    GraphEntity parent;
                    try { parent = r.getPlayer(); } catch (NullEntity e) { continue; }
                    if (parent != null && r.getName().endsWith("target") && "Role".equals(parent.getType())
                            && ids.add(parent.getID()))
                        result.add(parent);
                }
            }
        return result;
    }

    /**
     * A role and the roles that extend it (ARoleInheritance, from the role that
     * extends to the role extended), directly or through others, in this order:
     * a message to a role reaches the agents that play it or a role that extends
     * it, as in the IAF (an agent registers the roles its roles extend), since
     * play/3 of Moise only has the roles the agents adopt.
     */
    private List<GraphEntity> withDescendants(GraphEntity role) {
        List<GraphEntity> result = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        result.add(role);
        ids.add(role.getID());
        for (int i = 0; i < result.size(); i++)
            for (GraphRelationship rel : allRelationships(result.get(i))) {
                if (!"ARoleInheritance".equals(rel.getType()) || !playsEnd(rel, result.get(i), "target"))
                    continue;
                for (GraphRole r : rel.getRoles()) {
                    GraphEntity child;
                    try { child = r.getPlayer(); } catch (NullEntity e) { continue; }
                    if (child != null && r.getName().endsWith("source") && "Role".equals(child.getType())
                            && ids.add(child.getID()))
                        result.add(child);
                }
            }
        return result;
    }

    /** play(Ag, role, _) of a role, or the disjunction of those of several: (play(Ag, a, _) | play(Ag, b, _)). */
    private static String playsAny(List<GraphEntity> roles, String ag) {
        List<String> plays = new ArrayList<>();
        for (GraphEntity r : roles)
            plays.add("play(" + ag + ", " + JaCaMoNames.atom(r.getID()) + ", _)");
        return plays.size() == 1 ? plays.get(0) : "(" + String.join(" | ", plays) + ")";
    }

    /** The roles of a receiver role (it and the ones that extend it) that are played in a Moise group. */
    private List<GraphEntity> playedReceivers(GraphEntity role) {
        List<GraphEntity> result = new ArrayList<>();
        for (GraphEntity r : withDescendants(role))
            if (moise != null && moise.organisationOf(r.getID()) != null)
                result.add(r);
        return result;
    }

    /** Whether the element plays the end ("source" or "target") of the relationship. */
    private boolean playsEnd(GraphRelationship rel, GraphEntity element, String end) {
        for (GraphRole r : rel.getRoles()) {
            try {
                if (r.getName().endsWith(end) && r.getPlayer() != null
                        && r.getPlayer().getID().equals(element.getID()))
                    return true;
            } catch (NullEntity e) {
                // no player
            }
        }
        return false;
    }

    /**
     * A plan (or task) of the agent, or of a role it plays: its rules, for the
     * goals it satisfies; one the agent is responsible for that satisfies none,
     * consumes no event and receives no message is an initial intention of its
     * own, if its rules are triggered by it (+!plan).
     */
    private void addResponsibility(Repeat ar, GraphEntity element, String relType, Set<String> seen) {
        boolean responsible = "WFResponsable".equals(relType);
        if (responsible && satisfiedGoals(element).isEmpty() && consumedEvents(element).isEmpty()
                && JaCaMoMessages.receptionTriggers(element).isEmpty()
                && !isSubplan(element) && triggeredByItself(element))
            addGoal(ar, element, seen);
        if ("Plan".equals(element.getType()))
            addPlan(ar, element, seen);
        else if (responsible)
            addRules(ar, element, null, "task", seen);
    }

    /**
     * Warns about the roles responsible for plans or tasks (WFResponsable)
     * that no agent plays: their rules are in no .asl file.
     */
    private void checkUnplayedRoles() throws Exception {
        for (GraphEntity role : allOfType("Role")) {
            if (playedRoles.contains(role.getID()))
                continue;
            List<GraphEntity> plans = new ArrayList<>();
            for (GraphEntity e : related(role, "WFResponsable"))
                if ("Plan".equals(e.getType()) || "Task".equals(e.getType()))
                    plans.add(e);
            if (!plans.isEmpty())
                problem(false, "Role " + q(role.getID()) + " is responsible for " + names(plans) + " (WFResponsable), "
                        + "but no agent plays it (WFPlays, Organization Model), so their rules are in no .asl file. "
                        + "Make the agents that must have them play the role", role.getID());
        }
    }

    /**
     * The .asl files the generator wrote before for agents that are no longer
     * in the model (removed, renamed, or with another aslFile): they are not
     * in the .jcm. One whose rules are all in the model (the same rules in
     * the .asl of an agent, or none) is removed; one with rules that are not,
     * written in it after the last generation, is kept, with a warning. The
     * .asl files not written by the generator are not touched.
     */
    private void removeStaleAsl(File project, Set<String> current) {
        File[] files = new File(project, "src/agt").listFiles((d, n) -> n.endsWith(".asl"));
        if (files == null)
            return;
        for (File f : files) {
            if (current.contains(f.getName()))
                continue;
            String text;
            try {
                text = java.nio.file.Files.readString(f.toPath(), java.nio.charset.StandardCharsets.UTF_8);
            } catch (java.io.IOException e) {
                continue;
            }
            if (!text.contains("generated by the IDK from the AgentSpeak"))
                continue;
            List<String> unsaved = new ArrayList<>();
            for (Map.Entry<String, String> b : AslCode.blocks(text).entrySet()) {
                String rules = b.getValue(), generated = generatedBlocks.get(b.getKey());
                if (!rules.isBlank() && !rules.contains(".print(\"TODO: ")
                        && (generated == null || !AslCode.same(rules, generated)))
                    unsaved.add(b.getKey());
            }
            if (unsaved.isEmpty() && f.delete())
                Log.getInstance().logSYS("removed src/agt/" + f.getName() + ": it is the program of no agent of the "
                                         + "model (removed or renamed), and its rules are in the model");
            else if (!unsaved.isEmpty())
                problem(false, "src/agt/" + f.getName() + " is the program of no agent of the model (removed or "
                        + "renamed?), so it is not in the .jcm, but it has rules that are not in the model (blocks "
                        + String.join(", ", unsaved) + "). Upload them with the Code synchronizer (AgentSpeak), or "
                        + "move them to the .asl of another agent, and remove the file", f.getName());
        }
    }

    /** What an agent gets from a role it plays: its MentalState, its goals and its plans. */
    private void populateRole(Repeat ar, GraphEntity role, Set<String> seen) {
        try {
            for (GraphRelationship rel : allRelationships(role)) {
                for (GraphRole r : rel.getRoles()) {
                    GraphEntity other;
                    try { other = r.getPlayer(); } catch (NullEntity e) { continue; }
                    if (other == null || other.getID().equals(role.getID())) continue;
                    if ("AHasMS".equals(rel.getType()) && "MentalState".equals(other.getType()))
                        populateMentalState(ar, other, seen);
                    else if ("GTPursues".equals(rel.getType()) && "Goal".equals(other.getType()))
                        addGoal(ar, other, seen);
                    // the plans of the role are plans of the agents that play it
                    else if ("WFResponsable".equals(rel.getType())
                             && ("Plan".equals(other.getType()) || "Task".equals(other.getType())))
                        addResponsibility(ar, other, rel.getType(), seen);
                    // the interactions the role initiates or collaborates in
                    else if (("IInitiates".equals(rel.getType()) || "IColaborates".equals(rel.getType()))
                             && "Interaction".equals(other.getType()) && seen.add("interaction:" + other.getID()))
                        addInteraction(ar, other);
                }
            }
        } catch (Exception ex) {
            Log.getInstance().logERROR("Error processing role " + role.getID()
                    + ": " + ex.getMessage());
            ex.printStackTrace();
            fatalError();
        }
    }

    private void populateMentalState(Repeat ar, GraphEntity ms, Set<String> seen) {
        try {
            GraphRelationship[] rels = allRelationships(ms);
            for (GraphRelationship rel : rels) {
                if (!"AContainsME".equals(rel.getType())) continue;
                GraphRole[] roles = rel.getRoles();
                for (GraphRole role : roles) {
                    GraphEntity me;
                    try { me = role.getPlayer(); } catch (NullEntity e) { continue; }
                    if (me == null || me.getID().equals(ms.getID())) continue;
                    switch (me.getType()) {
                        case "FrameFact"            -> addBelief(ar, me, seen);
                        case "ApplicationEventSlots" -> {
                            addPerAgentAction(ar, me, seen);
                            agentTriggers.add(me);
                        }
                        case "Goal"                 -> addGoal(ar, me, seen);
                    }
                }
            }
        } catch (Exception ex) {
            Log.getInstance().logERROR("Error processing MentalState " + ms.getID()
                    + ": " + ex.getMessage());
            ex.printStackTrace();
            fatalError();
        }
    }

    // ── Element builders ──────────────────────────────────────────────────────

    private void addGoal(Repeat ar, GraphEntity g, Set<String> seen) {
        if (!seen.add("goal:" + g.getID())) return;
        List<GraphEntity> reactive = serviceGoal(g);
        Repeat r = new Repeat(reactive.isEmpty() ? "initialgoals" : "servicegoals");
        ar.add(r);
        r.add(new Var("goalid", JaCaMoNames.atom(g.getID())));
        if (!reactive.isEmpty())
            r.add(new Var("reactions", String.join(", ", ids(reactive))));
    }

    /**
     * The tasks that satisfy a goal, when all of them are triggered by events
     * or messages (and there are some): the agent pursues it by reacting to
     * them, as a service goal of the IAF, so it is not an initial goal (no
     * rule is triggered by +!goal). Empty for the other goals.
     */
    private List<GraphEntity> serviceGoal(GraphEntity goal) {
        List<GraphEntity> satisfiers = new ArrayList<>();
        for (GraphRelationship rel : allRelationships(goal)) {
            if (!"GTSatisfies".equals(rel.getType()) || !playsEnd(rel, goal, "target"))
                continue;
            for (GraphRole role : rel.getRoles()) {
                GraphEntity e;
                try { e = role.getPlayer(); } catch (NullEntity ex) { continue; }
                if (e != null && role.getName().endsWith("source")
                        && ("Task".equals(e.getType()) || "Plan".equals(e.getType())))
                    satisfiers.add(e);
            }
        }
        for (GraphEntity e : satisfiers)
            if (consumedEvents(e).isEmpty() && JaCaMoMessages.receptionTriggers(e).isEmpty())
                return List.of();
        return satisfiers;
    }

    private void addBelief(Repeat ar, GraphEntity b, Set<String> seen) {
        if (hasRule(b)) {
            addBeliefRule(ar, b, seen);
            return;
        }
        if (!seen.add("belief:" + b.getID())) return;
        Repeat r = new Repeat("beliefs");
        ar.add(r);
        // the values of its slots are the arguments: count(0)
        String values = slotValues(b);
        r.add(new Var("belief", JaCaMoNames.atom(b.getID()) + (values.isEmpty() ? "" : "(" + values + ")")));
    }

    /** The FrameFacts with code written as rules in some .asl (see addBeliefRule). */
    private final Set<String> beliefRules = new HashSet<>();

    /** Whether a FrameFact is defined by a rule: it has a code component (CDUsesCode). */
    private boolean hasRule(GraphEntity fact) {
        return "FrameFact".equals(fact.getType()) && !code(fact).isBlank();
    }

    /**
     * A belief defined by a rule (a FrameFact with a code component, Component
     * Diagram): head :- code, with a variable for each slot in the head, or its
     * code if it is complete rules, in a block of the initial beliefs that the
     * synchronizers upload. Warns when the model also gives it values that a
     * rule cannot take: an observable property of an artifact, or a belief a
     * task adds, changes or removes.
     */
    private void addBeliefRule(Repeat ar, GraphEntity fact, Set<String> seen) {
        if (!seen.add("belief:" + fact.getID())) return;
        String rules = AslCode.beliefRule(JaCaMoNames.ruleHead(fact), code(fact));
        Repeat r = new Repeat("beliefrules");
        ar.add(r);
        r.add(new Var("nodeid", fact.getID()));
        r.add(new Var("rules", rules));
        generatedBlocks.put(fact.getID(), rules);
        if (!beliefRules.add(fact.getID()))
            return;
        String what = "FrameFact " + q(fact.getID()) + " is defined by a rule (its code component)";
        for (GraphEntity app : related(fact, "EHasObservableProperty"))
            if (!app.getID().equals(fact.getID()))
                problem(false, what + ", but it is also an observable property of " + q(app.getID()) + ": the "
                        + "agents that focus on it believe both the values of the artifact and those of the rule. "
                        + "Give the rule another name", fact.getID());
        for (String rel : List.of("WFProduces", "GTCreates", "WFConsumes"))
            for (GraphEntity t : related(fact, rel))
                if ("Task".equals(t.getType()) || "Plan".equals(t.getType()))
                    problem(false, what + ", but " + t.getType() + " " + q(t.getID()) + " "
                            + ("WFConsumes".equals(rel) ? "removes" : "adds") + " it (" + rel + "): a rule cannot be "
                            + "added or removed, the task adds or removes a fact besides it", fact.getID());
    }

    /**
     * The beliefs defined by a rule that the current agent uses in the
     * condition of a task (SatisfactionBeliefs) without having them in its
     * MentalState: it gets their rules too.
     */
    private void addConditionRules(Repeat ar, Set<String> seen) {
        for (Condition c : conditions)
            for (GraphEntity b : c.beliefs())
                if (hasRule(b))
                    addBeliefRule(ar, b, seen);
    }

    /** Warns about the beliefs defined by a rule that no agent has. */
    private void checkUnusedBeliefRules() throws Exception {
        for (GraphEntity fact : allOfType("FrameFact"))
            if (hasRule(fact) && !beliefRules.contains(fact.getID()))
                problem(false, "FrameFact " + q(fact.getID()) + " is defined by a rule (its code component), but no "
                        + "agent has it: put it in the MentalState of the agents or roles that use it (AContainsME, "
                        + "Agent Model), or use it in the condition of one of their tasks (SatisfactionBeliefs)",
                        fact.getID());
    }

    /**
     * The rules of a plan connected to the agent: those of the tasks it
     * contains (WFContainsTask), one block each, those with a condition first
     * (the first rule that applies is the one that runs); then its own code
     * (code component), or its own rule if it has no tasks. Their trigger is
     * the goal they satisfy, or that of the plan (see triggers).
     */
    private void addPlan(Repeat ar, GraphEntity plan, Set<String> seen) {
        checkPlanConditions(plan);
        List<GraphEntity> parts = new ArrayList<>(), unconditional = new ArrayList<>();
        for (GraphEntity t : contained(plan))
            (hasCondition(t) ? parts : unconditional).add(t);
        parts.addAll(unconditional);
        for (GraphEntity part : parts)
            addRules(ar, part, plan, part.getType().toLowerCase(), seen);
        if (parts.isEmpty() || !code(plan).isBlank())
            addRules(ar, plan, null, "plan", seen);
    }

    /**
     * Whether a task has a condition for some goal (SatisfactionBeliefs of its
     * GTSatisfies), or its complete rules (code component) all have a context.
     */
    private boolean hasCondition(GraphEntity element) {
        if (!"Task".equals(element.getType()))
            return false;
        for (GraphRelationship sat : JaCaMoNames.satisfies(element))
            if (!hiddenByProfile(sat) && !JaCaMoNames.satisfactionBeliefs(sat).isEmpty())
                return true;
        String code = code(element);
        if (!AslCode.isCompleteRules(code))
            return false;
        List<AslCode.Rule> rules = new ArrayList<>();
        for (AslCode.Rule r : AslCode.splitRules(code))
            if (r.isPlan())
                rules.add(r);
        return !rules.isEmpty() && rules.stream().noneMatch(r -> AslCode.TRUE.equals(r.context()));
    }

    /**
     * A plan satisfies its goals without conditions: the SatisfactionBeliefs of
     * its GTSatisfies (from a previous version of the profile) are ignored.
     */
    private void checkPlanConditions(GraphEntity plan) {
        for (GraphRelationship sat : JaCaMoNames.satisfies(plan)) {
            List<GraphEntity> beliefs = JaCaMoNames.satisfactionBeliefs(sat);
            if (beliefs.isEmpty() || hiddenByProfile(sat))
                continue;
            report(false, sat, plan.getID(), "The GTSatisfies from plan " + q(plan.getID()) + " to goal "
                   + q(JaCaMoNames.goalOf(sat).getID()) + " has SatisfactionBeliefs (" + names(beliefs) + "), which are "
                   + "ignored: a plan satisfies its goals without conditions. Give the condition to the GTSatisfies "
                   + "of one of its tasks (Tasks and Goals Model), where it is the context of the rule of the task, "
                   + "and uncheck them in the GTSatisfies of the plan");
        }
    }

    /**
     * Whether the rules of a plan or task that satisfies no goal are triggered
     * by itself (+!plan): those the generator writes for the body of its code
     * component (or for none), or complete rules written for +!plan; not the
     * complete rules written for other goals (+!start), which would leave the
     * intention !plan without rules.
     */
    private boolean triggeredByItself(GraphEntity element) {
        String code = code(element);
        if (!AslCode.isCompleteRules(code))
            return true;
        return AslCode.triggerNames(code).contains(JaCaMoNames.atom(element.getID()));
    }

    /** The tasks or plans a plan contains (it is the source of WFContainsTask). */
    private List<GraphEntity> contained(GraphEntity plan) {
        return plansJoined(plan, "WFContainsTask", true);
    }

    /** The subplans (or subtasks) of a plan or task: the targets of the WFDecomposes it is the source of. */
    private List<GraphEntity> subplans(GraphEntity element) {
        return plansJoined(element, "WFDecomposes", true);
    }

    /** Whether a plan or task is the subplan of another one (the target of a WFDecomposes). */
    private boolean isSubplan(GraphEntity element) {
        return !plansJoined(element, "WFDecomposes", false).isEmpty();
    }

    /**
     * The tasks or plans joined to an element with relationships of a type in
     * which it is the source (the targets) or the target (the sources).
     */
    private List<GraphEntity> plansJoined(GraphEntity element, String relType, boolean asSource) {
        String mine = asSource ? "source" : "target", theirs = asSource ? "target" : "source";
        List<GraphEntity> result = new ArrayList<>();
        for (GraphRelationship rel : allRelationships(element)) {
            if (!relType.equals(rel.getType())) continue;
            boolean playsMine = false;
            List<GraphEntity> others = new ArrayList<>();
            for (GraphRole role : rel.getRoles()) {
                GraphEntity e;
                try { e = role.getPlayer(); } catch (NullEntity ex) { continue; }
                if (e == null) continue;
                if (e.getID().equals(element.getID()))
                    playsMine = playsMine || role.getName().endsWith(mine);
                else if (role.getName().endsWith(theirs) && ("Task".equals(e.getType()) || "Plan".equals(e.getType())))
                    others.add(e);
            }
            if (playsMine)
                for (GraphEntity o : others)
                    if (result.stream().noneMatch(x -> x.getID().equals(o.getID())))
                        result.add(o);
        }
        return result;
    }

    /**
     * The block of rules of a plan or task (of the plan given, or null), from
     * its code component, for the goals that trigger them.
     */
    private void addRules(Repeat ar, GraphEntity element, GraphEntity plan, String kind, Set<String> seen) {
        if (!seen.add("rules:" + element.getID())) return;
        List<String> triggers = triggers(element, plan);
        List<String> contexts = JaCaMoNames.contexts(element, triggers);
        for (String t : triggers)
            if (!t.startsWith("+") && !t.startsWith("-"))
                agentGoals.add(t);
            else if (t.startsWith("+!"))
                agentGoals.add(AslCode.triggerName(t));
        collectConditions(element, triggers);
        for (GraphEntity e : consumedEvents(element))
            handledSignals.putIfAbsent(e.getID(), element.getType().toLowerCase() + " " + element.getID());
        String code = code(element);
        checkTriggers(element, plan, code);
        checkOrder(element, triggers, contexts, code);
        String missing = "TODO: " + kind + " " + element.getID() + " has no AgentSpeak code component (CDUsesCode)";
        // its environment and organisation actions (Tasks and Goals Model): the body of a rule
        // without code, checked in the code written
        List<String[]> actions = ruleActions(ar, element, seen);
        if (code.isBlank() && !actions.isEmpty()) {
            List<String> body = new ArrayList<>();
            body.add(".print(\"" + missing + ": its actions come from the model\")");
            for (String[] a : actions)
                body.add(a[0]);
            code = String.join(";\n", body); // AslCode.rules indents every line of the body
        } else if (!code.isBlank()) {
            String written = code.replaceAll("\\s+", "");
            List<String> missed = new ArrayList<>(), add = new ArrayList<>();
            for (String[] a : actions)
                if (!written.contains(a[1])) {
                    missed.add(a[2] + " (" + a[3] + ")");
                    add.add(a[0]);
                }
            if (!missed.isEmpty())
                problem(false, element.getType() + " " + q(element.getID()) + " " + String.join("; ", missed)
                        + " in the model, but its code does not. Add to its code: " + String.join("; ", add)
                        + " (or remove those relationships from the Tasks and Goals Model)", element.getID());
        }
        Repeat r = new Repeat("plans");
        ar.add(r);
        r.add(new Var("nodeid", element.getID()));
        String rules = AslCode.rules(triggers, contexts, JaCaMoNames.atom(element.getID()), code, missing);
        r.add(new Var("rules", rules));
        generatedBlocks.put(element.getID(), rules);
        // its subplans (WFDecomposes): the agent has their rules too, for the !subgoal of its body
        for (GraphEntity sub : subplans(element)) {
            if ("Plan".equals(sub.getType()))
                addPlan(ar, sub, seen);
            else
                addRules(ar, sub, null, "task", seen);
        }
    }

    // ── Environment and organisation actions of a rule (Tasks and Goals Model) ─

    /** The entities a plan or task is joined to as the source of the relationships of a type, of some types. */
    private List<GraphEntity> targetsOf(GraphEntity element, String relType, String... types) {
        List<GraphEntity> result = new ArrayList<>();
        for (GraphRelationship rel : allRelationships(element)) {
            if (!relType.equals(rel.getType()) || !playsEnd(rel, element, "source"))
                continue;
            for (GraphRole role : rel.getRoles()) {
                GraphEntity e;
                try { e = role.getPlayer(); } catch (NullEntity ex) { continue; }
                if (e != null && role.getName().endsWith("target") && List.of(types).contains(e.getType())
                        && result.stream().noneMatch(x -> x.getID().equals(e.getID())))
                    result.add(e);
            }
        }
        return result;
    }

    /** The relationships of a type from a plan or task to an entity. */
    private List<GraphRelationship> relationshipsTo(GraphEntity element, String relType, GraphEntity target) {
        List<GraphRelationship> result = new ArrayList<>();
        for (GraphRelationship rel : allRelationships(element))
            if (relType.equals(rel.getType()) && playsEnd(rel, element, "source") && playsEnd(rel, target, "target"))
                result.add(rel);
        return result;
    }

    /** The tasks (or plans) that create a workspace (GTCreates : Task → Workspace). */
    private List<GraphEntity> creators(GraphEntity ws) {
        List<GraphEntity> result = new ArrayList<>();
        for (GraphRelationship rel : allRelationships(ws)) {
            if (!"GTCreates".equals(rel.getType()) || !playsEnd(rel, ws, "target"))
                continue;
            for (GraphRole role : rel.getRoles()) {
                GraphEntity e;
                try { e = role.getPlayer(); } catch (NullEntity ex) { continue; }
                if (e != null && role.getName().endsWith("source") && ("Task".equals(e.getType()) || "Plan".equals(e.getType())))
                    result.add(e);
            }
        }
        return result;
    }

    /** Whether the current agent perceives an application (EPerceives*: it focuses on the artifact). */
    private boolean perceives(GraphEntity app) {
        GraphEntity agent = getBrowser().findEntity(currentAgent);
        if (agent == null)
            return false;
        for (GraphRelationship rel : allRelationships(agent))
            if (rel.getType().startsWith("EPerceives") && playsEnd(rel, app, "target"))
                return true;
        return false;
    }

    /**
     * The group instances (artifact names of the .jcm) where a rule adopts or
     * leaves a role: the groups it uses (WFUses) that have the role, or else
     * the groups (OHasMember) or the Organization (its root group) that have
     * it; the first one if there are several, with a warning.
     */
    private List<String> groupsOfRole(GraphEntity element, GraphEntity role, List<GraphEntity> usedGroups) {
        List<String> own = new ArrayList<>();
        for (GraphEntity g : related(role, "OHasMember"))
            if ("OrganizationGroup".equals(g.getType()))
                own.add(JaCaMoNames.atom(g.getID()));
            else if ("Organization".equals(g.getType()))
                own.add(JaCaMoNames.atom(g.getID()) + "_group");
        List<String> result = new ArrayList<>();
        for (GraphEntity g : usedGroups)
            if (own.contains(JaCaMoNames.atom(g.getID())))
                result.add(JaCaMoNames.atom(g.getID()));
        if (!result.isEmpty())
            return result;
        if (!usedGroups.isEmpty()) {
            problem(false, element.getType() + " " + q(element.getID()) + " uses role " + q(role.getID()) + " in the "
                    + "groups it uses (WFUses), but none of them has it (OHasMember, Organization Model)", element.getID());
            return List.of(JaCaMoNames.atom(usedGroups.get(0).getID()));
        }
        if (own.isEmpty()) {
            problem(false, "Role " + q(role.getID()) + " of " + element.getType() + " " + q(element.getID()) + " is in no "
                    + "group (OHasMember from a group or an Organization, Organization Model), so the rule does not say "
                    + "in which group it is adopted or left", element.getID());
            return List.of();
        }
        if (own.size() > 1)
            problem(false, "Role " + q(role.getID()) + " is in the groups " + String.join(", ", own) + "; "
                    + element.getType() + " " + q(element.getID()) + " uses it in " + own.get(0) + ". Join the task "
                    + "with WFUses to the group to choose another one", element.getID());
        return List.of(own.get(0));
    }

    /** The scheme instance of a mission: the scheme the rule uses that has it, or the one of the mission. */
    private String schemeOf(GraphEntity element, GraphEntity mission, List<GraphEntity> usedSchemes) {
        List<GraphEntity> own = new ArrayList<>();
        for (GraphEntity s : related(mission, "WFDecomposesWF"))
            if ("Scheme".equals(s.getType()))
                own.add(s);
        for (GraphEntity s : usedSchemes)
            if (own.stream().anyMatch(o -> o.getID().equals(s.getID())))
                return JaCaMoNames.atom(s.getID());
        if (own.isEmpty()) {
            problem(false, "Mission " + q(mission.getID()) + " of " + element.getType() + " " + q(element.getID())
                    + " is in no scheme (WFDecomposesWF from a Scheme, Organization Model)", element.getID());
            return null;
        }
        return JaCaMoNames.atom(own.get(0).getID());
    }

    /**
     * "[artifact_name(team), wsp(shop)]": the annotation of an operation of an
     * organisational artifact (group or scheme) of the organisation of an
     * element, whose workspace JaCaMo needs to find it by its name.
     */
    private String in(String artifact, GraphEntity of) {
        if (artifact == null)
            return "";
        String o = moise == null ? null : moise.organisationOf(of.getID());
        return "[artifact_name(" + artifact + ")" + (o == null ? "" : ", wsp(" + o + ")") + "]";
    }

    /** "[wsp(shop)]": the workspace of the organisation of an element, for lookupArtifact. */
    private String wsp(GraphEntity of) {
        String o = moise == null ? null : moise.organisationOf(of.getID());
        return o == null ? "" : "[wsp(" + o + ")]";
    }

    /** A Jason variable for the parameter of an operation: n → N. */
    private static String variable(String name) {
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    /**
     * The actions of a rule, from its relationships in the Tasks and Goals
     * Model, in this order: the beliefs it removes (WFConsumes), the
     * workspaces it creates, the roles it adopts, the groups and schemes it
     * focuses on, the missions it commits to, the operations it calls, the
     * beliefs it adds (WFProduces), its subtasks, the goals it creates
     * (GTCreates), the messages it sends, the missions, roles and groups it
     * leaves and the groups it removes. Each one
     * is {action, what its code must contain, what it does, relationship}.
     */
    private List<String[]> ruleActions(Repeat ar, GraphEntity element, Set<String> seen) {
        List<String[]> result = new ArrayList<>();
        String what = element.getType() + " " + q(element.getID());
        // the FrameFacts it sends or receives as the content of an achieve or a question: they are a goal
        // or a query of the message, not beliefs, so producing or consuming them adds or removes nothing
        Set<String> contents = new HashSet<>();
        for (JaCaMoMessages.Message m : messages) {
            boolean sends = m.senderTasks.stream().anyMatch(t -> t.getID().equals(element.getID()));
            boolean receives = m.receiverTasks.stream().anyMatch(t -> t.getID().equals(element.getID()));
            // the content of a reply is the message itself, given to it as an argument (see replyRule)
            if (m.performative != null && (sends && m.inReplyTo != null
                    || (sends || receives) && !"tell".equals(m.performative) && !"untell".equals(m.performative)))
                for (GraphEntity c : m.contents)
                    contents.add(c.getID());
        }
        // the FrameFacts it receives in a tell: their beliefs have the source of the sender
        Set<String> received = new HashSet<>();
        for (JaCaMoMessages.Message m : messages)
            if ("tell".equals(m.performative) && m.wrapper == null
                    && m.receiverTasks.stream().anyMatch(t -> t.getID().equals(element.getID())))
                for (GraphEntity c : m.contents)
                    received.add(c.getID());
        // beliefs it removes (WFConsumes : Task → FrameFact): -count(_), -price(_)[source(Sender)] if received
        for (GraphEntity b : targetsOf(element, "WFConsumes", "FrameFact"))
            if (!contents.contains(b.getID()))
                result.add(new String[] {"-" + JaCaMoNames.beliefPattern(b)
                                         + (received.contains(b.getID()) ? "[source(Sender)]" : ""), "-" + JaCaMoNames.atom(b.getID()),
                                     "removes belief " + JaCaMoNames.atom(b.getID()), "WFConsumes"});
        // workspaces it creates: it joins them and makes their artifacts (focusing on the ones the agent perceives)
        for (GraphEntity ws : targetsOf(element, "GTCreates", "Workspace")) {
            String w = JaCaMoNames.atom(ws.getID());
            createdWorkspaces.add(w);
            result.add(new String[] {"createWorkspace(\"" + w + "\")", "createWorkspace(\"" + w + "\"",
                                     "creates workspace " + w, "GTCreates"});
            result.add(new String[] {"joinWorkspace(\"" + w + "\", _)", "joinWorkspace(\"" + w + "\"",
                                     "joins the workspace it creates, " + w, "GTCreates"});
            for (GraphEntity app : related(ws, "EContainsArtifact")) {
                if (!"EnvironmentApplication".equals(app.getType()))
                    continue;
                String a = JaCaMoNames.atom(app.getID()), v = "Art" + JaCaMoNames.className(app.getID());
                result.add(new String[] {"makeArtifact(\"" + a + "\", \"" + JaCaMoNames.artifactClass(app) + "\", [], " + v + ")",
                                         "makeArtifact(\"" + a + "\"", "makes artifact " + a + " of the workspace it "
                                         + "creates (EContainsArtifact)", "GTCreates"});
                if (perceives(app))
                    result.add(new String[] {"focus(" + v + ")", "focus(", "focuses on artifact " + a
                                             + ", which its agent perceives (EPerceives*)", "GTCreates"});
            }
        }
        // organisation (Moise): the agent joins the workspaces of the organisations (in the .jcm)
        List<GraphEntity> groups = targetsOf(element, "WFUses", "OrganizationGroup");
        List<GraphEntity> schemes = targetsOf(element, "WFUses", "Scheme");
        List<GraphEntity> organisational = new ArrayList<>();
        for (String rel : List.of("WFUses", "WFCancels", "GTDestroys"))
            organisational.addAll(targetsOf(element, rel, "Role", "OrganizationGroup", "Mission", "Scheme"));
        for (GraphEntity e : organisational) {
            String o = moise == null ? null : moise.organisationOf(e.getID());
            if (o != null)
                joinWorkspace(ar, o, seen);
            else
                problem(false, e.getType() + " " + q(e.getID()) + " of " + what + " is in no Moise organisation "
                        + "(Organization Model), so the rule cannot use it", element.getID());
        }
        Set<String> adoptedIn = new HashSet<>();
        for (GraphEntity role : targetsOf(element, "WFUses", "Role"))
            for (String g : groupsOfRole(element, role, groups)) {
                adoptedIn.add(g);
                String r = JaCaMoNames.atom(role.getID());
                result.add(new String[] {"adoptRole(" + r + ")" + in(g, role), "adoptRole(" + r,
                                         "adopts role " + r + " in group " + g, "WFUses"});
            }
        for (GraphEntity group : groups) {
            String g = JaCaMoNames.atom(group.getID()), v = "Grp" + JaCaMoNames.className(group.getID());
            if (!adoptedIn.contains(g))
                problem(false, what + " uses group " + q(group.getID()) + " (WFUses), but adopts none of its roles: "
                        + "an agent is a member of a Moise group by adopting a role in it. Join the task also to the "
                        + "role with WFUses (the rule only focuses on the group)", element.getID());
            result.add(new String[] {"lookupArtifact(\"" + g + "\", " + v + ")" + wsp(group), "lookupArtifact(\"" + g + "\"",
                                     "uses group " + g, "WFUses"});
            result.add(new String[] {"focus(" + v + ")", "focus(" + v, "focuses on group " + g, "WFUses"});
        }
        for (GraphEntity scheme : schemes) {
            String sc = JaCaMoNames.atom(scheme.getID()), v = "Sch" + JaCaMoNames.className(scheme.getID());
            result.add(new String[] {"lookupArtifact(\"" + sc + "\", " + v + ")" + wsp(scheme), "lookupArtifact(\"" + sc + "\"",
                                     "uses scheme " + sc, "WFUses"});
            result.add(new String[] {"focus(" + v + ")", "focus(" + v, "focuses on scheme " + sc, "WFUses"});
        }
        for (GraphEntity mission : targetsOf(element, "WFUses", "Mission")) {
            String m = JaCaMoNames.atom(mission.getID());
            result.add(new String[] {"commitMission(" + m + ")" + in(schemeOf(element, mission, schemes), mission),
                                     "commitMission(" + m, "commits to mission " + m, "WFUses"});
        }
        // operations of artifacts and internal actions
        for (GraphEntity app : targetsOf(element, "WFUses", "EnvironmentApplication", "InternalApplication")) {
            List<GraphEntity> own = operations(app);
            List<GraphEntity> used = new ArrayList<>();
            for (GraphRelationship rel : relationshipsTo(element, "WFUses", app))
                try {
                    GraphCollection c = rel.getAttributeByName("Operations").getCollectionValue();
                    for (int i = 0; i < c.size(); i++) {
                        GraphEntity op = c.getElementAt(i);
                        if (used.stream().noneMatch(o -> o.getID().equals(op.getID())))
                            used.add(op);
                    }
                } catch (Exception ex) {
                    // without Operations
                }
            boolean internal = "InternalApplication".equals(app.getType());
            String a = JaCaMoNames.atom(app.getID());
            if (used.isEmpty())
                problem(false, what + " uses " + app.getType() + " " + q(app.getID()) + " (WFUses), but checks none of "
                        + "its operations: check the ones the rule calls in the Operations of the relationship",
                        element.getID());
            boolean made = createdWorkspaces.contains(workspaceOf(app))
                           && targetsOf(element, "GTCreates", "Workspace").stream()
                                  .anyMatch(w -> JaCaMoNames.atom(w.getID()).equals(workspaceOf(app)));
            if (!internal && !used.isEmpty() && !perceives(app) && !made)
                problem(false, what + " calls operations of artifact " + q(app.getID()) + " (WFUses), but its agent "
                        + q(currentAgent) + " does not focus on it: join the agent to the artifact with EPerceives, "
                        + "EPerceivesPolling or EPerceivesNotification (Environment Model)", element.getID());
            for (GraphEntity op : used) {
                if (own.stream().noneMatch(o -> o.getID().equals(op.getID())))
                    problem(false, what + " calls operation " + q(opName(op)) + " of " + app.getType() + " "
                            + q(app.getID()) + " (Operations of WFUses), but it is not one of its Methods: add it to "
                            + "them or uncheck it", element.getID());
                List<String> args = new ArrayList<>();
                for (String[] slot : slots(op))
                    args.add(variable(slot[0]));
                String name = internal ? JaCaMoNames.internalPackage(app) + "." + opName(op) : opName(op);
                result.add(new String[] {name + (args.isEmpty() ? "" : "(" + String.join(", ", args) + ")"), name,
                                         "calls " + (internal ? "internal action " : "operation ") + name
                                         + (internal ? "" : " of artifact " + a), "WFUses"});
                addOperationUse(ar, op, app, seen);
            }
        }
        // beliefs it adds (WFProduces : Task → FrameFact): +count(N), after the operations that give their values
        for (String rel : List.of("WFProduces", "GTCreates"))
            for (GraphEntity b : targetsOf(element, rel, "FrameFact"))
                if (!contents.contains(b.getID()))
                    result.add(new String[] {"+" + JaCaMoNames.beliefTerm(b), "+" + JaCaMoNames.atom(b.getID()),
                                             "adds belief " + JaCaMoNames.atom(b.getID()), rel});
        // its subtasks (WFDecomposes): !subgoal
        for (GraphEntity sub : subplans(element))
            for (String t : triggers(sub, null))
                if (!t.startsWith("+") && !t.startsWith("-"))
                    result.add(new String[] {"!" + t, "!" + t, "has subtask " + sub.getID() + " (!" + t + ")",
                                             "WFDecomposes"});
        // goals it creates (GTCreates : Task → Goal): !goal, pursued by the rules of the agent for it
        for (GraphEntity goal : targetsOf(element, "GTCreates", "Goal")) {
            String g = JaCaMoNames.atom(goal.getID());
            createdGoals.add(new String[] {g, what, element.getID()});
            result.add(new String[] {"!" + g, "!" + g, "creates goal " + g + " (!" + g + ")", "GTCreates"});
        }
        // the messages it sends (UIExecutes of their UIInitiates): !message, the rule that sends it; a
        // reply, !message(Sender), to the sender of the message that triggered the task
        for (JaCaMoMessages.Message m : messages)
            if (m.performative != null && !isAnswer(m)
                    && m.senderTasks.stream().anyMatch(t -> t.getID().equals(element.getID()))) {
                agentSends.putIfAbsent(m.id, m);
                result.add(new String[] {"!" + m.id + replyArguments(m), "!" + m.id,
                                         (m.inReplyTo != null ? "replies to " + m.inReplyTo.id + " with " : "sends message ")
                                         + m.id + " (" + m.performative + ", " + m.what + ")", "UIInitiates"});
            }
        // what it leaves and removes
        for (GraphEntity mission : targetsOf(element, "WFCancels", "Mission")) {
            String m = JaCaMoNames.atom(mission.getID());
            result.add(new String[] {"leaveMission(" + m + ")" + in(schemeOf(element, mission, schemes), mission),
                                     "leaveMission(" + m, "leaves mission " + m, "WFCancels"});
        }
        for (GraphEntity role : targetsOf(element, "WFCancels", "Role"))
            for (String g : groupsOfRole(element, role, groups)) {
                String r = JaCaMoNames.atom(role.getID());
                result.add(new String[] {"leaveRole(" + r + ")" + in(g, role), "leaveRole(" + r,
                                         "leaves role " + r + " in group " + g, "WFCancels"});
            }
        for (GraphEntity group : targetsOf(element, "WFCancels", "OrganizationGroup")) {
            String g = JaCaMoNames.atom(group.getID());
            result.add(new String[] {".my_name(Me);\nfor (play(Me, R, " + g + ")) {\n    leaveRole(R)" + in(g, group)
                                     + ";\n}", "leaveRole(", "leaves group " + g + " (all its roles there)",
                                     "WFCancels"});
        }
        for (GraphEntity group : targetsOf(element, "GTDestroys", "OrganizationGroup")) {
            String g = JaCaMoNames.atom(group.getID());
            result.add(new String[] {"destroy" + in(g, group), "destroy[artifact_name(" + g, "removes group " + g, "GTDestroys"});
        }
        // the commissions it issues to intelligences (HIssues, HADK): !commission_c
        if (harness != null)
            result.addAll(harness.actions(element));
        return result;
    }

    /**
     * The workspaces a rule creates are not in the .jcm, so the agent cannot
     * join them or focus on their artifacts when it starts: warns when its own
     * rules do not create them (another agent does it later).
     */
    private void checkDynamicWorkspaces(GraphEntity agent) {
        Set<String> warned = new HashSet<>();
        for (String[] use : dynamicUses)
            if (!createdWorkspaces.contains(use[0]) && warned.add(use[1]))
                problem(false, "Agent " + q(agent.getID()) + " " + use[1] + ", but workspace " + use[0] + " is created "
                        + "by a rule (GTCreates : Task → Workspace), so the .jcm does not join it or focus on its "
                        + "artifacts when the agent starts. Do it in a rule of the agent after the workspace exists: "
                        + use[3], use[2]);
    }

    /**
     * The conditions of a task for the goals that trigger its rules: the
     * beliefs in the SatisfactionBeliefs of its GTSatisfies to them, checked
     * when all the beliefs of the agent are known (see checkConditions).
     */
    private void collectConditions(GraphEntity element, List<String> triggers) {
        if (!"Task".equals(element.getType()))
            return;
        for (GraphRelationship sat : JaCaMoNames.satisfies(element)) {
            String goal = JaCaMoNames.atom(JaCaMoNames.goalOf(sat).getID());
            List<GraphEntity> beliefs = JaCaMoNames.satisfactionBeliefs(sat);
            if (!beliefs.isEmpty() && triggers.contains(goal) && !hiddenByProfile(sat)
                    && conditions.stream().noneMatch(x -> x.rel().getID().equals(sat.getID())))
                conditions.add(new Condition(goal, beliefs, sat, element.getType() + " " + element.getID()));
        }
    }

    /**
     * Warns when the condition of a task (SatisfactionBeliefs of its
     * GTSatisfies) has a belief the agent never has: its rule never runs.
     */
    private void checkConditions(GraphEntity agent, Set<String> seen) {
        if (conditions.isEmpty())
            return;
        Set<String> beliefs = agentBeliefs(seen);
        for (Condition c : conditions)
            for (GraphEntity b : c.beliefs())
                if (!beliefs.contains(b.getID()))
                    report(false, c.rel(), b.getID(), c.element() + " satisfies the goal " + c.goal() + " only when "
                           + "the agent believes " + q(b.getID()) + " (SatisfactionBeliefs of its GTSatisfies, the "
                           + "context of its rule), but it is not a belief of agent " + q(agent.getID()) + ", so the "
                           + "rule never runs: put it in the MentalState of the agent (AHasMS, AContainsME, Agent "
                           + "Model), make it an observable property of an artifact it perceives or add it in one of "
                           + "its rules (GTCreates, Tasks and Goals Model)");
    }

    /**
     * Checks the rules of a plan or task against those generated before for
     * the same goals: Jason runs the first rule whose context holds, so a rule
     * after one without condition (true) for the same goal never runs. The
     * complete rules of a task with a condition must write it in their context.
     */
    private void checkOrder(GraphEntity element, List<String> triggers, List<String> contexts, String code) {
        String what = element.getType() + " " + q(element.getID());
        if (AslCode.isCompleteRules(code)) {
            List<String> missing = new ArrayList<>();
            for (int i = 0; i < triggers.size(); i++)
                for (String term : contexts.get(i).split("\\s*&\\s*"))
                    if (!AslCode.TRUE.equals(term) && !code.replaceAll("\\s+", "").contains(term.replaceAll("\\s+", ""))
                            && !missing.contains(term))
                        missing.add(term);
            if (!missing.isEmpty())
                problem(false, "The rules of " + what + " are written complete in its code component, so the "
                        + "generator does not give them its condition (SatisfactionBeliefs of its GTSatisfies), and "
                        + "their context does not have " + String.join(" & ", missing) + ". Write it in their "
                        + "context, or write only their body and the generator writes the rule", element.getID());
            return;
        }
        for (int i = 0; i < triggers.size(); i++) {
            String trigger = triggers.get(i);
            String before = unconditioned.get(trigger);
            if (before != null)
                problem(false, "The rule of " + what + " for " + AslCode.event(trigger) + " never runs: the rule of "
                        + before + ", before it in the .asl of agent " + q(currentAgent) + ", has no condition (true), "
                        + "so it is always the one chosen. Give that task a condition (SatisfactionBeliefs of its "
                        + "GTSatisfies to the goal) or join both rules in one", element.getID());
            else if (AslCode.TRUE.equals(contexts.get(i)))
                unconditioned.put(trigger, what);
        }
    }

    /**
     * The ids of the beliefs of the current agent: the initial ones, the
     * observable properties of the artifacts it focuses on and the FrameFacts
     * its rules add or remove (WFProduces, WFConsumes).
     */
    private Set<String> agentBeliefs(Set<String> seen) {
        Set<String> result = new HashSet<>();
        for (String key : seen) {
            String id = key.substring(key.indexOf(':') + 1);
            if (key.startsWith("belief:"))
                result.add(id);
            GraphEntity e = key.startsWith("focus:") || key.startsWith("rules:") ? getBrowser().findEntity(id) : null;
            if (e == null)
                continue;
            List<String> types = key.startsWith("focus:") ? List.of("EHasObservableProperty")
                                 : List.of("WFProduces", "GTCreates", "WFConsumes");
            for (String type : types)
                for (GraphEntity b : related(e, type))
                    if ("FrameFact".equals(b.getType()))
                        result.add(b.getID());
        }
        return result;
    }

    /** The goals (their atoms) a task or plan satisfies (GTSatisfies), in the order of the model. */
    private List<String> satisfiedGoals(GraphEntity element) {
        List<String> goals = new ArrayList<>();
        for (GraphEntity g : related(element, "GTSatisfies"))
            if (("Goal".equals(g.getType()) || "StateGoal".equals(g.getType()))
                    && !goals.contains(JaCaMoNames.atom(g.getID())))
                goals.add(JaCaMoNames.atom(g.getID()));
        return goals;
    }

    /**
     * The triggers of the rules of a task or plan: the signals (events) it
     * consumes (WFConsumes), +tick(N), and the messages it receives; else the
     * goals it satisfies (GTSatisfies); for a task that satisfies none, those
     * of its plan; without goals, the plan (+!plan) or else the task itself
     * (+!task), as before. A task triggered by events or messages satisfies
     * its goals by reacting to them: they are not triggers of its rules.
     */
    private List<String> triggers(GraphEntity element, GraphEntity plan) {
        // the rules of a trigger itself (its code component): +tick(N) or +count(V)
        if (JaCaMoNames.isEvent(element))
            return List.of(triggerOf(element));
        // the messages it receives (UIExecutes of their UIColaborates) trigger it too
        // a task triggered by events or messages satisfies its goals by reacting to them (a service
        // goal, as in the IAF): its goals are not triggers of its rules (see serviceGoal)
        List<String> messages = JaCaMoMessages.receptionTriggers(element);
        List<GraphEntity> events = consumedEvents(element);
        if (!events.isEmpty()) {
            List<String> result = new ArrayList<>();
            for (GraphEntity e : events)
                result.add(triggerOf(e));
            return JaCaMoMessages.merge(result, messages);
        }
        if (!messages.isEmpty())
            return messages;
        List<String> goals = satisfiedGoals(element);
        if (!goals.isEmpty())
            return goals;
        if (plan != null)
            goals = satisfiedGoals(plan);
        if (goals.isEmpty())
            goals = List.of(JaCaMoNames.atom((plan != null ? plan : element).getID()));
        return goals;
    }

    /**
     * Warns when the complete rules of a task or plan that satisfies goals are
     * triggered by none of them: they would not run when those goals are pursued.
     */
    private void checkTriggers(GraphEntity element, GraphEntity plan, String code) {
        if (!AslCode.isCompleteRules(code))
            return;
        if (JaCaMoNames.isEvent(element)) {
            String expected = triggerOf(element);
            if (!AslCode.triggerNames(code).contains(AslCode.triggerName(expected)))
                problem(false, "The rules of the code component of " + element.getType() + " " + q(element.getID())
                        + " are not triggered by " + expected + ", so they do not run when it is perceived. Write them "
                        + "for " + expected + ", or write only their body and the generator gives them the trigger",
                        element.getID());
            return;
        }
        List<String> written = AslCode.triggerNames(code);
        // rules for the messages it receives (+price(V)[source(S)], +?price(V)...)
        List<String> messages = JaCaMoMessages.receptionTriggers(element);
        if (messages.stream().map(AslCode::triggerName).anyMatch(written::contains))
            return;
        if (!messages.isEmpty() && consumedEvents(element).isEmpty() && satisfiedGoals(element).isEmpty()) {
            problem(false, "The rules of " + element.getType() + " " + q(element.getID()) + " are triggered by "
                    + (written.isEmpty() ? "nothing" : String.join(", ", written)) + ", but it receives messages "
                    + "(UIExecutes of their UIColaborates), so they do not run when those arrive. Write them for "
                    + messages.get(0) + ", or write only their body in the code component and the generator gives "
                    + "them the trigger", element.getID());
            return;
        }
        List<GraphEntity> events = consumedEvents(element);
        if (!events.isEmpty()) {
            List<String> expected = new ArrayList<>();
            for (GraphEntity e : events)
                expected.add(triggerOf(e));
            if (expected.stream().map(AslCode::triggerName).anyMatch(written::contains))
                return;
            problem(false, "The rules of " + element.getType() + " " + q(element.getID()) + " are triggered by "
                    + (written.isEmpty() ? "nothing" : String.join(", ", written)) + ", but it consumes the signal "
                    + String.join(", ", expected) + " (WFConsumes), so they do not run when it arrives. Write them "
                    + "for " + expected.get(0) + ", or write only their body in the code component and the generator "
                    + "gives them the trigger", element.getID());
            return;
        }
        List<String> goals = satisfiedGoals(element);
        if (goals.isEmpty() && plan != null)
            goals = satisfiedGoals(plan);
        if (goals.isEmpty())
            return;
        if (written.stream().anyMatch(goals::contains))
            return;
        problem(false, "The rules of " + element.getType() + " " + q(element.getID()) + " are triggered by "
                + (written.isEmpty() ? "no goal" : "+!" + String.join(", +!", written)) + ", but it satisfies "
                + "the goal" + (goals.size() > 1 ? "s " : " ") + "+!" + String.join(", +!", goals) + " (GTSatisfies), "
                + "so they do not run when " + (goals.size() > 1 ? "those goals are" : "that goal is") + " pursued. "
                + "Write them for +!" + goals.get(0) + ", or write only their body in the code component and the "
                + "generator gives them the trigger", element.getID());
    }

    /**
     * The code of the code component (CDUsesCode) of an element, which goes
     * into the .asl file of its agent: only a component in AgentSpeak (an
     * AslCodeComponent without Language is AgentSpeak; an INGENIASCodeComponent
     * without it is taken as AgentSpeak, with a warning). The code of a
     * component in another language is not included, with an error. The first
     * one if it has several, with a warning.
     */
    private String code(GraphEntity element) {
        List<GraphEntity> components = new ArrayList<>();
        for (GraphRelationship rel : allRelationships(element)) {
            if (!"CDUsesCode".equals(rel.getType())) continue;
            for (GraphRole role : rel.getRoles()) {
                GraphEntity c;
                try { c = role.getPlayer(); } catch (NullEntity ex) { continue; }
                if (c == null || c.getID().equals(element.getID()) || !c.getType().endsWith("CodeComponent")
                        || components.stream().anyMatch(o -> o.getID().equals(c.getID())))
                    continue;
                String language = CodeLanguage.of(c.getType(), attr(c, "Language"));
                String what = c.getType() + " " + q(c.getID()) + " of " + element.getType() + " " + q(element.getID());
                if (language.isEmpty()) {
                    report(false, rel, c.getID(), what + " has no Language, so its code is included in the .asl file "
                           + "of the agent as AgentSpeak. Set its Language to AgentSpeak");
                } else if (!CodeLanguage.AGENTSPEAK.equals(language)) {
                    report(true, rel, c.getID(), what + " is written in " + language + ", but the code of a "
                           + element.getType() + " goes into the .asl file of its agent, where only AgentSpeak code can "
                           + "be included: its code is not generated. If it is AgentSpeak code, set its Language to "
                           + "AgentSpeak. Java code goes into the classes of the artifacts (src/env, EnvironmentApplication) "
                           + "and of the internal actions (src/agt, InternalApplication), generated once for you to write it; "
                           + "Python code, into the module of an artifact or internal action implemented in Python (an "
                           + "INGENIASComponent with Language Python that realizes it, Component Diagram)");
                    continue;
                }
                components.add(c);
            }
        }
        if (components.isEmpty())
            return "";
        if (components.size() > 1)
            legacy(element, element.getID(), element.getType() + " " + q(element.getID()) + " has "
                   + components.size() + " AgentSpeak code components; only the code of " + q(components.get(0).getID())
                   + " is generated. Join all its rules in a single code component");
        return attr(components.get(0), "Code");
    }

    /**
     * Code components joined (CDUsesCode) to elements whose code is not taken
     * from the model in a JaCaMo project: only the code of agents, plans and
     * tasks goes into the .asl files; the Java code of artifacts and internal
     * actions is written in their classes.
     */
    private void checkUnusedCode() throws Exception {
        Set<String> withCode = Set.of("Agent", "Plan", "Task", "ApplicationEventSlots", "FrameFact");
        for (GraphEntity e : getBrowser().getAllEntities()) {
            if (withCode.contains(e.getType()) || e.getType().endsWith("CodeComponent")) continue;
            for (GraphRelationship rel : allRelationships(e)) {
                if (!"CDUsesCode".equals(rel.getType())) continue;
                for (GraphRole role : rel.getRoles()) {
                    GraphEntity c;
                    try { c = role.getPlayer(); } catch (NullEntity ex) { continue; }
                    if (c == null || c.getID().equals(e.getID()) || !c.getType().endsWith("CodeComponent")) continue;
                    String language = CodeLanguage.of(c.getType(), attr(c, "Language"));
                    boolean app = e.getType().equals("EnvironmentApplication") || e.getType().equals("InternalApplication");
                    // the Java initialization or shutdown code of an application of the IAF (a model shared by both
                    // profiles): not used here
                    if (app && CodeLanguage.JAVA.equals(CodeLanguage.normalize(language)))
                        continue;
                    String javaHint = e.getType().equals("EnvironmentApplication")
                            ? " The code of an artifact is written in its class (src/env/" + JaCaMoNames.artifactClass(e).replace('.', '/') + ".java)"
                            : e.getType().equals("InternalApplication")
                            ? " The code of its internal actions is written in their classes (src/agt/" + JaCaMoNames.internalPackage(e) + "/)"
                            : "";
                    if (app)
                        javaHint += ", or in a Python module if an INGENIASComponent with Language Python realizes it "
                                    + "(UMLRealizes, Component Diagram).";
                    report(false, rel, c.getID(), c.getType() + " " + q(c.getID()) + " (" + CodeLanguage.describe(language)
                           + ") is joined to " + e.getType() + " " + q(e.getID()) + ", whose code is not generated from the "
                           + "model: in a JaCaMo project only the AgentSpeak code of agents, plans and tasks is included, in "
                           + "the .asl files." + javaHint);
                }
            }
        }
    }

    /** After a fatal error nothing is written: the project folder may be unknown. */
    @Override
    protected boolean templatesAfterFatalError() {
        return false;
    }

    /**
     * HADK: the well-formedness rules of the harness (R1–R11, R13, R14) of a
     * specification with agentic intelligences, commissions or personas. An
     * error stops the generation: no code is written.
     */
    private boolean harnessRulesHold() {
        if (!ingenias.generator.harness.HarnessRules.hasHarness(getBrowser()))
            return true;
        boolean hold = true;
        for (ingenias.generator.harness.HarnessRules.Problem pr
                : ingenias.generator.harness.HarnessRules.check(getBrowser())) {
            if (pr.error()) {
                Log.getInstance().logERROR(pr.message(), pr.diagram(), pr.element());
                hold = false;
            } else
                Log.getInstance().logWARNING(pr.message(), pr.diagram(), pr.element());
        }
        if (!hold) {
            Log.getInstance().logERROR("The rules of the harness (R1–R14) do not hold: no code has been generated. "
                                       + "Correct the elements above and generate again");
            fatalError();
        }
        return hold;
    }

    /** An error or warning about a code component, once, with links to its diagram and to it. */
    private void report(boolean error, GraphRelationship rel, String element, String message) {
        if (!warned.add(message)) return;
        String diagram = "";
        try { diagram = rel.getGraph().getName(); } catch (Exception ex) { }
        if (error)
            Log.getInstance().logERROR(message, diagram, element);
        else
            Log.getInstance().logWARNING(message, diagram, element);
    }

    private void addPerceivedArtifact(Repeat ar, GraphEntity resource, Set<String> seen) {
        if (!seen.add("focus:" + resource.getID())) return;
        String ws = workspaceOf(resource);
        if (dynamicWorkspaces.contains(ws)) {
            String a = JaCaMoNames.atom(resource.getID()), v = "Art" + JaCaMoNames.className(resource.getID());
            dynamicUses.add(new String[] {ws, "focuses on artifact " + a, resource.getID(),
                                          "joinWorkspace(\"" + ws + "\", _); lookupArtifact(\"" + a + "\", " + v
                                          + "); focus(" + v + ")"});
            return;
        }
        Repeat r = new Repeat("perceived_artifacts");
        ar.add(r);
        r.add(new Var("artifactid", JaCaMoNames.atom(resource.getID())));
        r.add(new Var("workspaceid", ws));
        agentFocuses.computeIfAbsent(currentAgent, k -> new ArrayList<>())
                    .add(new String[] {ws, JaCaMoNames.atom(resource.getID())});
        joinWorkspace(ar, ws, seen);
    }

    /**
     * The agent joins a workspace: one it joins with EJoinsWorkspace, or the
     * one of an artifact it perceives or uses.
     */
    private void joinWorkspace(Repeat ar, String workspace, Set<String> seen) {
        if (!seen.add("join:" + workspace)) return;
        // a workspace a rule creates does not exist when the agent starts
        if (dynamicWorkspaces.contains(workspace)) {
            dynamicUses.add(new String[] {workspace, "joins workspace " + workspace, workspace,
                                          "joinWorkspace(\"" + workspace + "\", _)"});
            return;
        }
        agentJoins.computeIfAbsent(currentAgent, k -> new ArrayList<>()).add(workspace);
        Repeat r = new Repeat("joinworkspace");
        ar.add(r);
        r.add(new Var("workspaceid", workspace));
    }

    private void addActedArtifact(Repeat ar, GraphEntity resource, Set<String> seen) {
        if (!seen.add("acted:" + resource.getID())) return;
        Repeat r = new Repeat("acted_artifacts");
        ar.add(r);
        r.add(new Var("artifactid", JaCaMoNames.atom(resource.getID())));
        joinWorkspace(ar, workspaceOf(resource), seen);
    }

    private void addInteraction(Repeat ar, GraphEntity interaction) {
        Repeat r = new Repeat("interactions");
        ar.add(r);
        r.add(new Var("interactionid", JaCaMoNames.atom(interaction.getID())));
    }

    private void addRole(Repeat ar, GraphEntity role) {
        Repeat r = new Repeat("roles");
        ar.add(r);
        r.add(new Var("roleid", JaCaMoNames.atom(role.getID())));
    }

    private void addPerAgentAction(Repeat ar, GraphEntity slot, Set<String> seen) {
        if (!seen.add("event:" + slot.getID())) return;
        Repeat r = new Repeat("agentactions");
        ar.add(r);
        r.add(new Var("actionid", JaCaMoNames.atom(slot.getID())));
    }

    /**
     * The operations the agent uses of an application it is related with
     * (EPerceives*): the Methods checked in the Operations of the relationship.
     */
    private void addUsedOperations(Repeat ar, GraphRelationship rel, GraphEntity provider, Set<String> seen) {
        List<GraphEntity> own = operations(provider);
        try {
            GraphCollection used = rel.getAttributeByName("Operations").getCollectionValue();
            for (int i = 0; i < used.size(); i++) {
                GraphEntity op = used.getElementAt(i);
                if (own.stream().noneMatch(o -> o.getID().equals(op.getID())))
                    report(false, rel, provider.getID(), "Agent uses operation " + q(opName(op)) + " of "
                           + provider.getType() + " " + q(provider.getID()) + " (Operations of " + rel.getType()
                           + "), but it is not one of its Methods: add it to them or uncheck it");
                addOperationUse(ar, op, provider, seen);
            }
        } catch (Exception ex) {
            // without Operations
        }
    }

    /**
     * An operation the agent uses: how to call it and, for the operation of an
     * artifact, the artifact among the ones it acts upon.
     */
    private void addOperationUse(Repeat ar, GraphEntity op, GraphEntity provider, Set<String> seen) {
        if (!seen.add("operation:" + op.getID() + "@" + provider.getID())) return;
        String call = opName(op) + "(" + slotList(op) + ")";
        String where;
        if ("InternalApplication".equals(provider.getType())) {
            call = JaCaMoNames.internalPackage(provider) + "." + call;
            where = "internal action of " + JaCaMoNames.atom(provider.getID());
        } else {
            where = "operation of artifact " + JaCaMoNames.atom(provider.getID());
            addActedArtifact(ar, provider, seen);
        }
        Repeat r = new Repeat("operationuses");
        ar.add(r);
        r.add(new Var("operationcall", call));
        r.add(new Var("operationwhere", where));
    }

    // ── Interactions: the messages between agents (Interaction Model) ─────────

    /**
     * Checks the messages of the model: their performative (one of Jason; a
     * FIPA-ACL act of another profile is sent as its equivalent), who sends and
     * receives them, the task of a tellHow or untellHow (PlanLabel), the goal
     * of an askHow, and the tasks that send or receive them.
     */
    private void checkMessages() {
        for (JaCaMoMessages.Message m : messages) {
            String what = m.what;
            String id = m.unit != null ? m.unit.getID() : m.senders.get(0).getID();
            if (m.performative == null) {
                problem(true, what + " has the performative " + q(m.modelled) + ", which is not one of Jason ("
                        + String.join(", ", ingenias.editor.Performatives.JASON) + "), so it is not sent. Choose one "
                        + "in its SpeechAct", id);
                continue;
            }
            // a FIPA-ACL act with an equivalent in Jason (inform, request...) is sent as it: the model can
            // be shared with the IAF; one without equivalent is wrapped in a tell, with a warning
            if (m.wrapper != null)
                problem(false, what + " has the FIPA-ACL act " + q(m.modelled) + " (of the IAF and INGENIAS profiles), "
                        + "which has no equivalent in Jason, so it is sent as a tell with its content wrapped in "
                        + m.wrapper + "(...). Choose a performative of Jason in its SpeechAct", id);
            if (m.senders.isEmpty())
                problem(false, what + " is sent by no agent or role (UIInitiates, Interaction Model), so no agent "
                        + "sends it", id);
            if (m.receivers.isEmpty())
                problem(false, what + " is received by no agent or role (UIColaborates, Interaction Model), so it is "
                        + "not sent", id);
            if (ingenias.editor.Performatives.needsPlanLabel(m.performative)) {
                GraphEntity task = m.planLabel == null ? null : getBrowser().findEntity(m.planLabel);
                if (m.planLabel == null)
                    problem(true, what + " is sent with " + m.performative + ", which " + ("tellHow".equals(m.performative)
                            ? "sends the rules of a task or plan" : "removes the rules of a task or plan") + ": choose "
                            + "it in its PlanLabel", id);
                else if (task == null || !("Task".equals(task.getType()) || "Plan".equals(task.getType())))
                    problem(true, what + " " + ("tellHow".equals(m.performative) ? "sends" : "removes") + " the rules "
                            + "of " + q(m.planLabel) + " (PlanLabel), but there is no task or plan with that name: "
                            + "choose one of the model", id);
            }
            if ("askHow".equals(m.performative) && m.text == null
                    && m.contents.stream().noneMatch(c -> !"FrameFact".equals(c.getType())))
                problem(true, what + " is sent with askHow, which asks for the plans of a goal: put the goal in its "
                        + "TransferredInfo", id);
            if (isAnswer(m) && !m.senderTasks.isEmpty())
                problem(false, what + " is the answer to " + names(m.preceding) + " (UIPrecedes), which Jason sends by "
                        + "itself, so task " + names(m.senderTasks) + " does not send it (UIExecutes of its UIInitiates)",
                        id);
            if (!m.triggersReceiver() && !m.receiverTasks.isEmpty())
                problem(false, what + " is sent with " + m.performative + ", which Jason handles by itself when it arrives ("
                        + receptionNote(m) + "), so it does not trigger task " + names(m.receiverTasks)
                        + " (UIExecutes of its UIColaborates)", id);
        }
    }

    /** What Jason does with a message when it arrives. */
    private static String receptionNote(JaCaMoMessages.Message m) {
        return switch (m.performative) {
            case "tell" -> "it becomes a belief, with source(sender)";
            case "untell" -> "it removes that belief";
            case "achieve" -> "the receiver pursues the goal";
            case "unachieve" -> "the receiver drops the goal";
            case "askOne", "askAll" -> "the receiver answers with its beliefs, or with a rule +?belief";
            case "tellHow" -> "the receiver adds the rules to its plans";
            case "untellHow" -> "the receiver removes the rules with that label";
            case "askHow" -> "the receiver answers with its rules for the goal";
            default -> "";
        };
    }

    /**
     * Whether a message is the answer Jason sends by itself: a tell after
     * (UIPrecedes) an askOne or askAll, or a tellHow after an askHow.
     */
    private boolean isAnswer(JaCaMoMessages.Message m) {
        if (m.unit == null || m.wrapper != null || !("tell".equals(m.performative) || "tellHow".equals(m.performative)))
            return false;
        for (GraphEntity before : m.preceding) {
            String act = ingenias.editor.Performatives.toJason(attr(before, "SpeechAct"));
            if ("tell".equals(m.performative) ? "askOne".equals(act) || "askAll".equals(act) : "askHow".equals(act))
                return true;
        }
        return false;
    }

    /** Whether one of the agents or roles of a message is the current agent or a role it plays. */
    private static boolean involves(List<GraphEntity> parties, GraphEntity agent, Set<String> seen) {
        for (GraphEntity p : parties)
            if (p.getID().equals(agent.getID()) || ("Role".equals(p.getType()) && seen.contains("role:" + p.getID())))
                return true;
        return false;
    }

    /**
     * The messages of the current agent: a rule for each one it sends (as an
     * agent or role that sends it, or because one of its tasks does), +!message,
     * between //#start_generated and //#end_generated, and what it sends and
     * receives, as comments. Warns about the goals it is asked to achieve and
     * has no rule for.
     */
    private void addMessages(Repeat ar, GraphEntity agent, Set<String> seen) {
        for (JaCaMoMessages.Message m : messages)
            if (m.performative != null && !isAnswer(m) && involves(m.senders, agent, seen))
                agentSends.putIfAbsent(m.id, m);
        for (JaCaMoMessages.Message m : agentSends.values()) {
            String rule = sendRule(m, agent, seen);
            Repeat line = new Repeat("messages");
            ar.add(line);
            line.add(new Var("messageline", "sends " + m.id + ": " + m.performative + " " + content(m) + " to "
                             + (m.inReplyTo != null ? "the sender of " + m.inReplyTo.id : parties(m.receivers))
                             + (rule == null ? " (not sent: see the problems of the generator)"
                             : " (!" + m.id + replyArguments(m) + (m.senderTasks.isEmpty() ? ""
                             : ", in the body of " + String.join(", ", ids(m.senderTasks))) + ")")));
            if (rule == null)
                continue;
            Repeat r = new Repeat("messagerules");
            ar.add(r);
            r.add(new Var("messageid", m.id));
            r.add(new Var("messagerule", rule));
        }
        for (JaCaMoMessages.Message m : messages) {
            if (m.performative == null)
                continue;
            if (isAnswer(m) && involves(m.senders, agent, seen)) {
                Repeat line = new Repeat("messages");
                ar.add(line);
                line.add(new Var("messageline", "answers " + String.join(", ", ids(m.preceding)) + " with " + m.id
                                 + " (" + m.performative + " " + content(m) + "): Jason sends it by itself"));
            }
            if (!involves(m.receivers, agent, seen))
                continue;
            List<String> handlers = new ArrayList<>();
            for (GraphEntity t : m.receiverTasks)
                if (seen.contains("rules:" + t.getID()))
                    handlers.add(t.getID());
            Repeat line = new Repeat("messages");
            ar.add(line);
            line.add(new Var("messageline", "receives " + m.id + ": " + m.performative + " " + content(m) + " from "
                             + parties(m.senders) + " (" + (handlers.isEmpty() || !m.triggersReceiver()
                             ? receptionNote(m) : "triggers " + String.join(", ", handlers) + ": "
                             + String.join(", ", m.receptionTriggers())) + ")"));
            if ("achieve".equals(m.performative))
                for (String goal : m.terms(true)) {
                    String g = AslCode.triggerName(goal);
                    if (!agentGoals.contains(g) && !taught(g, agent, seen))
                        problem(false, "Agent " + q(agent.getID()) + " receives " + m.id + ", an achieve of " + g
                                + " (" + m.what + "), but it has no rule for +!" + g + ", so it fails: give it a task "
                                + "that satisfies " + g + " (GTSatisfies) or that receives the message (UIExecutes of "
                                + "its UIColaborates)", m.unit != null ? m.unit.getID() : agent.getID());
                }
        }
    }

    /** Whether a tellHow to the agent sends it rules for a goal. */
    private boolean taught(String goal, GraphEntity agent, Set<String> seen) {
        for (JaCaMoMessages.Message m : messages) {
            if (!"tellHow".equals(m.performative) || m.planLabel == null || !involves(m.receivers, agent, seen))
                continue;
            GraphEntity task = getBrowser().findEntity(m.planLabel);
            if (task != null && labelledParts(task).stream()
                    .anyMatch(p -> triggers(p, p == task ? null : task).stream()
                                   .anyMatch(t -> goal.equals(t) || goal.equals(AslCode.triggerName(t)))))
                return true;
        }
        return false;
    }

    /** What a message transfers, for the comments: price(_), deliver, the rules of quote... */
    private static String content(JaCaMoMessages.Message m) {
        if (m.planLabel != null && ingenias.editor.Performatives.needsPlanLabel(m.performative))
            return "the rules of " + m.planLabel;
        List<String> terms = new ArrayList<>();
        for (String t : m.terms("tell".equals(m.performative) || "untell".equals(m.performative)))
            terms.add(m.wrap(t));
        return String.join(", ", terms);
    }

    private static String parties(List<GraphEntity> parties) {
        List<String> result = new ArrayList<>();
        for (GraphEntity p : parties)
            result.add(("Role".equals(p.getType()) ? "role " : "agent ") + JaCaMoNames.atom(p.getID()));
        return result.isEmpty() ? "nobody" : String.join(", ", result);
    }

    private static List<String> ids(List<GraphEntity> entities) {
        List<String> result = new ArrayList<>();
        for (GraphEntity e : entities)
            result.add(e.getID());
        return result;
    }

    /**
     * The rule that sends a message, +!message: to the agents that receive it
     * (.send(bob, ...)) and to those that play the roles that receive it
     * (.findall over play(Ag, role, _), the players of the role in its Moise
     * group). Its content, by performative:
     *   tell        the beliefs of the sender of its FrameFacts (for each one it
     *               has), its goals or Message, or its name
     *   untell      those beliefs (price(_)), goals, Message or name
     *   achieve, unachieve, askOne, askAll   its goals, beliefs (price(_)),
     *               Message or name
     *   tellHow     the rules of the task or plan of its PlanLabel (.plan_label)
     *   untellHow   their labels
     *   askHow      the triggers of its goals ("+!deliver")
     * A FIPA-ACL act without equivalent in Jason is a tell of propose(content).
     * Null if it has no receivers or its task is wrong.
     */
    private String sendRule(JaCaMoMessages.Message m, GraphEntity agent, Set<String> seen) {
        if (m.inReplyTo != null)
            return replyRule(m, agent);
        List<String> body = new ArrayList<>(), to = new ArrayList<>(), agents = new ArrayList<>();
        Set<String> myOrgs = new HashSet<>();
        for (String key : seen)
            if (key.startsWith("role:") && moise != null && moise.organisationOf(key.substring(5)) != null)
                myOrgs.add(moise.organisationOf(key.substring(5)));
        for (GraphEntity r : m.receivers)
            if ("Agent".equals(r.getType()))
                agents.add(JaCaMoNames.atom(r.getID()));
        if (agents.size() == 1)
            to.add(agents.get(0));
        else if (agents.size() > 1)
            to.add("[" + String.join(", ", agents) + "]");
        for (GraphEntity r : m.receivers) {
            if (!"Role".equals(r.getType()))
                continue;
            // the role and the roles that extend it, in the groups where they are played
            List<GraphEntity> played = playedReceivers(r);
            String org = played.isEmpty() ? null : moise.organisationOf(played.get(0).getID());
            if (org == null)
                problem(false, m.what + " is sent to role " + q(r.getID()) + ", which is in no Moise group "
                        + "(OHasMember, Organization Model), nor is any role that extends it, so no agent plays it in "
                        + "JaCaMo and nobody receives it", r.getID());
            else if (!myOrgs.contains(org))
                problem(false, "Agent " + q(agent.getID()) + " sends " + m.id + " to role " + q(r.getID()) + " of "
                        + "organisation " + org + ", but it plays no role there, so it does not see who plays it "
                        + "(play/3 of the group): make it play a role of " + org, agent.getID());
            // who plays them is in the play/3 of their groups: the sender focuses on the groups where
            // it plays no role (in the .jcm)
            for (GraphEntity p : played)
                for (String g : moise.groupsOf(p.getID()))
                    if (moise.rolesOf(agent.getID()).stream().noneMatch(x -> x.endsWith(" in " + g))
                            && seen.add("focus:group:" + g)) {
                        String[] wa = g.split("\\.", 2);
                        agentFocuses.computeIfAbsent(agent.getID(), k -> new ArrayList<>()).add(wa);
                    }
            if (body.isEmpty())
                body.add(".my_name(Me)");
            String v = "To" + JaCaMoNames.className(r.getID());
            body.add(".findall(Ag, " + playsAny(played.isEmpty() ? List.of(r) : played, "Ag") + " & Ag \\== Me, " + v + ")");
            to.add(v);
        }
        if (to.isEmpty())
            return null;
        switch (m.performative) {
            case "tellHow", "untellHow" -> {
                GraphEntity task = m.planLabel == null ? null : getBrowser().findEntity(m.planLabel);
                if (task == null || !("Task".equals(task.getType()) || "Plan".equals(task.getType())))
                    return null;
                List<String> labels = labels(task);
                boolean has = labelledParts(task).stream().allMatch(p -> seen.contains("rules:" + p.getID()));
                if (!has)
                    problem(false, "Agent " + q(agent.getID()) + " sends " + m.id + " (" + m.performative + " of the "
                            + "rules of " + task.getType() + " " + q(task.getID()) + "), but it does not have them (it "
                            + "is not responsible for it, WFResponsable)" + ("tellHow".equals(m.performative)
                            ? ", so .plan_label finds nothing and the rule fails" : ""), agent.getID());
                for (int i = 0; i < labels.size(); i++) {
                    if ("tellHow".equals(m.performative))
                        body.add(".plan_label(Plan" + (i + 1) + ", " + labels.get(i) + ")");
                    for (String d : to)
                        body.add(".send(" + d + ", " + m.performative + ", "
                                 + ("tellHow".equals(m.performative) ? "Plan" + (i + 1) : labels.get(i)) + ")");
                }
            }
            case "askHow" -> {
                List<String> triggers = new ArrayList<>();
                if (m.text != null)
                    triggers.add(m.text.startsWith("+") || m.text.startsWith("-") ? m.text : "+!" + m.text);
                for (GraphEntity c : m.contents)
                    if (!"FrameFact".equals(c.getType()))
                        triggers.add("+!" + JaCaMoNames.atom(c.getID()));
                if (triggers.isEmpty())
                    return null;
                for (String t : triggers)
                    for (String d : to)
                        body.add(".send(" + d + ", askHow, \"" + t.replace("\"", "\\\"") + "\")");
            }
            case "tell" -> {
                // the beliefs it tells are those of the sender: one message for each one it has
                if (m.text != null || m.contents.isEmpty())
                    for (String t : m.terms(true))
                        for (String d : to)
                            body.add(".send(" + d + ", tell, " + m.wrap(t) + ")");
                for (GraphEntity c : m.contents) {
                    String t = "FrameFact".equals(c.getType()) ? JaCaMoMessages.factTerm(c, true)
                               : JaCaMoNames.atom(c.getID());
                    List<String> sends = new ArrayList<>();
                    for (String d : to)
                        sends.add(".send(" + d + ", tell, " + m.wrap(t) + ")");
                    body.add("FrameFact".equals(c.getType())
                             ? "for (" + t + ") {\n    " + String.join(";\n    ", sends) + "\n}"
                             : String.join(";\n", sends));
                }
            }
            default -> {
                for (String t : m.terms(false))
                    for (String d : to)
                        body.add(".send(" + d + ", " + m.performative + ", " + t + ")");
            }
        }
        String comment = "// " + m.performative + " " + content(m) + " from " + JaCaMoNames.atom(agent.getID()) + " to "
                         + parties(m.receivers) + " (" + m.what + ")\n";
        // while nobody plays a role it is sent to (the organisation is starting), it waits for a player
        List<String> roles = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (GraphEntity r : m.receivers)
            if ("Role".equals(r.getType()) && !playedReceivers(r).isEmpty()) {
                List<GraphEntity> played = playedReceivers(r);
                roles.add(JaCaMoNames.atom(played.size() == 1 ? played.get(0).getID() : r.getID()));
                missing.add("not " + playsAny(played, "_"));
            }
        String wait = "";
        if (!roles.isEmpty()) {
            wait = "// nobody plays " + String.join(" or ", roles) + " yet: it waits for a player\n"
                   + "@" + m.id + "_wait\n+!" + m.id + " : " + String.join(" | ", missing) + " <-\n    "
                   + (missing.size() == 1 && !missing.get(0).startsWith("not (") ? ".wait({+play(_, " + roles.get(0) + ", _)})" : ".wait(200)")
                   + ";\n    !" + m.id + ".\n";
        }
        return comment + wait + AslCode.rules(List.of(m.id), null, m.id, String.join(";\n", body), "");
    }

    /**
     * The rule that sends a reply, +!message(To): to the sender of the message
     * it replies to, whose task calls !message(Sender) (see JaCaMoMessages.Message.inReplyTo).
     * A tell sends what the task produced for that conversation, given as
     * arguments, +!message(To, Content): not the beliefs of the sender, which
     * could be those of other conversations going on at the same time.
     */
    private String replyRule(JaCaMoMessages.Message m, GraphEntity agent) {
        List<String> body = new ArrayList<>();
        String trigger = m.id + "(To)";
        if ("tell".equals(m.performative)) {
            if (m.text != null || m.contents.isEmpty())
                for (String t : m.terms(true))
                    body.add(".send(To, tell, " + m.wrap(t) + ")");
            List<String> params = new ArrayList<>();
            for (int i = 0; i < m.contents.size(); i++) {
                String v = "Content" + (m.contents.size() > 1 ? String.valueOf(i + 1) : "");
                params.add(v);
                body.add(".send(To, tell, " + m.wrap(v) + ")");
            }
            if (!params.isEmpty())
                trigger = m.id + "(To, " + String.join(", ", params) + ")";
        } else if (!m.performative.endsWith("How")) {
            for (String t : m.terms(false))
                body.add(".send(To, " + m.performative + ", " + t + ")");
        } else {
            return null;
        }
        String comment = "// " + m.performative + " " + content(m) + " from " + JaCaMoNames.atom(agent.getID())
                         + " to the sender of " + m.inReplyTo.id + " (" + m.what + ")\n";
        return comment + AslCode.rules(List.of(trigger), null, m.id, String.join(";\n", body), "");
    }

    /**
     * The arguments of the call to a reply in the body of the task that sends
     * it: (Sender) and, for a tell, the terms it sends (Sender, spot(Driver, Number)).
     */
    private static String replyArguments(JaCaMoMessages.Message m) {
        if (m.inReplyTo == null)
            return "";
        List<String> args = new ArrayList<>(List.of("Sender"));
        if ("tell".equals(m.performative))
            for (GraphEntity c : m.contents)
                args.add(m.wrap("FrameFact".equals(c.getType()) ? JaCaMoMessages.factTerm(c, true) : JaCaMoNames.atom(c.getID())));
        return "(" + String.join(", ", args) + ")";
    }

    /** The parts of a task or plan with rules in the .asl: the tasks of a plan and the plan, if it has code or no tasks. */
    private List<GraphEntity> labelledParts(GraphEntity element) {
        List<GraphEntity> parts = new ArrayList<>();
        if ("Plan".equals(element.getType()))
            parts.addAll(contained(element));
        if (parts.isEmpty() || !code(element).isBlank())
            parts.add(element);
        return parts;
    }

    /** The labels of the rules of a task or plan in the .asl (those of its tasks for a plan). */
    private List<String> labels(GraphEntity element) {
        List<String> result = new ArrayList<>();
        for (GraphEntity part : labelledParts(element)) {
            GraphEntity plan = part == element ? null : element;
            List<String> triggers = triggers(part, plan);
            String rules = AslCode.rules(triggers, JaCaMoNames.contexts(part, triggers), JaCaMoNames.atom(part.getID()),
                                         code(part), "-");
            for (AslCode.Rule r : AslCode.splitRules(rules))
                if (r.label() != null && !result.contains(r.label()))
                    result.add(r.label());
        }
        return result;
    }

    // ── Signals of the artifacts (EPerceivesNotification) ───────────────────

    /** The events a task or plan consumes (WFConsumes): the signals that trigger its rules. */
    private List<GraphEntity> consumedEvents(GraphEntity element) {
        List<GraphEntity> events = new ArrayList<>();
        for (GraphEntity e : related(element, "WFConsumes"))
            if (JaCaMoNames.isEvent(e) && events.stream().noneMatch(x -> x.getID().equals(e.getID())))
                events.add(e);
        return events;
    }

    private static String names(List<GraphEntity> entities) {
        List<String> names = new ArrayList<>();
        for (GraphEntity e : entities)
            names.add(q(e.getID()));
        return String.join(", ", names);
    }

    /**
     * The perceptions and signals that trigger rules of the agent: the Events of
     * its EPerceives* with an artifact (several ApplicationEventSlots, as an
     * operation may change several observable properties and emit several
     * signals). Those of an EPerceivesPolling stand for observable properties
     * (+count(V), see perceivedProperty); those of an EPerceivesNotification are
     * signals (+tick(N)); those of an EPerceives, observable properties when
     * their id begins with the name of one, else signals.
     */
    private void addTriggers(GraphRelationship rel, GraphEntity agent, GraphEntity artifact, Set<String> seen) {
        List<GraphEntity> events = JaCaMoNames.events(rel);
        String type = rel.getType();
        if (events.isEmpty()) {
            // without events it only focuses on the artifact: its observable properties are beliefs
            if ("EPerceivesNotification".equals(type))
                report(false, rel, artifact.getID(), "Agent " + q(agent.getID()) + " perceives the notifications of "
                       + "artifact " + q(artifact.getID()) + " (EPerceivesNotification), but the relationship does not say "
                       + "which signals: the agent only focuses on the artifact. Check in its Events the "
                       + "ApplicationEventSlots that stand for the signals (their slots are the arguments of signal(...))");
            return;
        }
        for (GraphEntity event : events) {
            boolean perception = "EPerceivesPolling".equals(type)
                                 || JaCaMoNames.perceptionIn(rel, event, artifact) != null;
            if ("EPerceivesPolling".equals(type) && perceivedProperty(event, artifact) == null)
                report(false, rel, artifact.getID(), "Agent " + q(agent.getID()) + " perceives " + q(event.getID())
                       + " of artifact " + q(artifact.getID()) + " (Events of EPerceivesPolling), but it is not one of "
                       + "the observable properties of the artifact (EHasObservableProperty): its rules are triggered by "
                       + triggerOf(event) + ", which the artifact never changes. Start the id of the event with the name "
                       + "of the property (count_changed for count), or use EPerceivesNotification for a signal");
            if (seen.add((perception ? "perception:" : "signal:") + event.getID() + "@" + artifact.getID()))
                agentSignals.add(perception ? new GraphEntity[] {event, artifact, null}
                                            : new GraphEntity[] {event, artifact});
        }
    }

    private GraphEntity perceivedProperty(GraphEntity event, GraphEntity artifact) {
        return JaCaMoNames.perceivedProperty(event, artifact);
    }

    /** The triggering event of the rules an event triggers (see JaCaMoNames.triggerEvent), +count(V) or +tick(N). */
    private final Map<String, String> triggers = new java.util.HashMap<>();

    private String triggerOf(GraphEntity event) {
        return triggers.computeIfAbsent(event.getID(), id -> JaCaMoNames.triggerEvent(event, getBrowser()));
    }

    /**
     * The signals the agent perceives, in its .asl: the task (or plan) that
     * handles each one, or how to handle it (with a warning) when none of the agent
     * consumes it.
     */
    private void addSignalHandlers(Repeat ar, GraphEntity agent) {
        // the triggers whose own code component has the rules (CDUsesCode, Component Diagram)
        List<GraphEntity> triggers = new ArrayList<>(agentTriggers);
        for (GraphEntity[] s : agentSignals)
            triggers.add(s[0]);
        Set<String> withRules = new HashSet<>();
        for (GraphEntity event : triggers)
            if (!handledSignals.containsKey(event.getID()) && withRules.add(event.getID()) && !code(event).isEmpty()) {
                addRules(ar, event, null, "event", new HashSet<>());
                handledSignals.putIfAbsent(event.getID(), "its code component");
            }
        for (GraphEntity[] s : agentSignals) {
            GraphEntity event = s[0], artifact = s[1];
            boolean signal = s.length < 3;
            String trigger = triggerOf(event);
            String handler = handledSignals.get(event.getID());
            Repeat r = new Repeat("signals");
            ar.add(r);
            r.add(new Var("signaltrigger", trigger));
            r.add(new Var("signalkind", signal ? "signal" : "observable property"));
            r.add(new Var("artifactid", JaCaMoNames.atom(artifact.getID())));
            if (handler != null) {
                r.add(new Var("signalhandler", "handled by " + handler));
            } else {
                r.add(new Var("signalhandler", "no task consumes it, for instance:  " + trigger
                              + " <- .print(\"" + JaCaMoNames.atom(event.getID()) + "\")."));
                problem(false, "Agent " + q(agent.getID()) + " receives the " + (signal ? "signal " : "perception ")
                        + trigger + " of artifact " + q(artifact.getID()) + " (Events of its EPerceives* with it), but "
                        + "none of its tasks consumes event " + q(event.getID())
                        + ", so it is not handled. Join the task (rule) that handles it to the event with WFConsumes "
                        + "(Tasks and Goals Model), or give the event a code component (CDUsesCode, Component "
                        + "Diagram): its rules are then triggered by " + trigger, agent.getID());
            }
        }
    }

    /**
     * The signals of an artifact: the Events of the EPerceivesNotification of the
     * agents with it, and those of their EPerceives that are not observable properties.
     */
    private List<GraphEntity> signalsOf(GraphEntity app) {
        List<GraphEntity> events = new ArrayList<>();
        for (GraphRelationship rel : allRelationships(app)) {
            boolean notification = "EPerceivesNotification".equals(rel.getType());
            if (!notification && !"EPerceives".equals(rel.getType()))
                continue;
            for (GraphEntity e : JaCaMoNames.events(rel))
                if ((notification || JaCaMoNames.perceptionIn(rel, e, app) == null)
                        && events.stream().noneMatch(x -> x.getID().equals(e.getID())))
                    events.add(e);
        }
        return events;
    }

    /**
     * The signals of an artifact in its Java skeleton (generated once), and a
     * warning for each one that its code (Java class or Python module) never emits.
     */
    private void addArtifactSignals(Repeat rr, GraphEntity app, File source) {
        String code = "";
        try {
            if (source != null && source.isFile())
                code = java.nio.file.Files.readString(source.toPath());
        } catch (java.io.IOException ex) {
            // read as empty
        }
        // without its comments (the skeleton lists the signals in comments)
        String calls = source != null && source.getName().endsWith(".py")
                       ? code.replaceAll("(?m)#.*$", "")
                       : code.replaceAll("(?s)/\\*.*?\\*/", "").replaceAll("(?m)//.*$", "");
        for (GraphEntity e : signalsOf(app)) {
            String name = JaCaMoNames.atom(e.getID());
            String call = "signal(\"" + name + "\"" + signalArgs(e) + ")";
            if (rr != null) {
                Repeat r = new Repeat("artifactsignals");
                rr.add(r);
                r.add(new Var("signalcall", call));
            }
            if (!code.isEmpty() && !java.util.regex.Pattern.compile("signal\\s*\\(\\s*[\"']" + name + "[\"']")
                                                           .matcher(calls).find())
                problem(false, "The agents perceive the signal " + name + " of artifact " + q(app.getID())
                        + " (EPerceivesNotification), but " + source.getName() + " never emits it. Add " + call
                        + " where it happens" + (source.getName().endsWith(".py")
                        ? " (jacamo_api.signal(\"" + name + "\", ...) in Python)" : ""), app.getID());
        }
    }

    /** ", n, who": the arguments of the signal of an event, named after its slots. */
    private String signalArgs(GraphEntity event) {
        StringBuilder sb = new StringBuilder();
        for (String[] s : slots(event))
            sb.append(", ").append(Character.toLowerCase(s[0].charAt(0))).append(s[0].substring(1));
        return sb.toString();
    }

    // ── Deployment ────────────────────────────────────────────────────────────

    /**
     * The agents of the .jcm. Without deployments, one of each agent type.
     * With DeploymentPackages, those of their deployment units: as many
     * instances of the type as the unit says, with its initial state; the agent
     * types that no unit deploys are not started.
     */
    private void jcmAgents(Sequences p, GraphEntity[] agents) {
        List<GraphEntity> units = deploymentUnits();
        if (units.isEmpty()) {
            for (GraphEntity agent : agents)
                jcmAgent(p, agent, JaCaMoNames.atom(agent.getID()), 0, List.of(), List.of());
            return;
        }
        // an agent type deployed by several units: its agents are named after each unit
        Map<String, Integer> unitsOfType = new java.util.HashMap<>();
        for (GraphEntity unit : units) {
            GraphEntity type = deployedType(unit);
            if (type != null)
                unitsOfType.merge(type.getID(), 1, Integer::sum);
        }
        Set<String> deployed = new HashSet<>();
        for (GraphEntity unit : units) {
            GraphEntity type = deployedType(unit);
            if (type == null)
                continue;
            int instances = instances(unit);
            if (instances <= 0)
                continue;
            deployed.add(type.getID());
            List<String> beliefs = new ArrayList<>();
            List<String> goals = new ArrayList<>();
            initialState(unit, beliefs, goals);
            String name = unitsOfType.get(type.getID()) == 1 ? JaCaMoNames.atom(type.getID())
                          : JaCaMoNames.atom(type.getID()) + "_" + JaCaMoNames.atom(unit.getID());
            jcmAgent(p, type, name, instances, beliefs, goals);
        }
        // the agent types of the other DeploymentPackages, when the property asdeployment chooses one
        Set<String> elsewhere = new HashSet<>();
        if (!prop("asdeployment", "").isEmpty())
            for (GraphEntity unit : deploymentUnits(""))
                if (entityAttr(unit, "AgentTypeDeployed") != null)
                    elsewhere.add(entityAttr(unit, "AgentTypeDeployed").getID());
        for (GraphEntity agent : agents)
            if (!deployed.contains(agent.getID()) && !elsewhere.contains(agent.getID()))
                problem(false, "Agent " + q(agent.getID()) + " is deployed by no deployment unit, so the .jcm does not "
                        + "start any agent of this type (its .asl file is generated). To start it, deploy it in a "
                        + "DeploymentPackage (Deploy Diagram) with a DeploymentUnitByType whose AgentTypeDeployed is "
                        + q(agent.getID()), agent.getID());
    }

    /** An agent of the .jcm: its type (.asl), instances, initial state, workspaces and focus. */
    private void jcmAgent(Sequences p, GraphEntity type, String name, int instances,
                          List<String> beliefs, List<String> goals) {
        Repeat r = new Repeat("jcmagents");
        p.addRepeat(r);
        r.add(new Var("agentname", name));
        r.add(new Var("aslfile", JaCaMoNames.aslFile(type)));
        if (instances > 1) {
            Repeat i = new Repeat("jcminstances");
            r.add(i);
            i.add(new Var("instances", String.valueOf(instances)));
        }
        if (!beliefs.isEmpty()) {
            Repeat b = new Repeat("jcmbeliefs");
            r.add(b);
            b.add(new Var("beliefs", String.join(", ", beliefs)));
        }
        if (!goals.isEmpty()) {
            Repeat g = new Repeat("jcmgoals");
            r.add(g);
            g.add(new Var("goals", String.join(", ", goals)));
        }
        // the roles it plays in the groups of the Moise organisations
        List<String> orgRoles = moise == null ? List.of() : moise.rolesOf(type.getID());
        if (!orgRoles.isEmpty()) {
            Repeat rl = new Repeat("jcmroles");
            r.add(rl);
            rl.add(new Var("roles", String.join(", ", orgRoles)));
        }
        for (String ws : agentJoins.getOrDefault(type.getID(), List.of())) {
            Repeat j = new Repeat("joinworkspace");
            r.add(j);
            j.add(new Var("workspaceid", ws));
        }
        for (String[] f : agentFocuses.getOrDefault(type.getID(), List.of())) {
            Repeat fr = new Repeat("perceived_artifacts");
            r.add(fr);
            fr.add(new Var("workspaceid", f[0]));
            fr.add(new Var("artifactid", f[1]));
        }
    }

    /**
     * The deployment units of all the DeploymentPackages: those of their
     * AgentsDeployed attribute and those joined to them with DefinesDeployment.
     */
    private List<GraphEntity> deploymentUnits() {
        return deploymentUnits(prop("asdeployment", ""));
    }

    /** The deployment units of a DeploymentPackage, or of all of them (chosen empty or not found). */
    private List<GraphEntity> deploymentUnits(String chosen) {
        Map<String, GraphEntity> units = new java.util.LinkedHashMap<>();
        try {
            if (!chosen.isEmpty() && java.util.Arrays.stream(allOfType("DeploymentPackage")).noneMatch(p -> p.getID().equals(chosen)))
                problem(false, "The property asdeployment of the generator names DeploymentPackage " + q(chosen)
                        + ", which does not exist: the .jcm starts the agents of all the DeploymentPackages", "");
            boolean exists = java.util.Arrays.stream(allOfType("DeploymentPackage")).anyMatch(p -> p.getID().equals(chosen));
            for (GraphEntity pack : allOfType("DeploymentPackage")) {
                if (exists && !pack.getID().equals(chosen))
                    continue;
                try {
                    GraphCollection deployed = pack.getAttributeByName("AgentsDeployed").getCollectionValue();
                    for (int i = 0; i < deployed.size(); i++)
                        units.putIfAbsent(deployed.getElementAt(i).getID(), deployed.getElementAt(i));
                } catch (Exception ex) {
                    // without AgentsDeployed
                }
                for (GraphEntity unit : related(pack, "DefinesDeployment"))
                    if (unit.getType().startsWith("DeploymentUnitByType"))
                        units.putIfAbsent(unit.getID(), unit);
            }
        } catch (Exception ex) {
            Log.getInstance().logERROR("Error reading the deployments: " + ex.getMessage());
            ex.printStackTrace();
            fatalError();
        }
        return new ArrayList<>(units.values());
    }

    /** The agent type of a deployment unit (AgentTypeDeployed), or null with an error. */
    private GraphEntity deployedType(GraphEntity unit) {
        GraphEntity type = entityAttr(unit, "AgentTypeDeployed");
        if (type == null || !"Agent".equals(type.getType())) {
            problem(true, "Deployment unit " + q(unit.getID()) + " does not say which agent it deploys, so it starts no "
                    + "agent. Choose the Agent in its AgentTypeDeployed attribute", unit.getID());
            return null;
        }
        return type;
    }

    /** The NumberInstances of a deployment unit, or 0 with an error if it is not a whole number above 0. */
    private int instances(GraphEntity unit) {
        String n = attr(unit, "NumberInstances").trim();
        try {
            int instances = Integer.parseInt(n);
            if (instances > 0)
                return instances;
        } catch (NumberFormatException ex) {
            // reported below
        }
        problem(true, "Deployment unit " + q(unit.getID()) + " has NumberInstances " + (n.isEmpty() ? "empty" : q(n))
                + ", so it starts no agent. Write how many agents to create (for instance 1)", unit.getID());
        return 0;
    }

    /**
     * The initial state of the agents of a deployment unit: the
     * MentalInstanceSpecifications of its InitialState (DeploymentUnitByTypeEnumInitMS)
     * or the elements of its MentalState (DeploymentUnitByTypeMSEntity, AContainsME).
     */
    private void initialState(GraphEntity unit, List<String> beliefs, List<String> goals) {
        List<GraphEntity> elements = new ArrayList<>();
        if ("DeploymentUnitByTypeEnumInitMS".equals(unit.getType())) {
            try {
                GraphCollection state = unit.getAttributeByName("InitialState").getCollectionValue();
                for (int i = 0; i < state.size(); i++)
                    elements.add(state.getElementAt(i));
            } catch (Exception ex) {
                // without initial state
            }
        } else if ("DeploymentUnitByTypeMSEntity".equals(unit.getType())) {
            GraphEntity ms = entityAttr(unit, "InitialState");
            if (ms != null)
                elements.addAll(related(ms, "AContainsME"));
        }
        for (GraphEntity e : elements) {
            switch (e.getType()) {
                case "MentalInstanceSpecification" -> {
                    String belief = instanceBelief(unit, e);
                    if (belief != null)
                        beliefs.add(belief);
                }
                case "FrameFact" -> {
                    String values = slotValues(e);
                    beliefs.add(JaCaMoNames.atom(e.getID()) + (values.isEmpty() ? "" : "(" + values + ")"));
                }
                case "Goal" -> goals.add(JaCaMoNames.atom(e.getID()));
                default -> { }
            }
        }
    }

    /**
     * The belief of a MentalInstanceSpecification: its InstanceType (a FrameFact)
     * with the values of its slots, in the order of the slots of the FrameFact:
     * greetTriggerer("Hello"). A slot without value takes the Value of the slot
     * of the FrameFact; without it, the belief is not generated, with an error.
     */
    private String instanceBelief(GraphEntity unit, GraphEntity instance) {
        GraphEntity type = entityAttr(instance, "InstanceType");
        if (type == null) {
            problem(true, "The initial state " + q(instance.getID()) + " of deployment unit " + q(unit.getID())
                    + " does not say which FrameFact it is an instance of, so it is not generated. Choose the FrameFact "
                    + "in its InstanceType attribute", instance.getID());
            return null;
        }
        // the values given in the instance, by the name of their slot
        Map<String, String> given = new java.util.HashMap<>();
        try {
            GraphCollection values = instance.getAttributeByName("SlotsValues").getCollectionValue();
            for (int i = 0; i < values.size(); i++) {
                GraphEntity v = values.getElementAt(i);
                GraphEntity slot = entityAttr(v, "Slot");
                if (slot != null)
                    given.put(attrDef(slot, "Name", slot.getID()), attr(v, "Value"));
            }
        } catch (Exception ex) {
            // without values
        }
        List<String> args = new ArrayList<>();
        try {
            GraphCollection slots = type.getAttributeByName("Slots").getCollectionValue();
            for (int i = 0; i < slots.size(); i++) {
                GraphEntity slot = slots.getElementAt(i);
                String name = attrDef(slot, "Name", slot.getID());
                String value = given.getOrDefault(name, "");
                if (value.isBlank())
                    value = attr(slot, "Value");
                if (value.isBlank()) {
                    problem(true, "The initial state " + q(instance.getID()) + " of deployment unit " + q(unit.getID())
                            + " gives no value to slot " + q(name) + " of " + q(type.getID()) + ", so it is not "
                            + "generated. Give it a value in the SlotsValues of " + q(instance.getID()), instance.getID());
                    return null;
                }
                args.add(term(value.trim(), attr(slot, "Type")));
            }
        } catch (Exception ex) {
            // a FrameFact without slots
        }
        return JaCaMoNames.atom(type.getID()) + (args.isEmpty() ? "" : "(" + String.join(", ", args) + ")");
    }

    /** A slot value as an AgentSpeak term: the value of a String slot between quotes. */
    private static String term(String value, String type) {
        if ("String".equalsIgnoreCase(type.trim()) && !(value.startsWith("\"") && value.endsWith("\"")))
            return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
        return value;
    }

    /** The entity value of an attribute, or null. */
    private static GraphEntity entityAttr(GraphEntity e, String name) {
        try { return e.getAttributeByName(name).getEntityValue(); }
        catch (Exception ex) { return null; }
    }

    // ── Environment builders ──────────────────────────────────────────────────

    /** The Java skeleton of an artifact (generated once). */
    private Repeat artifact(Sequences p, GraphEntity app) {
        return artifactVars(p, new Repeat("artifacts"), app);
    }

    private Repeat artifactVars(Sequences p, Repeat rr, GraphEntity app) {
        p.addRepeat(rr);
        String cls = JaCaMoNames.artifactClass(app);
        rr.add(new Var("artifactid",      JaCaMoNames.atom(app.getID())));
        rr.add(new Var("artifactclass",   cls));
        rr.add(new Var("artifactpackage", cls.substring(0, cls.lastIndexOf('.'))));
        rr.add(new Var("artifactsimple",  cls.substring(cls.lastIndexOf('.') + 1)));
        rr.add(new Var("artifactpath",    cls.replace('.', '/') + ".java"));
        rr.add(new Var("artifactargs",    ""));
        return rr;
    }

    /** The block of a workspace in the .jcm, created the first time it is needed. */
    private Repeat workspace(Sequences p, String name) {
        Repeat r = workspaces.get(name);
        if (r == null) {
            r = new Repeat("workspaces");
            p.addRepeat(r);
            r.add(new Var("workspaceid", name));
            workspaces.put(name, r);
        }
        return r;
    }

    /**
     * The workspace of an artifact: the Workspace that contains it
     * (EContainsArtifact), or the default one. An artifact can only be in one
     * workspace: if it is in several, the first one is used, with a warning.
     */
    private String workspaceOf(GraphEntity app) {
        List<GraphEntity> in = new ArrayList<>();
        for (GraphEntity ws : related(app, "EContainsArtifact"))
            if ("Workspace".equals(ws.getType()))
                in.add(ws);
        if (in.isEmpty())
            return DEFAULT_WORKSPACE;
        if (in.size() > 1) {
            List<String> names = new ArrayList<>();
            for (GraphEntity ws : in)
                names.add(q(ws.getID()));
            legacy(app, app.getID(), "Artifact " + q(app.getID()) + " is in the workspaces " + String.join(", ", names)
                   + " (EContainsArtifact), but a CArtAgO artifact is created in a single workspace: it is generated in "
                   + q(in.get(0).getID()) + ". Leave it in one of them");
        }
        return JaCaMoNames.atom(in.get(0).getID());
    }

    /** The artifact in its workspace of the .jcm. */
    private void jcmArtifact(Sequences p, GraphEntity app) {
        Repeat r = new Repeat("jcmartifacts");
        workspace(p, workspaceOf(app)).add(r);
        r.add(new Var("artifactid",    JaCaMoNames.atom(app.getID())));
        r.add(new Var("artifactclass", JaCaMoNames.artifactClass(app)));
        r.add(new Var("artifactargs",  ""));
    }

    /** The Java skeleton of an artifact implemented in Java. */
    private Repeat javaArtifact(Sequences p, GraphEntity app, File project) {
        staleGateway(new File(project, "src/env/" + JaCaMoNames.artifactClass(app).replace('.', '/') + ".java"),
                     app, project);
        return artifact(p, app);
    }

    // ── Python: artifacts and internal actions implemented in Python ───────

    /**
     * An artifact implemented in Python: its class is a gateway to the module
     * (rewritten every time), unless the class was written by hand.
     */
    private Repeat pythonArtifact(Sequences p, GraphEntity app, PythonBindings.Binding b, File project) {
        File javaFile = new File(project, "src/env/" + JaCaMoNames.artifactClass(app).replace('.', '/') + ".java");
        if (!replaceable(javaFile, app, b, project))
            return null;
        Repeat rr = artifactVars(p, new Repeat("pyartifacts"), app);
        rr.add(new Var("appid",       app.getID()));
        rr.add(new Var("componentid", b.component().getID()));
        rr.add(new Var("modulefile",  b.file()));
        rr.add(new Var("modulepath",  b.path()));
        boolean hasPycall = false;
        for (GraphEntity op : operations(app)) {
            String name = opName(op);
            hasPycall |= name.equals(PythonBindings.PYCALL);
            List<String[]> slots = slots(op);
            List<String> inputs = new ArrayList<>();
            List<String> outputs = new ArrayList<>();
            for (String[] s : slots)
                (PythonBindings.isOutput(s[1]) ? outputs : inputs).add(s[0]);
            StringBuilder call = new StringBuilder("call(\"" + name + "\", " + outputs.size());
            for (String in : inputs)
                call.append(", ").append(in);
            call.append(")");
            StringBuilder body = new StringBuilder();
            if (outputs.isEmpty()) {
                body.append("        ").append(call).append(";");
            } else {
                body.append("        Object[] out = ").append(call).append(";\n");
                body.append("        if (out != null) {\n");
                for (int i = 0; i < outputs.size(); i++)
                    body.append("            ").append(outputs.get(i)).append(".set(out[").append(i).append("]);\n");
                body.append("        }");
            }
            Repeat r = new Repeat("pyoperations");
            rr.add(r);
            r.add(new Var("operationid",        name));
            r.add(new Var("operationsignature", javaParameters(op)));
            r.add(new Var("operationinputs",    String.join(", ", pythonNames(inputs))));
            r.add(new Var("operationbody",      body.toString()));
        }
        if (!hasPycall)
            rr.add(new Repeat("pygenericcall"));
        return rr;
    }

    /** A library of internal actions implemented in Python: an internal action that calls each function. */
    private void pythonLibrary(Sequences p, GraphEntity lib, PythonBindings.Binding b, File project) {
        String pkg = JaCaMoNames.internalPackage(lib);
        Repeat lr = new Repeat("pylibraries");
        p.addRepeat(lr);
        lr.add(new Var("libraryid",   lib.getID()));
        lr.add(new Var("package",     pkg));
        lr.add(new Var("packagepath", pkg.replace('.', '/')));
        lr.add(new Var("componentid", b.component().getID()));
        lr.add(new Var("modulefile",  b.file()));
        lr.add(new Var("modulepath",  b.path()));
        boolean hasPycall = false;
        for (GraphEntity op : operations(lib)) {
            String name = opName(op);
            hasPycall |= name.equals(PythonBindings.PYCALL);
            File javaFile = new File(project, "src/agt/" + pkg.replace('.', '/') + "/" + name + ".java");
            if (!replaceable(javaFile, lib, b, project))
                continue;
            List<String> flags = new ArrayList<>();
            for (String[] s : slots(op))
                flags.add(String.valueOf(PythonBindings.isOutput(s[1])));
            Repeat r = new Repeat("pyactions");
            lr.add(r);
            r.add(new Var("operationid",     name));
            r.add(new Var("operationparams", slotList(op)));
            r.add(new Var("outputflags",     String.join(", ", flags)));
        }
        if (!hasPycall && replaceable(new File(project, "src/agt/" + pkg.replace('.', '/') + "/pycall.java"), lib, b, project))
            lr.add(new Repeat("pylibcall"));
    }

    /**
     * Whether a Java class can be (re)written as a gateway to Python: it does
     * not exist or it is a gateway generated before. A class written by hand
     * is never replaced.
     */
    private boolean replaceable(File javaFile, GraphEntity owner, PythonBindings.Binding b, File project) {
        if (!javaFile.isFile() || isGateway(javaFile))
            return true;
        problem(true, javaFile.getPath().substring(project.getPath().length() + 1) + " was written in Java, but "
                + owner.getType() + " " + q(owner.getID()) + " is implemented in Python (INGENIASComponent "
                + q(b.component().getID()) + "): the class is not replaced by the gateway to " + b.path()
                + ". Move its code to the module and delete the class, or set to Java the Language of the component",
                owner.getID());
        return false;
    }

    /** A gateway generated before for an application that is no longer implemented in Python. */
    private void staleGateway(File javaFile, GraphEntity owner, File project) {
        if (javaFile.isFile() && isGateway(javaFile))
            problem(false, javaFile.getPath().substring(project.getPath().length() + 1) + " is the gateway to Python "
                    + "generated before, but " + owner.getType() + " " + q(owner.getID()) + " is no longer implemented "
                    + "in Python (INGENIASComponent with Language Python joined with UMLRealizes): delete the class to get "
                    + "its Java skeleton", owner.getID());
    }

    private static boolean isGateway(File javaFile) {
        try {
            return java.nio.file.Files.readString(javaFile.toPath()).contains(PythonBindings.MARKER);
        } catch (java.io.IOException e) {
            return false;
        }
    }

    /**
     * The Python modules, generated once with a function for each operation;
     * the functions that a module written before lacks are reported. Also
     * copies the runtime of the gateways (src/java/pygateway, src/python).
     */
    private void pythonModules(Sequences p, PythonBindings python, File project) {
        if (python.byEntity.isEmpty())
            return;
        copyPythonRuntime(project);
        for (Map.Entry<String, List<PythonBindings.Binding>> file : python.byFile().entrySet()) {
            List<PythonBindings.Binding> bindings = file.getValue();
            String path = bindings.get(0).path();
            File module = new File(project, path);
            PythonModule existing = null;
            if (module.isFile()) {
                try {
                    existing = PythonModule.parse(module);
                } catch (java.io.IOException e) {
                    problem(false, "Cannot read " + path + ": " + e.getMessage(), bindings.get(0).component().getID());
                }
            }
            Repeat mr = new Repeat("pymodules");
            p.addRepeat(mr);
            mr.add(new Var("modulepath", path));
            Set<String> components = new java.util.LinkedHashSet<>();
            Set<String> functions = new HashSet<>();
            boolean artifact = false;
            for (PythonBindings.Binding b : bindings) {
                components.add(b.component().getID());
                GraphEntity e = b.entity();
                Repeat er = new Repeat("pymodentities");
                mr.add(er);
                String kind;
                if (b.isArtifact()) {
                    artifact = true;
                    kind = "the operations of the artifact " + JaCaMoNames.atom(e.getID()) + " (EnvironmentApplication "
                           + e.getID() + "), whose class src/env/" + JaCaMoNames.artifactClass(e).replace('.', '/')
                           + ".java calls these functions";
                } else {
                    kind = "the internal actions " + JaCaMoNames.internalPackage(e) + ".* (InternalApplication "
                           + e.getID() + ")";
                }
                er.add(new Var("entitykind", kind));
                for (GraphEntity op : operations(e)) {
                    String name = opName(op);
                    List<String> inputs = new ArrayList<>();
                    List<String> outputs = new ArrayList<>();
                    for (String[] s : slots(op))
                        (PythonBindings.isOutput(s[1]) ? outputs : inputs).add(s[0]);
                    String params = String.join(", ", pythonNames(inputs));
                    if (existing != null && existing.function(name) == null)
                        problem(false, path + " has no function for the operation " + q(name) + " of "
                                + e.getType() + " " + q(e.getID()) + ": add def " + name + "(" + params + "): to it"
                                + (outputs.isEmpty() ? "" : ", returning " + String.join(", ", outputs))
                                + " (the module is generated only once)", op.getID());
                    if (!functions.add(name))
                        continue;
                    String doc = (b.isArtifact() ? "Operation " + name + " of the artifact " + JaCaMoNames.atom(e.getID())
                                                 : "Internal action " + JaCaMoNames.internalPackage(e) + "." + name)
                                 + (outputs.isEmpty() ? "." : ": returns " + String.join(", ", outputs) + ".");
                    Repeat fr = new Repeat("pyfunctions");
                    mr.add(fr);
                    fr.add(new Var("functionname",   name));
                    fr.add(new Var("functionparams", params));
                    fr.add(new Var("functiondoc",    doc));
                    fr.add(new Var("functionreturn", outputs.size() <= 1 ? "None"
                                                     : String.join(", ", java.util.Collections.nCopies(outputs.size(), "None"))));
                }
            }
            mr.add(new Var("componentid", String.join(", ", components)));
            if (artifact)
                mr.add(new Repeat("pyinit"));
        }
    }

    /** Names of parameters valid in Python (a keyword gets a _). */
    private static List<String> pythonNames(List<String> names) {
        List<String> result = new ArrayList<>();
        for (String n : names)
            result.add(PythonBindings.pythonName(n));
        return result;
    }

    /** The runtime of the gateways, packed in this module: rewritten every time. */
    private void copyPythonRuntime(File project) {
        String[][] files = {
            {"runtime/pygateway/PythonGateway.java", "src/java/pygateway/PythonGateway.java"},
            {"runtime/pygateway/PythonActions.java", "src/java/pygateway/PythonActions.java"},
            {"runtime/pygateway/Json.java",          "src/java/pygateway/Json.java"},
            {"runtime/python/jacamo_gateway.py",     "src/python/jacamo_gateway.py"},
            {"runtime/python/jacamo_api.py",         "src/python/jacamo_api.py"}};
        try {
            for (String[] f : files) {
                java.io.InputStream is = getClass().getClassLoader().getResourceAsStream(f[0]);
                if (is == null)
                    throw new java.io.IOException(f[0] + " is not in the AgentSpeak module (modagentspeak.jar)");
                File target = new File(project, f[1]);
                target.getParentFile().mkdirs();
                try (is) {
                    java.nio.file.Files.copy(is, target.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (java.io.IOException e) {
            Log.getInstance().logERROR("Could not copy the runtime of the Python gateways to " + project + ": "
                    + e.getMessage());
            fatalError();
        }
    }

    /** An error or warning, once, with a link to the element. */
    private void problem(boolean error, String message, String element) {
        if (!warned.add(message)) return;
        if (error)
            Log.getInstance().logERROR(message, "", element);
        else
            Log.getInstance().logWARNING(message, "", element);
    }

    /**
     * The operations of an artifact or library of internal actions: its
     * Methods; also, with a warning, the ApplicationEventSlots joined to it with
     * EProvidesOperation (previous version of the profile, which the editor
     * converts into Methods when the specification is loaded).
     */
    private List<GraphEntity> operations(GraphEntity provider) {
        List<GraphEntity> ops = new ArrayList<>();
        try {
            GraphCollection methods = provider.getAttributeByName("Methods").getCollectionValue();
            for (int i = 0; i < methods.size(); i++)
                ops.add(methods.getElementAt(i));
        } catch (Exception ex) {
            // without Methods
        }
        for (GraphEntity op : related(provider, "EProvidesOperation")) {
            legacy(provider, op.getID(), "Operation " + q(op.getID()) + " of " + provider.getType() + " "
                   + q(provider.getID()) + " is an ApplicationEventSlots joined with EProvidesOperation, but in the "
                   + "AgentSpeak profile the operations are the Methods of the application and an ApplicationEventSlots "
                   + "is the trigger of a perception or a signal. Load the specification with the AgentSpeak profile "
                   + "active (the editor converts it) and save it");
            ops.add(op);
        }
        return ops;
    }

    /** The name of an operation: the Name of the Method (or its id), as an atom. */
    private String opName(GraphEntity op) {
        String name = "Method".equals(op.getType()) ? attr(op, "Name") : "";
        return JaCaMoNames.atom(name == null || name.isBlank() ? op.getID() : name);
    }

    /** The operations of an artifact or library of internal actions, in its class. */
    private void addOperations(Repeat rr, GraphEntity provider) {
        for (GraphEntity op : operations(provider)) {
            Repeat r = new Repeat("operations");
            rr.add(r);
            r.add(new Var("operationid",        opName(op)));
            r.add(new Var("operationparams",    slotList(op)));
            r.add(new Var("operationsignature", javaParameters(op)));
            List<String> args = new ArrayList<>();
            List<String[]> slots = slots(op);
            for (int i = 0; i < slots.size(); i++)
                args.add(" args[" + i + "] = " + slots.get(i)[0]);
            r.add(new Var("operationargsdoc", args.isEmpty() ? " (none)" : String.join(",", args)));
        }
    }

    /**
     * Name, Type and Value of the Slots of a FrameFact or ApplicationEventSlots;
     * of a Method (operation), its Parameters and, if it has a Result, an
     * output parameter result.
     */
    private List<String[]> slots(GraphEntity e) {
        List<String[]> result = new ArrayList<>();
        if ("Method".equals(e.getType())) {
            try {
                GraphCollection params = e.getAttributeByName("Parameter").getCollectionValue();
                for (int i = 0; i < params.size(); i++) {
                    GraphEntity param = params.getElementAt(i);
                    String name = attr(param, "Name");
                    result.add(new String[] {JaCaMoNames.javaName(name == null || name.isBlank() ? param.getID() : name),
                                             attr(param, "Type"), ""});
                }
            } catch (Exception ex) {
                // without parameters
            }
            String res = attr(e, "Result");
            if (res != null && !res.isBlank() && !res.trim().equals("void"))
                result.add(new String[] {"result", "out " + res.trim(), ""});
            return result;
        }
        try {
            GraphCollection slots = e.getAttributeByName("Slots").getCollectionValue();
            for (int i = 0; i < slots.size(); i++) {
                GraphEntity slot = slots.getElementAt(i);
                String name = attr(slot, "Name");
                result.add(new String[] {JaCaMoNames.javaName(name.isBlank() ? slot.getID() : name),
                                         attr(slot, "Type"), attr(slot, "Value")});
            }
        } catch (Exception ex) {
            // without slots
        }
        return result;
    }

    /** Names of the Slots of a FrameFact or ApplicationEventSlots, separated by commas. */
    private String slotList(GraphEntity e) {
        List<String> names = new ArrayList<>();
        for (String[] s : slots(e))
            names.add(s[0]);
        return String.join(", ", names);
    }

    /** The values of the Slots (for beliefs), empty if some slot has no value. */
    private String slotValues(GraphEntity e) {
        List<String> values = new ArrayList<>();
        for (String[] s : slots(e)) {
            if (s[2] == null || s[2].isBlank())
                return "";
            values.add(s[2].trim());
        }
        return String.join(", ", values);
    }

    /** ", 0, \"a\"": the initial values of an observable property (0 for a slot without value). */
    private String initialValues(GraphEntity prop) {
        StringBuilder sb = new StringBuilder();
        for (String[] s : slots(prop)) {
            String v = s[2] == null || s[2].isBlank() ? "0" : s[2].trim();
            boolean number = v.matches("-?\\d+(\\.\\d+)?");
            boolean quoted = v.startsWith("\"");
            sb.append(", ").append(number || quoted || v.equals("true") || v.equals("false") ? v : "\"" + v + "\"");
        }
        return sb.toString();
    }

    /**
     * "int x, OpFeedbackParam&lt;Object&gt; y": the parameters of the Java
     * method of an operation; an output slot (Type out, out int... or
     * OpFeedbackParam&lt;T&gt;) is an OpFeedbackParam.
     */
    private String javaParameters(GraphEntity op) {
        List<String> params = new ArrayList<>();
        for (String[] s : slots(op))
            params.add(javaType(s[1]) + " " + s[0]);
        return String.join(", ", params);
    }

    private static String javaType(String type) {
        String t = type == null ? "" : type.trim().toLowerCase();
        if (PythonBindings.isOutput(type))
            return t.startsWith("opfeedbackparam") ? type.trim()
                   : "OpFeedbackParam<" + boxed(javaType(type.trim().replaceFirst("(?i)^out\\s*", ""))) + ">";
        return switch (t) {
            case "int", "integer", "java.int", "java.integer" -> "int";
            case "long" -> "long";
            case "double", "float", "real", "number" -> "double";
            case "boolean", "bool" -> "boolean";
            case "string", "java.string", "java.lang.string" -> "String";
            default -> "Object";
        };
    }

    /** The class of a Java type, for an OpFeedbackParam: int → Integer. */
    private static String boxed(String type) {
        return switch (type) {
            case "int" -> "Integer";
            case "long" -> "Long";
            case "double" -> "Double";
            case "boolean" -> "Boolean";
            default -> type;
        };
    }

    /** Copies the Gradle wrapper (packed in this module) to a project that has none. */
    private void copyGradleWrapper(File project) {
        if (new File(project, "gradlew").exists())
            return;
        String[] files = {"gradlew", "gradlew.bat", "gradle/wrapper/gradle-wrapper.jar",
                          "gradle/wrapper/gradle-wrapper.properties"};
        try {
            for (String name : files) {
                java.io.InputStream is = getClass().getClassLoader().getResourceAsStream("wrapper/" + name);
                if (is == null)
                    return;
                File target = new File(project, name);
                target.getParentFile().mkdirs();
                try (is) {
                    java.nio.file.Files.copy(is, target.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            }
            new File(project, "gradlew").setExecutable(true, false);
        } catch (java.io.IOException e) {
            Log.getInstance().logWARNING("Could not copy the Gradle wrapper (gradlew) to " + project + ": "
                    + e.getMessage() + ". Copy gradlew and the gradle folder from the root folder of the IDK");
        }
    }

    /** The entities at the other end of the relationships of a type of an entity. */
    private List<GraphEntity> related(GraphEntity e, String relType) {
        List<GraphEntity> result = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        try {
            for (GraphRelationship rel : allRelationships(e)) {
                if (!relType.equals(rel.getType())) continue;
                for (GraphRole role : rel.getRoles()) {
                    GraphEntity other;
                    try { other = role.getPlayer(); } catch (NullEntity ex) { continue; }
                    if (other != null && !other.getID().equals(e.getID()) && ids.add(other.getID()))
                        result.add(other);
                }
            }
        } catch (Exception ex) {
            Log.getInstance().logERROR("Error reading the " + relType + " relationships of "
                    + e.getID() + ": " + ex.getMessage());
            ex.printStackTrace();
            fatalError();
        }
        return result;
    }

    /**
     * The relationships of an entity in all the diagrams where it appears
     * (getRelationships only returns the ones of one diagram).
     */
    private GraphRelationship[] allRelationships(GraphEntity e) {
        List<GraphRelationship> result = new ArrayList<>();
        for (Object o : e.getAllRelationships())
            if (o instanceof GraphRelationship && !hiddenByProfile((GraphRelationship) o))
                result.add((GraphRelationship) o);
        return result.toArray(new GraphRelationship[0]);
    }

    /**
     * Whether the AgentSpeak profile does not use a relationship in its diagram:
     * the editor hides it, so it is not generated either (with a warning).
     */
    private boolean hiddenByProfile(GraphRelationship rel) {
        DiagramFilter filter = profileFilter();
        String diagramType;
        try { diagramType = rel.getGraph().getType(); } catch (Exception ex) { return false; }
        if (filter == null || !filter.isValidDiagram(diagramType))
            return false;
        if (filter.isValidRelationship(diagramType, rel.getType()))
            return breaksConnectionRules(filter, diagramType, rel);
        // a relationship of the IAF profile, in a model common to both platforms: the AgentSpeak
        // generator ignores it without warnings, as the IAF ignores the ones it does not use
        DiagramFilter iaf = iafFilter();
        if (iaf != null && iaf.isValidDiagram(diagramType) && iaf.isValidRelationship(diagramType, rel.getType()))
            return true;
        List<String> ends = new ArrayList<>();
        String element = "";
        for (GraphRole role : rel.getRoles()) {
            try {
                element = role.getPlayer().getID(); // the link goes to an entity, the relationship is hidden
                ends.add(q(element));
            } catch (Exception ex) { }
        }
        String hint = switch (rel.getType()) {
            case "AObserves" -> " A belief goes in the MentalState of the agent (Agent Model); a perception is an "
                                + "observable property of an artifact (EHasObservableProperty, Environment Model).";
            case "AExecutes", "EProvidesOperation" -> " The operations of the artifacts and internal actions are "
                                + "the Methods of their application, and the agent uses the ones checked in the "
                                + "Operations of its EPerceives* with it (Environment Model); an ApplicationEventSlots "
                                + "is the trigger of a perception or a signal. Load the specification in the editor "
                                + "with the AgentSpeak profile active (it converts it) and save it.";
            case "WFUses", "WFProduces", "EResourceBelongsTo" ->
                                " The artifacts are EnvironmentApplications of the Environment Model, which the agents "
                                + "perceive with EPerceives* and use with the Operations (Methods) checked in it.";
            default -> " Model it as the profile expects, or open the specification with the "
                       + ProfileManager.PROFILE_INGENIAS + " profile to see it.";
        };
        legacy(rel, element, "The " + rel.getType() + " relationship between " + String.join(" and ", ends)
               + " is not used by the AgentSpeak profile in " + diagramType.replaceAll("(?<=[a-z])(?=[A-Z])", " ")
               + " diagrams, so the editor hides it"
               + " and it is not generated." + hint);
        return true;
    }

    /**
     * Whether a relationship the profile uses joins elements that its connection
     * rules do not admit (CDUsesCode of a Task with an INGENIASCodeComponent, for
     * instance): the editor hides it, so it is not generated either (with a warning).
     */
    /** How a rule changes its beliefs in the AgentSpeak profile, for the relationships of the previous version. */
    private static final String BELIEF_CHANGES = " A rule removes a belief (-b) with WFConsumes from the task to "
            + "the FrameFact, and adds it (+b) with WFProduces or GTCreates; with both it updates it. Replace the "
            + "relationship.";

    private boolean breaksConnectionRules(DiagramFilter filter, String diagramType, GraphRelationship rel) {
        if (filter.getConnections(diagramType, rel.getType()).isEmpty())
            return false;
        List<GraphEntity> sources = new ArrayList<>(), targets = new ArrayList<>();
        for (GraphRole role : rel.getRoles()) {
            try {
                if (role.getName().endsWith("source"))
                    sources.add(role.getPlayer());
                else if (role.getName().endsWith("target"))
                    targets.add(role.getPlayer());
            } catch (Exception ex) {
                // an end without entity
            }
        }
        for (GraphEntity s : sources)
            for (GraphEntity t : targets)
                if (!filter.isValidConnection(diagramType, rel.getType(), s.getType(), t.getType())) {
                    // the Java code of an element for the IAF (a model shared by both profiles): not used here
                    if ("CDUsesCode".equals(rel.getType()) && "INGENIASCodeComponent".equals(t.getType())
                            && ingenias.editor.CodeLanguage.JAVA.equals(ingenias.editor.CodeLanguage.normalize(attr(t, "Language"))))
                        return true;
                    // a connection of the IAF profile (its tests, for instance), in a model shared by both: not used here
                    DiagramFilter iaf = iafFilter();
                    if (iaf != null && iaf.isValidDiagram(diagramType)
                            && iaf.isValidConnection(diagramType, rel.getType(), s.getType(), t.getType()))
                        return true;
                    List<String> admitted = new ArrayList<>();
                    for (String[][] rule : filter.getConnections(diagramType, rel.getType()))
                        admitted.add(String.join(" or ", rule[0]) + " with " + String.join(" or ", rule[1]));
                    String hint = "CDUsesCode".equals(rel.getType()) && "INGENIASCodeComponent".equals(t.getType())
                                  ? " The AgentSpeak code of a " + s.getType() + " goes in an AslCodeComponent: join "
                                    + q(s.getID()) + " to an AslCodeComponent with CDUsesCode."
                                  : "FrameFact".equals(t.getType()) && "GTDestroys".equals(rel.getType())
                                  ? BELIEF_CHANGES
                                  : "Workflow".equals(s.getType()) || "Workflow".equals(t.getType())
                                  ? " A Moise scheme is a Scheme and a mission a Mission: refine the Workflow into one "
                                    + "of them (open the specification with the " + ProfileManager.PROFILE_INGENIAS
                                    + " profile, right button on the Workflow, Refinement); its relationships are kept."
                                  : "";
                    legacy(rel, t.getID(), "The " + rel.getType() + " relationship between " + s.getType() + " "
                           + q(s.getID()) + " and " + t.getType() + " " + q(t.getID()) + " is not used by the AgentSpeak "
                           + "profile, which only joins with " + rel.getType() + " " + String.join("; ", admitted) + " in "
                           + diagramType.replaceAll("(?<=[a-z])(?=[A-Z])", " ") + " diagrams, so the editor hides it and "
                           + "it is not generated." + hint);
                    return true;
                }
        return false;
    }

    private DiagramFilter agentSpeakFilter;

    /** The AgentSpeak profile (the active one in the editor, or read from its configuration). */
    private DiagramFilter profileFilter() {
        DiagramFilter active = ProfileManager.getActiveFilter();
        if (active != null && ProfileManager.PROFILE_AGENTSPEAK.equalsIgnoreCase(active.getName()))
            return active;
        if (agentSpeakFilter == null) {
            // packed in ingeniaseditor.jar (configs/ is relative to the editor folder)
            try (java.io.InputStream in = getClass().getClassLoader().getResourceAsStream("configs/agentspeakFilter.xml")) {
                if (in != null)
                    agentSpeakFilter = ingenias.editor.filters.FilterManager.obtainDiagramFilter(in);
            } catch (Exception ex) {
                System.err.println("AgentSpeak profile not found: " + ex);
            }
        }
        return agentSpeakFilter;
    }

    private DiagramFilter iafFilterCache;
    private boolean iafFilterRead;

    /** The IAF profile (configs/iafFilter.xml, packed in ingeniaseditor.jar), or null. */
    private DiagramFilter iafFilter() {
        if (!iafFilterRead) {
            iafFilterRead = true;
            try (java.io.InputStream in = getClass().getClassLoader().getResourceAsStream("configs/iafFilter.xml")) {
                if (in != null)
                    iafFilterCache = ingenias.editor.filters.FilterManager.obtainDiagramFilter(in);
            } catch (Exception ex) {
                System.err.println("IAF profile not found: " + ex);
            }
        }
        return iafFilterCache;
    }

    private static boolean inDiagram(GraphRelationship rel, String diagramType) {
        try { return diagramType.equals(rel.getGraph().getType()); }
        catch (Exception ex) { return false; }
    }

    /** Warns once about an element modelled as in the previous version of the profile. */
    private void legacy(Object where, String element, String message) {
        if (!warned.add(message)) return;
        String diagram = "";
        if (where instanceof GraphRelationship) {
            try { diagram = ((GraphRelationship) where).getGraph().getName(); } catch (Exception ex) { }
        }
        // with links to the diagram and the element in the Logs tab
        Log.getInstance().logWARNING(message, diagram, element);
    }

    private static String q(String id) {
        return "\"" + id + "\"";
    }

    // ── Utilities ─────────────────────────────────────────────────────────────

    private GraphEntity[] allOfType(String type) throws Exception {
        HashSet<GraphEntity> result = new HashSet<>();
        for (GraphEntity e : getBrowser().getAllEntities())
            if (e.getType().equals(type)) result.add(e);
        return result.toArray(new GraphEntity[0]);
    }

    private String prop(String key, String def) {
        ProjectProperty pp = getProperty(key);
        return (pp != null && pp.value != null && !pp.value.isBlank()) ? pp.value : def;
    }

    private String attr(GraphEntity e, String name) {
        try { return e.getAttributeByName(name).getSimpleValue(); }
        catch (Exception ex) { return ""; }
    }

    private String attrDef(GraphEntity e, String name, String def) {
        String v = attr(e, name); return v.isBlank() ? def : v;
    }

    private String attrRelDef(GraphRelationship r, String name, String def) {
        try { String v = r.getAttributeByName(name).getSimpleValue();
              return (v == null || v.isBlank()) ? def : v; }
        catch (Exception ex) { return def; }
    }

}
