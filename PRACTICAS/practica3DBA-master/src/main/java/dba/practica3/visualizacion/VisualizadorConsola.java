package dba.practica3.visualizacion;

import java.util.List;

/**
 * Visualizador del mapa por consola
 */
public class VisualizadorConsola {
    private static final String CELDA_LIBRE = "⬜";
    private static final String CELDA_OBSTACULO = "⬛";
    private static final String AGENTE = "🤖"; // Rudolph
    private static final String OBJETIVO_RENO = "🦌";
    private static final String SANTA = "🎅";
    private static final String AGENTE_EN_OBJETIVO = "✅";

    /**
     * Muestra el mapa completo por consola con el estado actual del sistema
     *
     * @param mapa matriz del entorno
     * @param agenteX posición X del agente
     * @param agenteY posición Y del agente
     * @param objetivoX posición X del objetivo actual
     * @param objetivoY posición Y del objetivo actual
     * @param renos lista de renos pendientes
     * @param santa coordenadas de Santa Claus
     */
    public static void mostrarMapa(char[][] mapa, int agenteX, int agenteY, int objetivoX, int objetivoY, List<int[]> renos, int[] santa) {
        int filas = mapa.length;
        int columnas = mapa[0].length;

        System.out.println("\n" + "=".repeat(50));
        System.out.printf("MAPA %dx%d | Agente: (%d,%d) | Objetivo: (%d,%d)%n",
                columnas, filas, agenteX, agenteY, objetivoX, objetivoY);
        System.out.println("=".repeat(50));

        for (int y = 0; y < filas; y++) {
            for (int x = 0; x < columnas; x++) {
                String simbolo = getSimbolo(mapa, x, y, agenteX, agenteY, objetivoX, objetivoY, renos, santa);
                System.out.print(simbolo);
            }
            System.out.println();
        }

        System.out.println("\nLeyenda:");
        System.out.println(AGENTE + " = Agente Buscador (Rudolph)");
        System.out.println(OBJETIVO_RENO + " = Reno");
        System.out.println(SANTA + " = Santa Claus");
        System.out.println(CELDA_LIBRE + " = Celda libre");
        System.out.println(CELDA_OBSTACULO + " = Obstáculo");
        System.out.println(AGENTE_EN_OBJETIVO + " = ¡Objetivo alcanzado!");
        System.out.println();
    }

    /**
     * Determina el símbolo a mostrar en una celda concreta del mapa
     *
     * Se da prioridad visual al agente, seguido de Santa, renos y finalmente
     * el contenido del mapa.
     *
     * @return símbolo Unicode representativo de la celda
     */
    private static String getSimbolo(char[][] mapa, int x, int y, int agenteX, int agenteY, int objetivoX, int objetivoY, List<int[]> renos, int[] santa) {
        if (agenteX == x && agenteY == y) {
            return (x == objetivoX && y == objetivoY) ? AGENTE_EN_OBJETIVO : AGENTE;
        }
        if (santa[0] == x && santa[1] == y) {
            return SANTA;
        }
        for (int[] reno : renos) {
            if (reno[0] == x && reno[1] == y) {
                return OBJETIVO_RENO;
            }
        }
        return mapa[y][x] == 'O' ? CELDA_OBSTACULO : CELDA_LIBRE;
    }
}
