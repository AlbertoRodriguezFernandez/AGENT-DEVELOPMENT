PRÁCTICA 2. MOVIMIENTO DE UN AGENTE EN UN MUNDO BIDIMENSIONAL

_________________________________________________________________________

CÓDIGO Y JUSTIFICACIÓN DE LA ARQUITECTURA SOFTWARE

1. Introducción

En esta práctica hemos implementado un agente reactivo, el cual tiene un estado interno, y debe navegar por un mundo con obstáculos hasta alcanzar una celda objetivo, que puede establecerse en un punto concreto, o por defecto. El agente dispone de energía limitada, solo puede moverse en cuatro direcciones y no puede acceder al mapa completo. Únicamente percibe información local en torno a su posición.


2. Arquitectura software

La arquitectura se organiza en varios paquetes bien diferenciados:

2.1. Mundo

La clase Mundo, representa el mapa como una matriz int[][]. Esta clase ofrece operaciones básicas, como esLibre(int x, int y), que indica si una celda es transitable, o getFilas(), getColumnas(), que se encargan de devolver las dimensiones del mundo.

El mapa se carga desde ficheros de texto, que se leen y con el MapaLoader, se construye la matriz que se pasa al constructor de Mundo. De esta forma, la lógica de entrada/salida de ficheros, y la construcción en sí del mundo, es independiente del agente.

2.2. Entorno

La clase Entorno, es el punto medio entre el agente y el mundo, y es el único componente que tiene una referencia directa al Mundo.

Lo más importante que ocurre en esta clase, podría resumirse en dos acciones. La primera, generar percepciones, es decir, que a partir del AgenteEstado consulta el mundo y construye un objeto Percepcion con cuatro direcciones, además de establecer la posición y energía del agente.

Por otro lado, es el que ejecuta las acciones. Es decir, el Entorno, recibe una Accion decidida por el agente, calcula la celda destino, comprueba en Mundo si es transitable y, si lo es, actualiza la posición y la energía del agente. Si la celda destino no es libre, ya sea por la existencia de un obstáculo o porque esté fuera de los límites, consume energía y marca al agente como muerto.

Gracias a este diseño, el agente nunca accede directamente a la matriz del mapa ni a las reglas del mundo, tal y como se exigía como condición necesaria en la práctica, sino que todo pasa por el Entorno.





2.3. Agente

Aquí hemos agrupado las clases relacionadas con el comportamiento del agente.

AgenteEstado: representa el estado interno del agente, es decir, su posición, energía y si está o no vivo. Solo es el Entorno el que llama, por ejemplo, a moverA() y consumirEnergia(), de modo que el agente no se mueve por sí mismo como tal.

Percepcion: es un DTO, que contiene los datos de los sensores y la información interna del agente, siendo la única información que este tiene sobre el mundo.

Accion: es un enum con los posibles movimientos UP, DOWN, LEFT, RIGHT. El agente elige una de estas acciones, pero no modifica sus coordenadas directamente.

AgenteMovil: es el agente JADE. En el setup() recibe el entorno, el estado, el mundo, el objetivo y el modo de RTA. Posteriormente, hay un TickerBehaviour que implementa el ciclo que desarrolla el agente, es decir percibir el entorno, tomar una decisión, y que se tome la acción.

PoliticaDecision: contiene la estrategia de decisión. Dado un objeto Percepcion, devuelve una Accion, utilizando RTAStarAlgoritmo cuando está disponible y una política simple para asegurar que se tome una decisión, en caso de que la anterior fallase o no se llevase a cabo.

RTAStarAlgoritmo y NodoRTAStar: implementan el algoritmo RTA/LRTA, con una heurística basada en el algoritmo de la distancia de Manhattan.

2.4. Visualización y punto de entrada

Se encarga de mostrar el mapa, el agente y el objetivo en una interfaz gráfica, sin afectar a la lógica del agente.

En la clase Main, se leen los parámetros de línea de comandos, se carga el mapa con MapaLoader, se crea posteriormente el Mundo, Entorno y AgenteEstado, y se configura el contenedor JADE para lanzar el AgenteMovil con los argumentos adecuados.


3. Ocultación del mundo y agente con estado interno

Tal y como hemos comentado anteriormente, la restricción de que el Agente no viese en su totalidad el mundo, se garantiza con el uso conjunto que hemos detallado ya del Mundo, el Entorno, y la Percepcion del Agente.

