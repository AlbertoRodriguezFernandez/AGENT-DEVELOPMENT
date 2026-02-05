// java
package dba.practica3.visualizacion;

import java.util.ArrayList;
import java.util.List;

public class VisualizadorManager {
    private static VisualizadorMapa visor;
    private static char[][] mapa;

    // Renos para mapa con obstáculos
    private static final int[][] RENOS_CON_OBSTACULOS = new int[][]{
            {11, 12}, {19, 41}, {41, 60}, {52, 33}, {63, 34}, {66, 56}, {92, 74}, {95, 10}
    };

    // Renos para mapa sin obstáculos
    private static final int[][] RENOS_SIN_OBSTACULOS = new int[][]{
            {5, 7}, {11, 71}, {23, 39}, {42, 61}, {46, 17}, {59, 39}, {86, 84}, {90, 4}
    };

    // Array actual que se usará por el visor y por los métodos públicos
    private static int[][] RENOS_INICIALES = copiarMatriz(RENOS_SIN_OBSTACULOS);

    // Posición fija de Santa (coincide con la implementación en AgenteSantaClaus)
    private static final int[] SANTA_POS = new int[]{0, 0};

    // Seleccionar conjunto de renos según el mapa
    public static synchronized void configurarRenosParaMapa(boolean conObstaculos) {
        if (conObstaculos) {
            RENOS_INICIALES = copiarMatriz(RENOS_CON_OBSTACULOS);
        } else {
            RENOS_INICIALES = copiarMatriz(RENOS_SIN_OBSTACULOS);
        }
        // Si ya hay visor, actualizar inmediatamente
        if (visor != null) {
            try {
                List<int[]> copia = new ArrayList<>();
                for (int[] r : RENOS_INICIALES) {
                    copia.add(new int[]{r[0], r[1]});
                }
                visor.setRenos(copia);
            } catch (Exception ignored) {}
        }
    }

    private static int[][] copiarMatriz(int[][] src) {
        int[][] copia = new int[src.length][2];
        for (int i = 0; i < src.length; i++) {
            copia[i][0] = src[i][0];
            copia[i][1] = src[i][1];
        }
        return copia;
    }

    public static synchronized void setVisor(VisualizadorMapa v) {
        visor = v;
        if (mapa != null && visor != null) {
            try { visor.setMapa(mapa); } catch (Exception ignored) {}
        }
        if (visor != null) {
            try {
                List<int[]> copia = new ArrayList<>();
                for (int[] r : RENOS_INICIALES) {
                    copia.add(new int[]{r[0], r[1]});
                }
                visor.setRenos(copia);
            } catch (Exception ignored) {}
        }
    }

    public static synchronized VisualizadorMapa getVisor() {
        return visor;
    }

    public static synchronized void setMapa(char[][] m) {
        mapa = m;
        if (visor != null && m != null) {
            try { visor.setMapa(m); } catch (Exception ignored) {}
        }
    }

    public static synchronized char[][] getMapa() {
        return mapa;
    }

    public static synchronized boolean isObstacle(int x, int y) {
        if (mapa == null) return false;
        if (y < 0 || y >= mapa.length || x < 0 || x >= mapa[0].length) return false;
        return isObstacleChar(mapa[y][x]);
    }

    private static boolean isObstacleChar(char c) {
        return c == 'O' || c == '-' || c == 'X' || c == 'x' || c == '#' || c == '*' || c == '1';
    }

    public static synchronized List<int[]> getRemainingRenos(int found) {
        List<int[]> list = new ArrayList<>();
        for (int i = found; i < RENOS_INICIALES.length; i++) {
            int[] r = RENOS_INICIALES[i];
            list.add(new int[]{r[0], r[1]});
        }
        return list;
    }

    public static synchronized void updateRenoPosition(int index, int x, int y) {
        if (index < 0 || index >= RENOS_INICIALES.length) return;
        RENOS_INICIALES[index] = new int[]{x, y};
        if (visor != null) {
            try {
                List<int[]> copia = new ArrayList<>();
                for (int[] r : RENOS_INICIALES) {
                    copia.add(new int[]{r[0], r[1]});
                }
                visor.setRenos(copia);
            } catch (Exception ignored) {}
        }
    }

    public static synchronized int[] getSantaPos() {
        return new int[]{SANTA_POS[0], SANTA_POS[1]};
    }
}
