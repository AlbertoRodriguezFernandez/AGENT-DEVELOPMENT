package dba.practica3.agente;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementación de la política de decisión basada en el algoritmo RTA*
 *
 * En cada iteración, evalúa las acciones posibles desde la percepción actual,
 * calcula su coste y heurística, y selecciona la acción con menor valor
 */
public class RTAStarAlgoritmo extends PoliticaDecision{

    /**
     * Constructor del algoritmo RTA*
     *
     * @param percepcion percepción actual del entorno
     */
    public RTAStarAlgoritmo(Percepcion percepcion) {
        super(percepcion);
    }

    @Override
    public Accion getAccion() {
        List<Accion> acciones = this.getPercepcion().getAcciones();
        List<NodoRTAStar> nodos = new ArrayList<>();
        for(Accion accion : acciones){
            nodos.add(new NodoRTAStar(accion.getX(), accion.getY(), this.getCoste(accion), this.getHeuristica(accion)));
        }
        Collections.sort(nodos);
        return new Accion(nodos.get(0).getX(),nodos.get(0).getY());
    }

    /**
     * Calcula el coste del movimiento desde la posición actual a la acción
     *
     * Movimiento diagonal tiene coste 14, ortogonal coste 10
     *
     * @param accion acción candidata
     * @return coste del movimiento
     */
    private int getCoste(Accion accion){
        int coste = 0;
        int x1 = this.getPercepcion().getPosicionActualX();
        int y1 = this.getPercepcion().getPosicionActualY();
        int x2 = accion.getX();
        int y2 = accion.getY();
        
        if(x1 != x2 && y1 != y2){
            coste = 14;
        }
        else{
            coste = 10;
        }
        return coste;
    }

    /**
     * Calcula la heurística estimada hasta el objetivo
     *
     * Se utiliza distancia Combinando de Manhattan y diagonal)
     *
     * @param accion acción candidata
     * @return valor heurístico
     */
    private int getHeuristica(Accion accion){
        int x1 = this.getPercepcion().getPosicionObjetivoX();
        int y1 = this.getPercepcion().getPosicionObjetivoY();
        int x2 = accion.getX();
        int y2 = accion.getY();
        
        int dx = Math.abs(x1 - x2);
        int dy = Math.abs(y1 - y2);
        
        return (int) (10 * (dx + dy) + (14 - 2 * 10) * Math.min(dx, dy));
    }
    
}