Mundo mantiene la matriz real, pero solo es el Entorno el que tiene acceso directo. Este se encarga de traducir la información del mapa en una Percepcion de cuatro “casillas” adyacentes al agente, más su energía y posición. De esta forma, el agente nunca consulta el Mundo ni la matriz, sino que solo trabaja con Percepcion y con su AgenteEstado.


El estado interno del agente se encuentra en el AgenteEstado. En el está, la posición actual (x,y), la energía que le queda, y si está vivo/muerto. Este estado solo es modificado por el entorno cuando se ejecutan acciones, y es el agente el que lo consulta indirectamente a través de Percepcion.

En cada tick del comportamiento, AgenteMovil pide la percepción actual al entorno, pasa la percepción a la política de decisión, y envía la acción al entorno para que sea aprobada y aplicada. Finalmente, comprueba si el agente ha llegado al objetivo o ha muerto, y detiene el comportamiento en ese caso.


4. RTA/LRTA

De cara a la toma de decisiones, la hemos organizado mediante dos clases, PoliticaDecision, que traduce una percepción en una acción, y RTAStarAlgoritmo, que implementa las dos formas del algoritmo, RTA, que actualiza la heurística usando el mejor sucesor, y LRTA, que utiliza el segundo mejor nodo hijo para explorar más posibilidades.

Al inicializarse, RTAStarAlgoritmo recibe el objetivo, las dimensiones del mapa y el modo de funcionamiento. Con esta información crea una tabla con distintos valores de las heurísticas, basados en la distancia Manhattan, sin acceder nunca al mapa real. Toda la información de los obstáculos procede de la Percepcion que el agente recibe en cada iteración.

En cada paso, el algoritmo, actualiza marcando como libres o bloqueadas la celda actual y sus vecinas. Posteriormente, genera los hijos permitidos por los sensores, consulta la tabla de heurísticas y ordena según su valor. Finalmente, actualiza la heurística de la celda actual según el modo elegido, y devuelve la acción asociada al sucesor más prometedor.

Por otro lado, PoliticaDecision se asegura de que pueda llevarse a cabo esta acción, gracias a la percepción del agente para evitar movimientos que no puedan llevarse a cabo. Si la acción no es válida o el algoritmo no puede planificar, se activa decidirSimple, que selecciona la primera dirección libre según un orden fijo. Gracias a esto hemos podido asegurarnos que no hay  bloqueos y que el agente puede seguir avanzando.


5. Decisiones de diseño y justificación

Separación Mundo–Entorno–Agente

Como se ha podido ver tanto en la práctica como a lo largo de este documento, hay una separación clave de varios elementos. El Mundo, que contiene el mapa real, el Entorno, que es el mediador con acceso al mundo, y el Agente, que es quien toma decisiones sin conocer la estructura del mapa.

Esto hace que cumplamos así con el requisito de ocultar el mundo al agente y llevemos a cabo en el entorno, todas las reglas del sistema.



Agente con estado interno controlado externamente

El agente mantiene un estado interno con posición, energía y estado de vida, pero no lo modifica por sí mismo, y es solo el entorno el que puede actualizarlo. Existe por tanto una separación de responsabilidades donde el agente decide qué quiere hacer y el entorno determina si puede o no hacerlo.

Planificación con RTA/LRTA

Hemos utilizado RTA y LRTA porque permiten planificar con información local del agente, junto con la heurística Manhattan, ya que da un valor adecuado para movimientos en cuatro direcciones.

Heurísticas

La tabla heuristicas[x][y] se va actualizando y permite que el agente vaya calculando un mejor coste hacia el objetivo.

Política de respaldo

Se incluye una política reactiva simple para garantizar que el agente pueda actuar incluso cuando RTA* no puede ofrecer una acción válida. Esta estrategia evita bloqueos y proporciona robustez en situaciones imprevistas, manteniendo la prioridad en la planificación en tiempo real.


6. Conclusiones

La solución implementada cumple con los requisitos de la práctica, ya que el mundo está exclusivamente en la clase Mundo y sólo es accesible a través del Entorno, lo que garantiza que el agente no puede leer ni modificar el mapa.

El agente es reactivo con un estado, mantiene información sobre su posición, energía y estado de vida, pero toma decisiones a partir de lo que puede ver.

La política de decisión usa un algoritmo de búsqueda heurística y una estrategia reactiva, lo que permite que el agente se mueva únicamente con sus percepciones, sin bloquearse.


