package dba.practica3.agente;

/**
 * Representa una acción del agente
 *
 * Una acción consiste en desplazarse a una celda concreta del mapa,
 * definida por sus coordenadas (x, y)
 *
 * Las acciones son generadas a partir de Percepcion y
 * seleccionadas por una PoliticaDecision
 */
public class Accion {
    private final int x;
    private final int y;

    /**
     * Crea una acción de movimiento hacia una posición concreta
     *
     * @param x coordenada X de destino
     * @param y coordenada Y de destino
     */
    public Accion(int x, int y){
        this.x = x;
        this.y = y;
    }

    /**
     * @return coordenada X de la acción
     */
    public int getX(){
        return this.x;
    }

    /**
     * @return coordenada Y de la acción
     */
    public int getY(){
        return this.y;
    }

}


