package dba.practica2.agente;

public class NodoRTAStar implements Comparable<NodoRTAStar> {
    public int pos_x;
    public int pos_y;
    public int objetivo_x;
    public int objetivo_y;
    public int h; // heurística
    public Accion ultima_accion;

    public NodoRTAStar(int pos_x, int pos_y, int objetivo_x, int objetivo_y) {
        this.pos_x = pos_x;
        this.pos_y = pos_y;
        this.objetivo_x = objetivo_x;
        this.objetivo_y = objetivo_y;
        this.h = calcularHeuristica();
        this.ultima_accion = null;
    }

    private int calcularHeuristica() {
        // Distancia Manhattan
        return Math.abs(pos_x - objetivo_x) + Math.abs(pos_y - objetivo_y);
    }

    @Override
    public int compareTo(NodoRTAStar otro) {
        return Integer.compare(this.h, otro.h);
    }
}
