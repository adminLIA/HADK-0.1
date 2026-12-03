"""The presentations of doc/presentaciones, in Spanish: one deck for each manual and one for the AI agents.

They summarise the manuals of doc (doc/src/*.es.txt) to explain the tool in
class; the speaker notes of each slide say what to tell. build_slides.py builds
them.
"""

from build_slides import Deck

META = ['IAg Development Kit (IADK) 1.0', 'Noviembre de 2026']


def iadk():
    d = Deck('IADK-presentacion', 'IADK 1.0 · El IAg Development Kit',
             'El IAg Development Kit (IADK) 1.0')
    d.cover('Manual del IADK', 'IAg Development Kit 1.0',
            'Modelar sistemas multiagente con INGENIAS y generar su código para JADE y Jason/JaCaMo',
            'idk_main.png', META,
            notes='Presentación general de la herramienta, basada en el manual del IADK (doc/IADKmanual-1.0-es.pdf). '
                  'Las guías del IAF y de AgentSpeak, y los agentes de IA, tienen sus propias presentaciones.')
    d.agenda(['Qué es el IADK', 'Instalación y arranque', 'El ejemplo Hello World', 'El editor gráfico',
              'Perfiles, sincronización y copias', 'Módulos', 'La metodología INGENIAS',
              'Un ejemplo completo: gestión de crisis'],
             notes='Primero el uso básico (instalar, modelar, generar y ejecutar), después los módulos y la '
                   'metodología, y al final un ejemplo completo.')

    d.section_slide('Qué es el IADK',
                    'Un entorno de desarrollo de sistemas multiagente dirigido por modelos, heredero del '
                    'INGENIAS Development Kit 2.8')
    d.cards('Tres herramientas en una', [
        ('Editor gráfico', 'Crea y modifica especificaciones de un SMA con los conceptos de INGENIAS. Los '
                           '**perfiles** lo adaptan a la plataforma de destino.'),
        ('Módulos', 'Generan código (IAF sobre JADE, Jason/JaCaMo) y documentación HTML, y mantienen el '
                    'modelo sincronizado con el código. Se pueden añadir módulos propios.'),
        ('Agentes de IA', 'Cada usuario configura sus agentes (Claude Code, Codex, Gemini, Ollama, APIs), cada '
                          'uno en una pestaña, con la especificación abierta como contexto.'),
    ], notes='El IADK no es solo un editor de diagramas: los módulos convierten el modelo en una implementación '
             'ejecutable, y los agentes de IA ayudan dentro del propio editor.')
    d.bullets('Ingeniería dirigida por modelos', [
        'El desarrollador trabaja con **modelos gráficos** del sistema multiagente',
        'Los módulos transforman los modelos en **implementaciones** para su despliegue y ejecución',
        'Iteraciones rápidas de especificación, implementación y prueba',
        'Modelo y código sincronizados **en los dos sentidos**',
        ('Dos plataformas de destino', ['INGENIAS Agent Framework: Java sobre JADE',
                                        'Jason/JaCaMo: AgentSpeak, CArtAgO y Moise']),
    ], image='old_idk_fig52.png', caption='Relación entre el IADK, los modelos y los componentes',
        notes='La idea central: el modelo es el núcleo del desarrollo. El código se genera, se completa y los '
              'cambios vuelven al modelo, de modo que la siguiente generación no los pierde.')
    d.table('Novedades de IADK 1.0', ['Área', 'Cambios respecto al IDK 2.8'], [
        ['Plataforma', 'JDK 17 o posterior; Gradle sustituye a Ant (wrapper incluido)'],
        ['Instalación', 'Un zip por perfil o con todos los perfiles, sin instalador ni plugin de Eclipse'],
        ['Editor', 'Aspecto nuevo (FlatLaf), menú Profiles, Search entities, pestaña Search'],
        ['Perfiles', 'Full INGENIAS, IAF y AgentSpeak: cada uno muestra lo que usa su plataforma'],
        ['Generación', 'Generador IAF actualizado; generador nuevo para Jason/JaCaMo'],
        ['Ida y vuelta', 'Code synchronizer, CodeUploader y AppLinker para proyectos IAF y AgentSpeak'],
        ['Agentes de IA', 'Una pestaña por cada agente de IA que configura cada usuario'],
    ], [2.2, 7.5], notes='Para quien conociera el IDK: funciona con Java actual, se construye con Gradle y añade '
                         'el destino JaCaMo, los perfiles y los agentes de IA.')

    d.section_slide('Instalación y arranque', 'Requisitos, distribuciones y cómo arrancar el editor')
    d.cards('Requisitos', [
        ('JDK 17 o posterior', 'El JDK completo, no solo el JRE: los proyectos generados se compilan. Probado con '
                               '17, 21, 23 y 25. `java -version` muestra el actual.'),
        ('Internet la primera vez', 'Gradle y, en los proyectos AgentSpeak, las bibliotecas de JaCaMo se '
                                    'descargan una vez y quedan guardadas.'),
        ('Python 3 (opcional)', 'Para los artefactos CArtAgO y las acciones internas escritos en Python '
                                '(perfil AgentSpeak).'),
        ('Agentes de IA (opcional)', 'Los que quiera usar cada usuario desde el editor, por ejemplo Claude Code.'),
    ], notes='Ant ya no hace falta. Si hay varios JDK, JAVA_HOME indica cuál se usa.')
    d.table('Las distribuciones', ['Fichero', 'Contenido'], [
        ['IADK-1.0-AgentSpeak-<fecha>.zip', 'Editor, perfil AgentSpeak, generador Jason/JaCaMo con su creador de '
                                            'proyectos y ejemplos, documentación HTML'],
        ['IADK-1.0-IAF-<fecha>.zip', 'Editor, perfil IAF, el IAF con su generador, creador de proyectos y '
                                     'herramientas de sincronización, ejemplos crisis y cinema'],
        ['IADK-1.0-<fecha>.zip', 'Todos los perfiles'],
    ], [4.2, 7.0], after='Se instala descomprimiendo el zip en una carpeta sin espacios ni acentos (C:\\IADK, '
                         '~/IADK). Para actualizar: descomprimir la versión nueva y copiar los proyectos de '
                         'workspace/ y editor/config/users/. Cada zip trae su guía INSTALAR.txt.',
        notes='Todas las distribuciones incluyen el perfil base Full INGENIAS. La instalación es la carpeta: para '
              'desinstalar basta con borrarla.')
    d.table('Arrancar el editor', ['Plataforma', 'Cómo se arranca'], [
        ['Windows', 'Doble clic en `IADK.bat` (o `scripts\\run-editor.bat` en un terminal)'],
        ['macOS', ['Doble clic en `IADK.command`',
                   'La primera vez: botón derecho > Abrir > Abrir, o '
                   '`xattr -dr com.apple.quarantine <carpeta>`']],
        ['Linux', '`scripts/run-editor`'],
        ['Copia de desarrollo', '`./gradlew compile` y `./gradlew runide`'],
    ], [2.6, 8.6], after='Se le puede pasar una especificación: `scripts/run-editor '
                         'workspace/crisis/spec/specification.xml`. El editor arranca con el perfil Full INGENIAS.',
        notes='En macOS, la cuarentena de los ficheros descargados de Internet impide abrir IADK.command la '
              'primera vez.')
    d.table('Estructura de la instalación', ['Carpeta', 'Contenido'], [
        ['editor/', 'El editor: fuentes, bibliotecas, módulos (ext), perfiles (configs), agentes de IA (config)'],
        ['iaf/', 'El INGENIAS Agent Framework: generador JADE, plantillas, modiaf.jar, creador de proyectos'],
        ['agentspeak/', 'El generador Jason/JaCaMo y sus ejemplos'],
        ['workspace/', 'Proyectos de ejemplo y del usuario'],
        ['scripts/', 'run-editor y create-iaf-project'],
        ['doc/', 'Manuales y guías, en inglés y en español (-es), y estas presentaciones'],
    ], [2.4, 8.8], notes='Las rutas relativas de las propiedades de un proyecto son relativas a la carpeta editor: '
                         'por eso los ejemplos usan ../workspace/<proyecto>.')

    d.section_slide('El ejemplo Hello World', 'Un agente que saluda al mundo: del diagrama a la ejecución en JADE')
    d.steps('Crear un proyecto IAF', [
        ('Desde un terminal', '`scripts/create-iaf-project workspace/HelloWorld` (Windows: '
                              '`scripts\\create-iaf-project.bat`)'),
        ('Desde el editor', 'Modules > Tools > IAFProjectCreator: carpeta y plantilla (vacía, Hello world, '
                            'agente con interfaz o interacción)'),
        ('Qué se crea', 'spec/specification.xml, un build.gradle con las tareas del proyecto y el wrapper de '
                        'Gradle'),
    ], image='iaf_creator.png', caption='El asistente de creación de proyectos IAF',
        notes='El asistente además genera el código y abre la especificación. Para seguir el ejemplo dibujando, '
              'se parte de la especificación vacía; para ver el resultado, de la plantilla Hello world.')
    d.image('Las propiedades del proyecto', 'idk_project_properties.png', 'Project > Properties: solo se edita '
            'la columna Value', points=[
                '**JADE main project folder**: la carpeta del proyecto, relativa a editor/',
                '**gensrc** se regenera siempre; **permsrc** se genera una vez; **src** es del programador',
                'Si se mueve el proyecto hay que cambiar la carpeta'],
            notes='Es el error más frecuente: una especificación copiada de otro ordenador apunta a una carpeta '
                  'que no existe y la generación no escribe nada, o escribe en otro sitio.')
    d.steps('El diagrama de agente', [
        ('Agente', 'Inserta HelloWorldAgent con la paleta o con *Insert Agent*; doble clic para cambiar su id'),
        ('Objetivo', 'GreetWorld: los objetivos son el motor de una arquitectura BDI'),
        ('Estado mental', 'InitialMentalState con el frame fact GreetTriggerer, que desencadena el saludo'),
        ('Relaciones', 'GTPursues, AHasMS y AContainsME: arrastrar desde el centro de una entidad hasta la otra'),
    ], image='idk_diag_agent.png', caption='Diagrama de agente del ejemplo', text_w=6.0,
        notes='El diagrama se crea con Add AgentModel en el menú contextual de Project. Si hay varias relaciones '
              'posibles, el editor pregunta cuál crear.')
    d.bullets('La tarea y su código', [
        'La tarea HelloWorldTask **satisface** el objetivo GreetWorld (GTSatisfies)',
        '**Consume** el frame fact GreetTriggerer (WFConsumes)',
        'El agente es **responsable** de ella (WFResponsable)',
        'Se ejecuta si el agente persigue su objetivo y sus entradas están en su estado mental',
        'Un **componente de código** (diagrama de componentes) guarda su código Java',
    ], image='idk_diag_task.png', caption='Definición de la tarea (diagrama de tareas y objetivos)',
        notes='El atributo Language del componente de código indica el lenguaje; el IAF solo incluye código '
              'Java en las clases que genera.')
    d.code('Generar, compilar y ejecutar', """cd workspace/HelloWorld
../../gradlew generate           # sin el editor
../../gradlew compile            # gensrc, permsrc y src
../../gradlew runProdStandAlone  # JADE y agentes

# con el depurador del IAF, en dos terminales
../../gradlew runjade
../../gradlew run""", items=[
        'Desde el editor: Modules > Code Generator > Ingenias Agent Framework generator > Generate',
        'La pestaña **Logs** lista los ficheros escritos; los errores enlazan con el elemento',
        '`./gradlew tasks --all` lista las tareas del proyecto',
    ], notes='El mensaje Hello World aparece al arrancar los agentes. El modo Product Stand Alone lanza todo en '
             'un proceso; run lanza el depurador del IAF, que muestra estados mentales, interacciones y tareas.')
    d.bullets('Varios agentes: despliegues', [
        'Un **diagrama de despliegue** define las unidades del SMA',
        'DeploymentPackage + DeploymentUnitByType: tipo de agente y número de instancias',
        'Cada generación añade al build.gradle las tareas del despliegue',
        ('Para el paquete ThreeAgentsDeployment', ['`run<paquete>ProdStandAlone`', '`runjade<paquete>` y '
                                                   '`run<paquete>`', '`debug<paquete>`']),
    ], image='old_idk_fig22.png', caption='Despliegue de tres agentes Hello World', text_w=6.6,
        notes='El tipo de agente se elige en el diálogo de edición de la unidad de despliegue.')
    d.flow('Modificar el código generado', [
        ('Generar', 'Las tareas se generan en gensrc/ingenias/jade/components'),
        ('Editar', 'Solo la región entre `//#start_node` y `//#end_node` de cada tarea'),
        ('Subir', 'CodeUploader lleva esa región al componente de código; Code synchronizer, todo el modelo'),
        ('Guardar', 'Guardar la especificación: la siguiente generación conserva el código'),
    ], note='Lo que se cambie fuera de las regiones se pierde: los métodos auxiliares van en clases de src '
            '(métodos estáticos o un singleton) y se usan nombres completamente cualificados en lugar de imports.',
        notes='Es la disciplina del desarrollo con código generado: el modelo manda, y el código que se escribe a '
              'mano vuelve al modelo con los módulos de sincronización.')

    d.section_slide('El editor gráfico', 'Vistas, diagramas, diálogos de edición y menús')
    d.image('Partes del editor', 'idk_parts.png', points=[
        'Vista del proyecto: los diagramas, en paquetes',
        'Vista de entidades: tipos e instancias',
        'Editor de diagramas: paleta, barra y pestañas',
        'Pestañas: Logs, Module Output, Search y agentes de IA'],
        notes='Recorrer cada zona con el editor abierto. El campo Search entities, al pie de la vista de '
              'entidades, localiza entidades por su nombre.')
    d.cards('Trabajar con las vistas', [
        ('Vista del proyecto', ['Doble clic: abre el diagrama', 'Botón derecho: *Add package*, *Add AgentModel*...,'
                                ' *Rename*, *Remove*', 'Arrastrar para mover; teclas Q y Z para ordenar']),
        ('Vista de entidades', ['*Add to current graph*: reutiliza la entidad en otro diagrama',
                                '*Remove* la borra de todos los diagramas',
                                '*Search occurrences*: dónde aparece']),
        ('Editor de diagramas', ['Paleta: un botón por tipo de entidad del diagrama y del perfil',
                                 'Deshacer solo afecta a posiciones', 'Pestañas en una fila que se desplaza']),
    ], notes='Una entidad puede aparecer en varios diagramas: es la misma instancia. Borrar un diagrama no borra '
             'sus entidades, pero sí sus relaciones.')
    d.bullets('Entidades y relaciones', [
        '**Relacionar**: arrastrar desde el centro de una entidad hasta la otra; el editor ofrece las relaciones '
        'válidas',
        '**Connect** (menú contextual) relaciona varias entidades seleccionadas',
        'Relaciones **n-arias**: arrastrar desde la relación hasta otra entidad',
        '**Doble clic**: diálogo de edición con los atributos (con IAF y AgentSpeak, solo los que usan)',
        '**views**: vista INGENIAS (iconos), UML, NOICON o LABEL; toda relación muestra su **nombre**',
    ], image='idk_edit_agent.png', caption='Diálogo de edición de un agente',
        notes='Las relaciones nuevas se dibujan como líneas con su nombre en medio (vista NOICON); la vista '
              'INGENIAS añade sus atributos y la vista LABEL su Label.')
    d.table('Notación UML de las relaciones', ['Relación UML', 'Por su nombre', 'Línea'], [
        ['Composición', '*Has*, *Contains*, *Decomposes*', 'Rombo relleno en el todo'],
        ['Agregación', '*BelongsTo*', 'Rombo vacío en el todo'],
        ['Generalización', '*Inherits*, Generalizes', 'Triángulo hueco en el padre'],
        ['Realización', '*Realizes*, *Satisfies*, *Pursues*', 'Discontinua, triángulo hueco'],
        ['Uso', '*Uses*, *Consumes*, *Accesses*', 'Discontinua, flecha abierta'],
        ['Dependencia', '*Depends*, InstanceOf, Extends, Includes', 'Discontinua, flecha abierta'],
        ['Asociación', 'Las demás (WFResponsable, WFPlays...)', 'Flecha abierta en el destino'],
    ], [2.8, 4.6, 3.8], notes='En todos los perfiles. Ejemplos: AHasMS y WFContainsTask son composiciones, '
                              'GTSatisfies una realización, WFUses y CDUsesCode usos. La GTSatisfies de una '
                              'misión es una agregación.')
    d.table('El menú principal', ['Menú', 'Para qué sirve'], [
        ['File', 'New, Load, Import file (une otra especificación), Save, recientes'],
        ['Edit', 'Copiar y pegar; *Copy diagram as a file* en PNG, SVG o EPS'],
        ['Project', 'Propiedades del proyecto, agrupadas por módulo'],
        ['Modules', '*Tools* y *Code Generator*: los módulos del perfil activo'],
        ['Profiles', 'Full INGENIAS, IAF y AgentSpeak'],
        ['Preferences', 'Agentes de IA, tamaño de las entidades, *Eliminate overlap* (F3), notación'],
        ['Help', '*Tool manual* abre los manuales PDF de la carpeta doc'],
    ], [2.2, 9.0], notes='SVG y EPS conservan la calidad de los diagramas en los documentos.')
    d.cards('Consejos de uso', [
        ('Reutiliza entidades', 'Copia y pega o *Add to current graph*: la vista de entidades tiene una sola '
                                'instancia.'),
        ('Organiza en paquetes', 'Piensa qué diagramas harán falta; los paquetes se pueden crear después.'),
        ('Nombres y descripciones', 'Los usan la documentación HTML y los agentes de IA.'),
        ('Busca', '*Search entities* y *Search occurrences* cuando no encuentres una entidad.'),
        ('Imágenes de calidad', '*Copy diagram as a file* en SVG o EPS para los documentos.'),
        ('Usa el perfil de destino', 'Paletas y diálogos más cortos, y solo las relaciones que entiende el '
                                     'generador.'),
    ], cols=3, notes='Recomendaciones prácticas del manual para especificaciones grandes.')

    d.section_slide('Perfiles, sincronización y copias', 'El editor adaptado a cada plataforma y el modelo al día '
                                                         'con el código')
    d.table('Perfiles', ['Perfil', 'Qué muestra'], [
        ['Full INGENIAS', 'Todos los elementos de la metodología y todos los módulos. Es el perfil inicial.'],
        ['IAF', 'Agentes, roles, tareas y objetivos, hechos y eventos, interacciones, aplicaciones, despliegues y '
                'pruebas; generador IAF y su creador de proyectos'],
        ['AgentSpeak', 'Agentes, planes, objetivos y creencias, workspaces y artefactos, organizaciones Moise, '
                       'mensajes y despliegues; generador Jason/JaCaMo'],
    ], [2.4, 8.8], intro='Un perfil decide qué entidades y relaciones ofrece cada diagrama, qué atributos muestran '
                         'los diálogos y qué módulos lista el menú Modules.',
        after='La especificación no cambia con el perfil: los valores ocultos se conservan y se puede abrir con '
              'cualquiera. Los perfiles están en editor/configs (iafFilter.xml, agentspeakFilter.xml).',
        notes='La distribución de un perfil solo incluye ese perfil y el perfil base Full INGENIAS.')
    d.flow('Mantener sincronizados el modelo y el código', [
        ('CodeUploader', 'Los componentes de código, desde las regiones `//#start_node` ... `//#end_node` '
                         '(tareas IAF, reglas de los .asl)'),
        ('AppLinker', 'Las aplicaciones desde su código: métodos IAF, operaciones y propiedades observables de los '
                      'artefactos, acciones internas'),
        ('Code synchronizer', 'Ambas cosas y, en IAF, los slots de los hechos y las entradas y salidas de las '
                              'tareas'),
    ], note='Primero muestran las diferencias y solo se aplican las seleccionadas; después hay que guardar la '
            'especificación. Lo que está en el modelo pero no en el código solo se elimina con removeMissing=yes.',
        notes='En el perfil AgentSpeak se llaman CodeUploader (AgentSpeak), AppLinker (AgentSpeak) y Code '
              'synchronizer (AgentSpeak). El Code synchronizer también se ejecuta desde la línea de órdenes.')
    d.steps('Copias de seguridad automáticas', [
        'Cada 5 minutos, si hay cambios, el editor guarda .idk/idkbackup0.xml ... idkbackup9.xml (50 minutos)',
        '**No abras el editor** todavía: se sobrescribirían las copias',
        'Copia a otra carpeta la copia más reciente (o todas)',
        'Abre el editor y carga el fichero copiado',
        'Guárdalo con otro nombre y sigue trabajando',
    ], intro='La carpeta .idk está en la carpeta personal del usuario (Documentos en Windows). Para recuperar el '
             'trabajo tras un cierre inesperado:',
        notes='Nunca se abre directamente un fichero de .idk: las copias automáticas podrían escribir en él.')

    d.section_slide('Módulos', 'Programas que procesan la especificación: generadores, informes y herramientas')
    d.table('Los módulos del IADK', ['Módulo (menú)', 'Perfiles', 'Para qué sirve'], [
        ['Ingenias Agent Framework generator', 'Full, IAF', 'Código Java de los agentes para JADE'],
        ['Jason/JaCaMo AgentSpeak generator', 'Full, AgentSpeak', 'Proyecto JaCaMo: .asl, CArtAgO, Moise, .jcm'],
        ['HTML Document generator', 'Todos', 'Documentación HTML con las imágenes de los diagramas'],
        ['IAFProjectCreator, JaCaMo project creator', 'IAF; AgentSpeak', 'Crean proyectos'],
        ['CodeUploader, AppLinker, Code synchronizer', 'IAF; AgentSpeak', 'Actualizan el modelo desde el código'],
        ['Example stats report', 'Todos', 'Módulo de ejemplo: estadísticas'],
    ], [4.6, 2.6, 4.6], after='Un módulo nuevo se instala dejando su jar en editor/ext: el editor lo carga '
                              'mientras se ejecuta y sustituye la versión anterior. Sus propiedades están en '
                              'Project > Properties.',
        notes='Los mensajes de los módulos van a la pestaña Logs y su salida a Module Output.')
    d.steps('Desarrollar un módulo', [
        ('Prototipo', 'el código que se espera generar para una parte de la especificación'),
        ('Marcar', 'etiquetar el código del prototipo: las plantillas'),
        ('Módulo', 'clases que extienden BasicToolImp o BasicCodeGeneratorImp'),
        ('Desplegar', 'un jar con clases y plantillas en editor/ext'),
        ('Probar', 'sobre especificaciones reales'),
        ('Depurar', 'volver al paso 2, 3 o 4 según el fallo'),
        ('Refinar', 'ampliar el módulo a otras partes de la especificación'),
    ], cols=2, notes='Es un proceso incremental: se empieza por una característica fácil de implementar y se '
                     'amplía. El módulo de ejemplo de editor/modules/srcexample es un buen punto de partida.')
    d.code('Plantillas', """@@@program@@@
@@@repeat id="rules"@@@
(defrule @@@v@@@name@@@/v@@@
  @@@v@@@cond@@@/v@@@ => @@@v@@@action@@@/v@@@)
@@@/repeat@@@
@@@/program@@@""", items=[
        '**repeat**: se duplica una vez por cada estructura repeat de los datos con su id',
        '**v**: variable, sustituida por su dato',
        '**saveto**: guarda el texto en un fichero',
        '@@@ en lugar de < y > evita escapar el código',
    ], label='Plantilla de reglas JESS', notes='Con dos repeat de datos (R1: A => assert B; R2: B => printout) '
                                              'la misma plantilla produce dos reglas. Los datos son un objeto '
                                              'Sequences con Repeat y Var.')
    d.code('Recorrer la especificación', """Browser browser = BrowserImp.getInstance();
for (Graph g : browser.getGraphs()) {
    System.out.println("Diagram " + g.getName());
    for (GraphEntity e : g.getEntities())
        System.out.println(e.getType() + " " + e.getID());
}""", items=[
        '**Project**, **Graph** (diagrama), **Entity**, **Relationship** (n-aria, con GraphRole) y '
        '**Attribute**',
        'GraphEntityFactory, GraphRelationshipFactory y GraphFactory crean elementos',
        'Fuera del editor: `BrowserImp.initialise(new File(spec))`',
    ], notes='La estructura es una interpretación del modelo GOPRR. Los módulos que modifican la especificación '
             'usan las factorías.')
    d.code('Desplegar un módulo', """// editor/build.gradle
moduleJarTasks << addModule('modexample', 'modules/srcexample',
                             ['modules/srchtmldoc/templates'])

./gradlew :editor:build_modexample
./gradlew :editor:buildModules      // todos""", items=[
        'Compila las fuentes con ingeniaseditor.jar en el classpath, añade la carpeta templates y deja el jar en '
        'editor/ext',
        'Si el editor está en marcha, la pestaña Logs confirma que se ha cargado',
    ], below=True, notes='Un módulo nuevo solo necesita una línea addModule con su nombre, la carpeta de sus '
                         'fuentes y sus plantillas.')

    d.section_slide('La metodología INGENIAS', 'Metamodelos y puntos de vista de un sistema multiagente')
    d.cards('Cinco puntos de vista', [
        ('Organización', 'La arquitectura del SMA: grupos, roles, flujos de trabajo. Con AgentSpeak, '
                         'organizaciones Moise.'),
        ('Entorno', 'Recursos, aplicaciones y agentes: lo que origina percepción y acción. Con AgentSpeak, '
                    'artefactos CArtAgO.'),
        ('Tareas y objetivos', 'Cómo cambia el estado mental, cómo se alcanzan los objetivos.'),
        ('Agente', 'Capacidades y estado mental: entidades mentales AOP y BDI.'),
        ('Interacción', 'Agentes que interactúan, como elemento de primera clase, con su protocolo.'),
        ('GOPRR', 'Graph, Object, Property, Relationship, Role: con ellos se definen los metamodelos (nivel M2).'),
    ], cols=3, notes='INGENIAS parte de MESSAGE e integra la investigación en agentes con el Rational Unified '
                     'Process. Una entidad no es exclusiva de un metamodelo: puede aparecer en varios diagramas.')
    d.image('Metamodelado', 'old_idk_fig62.png', 'Parte del metamodelo de agente, definido con GOPRR', points=[
        'Niveles de MOF: cada nivel define la gramática del siguiente',
        'INGENIAS usa GOPRR, más sencillo que MOF',
        'El IADK implementa los metamodelos; el desarrollador crea los modelos'],
        notes='Un agente es una entidad autónoma que persigue objetivos, desempeña roles y usa tareas para '
              'cambiar su estado mental y el entorno.')

    d.section_slide('Un ejemplo completo: gestión de crisis', 'Un tóxico liberado en una ciudad: los ciudadanos '
                                                               'se coordinan para ayudarse')
    d.bullets('El problema', [
        'Demasiados afectados para una solución centralizada',
        'Los ciudadanos con capacidades médicas ayudan a los afectados cercanos',
        'Se avisa a los demás de los lugares contaminados',
        'Los servicios centrales conocen todos los lugares afectados',
        'Las comunicaciones deben ser eficientes',
    ], image='old_idk_fig66.png', caption='Casos de uso (diagrama MainUseCases)', text_w=5.6,
        notes='El ejemplo crisis de workspace tiene la especificación y el código escrito a mano; el resto se genera. '
              'Tres objetivos: coordinación, eficiencia de la red e información a los servicios centrales.')
    d.image('Roles y agentes', 'old_idk_fig67.png', points=[
        '**Coordinador**: uno por usuario, en su dispositivo móvil',
        '**Red**: intermediario de todas las comunicaciones',
        '**Información**: el mapa de la ciudad con los lugares afectados'],
        notes='Aislar las comunicaciones en el rol de red separa los problemas de la red del resto.')
    d.image('El protocolo Networker-coordinator', 'old_idk_fig68.png', points=[
        'El agente de red pregunta a todos los coordinadores',
        'Cada uno responde si puede ayudar',
        'Solo uno recibe la petición de acudir'],
        notes='Un único mensaje sirve para pedir ayuda y para avisar: los que pueden ayudar responden y los demás '
              'avisan a sus usuarios.')
    d.image('Ejecutar el ejemplo', 'old_idk_fig69.png', 'Cuatro ciudadanos: CoordA_1 acude a ayudar a CoordA_0',
            points=['En workspace/crisis/iaf: `./gradlew runSimpleProdStandAlone`',
                    'O en dos terminales: `runjadeSimple` y `runSimple`',
                    'Las pruebas: `./gradlew alljunit`'],
        notes='Antes, abrir workspace/crisis/spec/specification.xml con el perfil IAF y generar el código: el '
              'proyecto solo trae el código escrito a mano. Las '
              'pruebas GeneralTest y OnlyOneComesTest necesitan pulsar Need Help en un agente coordinador.')
    d.closing('Para seguir', [
        'Manual del IADK: doc/IADKmanual-1.0-es.pdf (Help > Tool manual)',
        'Guía del IAF y su presentación: agentes JADE generados desde la especificación',
        'Guía de AgentSpeak y su presentación: aplicaciones Jason/JaCaMo',
        'Presentación de los agentes de IA del editor',
        'Ejemplos de workspace para el IAF y JaCaMo: carpark, gamsfire, hospital, cinema y crisis',
    ], meta='IAg Development Kit (IADK) 1.0', notes='Recordar que cada distribución incluye los manuales en '
                                                     'inglés y en español.')
    return d


