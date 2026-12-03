Car park: the example common to the profiles of the IADK
=========================================================

One INGENIAS specification, spec/specification.xml, from which the IAF
generates a JADE system (iaf/) and the AgentSpeak generator a JaCaMo system
(jacamo/). The guide "One model, two platforms" (doc/CommonExampleGuide.pdf,
in Spanish doc/CommonExampleGuide-es.pdf) explains each model, the code it
generates on each platform and how each language conditions the model.

Three drivers want to park in a car park with two spots. Each one asks the
attendant for a spot (request); the attendant reserves one in the car park
and answers with its number, or 0 when the car park is full (inform). A driver
with a spot parks, leaves after a while and tells the attendant (inform), who
frees the spot; the car park tells the attendant that the spot is free again
(an event of the application, a signal of the artifact). A driver without a
spot tries again a little later.

  spec/                  the specification (open it in the editor with any profile)
  iaf/                   IAF project (Full INGENIAS and IAF distributions)
    permsrc/.../CarParkAppImp.java   the car park, written by hand
  jacamo/                JaCaMo project (Full INGENIAS and AgentSpeak distributions)
    src/env/tools/CarPark.java       the car park, written by hand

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
  cd iaf    && ./gradlew runCarParkDeploymentProdStandAlone
  cd jacamo && ./gradlew run
The systems do not stop by themselves: stop them with Ctrl+C when the three
drivers have left.


Aparcamiento: el ejemplo común a los perfiles del IADK
=====================================================

Una sola especificación INGENIAS, spec/specification.xml, de la que el IAF
genera un sistema JADE (iaf/) y el generador AgentSpeak un sistema JaCaMo
(jacamo/). La guía "Un modelo, dos plataformas" (doc/CommonExampleGuide-es.pdf,
en inglés doc/CommonExampleGuide.pdf) explica cada modelo, el código que genera
en cada plataforma y cómo condiciona el modelo cada lenguaje.

Tres conductores quieren aparcar en un aparcamiento de dos plazas. Cada uno
pide una plaza al encargado (request); el encargado reserva una en el
aparcamiento y responde con su número, o con 0 si está lleno (inform). Un
conductor con plaza aparca, se va al cabo de un rato y avisa al encargado
(inform), que libera la plaza; el aparcamiento avisa al encargado de que la
plaza vuelve a estar libre (un evento de la aplicación, una señal del
artefacto). Un conductor sin plaza lo intenta de nuevo poco después.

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
  cd iaf    && ./gradlew runCarParkDeploymentProdStandAlone
  cd jacamo && ./gradlew run
Los sistemas no terminan solos: detenlos con Ctrl+C cuando se hayan ido los
tres conductores.
