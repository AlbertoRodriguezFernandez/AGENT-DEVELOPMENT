package dba.practica2.agente;

/**
 * Enum Accion
 * 
 * Representa las acciones posibles que el agente puede comunicar al entorno.
 * El agente decide una acción basándose en su percepción, pero NO la ejecuta él mismo.
 * El entorno es el responsable de validar y ejecutar la acción.
 * 
 * Acciones disponibles:
 *   UP    - Moverse hacia arriba (y-1)
 *   DOWN  - Moverse hacia abajo (y+1)
 *   LEFT  - Moverse hacia la izquierda (x-1)
 *   RIGHT - Moverse hacia la derecha (x+1)
 */
public enum Accion {
    UP,      // Movimiento hacia arriba
    DOWN,    // Movimiento hacia abajo
    LEFT,    // Movimiento hacia la izquierda
    RIGHT    // Movimiento hacia la derecha
}