def iaf():
    d = Deck('IAF-presentacion', 'IADK 1.0 · INGENIAS Agent Framework', 'INGENIAS Agent Framework (IAF)')
    d.cover('Guía de desarrollo del IAF', 'INGENIAS Agent Framework',
            'Agentes JADE generados automáticamente desde la especificación INGENIAS',
            'old_iaf_fig07.png', META,
            notes='Basada en la guía de desarrollo del IAF (doc/IAFDevelopmentGuide-es.pdf). Se supone conocido el '
                  'editor del IADK (presentación del IADK).')
    d.agenda(['Qué es el IAF', 'Desarrollar con código generado', 'El proyecto', 'Estado mental',
              'Interacciones', 'Tareas y objetivos', 'Aplicaciones y percepción', 'Despliegues',
              'Depuración y pruebas'], notes='El orden sigue la guía: primero el enfoque, después cada elemento de '
                                             'la especificación y cómo se traduce.')

    d.section_slide('Qué es el IAF', 'Un framework para un desarrollo completamente dirigido por modelos')
    d.cards('El INGENIAS Agent Framework', [
        ('Dirigido por modelos', 'El esfuerzo va a la especificación; la implementación es en buena parte una '
                                 'transformación automática.'),
        ('Sobre JADE', 'Código Java nativo, con una arquitectura de agente propia; se pueden usar las '
                       'herramientas de JADE.'),
        ('Interacciones', 'Elementos de primera clase en la especificación y en el código: conversaciones con '
                          'tiempos de espera.'),
        ('Pruebas', 'La especificación declara las pruebas y la configuración del SMA a la que se aplican.'),
    ], notes='El sistema generado es casi completamente operativo: falta el código de los procesos concretos de '
             'las tareas y de las aplicaciones.')
    d.table('El perfil IAF', ['Módulo (menú)', 'Para qué sirve'], [
        ['Ingenias Agent Framework generator', 'Genera el código del proyecto'],
        ['IAFProjectCreator (Tools)', 'Crea un proyecto (vacío, Hello world, agente con interfaz, interacción)'],
        ['CodeUploader (Tools)', 'Sube el código de las tareas a sus componentes de código'],
        ['AppLinker (Tools)', 'Actualiza los métodos de las aplicaciones desde su código'],
        ['Code synchronizer (Tools)', 'Actualiza el modelo con todo el código del proyecto'],
        ['HTML Document generator', 'Documentación HTML de la especificación'],
    ], [4.6, 6.6], intro='Profiles > IAF muestra solo las entidades, relaciones y atributos que usa el IAF, y sus '
                         'módulos en el menú Modules.',
        notes='El agente de IA Asistente IAF habla siempre del IAF; el agente Claude sigue al perfil activo.')
    d.flow('El ciclo de vida de un agente', [
        ('Deliberar', 'Planifica las tareas que satisfacen objetivos perseguidos y tienen sus entradas; quita las '
                      'que las han perdido'),
        ('Ejecutar', 'Una tarea planificada cada vez, en orden de cola: nunca concurrentemente'),
        ('Repetir', 'La información nueva llega en cualquier momento y puede habilitar tareas nuevas'),
    ], note='No hay paso de percepción. Para abortar una tarea ya planificada, se quitan del estado mental las '
            'entidades que la activaron.',
        notes='Ejecutar las tareas de una en una permite detectar con seguridad los cambios del estado mental que '
              'afectan a las tareas planificadas.')

    d.section_slide('Desarrollar con código generado', 'La especificación es el núcleo; el código se completa y se '
                                                        'devuelve al modelo')
    d.cards('Tres carpetas de código', [
        ('gensrc', 'Código generado: se reescribe por completo en cada generación. Las tareas tienen una región '
                   'para su código.'),
        ('permsrc', 'Código generado una sola vez, que completa el desarrollador: las aplicaciones, por ejemplo.'),
        ('src', 'Código escrito a mano, con cualquier entorno de desarrollo Java.'),
    ], intro='Además, el código de las tareas se guarda en la especificación (componentes de código) y las '
             'plantillas de iaf/src/templates se pueden modificar.',
        notes='Distinguir bien las tres carpetas evita perder trabajo al regenerar.')
    d.steps('Un ciclo de desarrollo', [
        'Crear la carpeta del proyecto', 'Crear la especificación en spec', 'Comprobar las propiedades del proyecto',
        'Definir el SMA que resuelve el problema', 'Generar el código (y completar la especificación)',
        'Añadir código en src', 'Completar los ficheros de permsrc', 'Compilar y ejecutar', 'Probar',
        'Subir los cambios a la especificación y volver al paso 4',
    ], cols=2, notes='Es una pauta simplificada, no un proceso de desarrollo: la metodología INGENIAS define uno.')
    d.code('Editor o línea de órdenes', """# en la carpeta del proyecto
../../gradlew generate
../../gradlew generate -Pspecfile=spec/otra.xml""", items=[
        '**Editor**: lo recomendable al principio; rápido y con errores enlazados a la especificación',
        '**Línea de órdenes**: sin editor, integrable (integración continua); termina con error si la '
        'especificación lo tiene',
        'Proyecto e IADK en la misma posición relativa, o cambiar *JADE main project folder*',
    ], code_w=6.4, notes='Desde el editor cada generación no vuelve a cargar la especificación.')

    d.section_slide('El proyecto', 'Carpetas, propiedades y lo que necesita el IAF de la especificación')
    d.table('Un proyecto IAF', ['Carpeta o fichero', 'Contenido'], [
        ['spec', 'La especificación, spec/specification.xml'],
        ['gensrc / permsrc / src', 'Código regenerado / generado una vez / escrito a mano'],
        ['lib', 'Bibliotecas: modiaf.jar, jade.jar...'],
        ['config', 'Properties.prop, la configuración del SMA'],
        ['jade, logs', 'Ficheros de la plataforma JADE y logs del SMA'],
        ['build.gradle, gradlew', 'Tareas generate, compile, run, runjade, runProdStandAlone, alljunit...'],
    ], [3.6, 7.6], intro='Se crea con Modules > Tools > IAFProjectCreator, con `scripts/create-iaf-project '
                         '<carpeta>` o con `./gradlew create -PmainP=<carpeta>`; mejor dentro de workspace.',
        notes='Los proyectos antiguos basados en Ant tienen un build.xml con los mismos objetivos.')
    d.image('Las propiedades del generador', 'iaf_props.png', 'Project > Properties', points=[
        '**JADE main project folder**: la carpeta del proyecto',
        '**JADE generated output folder** (gensrc) y **generate only once folder** (permsrc)',
        '**Main source folder** (src)'],
        notes='Los creadores de proyectos escriben las propiedades correctas. El Code synchronizer tiene la '
              'propiedad removeMissing.')
    d.cards('Lo que define la especificación', [
        ('Interacciones', 'Cómo se coordinan los agentes, en unidades de transferencia de información.'),
        ('Tareas', 'La unidad básica de comportamiento: cambian el estado mental y usan aplicaciones.'),
        ('Agentes', 'Definidos por su percepción, sus tareas y sus medios de coordinación.'),
        ('Despliegues', 'Cómo se crean e inicializan los agentes del sistema final.'),
        ('Pruebas', 'Las unidades de prueba que debe superar el SMA.'),
        ('Errores y avisos', 'Con errores el código se escribe incompleto; los avisos dicen qué no se ha podido '
                             'traducir.'),
    ], cols=3, notes='La pestaña Logs enlaza cada error con su elemento de la especificación.')

    d.section_slide('Estado mental', 'Objetivos, conversaciones, tareas, hechos y eventos')
    d.bullets('Entidades mentales', [
        'El estado mental hace posible la ejecución de las tareas: **mantenlo limpio**',
        'Cada frame fact y evento que aparece en un diagrama genera una clase Java',
        'Los objetivos son **StateGoal**; las conversaciones, **RuntimeConversation**',
        'Los slots tienen Name, Type (nombres completamente cualificados) y Value',
        'Las conversaciones aíslan la información de cada comunicación',
    ], image='iaf_slot.png', caption='Edición de un slot de un frame fact', text_w=6.6,
        notes='Cada vez que cambia el estado mental, el agente revisa sus tareas planificadas.')
    d.code('Un frame fact generado', """package ingenias.jade.mental;

public class MultipleAnswer
        extends ingenias.editor.entities.RuntimeFact {
    java.lang.String testField;

    public MultipleAnswer() {
        super(ingenias.jade.MentalStateManager
              .generateMentalEntityID());
    }
    public void settestField(java.lang.String v) {
        testField = v;
    }
    public java.lang.String gettestField() {
        return testField;
    }
}""", items=[
        'Extiende RuntimeFact: id automático, toString, getType',
        'Métodos get y set de cada slot',
        'Paquete ingenias.jade.mental, importado en todas las tareas',
    ], notes='El estado mental se modifica con los métodos set y se lee con los get.')
    d.cards('Estado mental en ejecución', [
        ('Al empezar', 'Instancias vacías de las entidades del MentalState del agente, más las del despliegue con '
                       'sus valores.'),
        ('Limpieza', 'Las conversaciones terminadas o abortadas se eliminan a los 10 s; una tarea borra lo que no '
                     'usa ninguna otra.'),
        ('Concurrencia', 'Las tareas se ejecutan de una en una y sus entradas se comprueban justo antes de '
                         'ejecutarlas.'),
    ], notes='Si la vista del estado mental del depurador está abarrotada, probablemente algo va mal. El intervalo '
             'se configura con ingenias.jade.GarbageCollectionInterval.')

    d.section_slide('Interacciones', 'Definición, protocolo y conversaciones en ejecución')
    d.bullets('Definir una interacción', [
        'Un rol **iniciador** (IInitiates), solo uno',
        'Roles **colaboradores** (IColaborates) con cardinalidad 1 o `1..*`',
        'La entidad de interacción y, opcionalmente, un objetivo',
        'Un **protocolo GRASIA**: otro diagrama de interacción, elegido con *Select one model*',
    ], image='old_iaf_fig05.png', caption='Participant1 con cardinalidad 1, Participant2 con 1..*', text_w=5.2,
        notes='Con 1..* se incluyen por defecto todos los agentes que desempeñan el rol; la tarea que lanza la '
              'interacción puede elegirlos.')
    d.bullets('El protocolo', [
        'Unidades de interacción: un emisor entrega entidades mentales a un receptor',
        '**UIPrecedes** ordena las unidades en el tiempo',
        'Puede haber varias líneas: la primera que termina, termina la interacción',
        'Las tareas asociadas a UIInitiates y UIColaborates acceden a la información',
        'La transferencia es **automática** cuando el emisor tiene la información',
    ], image='old_iaf_fig07.png', caption='Un protocolo con tareas asociadas', text_w=5.2,
        notes='Con 1..* en los dos extremos, cada emisor envía a cada receptor: 3 emisores y 4 receptores son 12 '
              'mensajes. Las condiciones adicionales se definen con GRASIAMentalStatePattern.')
    d.code('Lanzar una conversación', """// componente de código de la tarea iniciadora
outputsdefaultConversation.addCollaborators("C_2");
outputsdefaultConversation.addCollaborators("C_3");
outputsdefaultConversation.addCollaborators("B_1");""", items=[
        'Una tarea crea la conversación con **GTCreates**',
        'Por defecto, las páginas amarillas de JADE eligen los participantes',
        'addCollaborators fija los colaboradores por su id local',
    ], code_w=7.4,
        notes='Si los agentes indicados no desempeñan los roles de la interacción, se lanza una excepción.')
    d.table('Estados de una conversación', ['Estado', 'Significado'], [
        ['INITIATED', 'Creada localmente: los colaboradores aún no la conocen'],
        ['RUNNING', 'En ejecución'],
        ['FINISHED', 'Terminada con éxito'],
        ['ABORTED', ['**TIMEOUT**: la información no llegó a tiempo', '**NO_AGENTS**: no hay agentes con los roles',
                     '**INTERNAL_FAILURE**: otro error']],
    ], [2.6, 8.6], after='getAbortCode devuelve el código. Los tiempos de espera se definen en milisegundos en los '
                         'extremos de cada unidad de interacción; sin valor, la espera es indefinida.',
        notes='Una tarea puede acceder a todas las conversaciones de un tipo (IAccesses, GTModifies) para decidir '
              'qué hacer con las abortadas.')

    d.section_slide('Tareas y objetivos', 'Entradas, salidas y el código de cada tarea')
    d.cards('Cuándo se ejecuta una tarea', [
        ('Objetivos de servicio', 'Nunca se destruyen ni se satisfacen: guían continuamente la selección de '
                                  'tareas.'),
        ('Dos condiciones', 'Existen sus entradas y el agente persigue un objetivo que la tarea satisface '
                            '(GTSatisfies).'),
        ('Para generarla', 'WFResponsable con un rol o agente, GTSatisfies y al menos una entrada; WFUses para '
                           'usar aplicaciones.'),
    ], notes='El orden de ejecución es arbitrario: depende del momento en que se planificaron las tareas.')
    d.table('Entradas y salidas', ['Relación', 'Efecto'], [
        ['WFConsumes', 'De la conversación vinculada o, si no, del estado mental; se borra al terminar'],
        ['Consumes', 'Solo del estado mental; se borra al terminar'],
        ['GTModifies', 'Se lee y se puede modificar; no se borra'],
        ['WFProduces', 'Salida en la conversación vinculada o en el estado mental'],
        ['GTCreates', 'Salida en el estado mental; la única forma de crear conversaciones'],
    ], [2.6, 8.6], after='Cardinalidad de las entradas: 1 (al menos una), `1..*` (todas, al menos una) y `0..*` '
                         '(todas, ninguna obligatoria). Un frame fact Agent_data da el id del agente.',
        notes='Una tarea solo con GTModifies se planifica una y otra vez: conviene al menos un Consumes o '
              'WFConsumes.')
    d.code('El código generado de una tarea', """public void execute() throws TaskException {
  Collection<MultipleAnswer> eiMultipleAnswer =
      new Vector(getAllInputsOfType("MultipleAnswer"));
  TimeOut_generatorApp eaTimeOut_generator =
      (TimeOut_generatorApp) getApplication("TimeOut_generator");
  TaskOutput outputsdefault =
      findOutputAlternative("default", getOutputs());
  SingleQuestion outputsdefaultSingleQuestion = ...
  //#start_node:INGENIASCodeComponent0 <--- DO NOT REMOVE THIS
  // HERE YOUR CODE GOES
  //#end_node:INGENIASCodeComponent0 <--- DO NOT REMOVE THIS
}""", items=[
        'Las entradas, las aplicaciones y las salidas ya están en variables; las salidas se crean y se insertan '
        'solas, y la tarea las inicializa',
        '`outputsdefault.removeEntity(...)` cancela una salida',
    ], below=True, notes='Las variables de páginas amarillas solo están en las tareas que inician interacciones.')
    d.flow('Guardar el código en la especificación', [
        ('CodeUploader', 'La región de cada clase de tarea de gensrc pasa a su componente de código'),
        ('AppLinker', 'Los métodos públicos de <App>AppImp.java pasan a la aplicación del modelo'),
        ('Code synchronizer', 'Además, los slots de los hechos y las entradas y salidas de las tareas; crea lo que '
                              'solo existe en el código'),
    ], note='Desde la línea de órdenes, en editor: `java -cp "ext/modcodesync.jar:lib/ingeniaseditor.jar:lib/*" '
            'ingenias.module.codesync.CodeSynchronizer <spec.xml> [--save]`',
        notes='Lo que una tarea lee con getFirstInputOfType o getAllInputsOfType se le conecta con WFConsumes. Lo '
              'que falta en el código solo se borra del modelo con removeMissing=yes.')

    d.section_slide('Aplicaciones y percepción', 'El software que no son agentes y cómo informa a los agentes')
    d.bullets('Aplicaciones', [
        'Envoltorios del software que no son agentes: **externas** o **internas**',
        'Un INGENIASComponent la realiza (UMLRealizes) con un FileSpecPatternMapping',
        '**Singleton** (compartida) o **instancias múltiples** (una por agente)',
        ('Tres ficheros en permsrc', ['<App>App.java y <App>AppImp.java: una vez',
                                      '<App>AppInit.java: en cada generación']),
        'Paquetes "system init" y "system shutdown" para inicializar y terminar',
    ], image='old_iaf_fig18.png', caption='Asociación de una aplicación a un agente', text_w=6.2,
        notes='Un singleton usado por varios agentes no debería producir eventos: no se sabe quién es su '
              'propietario.')
    d.code('Percepción', """SensorInformationUpdated nevent =
    new SensorInformationUpdated();
try {
    this.getOwner().getMSM().addMentalEntity(nevent);
} catch (InvalidEntity e) {
    e.printStackTrace();
}""", items=[
        'Relación **EPerceivesNotification** del agente con la aplicación',
        'El evento es un **ApplicationEventSlots**',
        'La aplicación crea el evento y lo inserta en el estado mental de su propietario',
    ], code_w=7.3,
        notes='Hay que usar siempre el constructor vacío de la entidad mental: elige un id sin conflictos. En '
              'ejecución, la vista de aplicaciones del depurador simula los eventos.')

    d.section_slide('Despliegues', 'Cuántos agentes se lanzan y con qué estado inicial')
    d.bullets('Configuraciones de despliegue', [
        '**DeploymentPackage**: cada uno se convierte en tareas de la construcción',
        '**DeploymentUnitByType**: tipo de agente y número de instancias',
        '**DeploymentUnitByTypeEnumInitMS**: además, entidades mentales iniciales con valores',
        'Parámetros **port** (60000) y **memory** (128m)',
    ], image='old_iaf_fig27.png', caption='Un diagrama de despliegue', text_w=5.6,
        notes='Por defecto el agente se crea con instancias vacías de las entidades de su MentalState; '
              'EnumInitMS permite dar valores a sus slots.')
    d.table('Tareas Gradle de un despliegue <nodo>', ['Tarea', 'Para qué sirve'], [
        ['run<nodo>', 'Los agentes contra una plataforma JADE en marcha, con el depurador del IAF'],
        ['run<nodo>ProdStandAlone', 'JADE y agentes en un solo proceso, sin interfaz (producción)'],
        ['runjade<nodo>', 'La plataforma JADE con el puerto del despliegue'],
        ['runfederatedjade<nodo>', 'Una plataforma JADE federada'],
        ['debug<nodo>', 'Con el depurador de Java (JDWP, puerto 60005)'],
    ], [4.0, 7.2], after='Sin nombre de despliegue (run, runjade...) se lanza la configuración por defecto; '
                         'junit<TestingPackage> y alljunit ejecutan las pruebas.',
        notes='Cada generación reescribe el build.gradle con las tareas de los despliegues.')

    d.section_slide('Depuración y pruebas', 'El depurador del IAF, la configuración y las pruebas JUnit')
    d.image('El depurador del IAF', 'old_iaf_fig34.png', 'Vista de interacciones: los estados actuales en rojo',
            points=['Vistas de interacciones, logs, aplicaciones, estado mental y tareas',
                    '**Paso a paso**: el usuario elige la tarea que se ejecuta',
                    'Puntos de ruptura en las tareas'],
            notes='Arranca con run o run<nodo>. Los identificadores de los logs son los de la especificación con '
                  'los espacios cambiados por guiones bajos.')
    d.code('Configuración y trazas', """# config/Properties.prop
ingenias.jade.LogFileOn=true
ingenias.jade.GUIOn=true
ingenias.jade.GarbageCollectionInterval=10

// en una tarea: el origen de un hecho
DebugUtils.printStackTrace(eiDemoFact);""", items=[
        '**LogFileOn**: logs en ficheros (pueden crecer mucho)',
        '**GUIOn**: el depurador, más lento y con más memoria',
        '**GarbageCollectionInterval**: segundos entre revisiones',
    ], notes='Conviene una configuración para desarrollo y otra para producción.')
    d.code('Pruebas', """MentalStateManager msm =
    MSMRepository.getInstance().waitFor("CoordA_0");
TestUtils.snapShot(msm, "initial");
MainInteractionManager.goAutomatic();
TestUtils.doNothing(5000);
assertTrue("Only one comes",
    msm.getMentalEntityByType("NRespFF").size() == 1);

../../gradlew alljunit""", items=[
        'Pruebas de caja negra con JUnit 4 sobre los estados mentales',
        'Se declaran en la especificación: componente y paquete de pruebas',
        'Instantáneas y comparaciones con TestUtils',
    ], notes='Las pruebas desactivan el depurador gráfico por defecto. El ejemplo crisis tiene las pruebas '
             'GeneralTest y OnlyOneComesTest.')
    d.table('Problemas frecuentes', ['Problema', 'Qué comprobar'], [
        ['El generador no escribe nada', 'JADE main project folder apunta a otra carpeta'],
        ['La tarea no se ejecuta', 'Faltan sus entradas en el estado mental; el modo paso a paso ayuda'],
        ['La interacción no avanza', 'Aún no existen las entidades que hay que enviar'],
        ['Necesito métodos en la tarea', 'Una aplicación con WFUses, o métodos estáticos en src'],
        ['El estado mental se llena', 'Ninguna tarea consume lo que se añade'],
        ['Mis cambios desaparecen', 'CodeUploader o Code synchronizer antes de generar, y guardar'],
    ], [4.4, 6.8], notes='La guía tiene la lista completa en su último capítulo.')
    d.closing('Para seguir', [
        'Guía de desarrollo del IAF: doc/IAFDevelopmentGuide-es.pdf',
        'Ejemplos: workspace/crisis (gestión de crisis) y workspace/cinema',
        'Plantillas del generador: iaf/src/templates',
        'Agentes de IA: el Asistente IAF responde sobre la especificación y el código del proyecto',
    ], meta='IAg Development Kit (IADK) 1.0', notes='')
    return d


