GAMS-Fire: night wildfire response, a model common to the IAF and AgentSpeak profiles
===================================================================================

The GAMS-Fire case study (HAC-ER, Ramchurn et al. 2016, rebuilt as a governed
agentic multi-agent system) as one INGENIAS specification, spec/specification.xml,
from which the IAF generates a JADE system (iaf/) and the AgentSpeak generator a
JaCaMo system (jacamo/). It is made from the INGENIAS model of the case study
(gams-fire.ingenias.yaml) and follows the conventions of the car park example
(doc/CommonExampleGuide.pdf).

The night: a fire starts near Aldea (400 people) and reaches Vilar (1500 people)
at tick 6; citizens and responders send reports, one of them false. In 12 ticks:

  - the analyst (SituationAnalyst) reads the reports through the MCP harness,
    the LLM interprets them and the analyst only adopts confident ones that
    refer to a known landmark; the knowledge space fuses them into incidents;
  - the UAV coordinator scans the targets the LLM proposes (not scanned in the
    last 2 ticks): the firefront, the threatened zones and the unsafe roads;
  - the coordinator (agent Planner) delegates each confirmed incident to a
    Bronze unit (TaskAllocation), which chooses a route the knowledge space does
    not mark unsafe and accepts and is dispatched, or refuses (busy);
  - the coordinator evacuates the threatened zones; from 1000 people Silver has
    to approve it (PlanApproval) and reroutes it when the road is closed;
  - a clear thermal scan invalidates the false report: the provenance monitor
    tells the coordinator (ProvenanceAlert), who cancels the decision based on it;
  - the Bronze units hand off at the shift change through the knowledge space;
  - every action goes through the governance gate of the harness (TOOL-ROLE,
    ROAD-007, EVAC-001, HUMAN-001, UAV-001) and everything is audited.

  spec/                      the specification (open it with any profile)
  iaf/                       IAF project
    src/gamsfire/            the simulated world, the policies, the knowledge
                             space, the emulated LLM and the audit (shared)
    permsrc/.../*AppImp.java the five applications, written by hand
  jacamo/                    JaCaMo project
    src/java/gamsfire/       the same shared classes
    src/env/tools/*.java     the five CArtAgO artifacts, written by hand

Diagrams: Agents; Incident response organisation, Bronze roles and Goals
(Organization Model); Roles and goals and the tasks of each part (Tasks and
Goals Model); Environment and the agents of each application (Environment
Model); Interactions and the three protocols (Interaction Model); Java code and
AgentSpeak code (Component Diagram); Deployment. The notes keep what the IDK
does not generate: the Moise norms and missions, the authority matrix, the risk
register, the MCP policies and the sovereignty of each LLM capability.

Differences with the original implementations: the world is a deterministic
Java simulation instead of the MCP server, and the LLM is emulated (as with
GAMS_LLM=mock); the Moise obligations are documented, not generated; the
messages are inform (tell), since they carry data; the coordinator agent is
called Planner, because Coordinator is its role.

Generating the code: iaf/ and jacamo/ only have the code written by hand;
the rest is generated from the specification, so generate it before running
the example. Open spec/specification.xml in the editor (IADK.bat, IADK.command
or scripts/run-editor) and use Modules > Code Generator > Ingenias Agent
Framework generator > Generate (iaf/) or Jason/JaCaMo AgentSpeak generator >
Generate (jacamo/). The IAF generator also adds to iaf/ the libraries (lib/),
config/ and the Gradle wrapper; the AgentSpeak generator makes the whole JaCaMo
project. The project folders are properties of the specification (Project >
Properties). Once iaf/ has been generated, ./gradlew generate in it generates
the code again.

Running it:
  cd iaf    && ./gradlew runGamsFireSmallProdStandAlone
  cd jacamo && ./gradlew run
Each run prints the audit, [audit] #n t=tick TYPE role: detail, and at the end
"[clock] scenario over: evacuated [Aldea, Vilar] ..." with the number of events
of each type; then stop it with Ctrl+C. Both platforms go through the same
steps; the order of the events within a tick depends on the scheduling of each
platform, and with it which landmark the UAV scans (a firefront more or less).


HADK: the harness of an agentic intelligence (AgentSpeak profile). The UAV
coordinator governs the intelligence ScanAdvisor (Harness of the UAV
coordinator, Harness Model): the task ScanFirefront commissions ProposeScan to
it (Commission of the UAV coordinator, Tasks and Goals Model), whose tools are
proposeScanTarget of LlmAdvisor and getWeather of WeatherService, the regional
weather service, which is on another node: the remote MCP server WeatherNode
exposes it, and the coordinator runs the call through it (harness.remote).
The Deployment of the harness diagram shows where ScanAdvisor runs (in the
process of the coordinator) and the node. The coordinator keeps the decision: it
takes the proposal unless it was scanned in the last two ticks. Its model is
Claude (ANTHROPIC_API_KEY); without the key, or with HADK_MODEL=emulator, the
emulator follows jacamo/src/resources/harness/emulator/proposeScan.txt. The
skill is jacamo/skills/firefront-scanning.md. Each step is printed:
[harness] uavc: ... The IAF ignores the harness in HADK 0.1 (its generator
only writes an empty WeatherServiceAppImp in permsrc).

The weather node is node/weather_node.py (official MCP SDK for Python, 2.x):

    python -m venv venv && venv/bin/pip install mcp
    venv/bin/python node/weather_node.py      (http://127.0.0.1:8770/mcp)

Start it before the JaCaMo project. Without it the example runs the same:
the call fails ([harness] uavc: remote getWeather[Aldea] ... failed) and the
advisor proposes the target of the ranking.

GAMS-Fire: respuesta nocturna a incendios, un modelo común a los perfiles IAF y AgentSpeak
=========================================================================================

El caso de estudio GAMS-Fire (HAC-ER, Ramchurn et al. 2016, reconstruido como
sistema multiagente agéntico gobernado) como una sola especificación INGENIAS,
spec/specification.xml, de la que el IAF genera un sistema JADE (iaf/) y el
generador AgentSpeak un sistema JaCaMo (jacamo/). Está hecha a partir del modelo
INGENIAS del caso (gams-fire.ingenias.yaml) y sigue las convenciones del ejemplo
del aparcamiento (doc/CommonExampleGuide-es.pdf).

La noche: un incendio empieza cerca de Aldea (400 personas) y llega a Vilar (1500
personas) en el tick 6; ciudadanos y unidades envían informes, uno de ellos
falso. En 12 ticks:

  - el analista (SituationAnalyst) lee los informes a través del harness MCP,
    el LLM los interpreta y el analista solo adopta los fiables que se refieren
    a un lugar conocido; el espacio de conocimiento los fusiona en incidentes;
  - el coordinador de UAV escanea los objetivos que propone el LLM (no
    escaneados en los 2 últimos ticks): el frente, las zonas amenazadas y las
    carreteras inseguras;
  - el coordinador (agente Planner) delega cada incidente confirmado en una
    unidad Bronze (TaskAllocation), que elige una ruta que el espacio de
    conocimiento no marca como insegura y acepta y es despachada, o rechaza
    (ocupada);
  - el coordinador evacúa las zonas amenazadas; desde 1000 personas Silver
    tiene que aprobarlo (PlanApproval) y cambia la ruta si la carretera está
    cortada;
  - un escaneo térmico sin fuego invalida el informe falso: el monitor de
    procedencia avisa al coordinador (ProvenanceAlert), que cancela la decisión
    basada en él;
  - las unidades Bronze hacen el relevo de turno a través del espacio de
    conocimiento;
  - toda acción pasa por la puerta de gobernanza del harness (TOOL-ROLE,
    ROAD-007, EVAC-001, HUMAN-001, UAV-001) y todo queda auditado.

  spec/                      la especificación (ábrela con cualquier perfil)
  iaf/                       proyecto IAF
    src/gamsfire/            el mundo simulado, las políticas, el espacio de
                             conocimiento, el LLM emulado y la auditoría (comunes)
    permsrc/.../*AppImp.java las cinco aplicaciones, escritas a mano
  jacamo/                    proyecto JaCaMo
    src/java/gamsfire/       las mismas clases comunes
    src/env/tools/*.java     los cinco artefactos CArtAgO, escritos a mano

Diagramas: Agents; Incident response organisation, Bronze roles y Goals
(Organization Model); Roles and goals y las tareas de cada parte (Tasks and
Goals Model); Environment y los agentes de cada aplicación (Environment Model);
Interactions y los tres protocolos (Interaction Model); Java code y AgentSpeak
code (Component Diagram); Deployment. Las notas recogen lo que el IDK no genera:
las normas y misiones de Moise, la matriz de autoridad, el registro de riesgos,
las políticas MCP y la soberanía de cada capacidad del LLM.

Diferencias con las implementaciones originales: el mundo es una simulación
determinista en Java en lugar del servidor MCP, y el LLM está emulado (como con
GAMS_LLM=mock); las obligaciones de Moise se documentan, no se generan; los
mensajes son inform (tell), porque llevan datos; el agente coordinador se llama
Planner, porque Coordinator es su rol.

Generar el código: iaf/ y jacamo/ solo tienen el código escrito a mano; el
resto se genera a partir de la especificación, así que genéralo antes de
ejecutar el ejemplo. Abre spec/specification.xml en el editor (IADK.bat,
IADK.command o scripts/run-editor) y usa Modules > Code Generator > Ingenias
Agent Framework generator > Generate (iaf/) o Jason/JaCaMo AgentSpeak generator
> Generate (jacamo/). El generador del IAF añade además a iaf/ las bibliotecas
(lib/), config/ y el wrapper de Gradle; el generador AgentSpeak crea todo el
proyecto JaCaMo. Las carpetas de los proyectos son propiedades de la
especificación (Project > Properties). Una vez generado iaf/, ./gradlew
generate en esa carpeta vuelve a generar el código.

Ejecutarlo:
  cd iaf    && ./gradlew runGamsFireSmallProdStandAlone
  cd jacamo && ./gradlew run
Cada ejecución imprime la auditoría, [audit] #n t=tick TIPO rol: detalle, y al
final "[clock] scenario over: evacuated [Aldea, Vilar] ..." con el número de
eventos de cada tipo; después detenla con Ctrl+C. Las dos plataformas pasan por
los mismos pasos; el orden de los eventos dentro de un tick depende de la
planificación de cada plataforma, y con él qué lugar escanea el UAV (un frente
más o menos).

HADK: el arnés de una inteligencia agéntica (perfil AgentSpeak). El
coordinador de los drones gobierna la inteligencia ScanAdvisor (Harness of the
UAV coordinator, Modelo de arnés): la tarea ScanFirefront le encarga la
comisión ProposeScan (Commission of the UAV coordinator, Modelo de tareas y
objetivos), cuyas herramientas son proposeScanTarget de LlmAdvisor y
getWeather de WeatherService, el servicio meteorológico regional, que está en
otro nodo: lo expone el servidor MCP remoto WeatherNode y el coordinador hace
la llamada a través de él (harness.remote). El diagrama Deployment of the
harness muestra dónde se ejecuta ScanAdvisor (en el proceso del coordinador)
y el nodo. El coordinador conserva la decisión: acepta la propuesta salvo que se haya
escaneado en los dos últimos ticks. Su modelo es Claude (ANTHROPIC_API_KEY);
sin la clave, o con HADK_MODEL=emulator, el emulador sigue
jacamo/src/resources/harness/emulator/proposeScan.txt. La skill está en
jacamo/skills/firefront-scanning.md. Cada paso se imprime: [harness] uavc: ...
El IAF no usa el arnés en HADK 0.1 (su generador solo escribe un
WeatherServiceAppImp vacío en permsrc).

El nodo meteorológico es node/weather_node.py (SDK oficial de MCP para
Python, 2.x):

    python -m venv venv && venv/bin/pip install mcp
    venv/bin/python node/weather_node.py      (http://127.0.0.1:8770/mcp)

Arráncalo antes que el proyecto JaCaMo. Sin él el ejemplo funciona igual: la
llamada falla ([harness] uavc: remote getWeather[Aldea] ... failed) y el
asesor propone el objetivo de la clasificación.
