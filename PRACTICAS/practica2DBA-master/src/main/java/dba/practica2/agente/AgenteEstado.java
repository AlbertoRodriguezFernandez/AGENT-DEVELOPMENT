package dba.practica2.agente;

/**
 * Clase AgenteEstado
 * 
 * Representa el estado interno del agente: posición en el mundo y energía disponible.
 * 
 * IMPORTANTE: El agente NO modifica su propio estado directamente.
 * Solo el Entorno puede modificar la posición y energía del agente
 * mediante los métodos moverA() y consumirEnergia().
 */
public class AgenteEstado {
    // Posición actual del agente en el mundo
    private int x, y;
    
    // Energía disponible (se consume con cada movimiento)
    private int energia;
    private int energiaInicial; // Para calcular energía consumida
    
    // Contador de movimientos realizados
    private int movimientosRealizados = 0;
    
    // Estado de vida del agente
    private boolean vivo = true;

    /**
     * Constructor del estado del agente
     * @param x Posición inicial X (columna)
     * @param y Posición inicial Y (fila)
     * @param energia Energía inicial del agente
     */
    public AgenteEstado(int x, int y, int energia) {
        this.x = x;
        this.y = y;
        this.energia = energia;
        this.energiaInicial = energia;
    }

    /**
     * Actualiza la posición del agente.
     * SOLO el Entorno puede llamar a este método al ejecutar una acción válida.
     * 
     * @param nuevoX Nueva posición X
     * @param nuevoY Nueva posición Y
     */
    public void moverA(int nuevoX, int nuevoY) {
        this.x = nuevoX;
        this.y = nuevoY;
    }

    /**
     * Consume 1 unidad de energía.
     * SOLO el Entorno puede llamar a este método al ejecutar una acción.
     * Si la energía llega a 0 o menos, el agente muere.
     */
    public void consumirEnergia() {
        energia--;
        movimientosRealizados++;
        if (energia <= 0) vivo = false;
    }

    // Getters para consultar el estado
    public int getX() { return x; }
    public int getY() { return y; }
    public int getEnergia() { return energia; }
    public int getEnergiaInicial() { return energiaInicial; }
    public int getMovimientosRealizados() { return movimientosRealizados; }
    public int getEnergiaConsumida() { return energiaInicial - energia; }
    public boolean isVivo() { return vivo; }
    
    /**
     * Establece el estado de vida del agente
     * @param vivo true si el agente está vivo, false si está muerto
     */
    public void setVivo(boolean vivo) { this.vivo = vivo; }
}