def agentspeak():
    d = Deck('AgentSpeak-presentacion', 'IADK 1.0 · Perfil AgentSpeak (Jason/JaCaMo)',
             'Perfil AgentSpeak (Jason/JaCaMo)')
    d.cover('Guía de desarrollo del perfil AgentSpeak', 'Perfil AgentSpeak',
            'De los modelos INGENIAS a aplicaciones Jason/JaCaMo: agentes, artefactos y organizaciones',
            'as_main.png', META,
            notes='Basada en la guía de AgentSpeak (doc/AgentSpeakDevelopmentGuide-es.pdf). Se supone conocido '
                  'el editor del IADK y los fundamentos de Jason, CArtAgO y Moise.')
    d.agenda(['JaCaMo y el perfil AgentSpeak', 'Primeros pasos', 'El ejemplo paso a paso', 'Agentes y planes',
              'Reglas y objetivos', 'Entorno: CArtAgO', 'Organización: Moise', 'Despliegues y sincronización'],
             notes='Un ejemplo guía toda la presentación: el proyecto Hello world del creador convertido en un '
                   'agente que cuenta con un artefacto dentro de una organización.')

    d.section_slide('JaCaMo y el perfil AgentSpeak', 'Tres dimensiones de un SMA modeladas con diagramas INGENIAS')
    d.cards('JaCaMo', [
        ('Jason: los agentes', 'Agentes BDI en AgentSpeak con creencias, objetivos y planes: '
                               '`+!objetivo : contexto <- cuerpo.`'),
        ('CArtAgO: el entorno', 'Artefactos en workspaces: operaciones para los agentes y propiedades observables '
                                'que perciben como creencias.'),
        ('Moise: la organización', 'Grupos y roles, esquemas y misiones, y normas que obligan o permiten '
                                   'comprometerse con misiones.'),
    ], intro='El generador Jason/JaCaMo AgentSpeak produce un proyecto JaCaMo 1.3 estándar, que se ejecuta con '
             '`./gradlew run`.', notes='Gradle descarga JaCaMo la primera vez.')
    d.bullets('El perfil AgentSpeak', [
        'Profiles > AgentSpeak',
        'Paletas y relaciones: solo las que usa el generador',
        'Diálogos: solo los atributos que usa (los demás se conservan)',
        'Árbol de entidades organizado por la organización',
        ('Módulos', ['Generador y creador de proyectos JaCaMo',
                     'CodeUploader, AppLinker y Code synchronizer (AgentSpeak)']),
    ], image='as_modules_tools.png', caption='Las herramientas del perfil (Modules > Tools)', text_w=5.6,
        notes='Las relaciones que el perfil no usa siguen en el modelo; el perfil Full INGENIAS las vuelve a '
              'mostrar.')
    d.table('De INGENIAS a JaCaMo', ['Elemento del modelo', 'En JaCaMo'], [
        ['Agent', 'Agente Jason: src/agt/<agente>.asl y su entrada en el .jcm'],
        ['MentalState con FrameFacts y Goals', 'Creencias iniciales `count(5).` y objetivos iniciales `!start.`'],
        ['FrameFact con código (CDUsesCode)', 'Regla sobre las creencias: `enough :- count(C) & C >= 3.`'],
        ['Plan (WFResponsable, GTSatisfies)', 'Reglas para el objetivo, con el código de su componente'],
        ['Task de un Plan', 'Una regla del plan, refinada por sus relaciones'],
        ['Workspace, EnvironmentApplication', 'Workspace y artefacto CArtAgO (src/env/tools)'],
        ['InternalApplication', 'Biblioteca de acciones internas (src/agt/<biblioteca>)'],
        ['Organization, Group, Role, Scheme, Mission', 'Organización Moise src/org/<organización>.xml'],
        ['InteractionUnit, UMLSendsMessage', 'Un mensaje: la regla +!unidad con el .send del emisor'],
        ['DeploymentPackage', 'Instancias de los agentes en el .jcm'],
    ], [4.8, 6.4], notes='Es el mapa de toda la presentación: cada sección detalla una fila.')

    d.section_slide('Primeros pasos', 'Crear un proyecto JaCaMo, generarlo y ejecutarlo')
    d.steps('Crear un proyecto', [
        'Arranca el editor y elige Profiles > AgentSpeak',
        'Modules > Tools > JaCaMo project creator',
        'Carpeta y punto de partida: *Hello world*, *Hello world with Python*, *Interaction protocol* o '
        '*Empty specification*',
        '*Create*: escribe la especificación, genera el código y la abre',
    ], image='as_creator.png', caption='El creador de proyectos JaCaMo',
        notes='La carpeta no debe contener ya una especificación.')
    d.code('Estructura del proyecto', """myjacamo/
  spec/specification.xml          el modelo
  myjacamo.jcm                    se reescribe
  src/agt/<agente>.asl            se reescribe
  src/env/tools/<Artefacto>.java  una vez
  src/agt/<biblioteca>/<acc>.java una vez
  src/org/<organización>.xml      se reescribe
  src/python/                     módulos Python
  build.gradle, gradlew ...       una vez""", items=[
        'Lo que se **reescribe** no se edita a mano, salvo las regiones de los componentes de código de los .asl',
        'Lo que se escribe **una vez** es del desarrollador',
    ], code_w=7.5, notes='La pestaña Logs avisa cuando el generador no sustituye un fichero que ya existe.')
    d.code('Generar y ejecutar', """# Modules > Code Generator >
#   Jason/JaCaMo AgentSpeak generator > Generate

cd myjacamo
./gradlew run        (Windows: gradlew.bat run)""", items=[
        'Logs: ficheros escritos y errores con enlaces',
        'Inspector de la mente: http://127.0.0.1:3272',
        'También inspectores de CArtAgO y de Moise',
        'Ctrl+C detiene la aplicación',
    ], code_w=6.8, notes='El código también se genera desde la línea de órdenes con ingenias.codeproc.'
                          'AgentSpeakGenerator.')
    d.code('El ejemplo de la guía', """[Moise] OrgBoard counting_org created.
[Cartago] artifact counter: tools.Counter() at env created.
[greeter] focus on counter: done
[greeter] Hello world!
[greeter] I am obliged to commit to m_count on count_sch...
[greeter] The counter is now 1
[greeter] The counter is now 2
[greeter] The counter is now 3
[greeter] Target reached""", items=[
        'El agente **greeter** saluda y usa el artefacto **counter**; su objetivo **reach_target** se alcanza '
        'contando hasta 3',
        'Organización **counting_org**: una norma le obliga a comprometerse con la misión m_count',
    ], below=True, notes='Es el resultado que se construye paso a paso en la sección siguiente.')

    d.section_slide('El ejemplo paso a paso', 'Del proyecto Hello world a un agente con objetivo, artefacto y '
                                              'organización')
    d.steps('Pasos 1 a 3: objetivo, plan y reglas', [
        ('Crear y ejecutar', 'el proyecto *Hello world*: imprime "Hello world!" y "The counter is now 1"'),
        ('Agent Model', 'Goal reach_target y Plan counting; WFResponsable (agente-plan) y GTSatisfies '
                        '(plan-objetivo)'),
        ('Tasks and Goals Model', 'Tasks step y stop en el plan (WFContainsTask); step añade enough '
                                  '(WFProduces), crea reach_target (GTCreates) y usa inc de Counter (WFUses); '
                                  'stop satisface reach_target (GTSatisfies)'),
    ], image='as_diag_agent.png', caption='Agent Model del ejemplo', text_w=6.6,
        notes='Recordar las operaciones básicas del editor: insertar con la paleta, doble clic para editar, '
              'arrastrar para relacionar, Add to current graph para reutilizar.')
    d.code('Pasos 4 y 5: código y condición', """inc;
?count(N);
.print("The counter is now ", N);
if (N >= 3) { +enough };
!reach_target""", items=[
        '**Paso 4.** Un AslCodeComponent step_code unido a step con CDUsesCode; su Code es el cuerpo de la regla. '
        'stop_code, de stop: `.print("Target reached")`',
        '**Paso 5.** En las SatisfactionBeliefs de la GTSatisfies de stop, marca enough: stop satisface el '
        'objetivo solo cuando el agente cree enough',
    ], code_w=6.6, label='Código de la tarea step',
        notes='El generador completa el cuerpo con el disparador +!reach_target, el contexto y la etiqueta @step. '
              'La regla de stop, con su condición enough, va antes que la de step: el agente cuenta mientras no '
              'cree enough y para cuando lo cree.')
    d.steps('Pasos 6 a 9: entorno, organización y ciclo', [
        ('Environment Model', 'Workspace env con Counter (EContainsArtifact)'),
        ('Organization Model', 'counting_org, grupo team, rol counter_role, esquema count_sch, misión m_count; '
                               'norma WFParticipates (obligation); Greeter desempeña el rol (WFPlays)'),
        ('Generar y ejecutar', 'el agente se compromete con su misión y cuenta hasta 3'),
        ('Cambiar y subir', '`N >= 5` en greeter.asl; Code synchronizer (AgentSpeak), *Apply selected* y guardar'),
    ], image='as_diag_org.png', caption='Organization Model del ejemplo', start=6, text_w=6.6,
        notes='El paso 9 muestra el ciclo de ida y vuelta: el cambio hecho en el código pasa al modelo y la '
              'siguiente generación lo conserva.')

    d.section_slide('Agentes y planes', 'Creencias, objetivos iniciales y planes de cada agente')
    d.code('Agentes y estado mental', """agent greeter : greeter.asl {
    roles: counter_role in counting_org.team
    join: env
    focus: env.counter
}""", items=[
        'Cada Agent es un agente Jason; los nombres pasan a átomos (Greeter → greeter)',
        'Un **FrameFact** es una creencia: `count(5).` (da valor a todos sus slots)',
        'Un **Goal** del MentalState o perseguido (GTPursues) es un objetivo inicial',
        'Los roles (WFPlays) aportan su estado mental y objetivos',
    ], label='Entrada del agente en el .jcm', code_w=6.4,
        notes='Sin despliegues, el .jcm arranca un agente de cada tipo, que se une a los workspaces que usa y hace '
              'focus en los artefactos que percibe.')
    d.bullets('Planes y componentes de código', [
        'Un Plan que satisface un Goal es un conjunto de **reglas** para ese objetivo',
        'Una regla por tarea, y después la del código del plan',
        'En el .asl de **cada agente responsable** del plan (o que desempeña un rol responsable)',
        'Un **AslCodeComponent** (CDUsesCode) tiene reglas completas o solo el cuerpo',
        'Con solo el cuerpo, el generador añade disparador, contexto y etiqueta',
    ], image='as_diag_code.png', caption='El código del plan greet y de las tareas step y stop',
        notes='Un plan que no satisface ningún objetivo ni consume eventos es una intención inicial. Language debe '
              'ser AgentSpeak.')
    d.code('El programa del agente', """!start.

//#start_node:stop <--- DO NOT REMOVE THIS
@stop
+!reach_target : enough <-
    .print("Target reached").
//#end_node:stop <--- DO NOT REMOVE THIS

//#start_node:step <--- DO NOT REMOVE THIS
@step
+!reach_target : true <-
    inc; ?count(N);
    .print("The counter is now ", N);
    if (N >= 3) { +enough };
    !reach_target.
//#end_node:step <--- DO NOT REMOVE THIS""", items=[
        '`//#start_node` ... `//#end_node`: se editan y se suben al modelo',
        'Si solo cambia el cuerpo, se sube solo el cuerpo',
        'Fuera de las marcas, se pierde al generar',
    ], code_w=8.0, notes='El .asl tiene una sección por cada tipo de elemento del modelo, con comentarios que '
                         'dicen de dónde sale.')

    d.section_slide('Reglas y objetivos', 'Las tareas de un plan, sus condiciones y las acciones')
    d.table('Las relaciones de una tarea', ['Relación de la Task', 'En la regla'], [
        ['GTSatisfies Goal', 'Su objetivo; sus SatisfactionBeliefs, la condición (contexto)'],
        ['GTCreates Goal', 'Un objetivo que crea: `!objetivo`'],
        ['WFProduces / GTCreates FrameFact', 'Una creencia que añade: `+b`'],
        ['WFConsumes FrameFact', 'Una creencia que elimina: `-b` (con WFProduces, la actualiza)'],
        ['WFConsumes ApplicationEventSlots', 'La percepción o señal que la dispara: `+tick(N) : true <- ...`'],
        ['GTCreates / WFCancels Conversation', 'Mensajes que inicia o cancela'],
        ['WFDecomposes Task', 'Una subtarea: `!subtarea`'],
        ['WFUses con entorno u organización', 'Acciones: operaciones, adoptRole, commitMission...'],
    ], [4.6, 6.6], notes='Cada Task es una regla para el objetivo de su plan, o para el objetivo que satisface la '
                         'propia tarea. Entre una tarea y un FrameFact solo hay WFProduces y WFConsumes; entre una '
                         'tarea y un Goal, GTSatisfies y GTCreates. Sin código, el cuerpo sale del modelo; con '
                         'código, el generador avisa de lo que falta.')
    d.code('La condición de una tarea', """@stop
+!reach_target : enough <-
    .print("Target reached").

@step
+!reach_target : true <-
    inc; ...""", items=[
        'Las **SatisfactionBeliefs** de la GTSatisfies de una tarea: su **condición**, el contexto de su regla',
        'Jason ejecuta la primera regla cuyo contexto se cumple: primero las que tienen condición',
        'Un **plan** satisface sus objetivos **sin condiciones**',
        'Aviso si una regla nunca se ejecuta',
    ], code_w=6.6,
        notes='El diálogo lista las creencias del agente: las de su estado mental y roles, las propiedades '
              'observables que percibe y las que crean o consultan sus reglas. La GTSatisfies de un plan no ofrece '
              'SatisfactionBeliefs; las de una versión anterior se ignoran con un aviso.')
    d.table('Acciones de entorno y de organización', ['Relación de la Task', 'Acciones de la regla'], [
        ['GTCreates Workspace', '`createWorkspace`, `joinWorkspace`, makeArtifact y focus'],
        ['WFUses EnvironmentApplication', 'Las operaciones marcadas: `inc`; el agente hace focus (EPerceives)'],
        ['WFUses InternalApplication', '`util.show(X)`'],
        ['WFUses Role / Mission', '`adoptRole(worker)[...]` / `commitMission(m)[...]`'],
        ['WFCancels Role / Mission', 'leaveRole / leaveMission'],
        ['GTDestroys OrganizationGroup', '`destroy[artifact_name(team), wsp(shop)]`'],
    ], [4.4, 6.8], after='Sin componente de código, el generador escribe las acciones en el cuerpo (tras un TODO); '
                         'con código, avisa de las que el código no hace.',
        notes='Moise comprueba sus normas: no se puede abandonar una misión cuyos objetivos no se han alcanzado.')

    d.section_slide('Entorno: CArtAgO', 'Artefactos, percepciones, señales y acciones internas')
    d.bullets('El Environment Model', [
        '**Workspace**: un workspace CArtAgO (por defecto, env)',
        '**EnvironmentApplication**: un artefacto; sus Methods son operaciones',
        '**FrameFact** con EHasObservableProperty: propiedad observable',
        '**EPerceives**: focus del agente, operaciones que usa y eventos que disparan sus reglas',
        '**InternalApplication**: biblioteca de acciones internas',
    ], image='as_diag_env.png', caption='El artefacto counter, su propiedad count y su workspace env',
        notes='Un Result distinto de void en un Method es un parámetro de salida (OpFeedbackParam).')
    d.code('La clase del artefacto', """package tools;
import cartago.*;

public class Counter extends Artifact {
    void init() {
        defineObsProperty("count", 0);
    }

    @OPERATION
    void inc() {
        ObsProperty count = getObsProperty("count");
        count.updateValue(count.intValue() + 1);
    }
}""", items=[
        'Se genera **una vez**: el desarrollador escribe las operaciones',
        'Las propiedades observables son creencias del agente: `count(N)`',
        'Las operaciones nuevas del código pasan al modelo con el **AppLinker (AgentSpeak)**',
    ], code_w=7.2,
        notes='El esqueleto lista también las señales que debe emitir el artefacto.')
    d.table('Percepciones y señales', ['Relación del agente', 'Sus Events son', 'Regla que disparan'], [
        ['EPerceivesPolling', 'Percepciones de propiedades observables (count_changed)', '`+count(Valor)`'],
        ['EPerceivesNotification', 'Señales que el artefacto emite con `signal("tick", n)`', '`+tick(N)`'],
        ['EPerceives', 'Percepciones (con el nombre de una propiedad) y señales (los demás)', 'Ambas'],
    ], [3.4, 5.4, 2.6], intro='Un ApplicationEventSlots es el disparador de reglas; la tarea que lo consume '
                              '(WFConsumes) se dispara con él: `@onTick +tick(N) : true <- cuerpo.`',
        after='El .asl lista las percepciones y señales del agente y la tarea que atiende cada una.',
        notes='El generador avisa de las señales que no atiende ninguna tarea y de las que el código del artefacto '
              'nunca emite.')
    d.code('Artefactos y acciones internas en Python', """src/python/<módulo>.py           una función por operación
src/env/tools/<Artefacto>.java   pasarela al módulo
src/agt/<biblioteca>/<op>.java   acción interna como llamada

jacamo_api.update("count", n)    # propiedad observable
jacamo_api.signal("tick", n)     # señal""", items=[
        'Un INGENIASComponent con Language Python realiza (UMLRealizes) la aplicación; cada artefacto ejecuta su '
        'propio proceso Python',
        'El ejemplo *Hello world with Python* del creador de proyectos JaCaMo',
    ], below=True, notes='Hace falta Python 3 (o la variable JACAMO_PYTHON). El AppLinker lee también los módulos '
                         'Python.')

    d.section_slide('Organización: Moise', 'Especificación estructural, funcional y normativa')
    d.bullets('El Organization Model', [
        ('Estructural', ['Organization con sus grupos (OHasGroup)', 'Roles de cada grupo con cardinalidad '
                                                                    '(OHasMember)']),
        ('Funcional', ['Scheme (OHasWF), Missions (WFDecomposesWF)', 'Objetivos (GTSatisfies), con MinAgents']),
        ('Normativa', ['WFParticipates : Role → Mission', 'Obligación o permiso']),
        'Cada Organization genera src/org/<organización>.xml',
    ], image='as_diag_org.png', caption='Organization Model del ejemplo', text_w=5.8,
        notes='Los agentes desempeñan sus roles (WFPlays) en los grupos que los tienen. Si sus roles tienen normas, '
              'su programa incluye org-obedient.asl.')
    d.code('La organización generada', """<group-specification id="team" min="1" max="1">
  <roles><role id="counter_role" min="1" max="1"/></roles>
</group-specification>
<scheme id="count_sch">
  <goal id="reach_target"/>
  <mission id="m_count" min="1" max="1">
    <goal id="reach_target"/> </mission>
</scheme>
<norm id="n1" type="obligation" role="counter_role"
      mission="m_count"/>

organisation counting_org : counting_org.xml {
    group counting_org_group : counting_org {
        group team : team { responsible-for: count_sch }
    }
    scheme count_sch : count_sch
}""", items=[
        'La especificación Moise y su bloque del .jcm',
        'El generador avisa de lo que Moise no admite',
    ], code_w=8.3,
        notes='Por ejemplo: un esquema sin objetivos, una norma sobre un esquema u objetivos que no forman un único '
              'árbol.')

    d.section_slide('Mensajes entre agentes', 'El Interaction Model con las performativas de Jason')
    d.image('Un protocolo: comprador y vendedores', 'as_diag_protocol.png',
            'Ejemplo Interaction protocol del creador (diagrama Purchase protocol)', points=[
        'Cada InteractionUnit es un mensaje: UIInitiates lo envía, UIColaborates lo recibe',
        'UIExecutes: la tarea que lo envía (!unidad) y la que se dispara al llegar',
        'A un rol: a todos los agentes que lo desempeñan (play/3 de su grupo)',
        'offer, después del askOne, es la respuesta que envía Jason',
    ], notes='bob pregunta el precio a los vendedores, les enseña a envolver un regalo con tellHow y les hace el '
             'pedido con achieve. El SpeechAct solo ofrece las performativas de Jason con este perfil; con IAF e '
             'INGENIAS, las de FIPA-ACL, y un valor de otro perfil se muestra con su equivalente.')
    d.table('Performativas de Jason', ['Performativa', 'Emisor: regla +!unidad', 'Receptor: su tarea'], [
        ['tell / untell', '`.send(R, tell, price(V))` por cada creencia', '`+price(V)[source(Sender)]` / `-price(V)`'],
        ['achieve / unachieve', '`.send(R, achieve, deliver)`', '`+!deliver[source(Sender)]` / la abandona'],
        ['askOne / askAll', '`.send(R, askOne, price(_))`', '`+?price(V)`: la regla que responde'],
        ['tellHow / untellHow', '`.plan_label(P, wrap_gift)` y `.send(R, tellHow, P)`', 'Añade / quita las reglas'],
        ['askHow', '`.send(R, askHow, "+!wrap")`', 'Jason responde con sus reglas'],
    ], [3.2, 5.0, 4.0], after='PlanLabel: la tarea o plan cuyas reglas envía tellHow o quita untellHow, elegida en una '
                             'lista de las tareas del modelo',
        notes='Las reglas de los mensajes van entre //#start_generated y //#end_generated: se reescriben y no se '
              'suben al modelo. El generador avisa de unidades sin emisor o receptor, de un tellHow sin PlanLabel '
              'o de un achieve de un objetivo sin reglas en el receptor.')

    d.section_slide('Despliegues y sincronización', 'Instancias de los agentes y el modelo al día con el código')
    d.code('Despliegues', """agent greeter : greeter.asl {
    instances: 2
    beliefs: target(5)
    roles: counter_role in counting_org.team
    join: env
    focus: env.counter
}""", items=[
        '**DeploymentUnitByType**: con el estado inicial de su tipo',
        '**DeploymentUnitByTypeEnumInitMS**: creencias de su InitialState',
        '**DeploymentUnitByTypeMSEntity**: las de un MentalState',
        'Los tipos no desplegados no se arrancan',
    ], code_w=6.6,
        notes='Dos greeters que desempeñan counter_role necesitan que la cardinalidad del rol en el grupo lo '
              'admita (1..2); si no, Moise rechaza el segundo.')
    d.image('Sincronizar el modelo y el código', 'as_sync.png',
            'El Code synchronizer (AgentSpeak) tras cambiar el código de la tarea step', points=[
                'Generar y ejecutar',
                'Cambiar reglas entre sus marcas y operaciones de los artefactos',
                'Code synchronizer (AgentSpeak) y *Apply selected*',
                'Guardar y volver a generar'],
            notes='CodeUploader sube las reglas; AppLinker los artefactos y las acciones internas; Code synchronizer '
                  'ambas cosas. Una especificación de una versión anterior del perfil se convierte al cargarla.')
    d.table('Reglas nuevas de un plan: tareas nuevas', ['Regla añadida al bloque', 'Task del plan (WFContainsTask)'], [
        ['`@finish +!reach_target <- ...`', 'GTSatisfies a reach_target (un Goal nuevo si no existe); '
                                                 'el cuerpo, en finish_code'],
        ['`+!g : enough & count(0) <- ...`', 'Lo mismo; las creencias del contexto, sus SatisfactionBeliefs'],
        ['`+tick(N) <- ...`', 'WFConsumes del evento de esa señal o percepción'],
        ['Otro contexto, `+!g(X)`, `-!g`...', 'La regla completa es su código'],
    ], [4.6, 6.6], after='En un diagrama de tareas del plan («Tasks from code» si no hay), junto a él; el nombre, '
                         'el de la etiqueta o el del plan y el objetivo',
        notes='Una regla de otro bloque que no es de ese elemento (otra etiqueta, o sin etiqueta y con otro '
              'disparador o contexto) es una tarea nueva. Si repite el disparador y la condición de otra regla '
              'del plan, un aviso dice que Jason solo ejecuta la primera.')
    d.table('Problemas frecuentes', ['Problema', 'Qué comprobar'], [
        ['`./gradlew run` falla la primera vez', 'Internet para descargar Gradle y JaCaMo (o el proxy)'],
        ['El agente no hace nada', 'Sus objetivos iniciales (sección "Initial goals" del .asl)'],
        ['No hay plan aplicable', 'Las GTSatisfies de los planes y tareas, o el contexto de sus reglas'],
        ['Una tarea no se ejecuta nunca', 'Su condición, o una regla sin condición antes (pestaña Logs)'],
        ['No se encuentra una operación', 'Falta la EPerceives del agente al artefacto'],
        ['Mis reglas han desaparecido', 'Estaban fuera de las marcas, o no se subieron antes de generar'],
    ], [4.6, 6.6], notes='La pestaña Logs dice por qué un elemento del modelo no se genera y cómo modelarlo.')
    d.closing('Para seguir', [
        'Guía de AgentSpeak: doc/AgentSpeakDevelopmentGuide-es.pdf',
        'JaCaMo: https://jacamo-lang.github.io',
        'Ejemplos del creador de proyectos JaCaMo: Hello world y Hello world with Python',
        'Agentes de IA: el Asistente JaCaMo responde sobre el modelo, los .asl y los artefactos',
    ], meta='IAg Development Kit (IADK) 1.0', notes='')
    return d


