package dba.practica2.agente;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class RTAStarAlgoritmo {
    // Ya NO tiene acceso directo al mundo
    private int[][] heuristicas; // [x][y]
    private int objetivo_x;
    private int objetivo_y;
    private int nodos_expandidos = 0;
    private long runtime = 0;
    private int col; // ancho del mundo (estimado)
    private int row; // alto del mundo (estimado)
    private int modoRTA; // 1 = primer mejor (RTA*), 2 = segundo mejor (LRTA*)
    
    // Mapa de celdas conocidas: true = libre, false = bloqueada
    private Map<String, Boolean> celdasConocidas;

    public RTAStarAlgoritmo(int objetivo_x, int objetivo_y, int modoRTA, int maxCol, int maxRow) {
        this.objetivo_x = objetivo_x;
        this.objetivo_y = objetivo_y;
        this.col = maxCol;
        this.row = maxRow;
        this.modoRTA = modoRTA;
        this.celdasConocidas = new HashMap<>();

        // Inicializar matriz de heurísticas (simplificada sin capas)
        this.heuristicas = new int[col][row]; // [x][y]

        // Inicializar heurísticas con distancia Manhattan
        for (int x = 0; x < col; x++) {
            for (int y = 0; y < row; y++) {
                heuristicas[x][y] = calcularHeuristica(x, y);
            }
        }
    }

    /**
     * Calcula la heurística (distancia Manhattan) desde una posición hasta el objetivo
     */
    private int calcularHeuristica(int x, int y) {
        return Math.abs(x - objetivo_x) + Math.abs(y - objetivo_y);
    }
    
    /**
     * Actualiza el conocimiento del agente sobre las celdas adyacentes
     * basándose en la percepción actual de los sensores
     */
    private void actualizarConocimiento(Percepcion percepcion) {
        int x = percepcion.x;
        int y = percepcion.y;
        
        // Registrar celda actual como libre (el agente está ahí)
        celdasConocidas.put(x + "," + y, true);
        
        // Actualizar conocimiento de celdas adyacentes según sensores
        celdasConocidas.put(x + "," + (y-1), percepcion.libreArriba);     // UP
        celdasConocidas.put(x + "," + (y+1), percepcion.libreAbajo);      // DOWN
        celdasConocidas.put((x-1) + "," + y, percepcion.libreIzquierda);  // LEFT
        celdasConocidas.put((x+1) + "," + y, percepcion.libreDerecha);    // RIGHT
    }
    
    /**
     * Verifica si una celda es conocida como libre según la percepción
     */
    private boolean esCeldaLibreConocida(int x, int y) {
        String key = x + "," + y;
        // Si no hemos percibido esta celda, asumimos que es libre (optimista)
        // En una versión más conservadora, podríamos asumir que es bloqueada
        return celdasConocidas.getOrDefault(key, true);
    }

    public boolean posibleMovimiento(Accion action, int pos_x, int pos_y, Percepcion percepcion) {
        switch (action) {
            case RIGHT:
                return percepcion.libreDerecha && (pos_x + 1 < col);
            case LEFT:
                return percepcion.libreIzquierda && (pos_x - 1 >= 0);
            case UP:
                return percepcion.libreArriba && (pos_y - 1 >= 0);
            case DOWN:
                return percepcion.libreAbajo && (pos_y + 1 < row);
            default:
                return false;
        }
    }

    public Accion RTAStarPlan(AgenteEstado estado, Percepcion percepcion) {
        Accion accion = null;

        int pos_x = estado.getX();
        int pos_y = estado.getY();
        
        // Actualizar conocimiento del mundo basándose en la percepción actual
        actualizarConocimiento(percepcion);

        ArrayList<NodoRTAStar> nodos_sucesores = new ArrayList<NodoRTAStar>();

        // Genero hijo RIGHT - Usa SOLO la percepción del sensor
        if (posibleMovimiento(Accion.RIGHT, pos_x, pos_y, percepcion)) {
            NodoRTAStar derecha = new NodoRTAStar(
                pos_x + 1,
                pos_y,
                objetivo_x,
                objetivo_y
            );
            // Usar la heurística almacenada en la tabla
            derecha.h = heuristicas[pos_x + 1][pos_y];
            derecha.ultima_accion = Accion.RIGHT;
            nodos_sucesores.add(derecha);
        }

        // Genero hijo LEFT - Usa SOLO la percepción del sensor
        if (posibleMovimiento(Accion.LEFT, pos_x, pos_y, percepcion)) {
            NodoRTAStar izquierda = new NodoRTAStar(
                pos_x - 1,
                pos_y,
                objetivo_x,
                objetivo_y
            );
            // Usar la heurística almacenada en la tabla
            izquierda.h = heuristicas[pos_x - 1][pos_y];
            izquierda.ultima_accion = Accion.LEFT;
            nodos_sucesores.add(izquierda);
        }

        // Genero hijo UP - Usa SOLO la percepción del sensor
        if (posibleMovimiento(Accion.UP, pos_x, pos_y, percepcion)) {
            NodoRTAStar arriba = new NodoRTAStar(
                pos_x,
                pos_y - 1,
                objetivo_x,
                objetivo_y
            );
            // Usar la heurística almacenada en la tabla
            arriba.h = heuristicas[pos_x][pos_y - 1];
            arriba.ultima_accion = Accion.UP;
            nodos_sucesores.add(arriba);
        }

        // Genero hijo DOWN - Usa SOLO la percepción del sensor
        if (posibleMovimiento(Accion.DOWN, pos_x, pos_y, percepcion)) {
            NodoRTAStar abajo = new NodoRTAStar(
                pos_x,
                pos_y + 1,
                objetivo_x,
                objetivo_y
            );
            // Usar la heurística almacenada en la tabla
            abajo.h = heuristicas[pos_x][pos_y + 1];
            abajo.ultima_accion = Accion.DOWN;
            nodos_sucesores.add(abajo);
        }

        // Si no hay sucesores válidos, no hay acción posible
        if (nodos_sucesores.isEmpty()) {
            return null;
        }

        // Ordenamos los nodos sucesores por su heurística (usando la tabla almacenada)
        nodos_sucesores.sort(null);

        // Calculamos la nueva heurística para el nodo actual
        int nueva_h = 0;
        if (modoRTA == 1) {
            // Modo 1: RTA* clásico - usa el MEJOR sucesor (primer mejor)
            nueva_h = 1 + nodos_sucesores.get(0).h;
        } else {
            // Modo 2: LRTA* - usa el SEGUNDO mejor sucesor
            if (nodos_sucesores.size() == 1) {
                // Si solo hay un sucesor, usamos su valor + 1 (costo del movimiento)
                nueva_h = 1 + nodos_sucesores.get(0).h;
            } else if (nodos_sucesores.size() > 1) {
                // Si hay varios, tomamos el segundo mejor + 1 (costo del movimiento)
                nueva_h = 1 + nodos_sucesores.get(1).h;
            }
        }

        // Actualizamos la heurística del nodo actual
        // Se actualiza SIEMPRE con el valor calculado (no solo si es mayor)
        // Esto permite que la heurística se ajuste tanto hacia arriba como hacia abajo
        heuristicas[pos_x][pos_y] = nueva_h;
        System.out.println("[RTA] Heurística actualizada en ("+pos_x+","+pos_y+"): h=" + nueva_h);

        // Seleccionamos la mejor acción (el primer sucesor tras ordenar)
        NodoRTAStar siguiente = nodos_sucesores.get(0);
        accion = siguiente.ultima_accion;
        System.out.println("[RTA] Acción elegida final: " + accion); //probando si pasa mapa5 y viendo que hace

        // Verificar si hemos llegado al objetivo
        if (pos_x == objetivo_x && pos_y == objetivo_y) {
            System.out.println("Objetivo alcanzado!");
            System.out.println("Nodos expandidos: " + nodos_expandidos);
            System.out.println("Runtime(acumulado): " + runtime/1000000 + " ms.");
        } else {
            nodos_expandidos++;
        }

        return accion;
    }

    public Accion planificar(AgenteEstado estado, Percepcion percepcion) {
        if (estado.getX() != objetivo_x || estado.getY() != objetivo_y) {
            long tInicio = System.nanoTime();
            Accion accion = RTAStarPlan(estado, percepcion);
            long tFin = System.nanoTime();
            long tTotal = tFin - tInicio;
            runtime += tTotal;
            return accion;
        }
        return null; // Ya estamos en el objetivo
    }

    public void setObjetivo(int x, int y) {
        this.objetivo_x = x;
        this.objetivo_y = y;

        // Recalcular heurísticas para el nuevo objetivo
        for (int px = 0; px < col; px++) {
            for (int py = 0; py < row; py++) {
                heuristicas[px][py] = calcularHeuristica(px, py);
            }
        }
    }

    public int getNodosExpandidos() {
        return nodos_expandidos;
    }

    public long getRuntime() {
        return runtime;
    }
}
