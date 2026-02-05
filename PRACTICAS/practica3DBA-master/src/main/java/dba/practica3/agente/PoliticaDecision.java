package dba.practica3.agente;

/**
 * Política de decisión abstracta del agente
 *
 * Define la interfaz común que deben implementar los distintos algoritmos de decisión
 * a partir de la percepción actual del entorno
 *
 * Cada política recibe una Percepcion y devuelve la siguiente Accion
 * que el agente debe ejecutar
 */
public abstract class PoliticaDecision {
    private final Percepcion percepcion;

    /**
     * Constructor de la política de decisión.
     *
     * @param percepcion percepción del entorno sobre la que se basará la decisión
     */
    public PoliticaDecision(Percepcion percepcion){
        this.percepcion = percepcion;
    }

    /**
     * Devuelve la percepción asociada a esta política
     *
     * @return percepción actual del entorno
     */
    public Percepcion getPercepcion(){
        return this.percepcion;
    }

    /**
     * Calcula la siguiente acción que debe ejecutar el agente
     *
     * @return acción seleccionada
     */
    public abstract Accion getAccion();
}