def ai():
    d = Deck('AgentesIA-presentacion', 'IADK 1.0 · Agentes de IA en el editor', 'Agentes de IA en el editor del IADK')
    d.cover('Capítulo de agentes de IA de los manuales', 'Agentes de IA en el editor',
            'Claude Code, Codex, Gemini, Ollama y las APIs de Anthropic y OpenAI, con la especificación como '
            'contexto', 'idk_ai_tab.png', META,
            notes='Basada en el capítulo de agentes de IA, común a los tres manuales.')
    d.image('Una pestaña por agente', 'idk_ai_tab.png', points=[
        'Junto a Logs, Module Output y Search',
        'Contexto: el perfil activo o uno fijo',
        'Opcional: la especificación abierta y las carpetas del proyecto'],
        notes='Ayudan a completar descripciones, comprobar la coherencia del modelo, escribir o revisar código y '
              'explicar conceptos de INGENIAS, IAF, JADE, Jason, CArtAgO, Moise o JaCaMo.')
    d.steps('Usar la pestaña de un agente', [
        ('Enviar', 'escribe la petición y pulsa Intro o *Enviar*; la respuesta aparece a medida que se genera'),
        ('Detener y Limpiar', 'interrumpen la respuesta o empiezan una conversación nueva'),
        ('Configurar...', 'abre el gestor de agentes'),
        ('Línea de estado', 'el programa o servicio que usa, y si no lo encuentra o falta la clave'),
        ('Contexto', 'se envía la especificación **guardada**: guarda antes de preguntar'),
    ], notes='Claude Code solo vuelve a enviar la especificación cuando cambia. Los agentes que pueden leer '
             'ficheros abren también el código del proyecto.')
    d.table('Los agentes de una instalación', ['Agente', 'Contexto', 'Distribuciones'], [
        ['Claude', 'Automático: el perfil activo', 'Todas'],
        ['Asistente JaCaMo', 'Siempre AgentSpeak (.asl, CArtAgO, Moise, .jcm)', 'AgentSpeak y completa'],
        ['Asistente IAF', 'Siempre IAF (Java/JADE, gensrc y permsrc)', 'IAF y completa'],
    ], [2.8, 5.6, 2.8], intro='La primera vez que un usuario arranca el editor, sus agentes se crean a partir de '
                              'editor/config/agents-default.json:',
        after='Los tres usan Claude Code (sonnet, esfuerzo bajo, herramientas Read, Glob y Grep) o, si no está, la '
              'API de Anthropic con ANTHROPIC_API_KEY. Los agentes de cada usuario se guardan en '
              'editor/config/users/<usuario>/agents.json, legible solo por él.',
        notes='En una instalación compartida, editor/config/users necesita permiso de escritura para todos '
              '(chmod 1777).')
    d.bullets('El gestor de agentes', [
        'Preferences > *Agentes de IA...* o *Configurar...*',
        'Añadir, editar, duplicar, reordenar y eliminar',
        '*Guardar*: las pestañas cambian sin reiniciar',
        '*Predeterminados...* añade los de la instalación',
    ], image='idk_ai_manager.png', caption='El gestor de agentes', text_w=4.6,
        notes='El diálogo de edición solo muestra los campos del tipo de agente elegido.')
    d.table('Campos comunes', ['Campo', 'Significado'], [
        ['Nombre (pestaña)', 'El nombre del agente y de su pestaña'],
        ['Tipo', 'Claude Code (CLI), Agente de línea de órdenes, API de Anthropic, API compatible con OpenAI'],
        ['Modelo', 'sonnet u opus con Claude Code; el nombre del modelo con las APIs'],
        ['Contexto', 'Automático, INGENIAS, IAF (Java/JADE) o AgentSpeak (Jason/JaCaMo)'],
        ['Enviar la especificación', 'La especificación abierta y las carpetas de su proyecto'],
        ['Instrucciones adicionales', 'Por ejemplo, "Sigue las convenciones de la asignatura"'],
    ], [3.6, 7.6], notes='Las instrucciones adicionales son un buen sitio para las normas de una asignatura.')
    d.steps('Paso a paso: Claude Code', [
        ('Instalar', '`curl -fsSL https://claude.ai/install.sh | bash` o `npm install -g @anthropic-ai/claude-code`'),
        ('Iniciar sesión', 'ejecuta `claude` una vez en un terminal; /exit'),
        ('Arrancar el editor', 'la pestaña *Claude* ya lo usa'),
        ('Si dice "NO ENCONTRADO"', 'escribe en *Programa* la ruta de `which claude` (`where claude` en Windows)'),
        ('Ajustar', 'Modelo, Esfuerzo, Herramientas, Carpeta de trabajo'),
    ], image='idk_ai_edit_claude.png', caption='Configuración de un agente Claude Code', text_w=6.8,
        notes='El editor busca claude en el PATH, en el de un shell de inicio de sesión, en ~/.local/bin, '
              '/opt/homebrew/bin, /usr/local/bin y en la extensión de VS Code.')
    d.cards('Herramientas: leer o cambiar', [
        ('Vacío', 'Ninguna herramienta: el agente solo conversa.'),
        ('Read, Glob, Grep', 'Puede leer el proyecto, pero no cambiarlo. Es la opción predeterminada.'),
        ('Con Edit (y Write)', 'Puede cambiar el código: revisa sus cambios antes de volver a generar.'),
    ], intro='El código de los componentes está en el modelo, y los generadores reescriben gensrc y los .asl: los '
             'cambios del agente se suben con CodeUploader o Code synchronizer.',
        notes='"default" da todas las herramientas, incluidas ejecutar órdenes. *No cargar mis servidores MCP* '
              'hace que arranque más rápido.')
    d.table('Otros agentes de línea de órdenes', ['Agente', 'Programa', 'Argumentos'], [
        ['OpenAI Codex CLI', 'codex', '`exec --skip-git-repo-check --sandbox read-only -`'],
        ['Google Gemini CLI', 'gemini', '`-p "Responde a la petición recibida por la entrada estándar"`'],
        ['Ollama', 'ollama', '`run qwen2.5-coder`'],
        ['Un script propio', 'el script', 'Lee la petición de la entrada estándar e imprime la respuesta'],
    ], [2.9, 1.9, 6.4], intro='Tipo *Agente de línea de órdenes*: la petición sustituye a {prompt} en los '
                              'argumentos o, sin {prompt}, va por la entrada estándar (recomendado).',
        after='Las opciones cambian de una versión a otra: compruébalas con `<programa> --help`.',
        notes='Instalar e iniciar sesión una vez: npm install -g @openai/codex o @google/gemini-cli. Para Ollama es '
              'mejor la API compatible con OpenAI.')
    d.steps('Paso a paso: API de Anthropic', [
        ('Clave', 'créala en https://console.anthropic.com'),
        ('Variable de entorno', '`export ANTHROPIC_API_KEY=...` en ~/.zshrc (Windows: `setx`)'),
        ('Arrancar desde un terminal', 'con ese entorno'),
        ('Añadir...', 'Tipo API de Anthropic, *Variable con la clave* ANTHROPIC_API_KEY'),
        ('Modelo y tokens', 'vacío: claude-sonnet-5; máximo 8192 tokens'),
    ], image='idk_ai_edit_anthropic.png', caption='Configuración de la API de Anthropic', text_w=6.8,
        notes='La clave también se puede escribir en el campo Clave API, pero entonces se guarda en agents.json: '
              'una variable de entorno es más segura.')
    d.table('APIs compatibles con OpenAI', ['Servidor', 'URL', 'Clave'], [
        ['Ollama (local)', '`http://localhost:11434/v1/chat/completions`', 'Ninguna'],
        ['LM Studio (local)', '`http://localhost:1234/v1/chat/completions`', 'Ninguna'],
        ['OpenAI', 'Vacía: api.openai.com', 'OPENAI_API_KEY'],
    ], [2.6, 6.2, 2.4], intro='Tipo *API compatible con OpenAI* (chat completions). El *Modelo* es obligatorio: '
                              'por ejemplo qwen2.5-coder tras `ollama pull qwen2.5-coder`.',
        after='Con un modelo local, la especificación no sale del ordenador.',
        notes='Con LM Studio hay que arrancar su servidor local (pestaña Developer) con un modelo cargado.')
    d.cards('Peticiones útiles', [
        ('Modelado', ['"¿Hay alguna tarea que no satisfaga ningún objetivo?"',
                      '"Escribe la descripción de los agentes para la documentación HTML."']),
        ('IAF', ['"Explica qué hace HelloWorldTask y qué entradas y salidas le genera el IAF."',
                 '"¿Por qué no se ejecuta nunca la tarea CNNHelpT?" (con los logs)']),
        ('AgentSpeak', ['"¿Por qué no se satisface nunca reach_target?"',
                        '"Escribe la operación reset de Counter y dime cómo añadirla al modelo."']),
    ], intro='Con *Automático* el agente sigue al perfil del editor; con un contexto fijo habla siempre de su '
             'plataforma. Se pueden tener varios agentes a la vez.',
        notes='Por ejemplo: Claude Code para el código y un modelo local para las preguntas que no deben salir del '
              'ordenador.')
    d.table('Problemas frecuentes', ['Problema', 'Solución'], [
        ['"NO ENCONTRADO"', 'Instala Claude Code o escribe la ruta completa en Programa'],
        ['"SIN CLAVE API"', 'Arranca el editor desde un terminal con la variable definida'],
        ['HTTP 401 o 403', 'Clave incorrecta o sin permisos para el modelo'],
        ['HTTP 404 (OpenAI)', 'URL o modelo incorrectos (`ollama list`)'],
        ['Error de un agente de órdenes', 'Ejecuta la orden en un terminal para ver su mensaje'],
        ['No ve los últimos cambios', 'Guarda la especificación'],
        ['No se puede guardar', 'Permiso de escritura en editor/config/users'],
    ], [3.8, 7.4], notes='')
    d.closing('Para seguir', [
        'El capítulo "Agentes de IA en el editor" de cada manual',
        'editor/config/README.txt: el formato de agents-default.json',
        'Guarda la especificación antes de preguntar',
        'Revisa los cambios del agente y súbelos al modelo antes de generar',
    ], meta='IAg Development Kit (IADK) 1.0', notes='')
    return d


def decks():
    return [iadk(), iaf(), agentspeak(), ai()]
