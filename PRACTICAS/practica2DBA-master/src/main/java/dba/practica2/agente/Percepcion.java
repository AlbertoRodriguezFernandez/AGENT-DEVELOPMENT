package dba.practica2.agente;

/**
 * Clase Percepcion
 * 
 * Representa la información sensorial que el agente recibe del entorno.
 * Es un DTO (Data Transfer Object) inmutable que encapsula los datos de los 4 sensores
 * direccionales más el estado interno del agente.
 * 
 * IMPORTANTE: Esta es la ÚNICA información que el agente tiene sobre el mundo.
 * El agente NO puede ver el mapa completo, solo las 4 celdas adyacentes.
 */
public class Percepcion {
    // Sensores direccionales: indican si cada celda adyacente está libre
    public final boolean libreArriba;      // Celda en (x, y-1)
    public final boolean libreAbajo;       // Celda en (x, y+1)
    public final boolean libreIzquierda;   // Celda en (x-1, y)
    public final boolean libreDerecha;     // Celda en (x+1, y)
    
    // Estado interno del agente
    public final int energia;  // Energía restante del agente
    public final int x;        // Posición X actual del agente
    public final int y;        // Posición Y actual del agente

    /**
     * Constructor de Percepcion
     * 
     * @param libreArriba    true si la celda superior está libre
     * @param libreAbajo     true si la celda inferior está libre
     * @param libreIzquierda true si la celda izquierda está libre
     * @param libreDerecha   true si la celda derecha está libre
     * @param energia        Energía restante del agente
     * @param x              Posición X actual
     * @param y              Posición Y actual
     */
    public Percepcion(boolean libreArriba, boolean libreAbajo, boolean libreIzquierda, boolean libreDerecha,
                      int energia, int x, int y) {
        this.libreArriba = libreArriba;
        this.libreAbajo = libreAbajo;
        this.libreIzquierda = libreIzquierda;
        this.libreDerecha = libreDerecha;
        this.energia = energia;
        this.x = x;
        this.y = y;
    }
}

