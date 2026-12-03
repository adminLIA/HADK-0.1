Cinema: buying a cinema ticket, a model common to the IAF and AgentSpeak profiles
================================================================================

One INGENIAS specification, spec/specification.xml, from which the IAF generates
a JADE system (iaf/) and the AgentSpeak generator a JaCaMo system
(jacamo/). It is the cinema example of the IDK 2.8 rebuilt as a model common to
both platforms, with its agents, roles, interactions and tasks: the previous
specification, kept in spec/specification.idk28.xml, could not run, since its
user interface was empty and it had no initial data.

The user wants to watch Rambo at 19:00 for 9 euros at most. Its interface
agent asks the buyer agent (Asking for a ticket); the buyer asks the cinemas
one after the other (Buy ticket): Plaza offers a seat for 12 euros, which the
buyer rejects (I do not want it) before looking for another cinema; Sol offers
one for 8 euros, which the buyer accepts and pays with its virtual terminal (I
want it); the cinema sells the seat (Sell ticket) and the buyer gives the
ticket to the interface agent (Deliver ticket), which presents it to the user.

  spec/                       the specification (open it with any profile)
  iaf/                        IAF project (Full INGENIAS and IAF distributions)
    src/cine/Cines.java       the box offices, the virtual terminal and the user (shared)
    permsrc/.../*AppImp.java  the applications UserGUI, VirtualTerminal and BoxOffice
  jacamo/                     JaCaMo project (Full INGENIAS and AgentSpeak distributions)
    src/java/cine/            the same shared class
    src/env/tools/*.java      the artifacts UserGUI, VirtualTerminal and BoxOffice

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
  cd iaf    && ./gradlew runSimpleConfigurationProdStandAlone
  cd jacamo && ./gradlew run
Both print the same trace, [cinema] ..., until "the user gets the ticket";
then stop them with Ctrl+C.


Cine: comprar una entrada de cine, un modelo común a los perfiles IAF y AgentSpeak
================================================================================

Una sola especificación INGENIAS, spec/specification.xml, de la que el IAF genera
un sistema JADE (iaf/) y el generador AgentSpeak un sistema JaCaMo
(jacamo/). Es el ejemplo del cine del IDK 2.8 reconstruido como modelo común a
las dos plataformas, con sus agentes, roles, interacciones y tareas: la
especificación anterior, que se conserva en spec/specification.idk28.xml, no
podía ejecutarse, porque su interfaz de usuario estaba vacía y no tenía datos
iniciales.

El usuario quiere ver Rambo a las 19:00 por 9 euros como mucho. Su agente de
interfaz se lo pide al comprador (Asking for a ticket); el comprador pregunta a
los cines uno tras otro (Buy ticket): Plaza ofrece una butaca por 12 euros, que
el comprador rechaza (I do not want it) antes de buscar otro cine; Sol ofrece
una por 8 euros, que acepta y paga con su terminal virtual (I want it); el cine
vende la butaca (Sell ticket) y el comprador entrega la entrada al agente de
interfaz (Deliver ticket), que se la presenta al usuario.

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
  cd iaf    && ./gradlew runSimpleConfigurationProdStandAlone
  cd jacamo && ./gradlew run
Las dos versiones imprimen la misma traza, [cinema] ..., hasta "the user gets
the ticket"; después detenlas con Ctrl+C.
