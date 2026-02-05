package dba.practica2.mundo;

/**
 * Clase Mundo
 * 
 * Representa el estado real del entorno donde se mueve el agente.
 * Contiene el mapa completo con todas las celdas (libres y bloqueadas).
 * 
 * IMPORTANTE: Esta clase NO debe ser accesible directamente por el agente.
 * El agente solo puede interactuar con el mundo a través del Entorno.
 * 
 * Valores del mapa:
 *   0 = celda libre (transitable)
 *  -1 = obstáculo (no transitable)
 */
public class Mundo {
    // Matriz que representa el mapa del mundo
    // mapa[fila][columna] donde cada celda contiene 0 (libre) o -1 (obstáculo)
    private int[][] mapa;
    
    // Dimensiones del mundo
    private int filas;
    private int columnas;

    /**
     * Constructor del mundo
     * @param mapa Matriz bidimensional que representa el estado del mundo
     */
    public Mundo(int[][] mapa) {
        this.mapa = mapa;
        this.filas = mapa.length;
        this.columnas = mapa[0].length;
    }

    /**
     * Obtiene el valor de una celda específica
     * @param x Coordenada X (columna)
     * @param y Coordenada Y (fila)
     * @return Valor de la celda (0=libre, -1=obstáculo/fuera de límites)
     */
    public int getValor(int x, int y) {
        // Si está fuera de los límites, se considera obstáculo
        if (x < 0 || y < 0 || y >= filas || x >= columnas)
            return -1;
        return mapa[y][x];
    }

    /**
     * Verifica si una celda es transitable (libre de obstáculos)
     * @param x Coordenada X (columna)
     * @param y Coordenada Y (fila)
     * @return true si la celda es libre (valor = 0), false en caso contrario
     */
    public boolean esLibre(int x, int y) {
        return getValor(x, y) == 0;
    }

    /**
     * @return Número de filas del mundo
     */
    public int getFilas() { return filas; }
    
    /**
     * @return Número de columnas del mundo
     */
    public int getColumnas() { return columnas; }
}
