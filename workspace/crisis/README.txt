Crisis: helping each other in a poisoning crisis, for the IAF and AgentSpeak profiles
====================================================================================

The crisis example of the IDK 2.8, also generated now for JaCaMo: from the same
specification, spec/specification.xml, the IAF generates a JADE system (iaf/)
and the AgentSpeak generator a JaCaMo system (jacamo/). The original
specification is kept in spec/specification.idk28.xml.

How to use it is explained in doc/readme.txt and doc/detailedInstructions.pdf
(written for the IDK 2.8, which ran it with Ant): a window for each user (its
coordinator agent) and the city map. Set a location and press 'Update
Location'; press 'Can Help' in the windows of the users with medical
capabilities; press 'Need Help' in the window of the poisoned user: a doctor
close enough is asked to come, the other users are alerted and the map shows
the infected location in red.

The map is a city of Galicia chosen at random every time the system starts
(Vigo, Ourense, Santiago de Compostela or A Coruña, from OpenStreetMap; see
iaf/img/maps/README.txt). Its window opens in the foreground and stays on top of
the windows of the users. Any image left in iaf/img/maps (jacamo/img/maps for
JaCaMo) takes part in the draw.

For JaCaMo the model also has: the organisation (diagram "Crisis organisation",
group City), what the agents perceive and use of the windows (UserApp and InfApp
are EnvironmentApplications: artifacts in JaCaMo), the AgentSpeak code of the
tasks (diagram "TasksAgentSpeakCode") and, for the tasks that follow one
another in an agent, the condition of the goal they satisfy and the goal
pursued again. The JaCaMo version starts the deployment Simple (property
asdeployment of the generator). The IAF version chooses the collaborators of
its conversations as the IAF expects (src/.../Yellow.java).

  spec/                          the specification (open it with any profile)
  doc/                           the instructions of the IDK 2.8
  iaf/                           IAF project (Full INGENIAS and IAF distributions)
    permsrc/.../*AppImp.java     the windows of the users and the map
    permsrc/ingenias/tests/      the tests of the deployments
    src/.../Yellow.java          looks for the collaborators in the yellow pages
    img/                         the maps
  jacamo/                        JaCaMo project (Full INGENIAS and AgentSpeak distributions)
    src/env/tools/*.java         the artifacts UserApp and InfApp (the same windows)
    img/                         the maps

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

Running it (the deployment Simple, four users):
  cd iaf    && ./gradlew runSimpleProdStandAlone     (also runSerious..., etc.)
  cd jacamo && ./gradlew run


Crisis: ayuda mutua en una crisis por envenenamiento, para los perfiles IAF y AgentSpeak
======================================================================================

El ejemplo de la crisis del IDK 2.8, que ahora también se genera para JaCaMo: de
la misma especificación, spec/specification.xml, el IAF genera un sistema JADE
(iaf/) y el generador AgentSpeak un sistema JaCaMo (jacamo/). La especificación
original se conserva en spec/specification.idk28.xml.

Cómo usarlo lo explican doc/readme.txt y doc/detailedInstructions.pdf (escritos
para el IDK 2.8, que lo ejecutaba con Ant): una ventana para cada usuario (su
agente coordinador) y el mapa de la ciudad. Escribe una posición y pulsa
'Update Location'; pulsa 'Can Help' en las ventanas de los usuarios con
capacidades médicas; pulsa 'Need Help' en la del usuario envenenado: se pide a
un médico cercano que acuda, se avisa a los demás y el mapa muestra en rojo el
lugar infectado.

El mapa es una ciudad gallega elegida al azar cada vez que arranca el sistema
(Vigo, Ourense, Santiago de Compostela o A Coruña, de OpenStreetMap; véase
iaf/img/maps/README.txt). Su ventana se abre en primer plano y queda por encima de
las ventanas de los usuarios. Cualquier imagen que se deje en iaf/img/maps
(jacamo/img/maps para JaCaMo) entra en el sorteo.

Para JaCaMo el modelo tiene además: la organización (diagrama "Crisis
organisation", grupo City), lo que los agentes perciben y usan de las ventanas
(UserApp e InfApp son EnvironmentApplication: artefactos en JaCaMo), el código
AgentSpeak de las tareas (diagrama "TasksAgentSpeakCode") y, para las tareas que
se encadenan en un agente, la condición del objetivo que satisfacen y el
objetivo perseguido de nuevo. La versión JaCaMo arranca el despliegue Simple
(propiedad asdeployment del generador). La versión IAF elige los colaboradores
de sus conversaciones como espera el IAF (src/.../Yellow.java).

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

Ejecutarlo (el despliegue Simple, cuatro usuarios):
  cd iaf    && ./gradlew runSimpleProdStandAlone     (también runSerious..., etc.)
  cd jacamo && ./gradlew run
