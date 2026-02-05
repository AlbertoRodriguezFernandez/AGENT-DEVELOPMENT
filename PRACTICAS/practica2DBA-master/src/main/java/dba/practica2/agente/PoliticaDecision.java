package dba.practica2.agente;

/**
 * Clase PoliticaDecision
 * 
 * Encapsula la estrategia de decisión del agente.
 * Traduce percepciones en acciones usando el algoritmo RTA* (Real-Time A*).
 * 
 * IMPORTANTE: Esta clase NO tiene acceso al mundo completo.
 * Solo puede decidir basándose en la percepción recibida (4 celdas adyacentes).
 * 
 * Responsabilidades:
 * - Mantener el algoritmo de planificación (RTA*)
 * - Decidir acciones basándose EXCLUSIVAMENTE en percepciones
 * - Proporcionar estrategia de respaldo si RTA* falla
 */
public class PoliticaDecision {
    // Algoritmo de planificación RTA* (Real-Time A*)
    private RTAStarAlgoritmo rtaStar;
    private boolean algoritmoInicializado = false;

    /**
     * Inicializa el algoritmo RTA* con los parámetros necesarios.
     * 
     * IMPORTANTE: Ya NO recibe el mundo completo, solo las dimensiones máximas.
     * Esto asegura que el agente no pueda "ver" todo el mapa.
     * 
     * @param objetivo_x Coordenada X del objetivo
     * @param objetivo_y Coordenada Y del objetivo
     * @param modoRTA    Modo de actualización heurística (1=primer mejor RTA*, 2=segundo mejor LRTA*)
     * @param maxCol     Número máximo de columnas del mundo
     * @param maxRow     Número máximo de filas del mundo
     */
    public void inicializarRTAStar(int objetivo_x, int objetivo_y, int modoRTA, int maxCol, int maxRow) {
        this.rtaStar = new RTAStarAlgoritmo(objetivo_x, objetivo_y, modoRTA, maxCol, maxRow);
        this.algoritmoInicializado = true;
        System.out.println("[RTA*] Algoritmo inicializado con objetivo en (" + objetivo_x + ", " + objetivo_y + ")");
        System.out.println("[RTA*] Modo: " + (modoRTA == 1 ? "Primer mejor (RTA* clásico)" : "Segundo mejor (LRTA*)"));
        System.out.println("[RTA*] El agente usará SOLO sensores para percibir el entorno");
    }

    /**
     * Decide qué acción tomar basándose ÚNICAMENTE en la percepción actual.
     * 
     * Proceso de decisión:
     * 1. Si RTA* está inicializado, usarlo para planificar
     * 2. Validar que la acción propuesta sea legal según la percepción
     * 3. Si RTA* falla o propone acción inválida, usar estrategia simple
     * 
     * CASOS EN QUE SE USA LA DECISIÓN SIMPLE:
     * 
     * CASO 1: RTA* no inicializado
     *   - Ocurre si no se llamó a inicializarRTAStar() antes de decidir()
     *   - Es un error de configuración, pero permite que el agente sobreviva
     * 
     * CASO 2: RTA* no encuentra ninguna acción válida
     *   - Puede ocurrir si el agente está rodeado de obstáculos según su tabla heurística
     *   - RTA* devuelve null cuando no hay sucesores válidos
     *   - La estrategia simple intenta encontrar CUALQUIER movimiento posible
     * 
     * CASO 3: La acción propuesta por RTA* no es válida según los sensores
     *   - Inconsistencia entre la tabla heurística interna de RTA* y la percepción real
     *   - Puede ocurrir si el mapa cambia dinámicamente (aunque no es el caso aquí)
     *   - La estrategia simple usa directamente la percepción actual (más seguro)
     * 
     * @param percepcion Información sensorial del entorno (4 celdas adyacentes)
     * @return Acción decidida por el agente
     */
    public Accion decidir(Percepcion percepcion) {
        // ============================================
        // CASO 1: RTA* NO INICIALIZADO
        // ============================================
        if (!algoritmoInicializado) {
            // Situación: Se intentó decidir sin haber inicializado el algoritmo
            // Causa: Error de configuración o flujo de ejecución incorrecto
            // Solución: Usar estrategia simple que no requiere inicialización
            System.out.println("[ADVERTENCIA] RTA* no inicializado, usando estrategia simple");
            return decidirSimple(percepcion);
        }

        // Crear estado temporal para el algoritmo RTA*
        AgenteEstado estadoTemporal = new AgenteEstado(percepcion.x, percepcion.y, percepcion.energia);

        // Usar RTA* para planificar, PASANDO LA PERCEPCIÓN (no el mundo)
        Accion accion = rtaStar.planificar(estadoTemporal, percepcion);

        // ============================================
        // CASO 2: RTA* NO ENCUENTRA ACCIÓN VÁLIDA
        // ============================================
        if (accion == null) {
            // Situación: RTA* devolvió null (sin acción)
            // Causas posibles:
            //   - El agente está en un callejón sin salida según la tabla heurística
            //   - No hay sucesores válidos desde la posición actual
            //   - Error en el algoritmo RTA* al generar sucesores
            // Solución: Usar estrategia simple que busca CUALQUIER dirección libre
            System.out.println("[RTA*] No se encontró acción, usando estrategia simple");
            return decidirSimple(percepcion);
        }

        // ============================================
        // VALIDACIÓN: Verificar acción contra sensores
        // ============================================
        // IMPORTANTE: Esta validación es crucial porque:
        // - RTA* usa una tabla heurística que puede estar desactualizada
        // - La percepción actual es la verdad absoluta del entorno
        // - Evita que el agente intente moverse a un obstáculo
        if (esAccionValida(accion, percepcion)) {
            // La acción es válida: la celda destino está libre según los sensores
            System.out.println("[RTA*] Acción elegida: " + accion);
            return accion;
        } else {
            // ============================================
            // CASO 3: ACCIÓN DE RTA* INVÁLIDA SEGÚN SENSORES
            // ============================================
            // Situación: RTA* propuso una acción pero los sensores indican que está bloqueada
            // Causas posibles:
            //   - Inconsistencia entre tabla heurística y realidad
            //   - Cambio dinámico en el mapa (obstáculo nuevo)
            //   - Error lógico en RTA* al verificar movimientos posibles
            // Solución: Ignorar RTA* y usar estrategia simple basada en sensores actuales
            System.out.println("[RTA*] Acción no válida según percepción, usando estrategia simple");
            return decidirSimple(percepcion);
        }
    }

