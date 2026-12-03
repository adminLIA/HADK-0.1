Hospital: material orders delivered by robots, a model common to the IAF and AgentSpeak profiles
===============================================================================================

One INGENIAS specification, spec/specification.xml, from which the IAF generates
a JADE system (iaf/) and the AgentSpeak generator a JaCaMo system
(jacamo/). It follows the hospital_iadk project (JaCaMo) and the conventions
of the car park example (doc/CommonExampleGuide.pdf).

A nurse needs material during the shift (two orders: p1 from the pharmacy to
room 3, urgent; p2 from the store to room 5). For each order:

  - the nurse publishes it on the board of orders (Pedidos);
  - the manager runs a contract net among the robots (interaction
    Adjudicacion): each robot bids a cost (100 - battery) or does not bid when
    it is busy or its battery is low; the cheapest one wins;
  - the nurse prepares the order, and the robot (interaction Reparto) goes to
    the origin, picks it up when it is prepared and takes it to the
    destination, with the lift when it changes floor (one robot at a time);
  - the robot tells the manager, who removes the order from the board.

  spec/                       the specification (open it with any profile)
  iaf/                        IAF project (Full INGENIAS and IAF distributions)
    src/hospital/Planta.java  the ward: orders, contract nets, lift and robots (shared)
    permsrc/.../*AppImp.java  the applications Pedidos, Ascensor and Cuerpo
  jacamo/                     JaCaMo project (Full INGENIAS and AgentSpeak distributions)
    src/java/hospital/        the same shared class
    src/env/tools/*.java      the artifacts Pedidos, Ascensor and Cuerpo

The JaCaMo project hospital_iadk created a Moise group (cuadrilla) and a
scheme (entrega) for each order; the IAF cannot create them at run time, so the
common model coordinates the same with messages and the board (a note of the
diagram "Organizacion del hospital" keeps them).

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
  cd iaf    && ./gradlew runTurnoProdStandAlone
  cd jacamo && ./gradlew run
Each run prints the ward, [planta] ..., until "todos los pedidos entregados";
then stop it with Ctrl+C. Which robot wins each order depends on the
scheduling of each platform.


Hospital: pedidos de material entregados por robots, un modelo común a los perfiles IAF y AgentSpeak
==================================================================================================

Una sola especificación INGENIAS, spec/specification.xml, de la que el IAF genera
un sistema JADE (iaf/) y el generador AgentSpeak un sistema JaCaMo
(jacamo/). Sigue el proyecto hospital_iadk (JaCaMo) y las convenciones del
ejemplo del aparcamiento (doc/CommonExampleGuide-es.pdf).

Una enfermera necesita material durante el turno (dos pedidos: p1 de la
farmacia a la sala 3, urgente; p2 del almacén a la sala 5). Para cada pedido:

  - la enfermera lo publica en el tablón de pedidos (Pedidos);
  - el gestor hace un Contract Net entre los robots (interacción
    Adjudicacion): cada robot oferta un coste (100 - batería) o no oferta si
    está ocupado o le queda poca batería; gana el más barato;
  - la enfermera prepara el pedido, y el robot (interacción Reparto) va al
    origen, lo recoge cuando está preparado y lo lleva al destino, con el
    ascensor cuando cambia de piso (un robot a la vez);
  - el robot avisa al gestor, que retira el pedido del tablón.

El proyecto JaCaMo hospital_iadk creaba un grupo Moise (cuadrilla) y un
esquema (entrega) para cada pedido; el IAF no puede crearlos en ejecución, así
que el modelo común coordina lo mismo con mensajes y con el tablón (una nota del
diagrama "Organizacion del hospital" los recoge).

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
  cd iaf    && ./gradlew runTurnoProdStandAlone
  cd jacamo && ./gradlew run
Cada ejecución imprime la planta, [planta] ..., hasta "todos los pedidos
entregados"; después detenla con Ctrl+C. Qué robot gana cada pedido depende de
la planificación de cada plataforma.
