package dba.practica2.entorno;

import dba.practica2.agente.*;
import dba.practica2.mundo.Mundo;

/**
 * Clase Entorno
 * 
 * Actúa como MEDIADOR entre el agente y el mundo.
 * Es el ÚNICO componente que tiene acceso directo al mundo.
 * 
 * Responsabilidades:
 * 1. Generar percepciones: consulta el mundo y crea objetos Percepcion con información limitada
 * 2. Ejecutar acciones: valida y aplica las acciones decididas por el agente
 * 
 * IMPORTANTE: El agente NO puede acceder directamente al mundo, solo a través de este entorno.
 */
public class Entorno {
    // Referencia al mundo real (ÚNICO punto de acceso)
    private final Mundo mundo;

    /**
     * Constructor del entorno
     * @param mundo El mundo sobre el que actúa el entorno
     */
    public Entorno(Mundo mundo) {
        this.mundo = mundo;
    }

    /**
     * Genera una percepción para el agente basándose en su estado actual.
     * 
     * Simula 4 sensores direccionales que detectan si las celdas adyacentes están libres.
     * Esta es la ÚNICA forma en que el agente puede obtener información del mundo.
     * 
     * @param estado Estado actual del agente (posición y energía)
     * @return Percepcion con información de las 4 celdas adyacentes
     */
    public Percepcion getPercepcion(AgenteEstado estado) {
        int x = estado.getX();
        int y = estado.getY();
        
        // Consultar el mundo para cada dirección cardinal
        boolean arriba = mundo.esLibre(x, y - 1);      // Sensor norte
        boolean abajo = mundo.esLibre(x, y + 1);       // Sensor sur
        boolean izquierda = mundo.esLibre(x - 1, y);   // Sensor oeste
        boolean derecha = mundo.esLibre(x + 1, y);     // Sensor este
        int energia = estado.getEnergia();

        // Crear y retornar la percepción con información limitada
        return new Percepcion(arriba, abajo, izquierda, derecha, energia, x, y);
    }

    /**
     * Ejecuta una acción decidida por el agente.
     * 
     * El entorno es el responsable de:
     * 1. Validar que la acción sea legal (celda destino libre)
     * 2. Aplicar las consecuencias (mover agente, consumir energía)
     * 3. Aplicar penalizaciones (muerte si intenta moverse a obstáculo)
     * 
     * @param estado Estado del agente a modificar
     * @param accion Acción decidida por el agente
     */
    public void ejecutarAccion(AgenteEstado estado, Accion accion) {
        // No ejecutar si el agente está muerto
        if (!estado.isVivo()) return;

        // Calcular posición destino según la acción
        int nuevoX = estado.getX();
        int nuevoY = estado.getY();

        switch (accion) {
            case UP -> nuevoY -= 1;      // Moverse hacia arriba
            case DOWN -> nuevoY += 1;    // Moverse hacia abajo
            case LEFT -> nuevoX -= 1;    // Moverse hacia la izquierda
            case RIGHT -> nuevoX += 1;   // Moverse hacia la derecha
        }

        // VALIDACIÓN: verificar si la celda destino es transitable
        if (!mundo.esLibre(nuevoX, nuevoY)) {
            // Movimiento inválido: el agente intenta moverse a un obstáculo
            estado.consumirEnergia(); // Consume energía de todas formas
            estado.setVivo(false);    // Penalización: muerte del agente
            System.out.println("[ENTORNO] Movimiento inválido. El agente muere.");
            return;
        }

        // EJECUCIÓN: movimiento válido
        estado.moverA(nuevoX, nuevoY);  // Actualizar posición
        estado.consumirEnergia();        // Consumir 1 unidad de energía
    }
}
