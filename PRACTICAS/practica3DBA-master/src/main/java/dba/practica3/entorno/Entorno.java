package dba.practica3.entorno;

import dba.practica3.mundo.Mundo;
import dba.practica3.utils.MapaLoader;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Representa el entorno del agente
 *
 * Se encarga de cargar el mapa y las coordenadas desde ficheros, inicializar el Mundo
 * y mantener el estado necesario para la toma de decisiones
 *
 */
public class Entorno {

    private final Mundo mundo;
    private int posicionActualX;
    private int posicionActualY;
    private int posicionObjetivoX;
    private int posicionObjetivoY;

    /**
     * Construye el entorno cargando mapa y coordenadas desde ficheros
     *
     * @param rutaMapa ruta al fichero del mapa
     * @param rutaCoordenadas ruta al fichero de coordenadas (renos y Santa)
     * @throws RuntimeException si ocurre un error al cargar los recursos
     */
    public Entorno(String rutaMapa, String rutaCoordenadas) {
        try {
            char[][] mapa = MapaLoader.cargarMapa(rutaMapa);
            Map<String, List<int[]>> coordenadas = MapaLoader.cargarCoordenadas(rutaCoordenadas);

            // Asumimos una posición inicial, por ejemplo (1,1) o leída de algún sitio
            this.posicionActualX = 1;
            this.posicionActualY = 1;

            this.mundo = new Mundo(mapa, coordenadas.get("RENOS"), coordenadas.get("SANTA").get(0));
        } catch (IOException e) {
            throw new RuntimeException("Error al cargar el entorno", e);
        }
    }

    /**
     * Devuelve el mapa del mundo
     *
     * @return matriz de caracteres que representa el mapa
     */
    public char[][] getMundo() {
        return mundo.getMapa();
    }

    /** @return coordenada X actual */
    public int getPosicionActualX() {
        return posicionActualX;
    }

    /** @return coordenada Y actual */
    public int getPosicionActualY() {
        return posicionActualY;
    }


    /**
     * Actualiza la posición actual del agente
     *
     * @param x nueva coordenada X
     * @param y nueva coordenada Y
     */
    public void setPosicion(int x, int y) {
        this.posicionActualX = x;
        this.posicionActualY = y;
    }

    /** @return coordenada X del objetivo */
    public int getPosicionObjetivoX() {
        return posicionObjetivoX;
    }

    /** @return coordenada Y del objetivo */
    public int getPosicionObjetivoY() {
        return posicionObjetivoY;
    }

    /**
     * Actualiza el objetivo (destino) actual.
     *
     * @param x coordenada X del objetivo
     * @param y coordenada Y del objetivo
     */
    public void setObjetivo(int x, int y) {
        this.posicionObjetivoX = x;
        this.posicionObjetivoY = y;
    }


    /**
     * Comprueba si el agente ha alcanzado el objetivo actual.
     *
     * @return true si la posición actual coincide con el objetivo
     */
    public boolean objetivo() {
        return this.posicionActualX == this.posicionObjetivoX && this.posicionActualY == this.posicionObjetivoY;
    }

    /**
     * Obtiene el siguiente reno pendiente del mundo.
     *
     * @return coordenadas {x, y} del siguiente reno
     */
    public int[] getNextReno() {
        return mundo.getReno();
    }

    /**
     * Indica si quedan renos por rescatar.
     *
     * @return true si aún quedan renos
     */
    public boolean quedanRenos() {
        return mundo.quedanRenos();
    }

    /**
     * Devuelve la posición de Santa Claus.
     *
     * @return coordenadas {x, y} de Santa
     */
    public int[] getSanta() {
        return mundo.getSanta();
    }
}
