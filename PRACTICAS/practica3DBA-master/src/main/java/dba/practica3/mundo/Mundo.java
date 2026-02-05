package dba.practica3.mundo;

import java.util.List;

/**
 * Modelo del mundo de la simulación
 *
 * Contiene la información del problema
 *  - el mapa del entorno
 *  - la lista de renos pendientes
 *  - la posición de Santa Claus
 *
 * Esta clase no contiene lógica de decisión ni de movimiento,
 * únicamente gestiona el estado del mundo
 */
public class Mundo {
    private final char[][] mapa;
    private final List<int[]> renos;
    private final int[] santa;

    /**
     * Construye el mundo con el mapa, los renos y la posición de Santa
     *
     * @param mapa matriz que representa el mapa
     * @param renos lista de coordenadas de los renos
     * @param santa coordenadas {x,y} de Santa Claus
     */
    public Mundo(char[][] mapa, List<int[]> renos, int[] santa) {
        this.mapa = mapa;
        this.renos = renos;
        this.santa = santa;
    }

    /**
     * Devuelve el mapa del mundo.
     *
     * @return matriz de caracteres del mapa
     */
    public char[][] getMapa() {
        return mapa;
    }

    /**
     * Devuelve y elimina el siguiente reno pendiente.
     *
     * @return coordenadas {x,y} del siguiente reno o null si no quedan
     */
    public int[] getReno() {
        if (!renos.isEmpty()) {
            return renos.remove(0);
        }
        return null;
    }

    /**
     * Indica si quedan renos por rescatar.
     *
     * @return true si aún hay renos pendientes
     */
    public boolean quedanRenos() {
        return !renos.isEmpty();
    }

    /**
     * Devuelve la posición de Santa Claus.
     *
     * @return coordenadas {x,y} de Santa
     */
    public int[] getSanta() {
        return santa;
    }
}
