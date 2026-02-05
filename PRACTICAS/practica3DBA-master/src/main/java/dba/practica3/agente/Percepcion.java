package dba.practica3.agente;

import dba.practica3.entorno.Entorno;
import dba.practica3.visualizacion.VisualizadorManager;
import java.util.ArrayList;
import java.util.List;

/**
 * Percepción del agente sobre el entorno
 *
 * Encapsula el acceso al Entorno y ofrece la información necesaria para que una
 * PoliticaDecision pueda decidir el siguiente movimiento
 *
 * Además, genera la lista de acciones disponibles desde la posición actual, teniendo en cuenta
 * los límites del mapa y los obstáculos conocidos
 */
public class Percepcion {
    private final Entorno entorno;

    /**
     * Crea una percepción asociada a un entorno
     * @param entorno entorno del que se obtendrán las percepciones (posición actual y objetivo)
     */
    public Percepcion(Entorno entorno){
        this.entorno = entorno;
    }

    /** @return coordenada X actual del agente */
    public int getPosicionActualX(){
        return this.entorno.getPosicionActualX();
    }

    public int getPosicionActualY(){
        return this.entorno.getPosicionActualY();
    }

    public int getPosicionObjetivoX(){
        return this.entorno.getPosicionObjetivoX();
    }

    public int getPosicionObjetivoY(){
        return this.entorno.getPosicionObjetivoY();
    }

    /**
     * Genera las acciones posibles desde la posición actual
     *
     * Se consideran únicamente movimientos en 4 direccione y se descartan
     * las celdas fuera de límites o marcadas como obstáculo
     *
     * @return lista de acciones válidas
     */
    public List<Accion> getAcciones(){
        List<Accion> acciones = new ArrayList<>();
        int x = this.getPosicionActualX();
        int y = this.getPosicionActualY();

        char[][] mapa = VisualizadorManager.getMapa();
        int filas = (mapa != null) ? mapa.length : 0;
        int cols = (mapa != null && mapa.length>0) ? mapa[0].length : 0;

        java.util.function.BiPredicate<Integer,Integer> esLibre = (xx, yy) -> {
            if (mapa == null) return true; // Si no hay mapa, asumimos libre para no bloquear la lógica del agente
            if (xx < 0 || yy < 0 || yy >= filas || xx >= cols) return false;
            return !VisualizadorManager.isObstacle(xx, yy);
        };

        //Norte
        if(esLibre.test(x, y-1)){
            acciones.add(new Accion(x,y-1));
        }

        //Sur
        if(esLibre.test(x, y+1)){
            acciones.add(new Accion(x,y+1));
        }

        //Este
        if(esLibre.test(x+1, y)){
            acciones.add(new Accion(x+1,y));
        }

        //Oeste
        if(esLibre.test(x-1, y)){
            acciones.add(new Accion(x-1,y));
        }

        // Nota: movimientos diagonales no permitidos (solo N,S,E,O)

        return acciones;
    }
}