    /**
     * Verifica si una acción es válida según la percepción actual.
     * Una acción es válida si la celda destino está libre según los sensores.
     * 
     * @param accion     Acción a validar
     * @param percepcion Percepción actual de los sensores
     * @return true si la acción es válida (celda destino libre)
     */
    private boolean esAccionValida(Accion accion, Percepcion percepcion) {
        switch (accion) {
            case UP: return percepcion.libreArriba;      // ¿Puedo ir arriba?
            case DOWN: return percepcion.libreAbajo;     // ¿Puedo ir abajo?
            case LEFT: return percepcion.libreIzquierda; // ¿Puedo ir a la izquierda?
            case RIGHT: return percepcion.libreDerecha;  // ¿Puedo ir a la derecha?
            default: return false;
        }
    }

    /**
     * Estrategia de decisión simple (fallback/respaldo).
     * 
     * CUÁNDO SE USA:
     * - Cuando RTA* no está disponible o falla
     * - Como último recurso para mantener al agente en movimiento
     * - Para manejar situaciones imprevistas
     * 
     * CÓMO FUNCIONA:
     * - No usa ninguna tabla heurística ni conocimiento previo
     * - Se basa ÚNICAMENTE en la percepción actual (sensores)
     * - Elige la primera dirección libre según el orden de prioridad
     * 
     * ORDEN DE PREFERENCIA: ABAJO → DERECHA → ARRIBA → IZQUIERDA
     * 
     * Razón del orden:
     * - ABAJO y DERECHA tienden a avanzar hacia esquinas inferiores derechas
     * - Es una estrategia greedy simple sin planificación
     * - No garantiza camino óptimo ni siquiera encontrar el objetivo
     * 
     * COMPORTAMIENTO EN SITUACIONES EXTREMAS:
     * - Si TODAS las direcciones están bloqueadas:
     *   * Devuelve DOWN de todas formas
     *   * Esto causará que el entorno rechace el movimiento
     *   * El agente morirá al intentar moverse a un obstáculo
     *   * Es mejor que quedarse en un bucle infinito sin decidir nada
     * 
     * @param percepcion Percepción actual de los 4 sensores direccionales
     * @return Acción basada en estrategia simple de prioridades
     */
    private Accion decidirSimple(Percepcion percepcion) {
        // Intentar moverse en orden de prioridad
        // Devuelve la PRIMERA dirección libre que encuentra
        
        if (percepcion.libreAbajo) return Accion.DOWN;       // Prioridad 1: Abajo
        if (percepcion.libreDerecha) return Accion.RIGHT;    // Prioridad 2: Derecha
        if (percepcion.libreArriba) return Accion.UP;        // Prioridad 3: Arriba
        if (percepcion.libreIzquierda) return Accion.LEFT;   // Prioridad 4: Izquierda
        
        // CASO EXTREMO: Todas las direcciones bloqueadas
        // Situación: El agente está completamente rodeado de obstáculos
        // Acción: Devolver DOWN de todas formas (movimiento suicida)
        // Consecuencia: El entorno detectará movimiento inválido y matará al agente
        // Alternativa rechazada: Lanzar excepción o devolver null causaría errores más graves
        return Accion.DOWN;
    }

    /**
     * Cambia el objetivo del algoritmo RTA* durante la ejecución.
     * 
     * @param x Nueva coordenada X del objetivo
     * @param y Nueva coordenada Y del objetivo
     */
    public void cambiarObjetivo(int x, int y) {
        if (algoritmoInicializado) {
            rtaStar.setObjetivo(x, y);
            System.out.println("[RTA*] Objetivo cambiado a (" + x + ", " + y + ")");
        }
    }

    /**
     * @return Referencia al algoritmo RTA* (para consultar estadísticas)
     */
    public RTAStarAlgoritmo getRTAStar() {
        return rtaStar;
    }
}
