package dba.practica3.agente;


/**
 * Nodo utilizado por el algoritmo RTA*
 *
 * Estado del espacio de búsqueda, definido por una posición (x, y) y los costes asociados
 *
 * Implementa Comparable para la ordenación de nodos según su valor f
 * y, en caso de empate, según el valor heurístico h
 */
public class NodoRTAStar implements Comparable<NodoRTAStar>{
    private final int x;
    private final int y;
    private final int g;
    private final int h;
    private final int f;

    /**
     * Constructor del nodo RTA*
     *
     * @param x coordenada X
     * @param y coordenada Y
     * @param g coste acumulado desde el origen
     * @param h heurística estimada hasta el objetivo
     */
    public NodoRTAStar(int x, int y, int g, int h){
        this.x = x;
        this.y = y;
        this.g = g;
        this.h = h;
        this.f = this.g + this.h;
    }
    
    public int getX(){
        return this.x;
    }
    
    public int getY(){
        return this.y;
    }
    
    public int getG(){
        return this.g;
    }
    
    public int getH(){
        return this.h;
    }
    
    public int getF(){
        return this.f;
    }


    /**
     * Comparación entre nodos para ordenarlos en estructuras de prioridad
     *
     * Se prioriza el nodo con menor valor f. En caso de empate,
     * se utiliza el valor h
     *
     * @param o nodo a comparar
     * @return valor negativo, cero o positivo según el orden relativo
     */
    @Override
    public int compareTo(NodoRTAStar o) {
        int result = 0;
        if(o.getF() < this.getF()){
            result = 1;
        }
        else if(o.getF() > this.getF()){
            result = -1;
        }
        else{
            if(o.getH() < this.getH()){
                result = 1;
            }
            else if(o.getH() > this.getH()){
                result = -1;
            }
        }
        return result;
    }
}

