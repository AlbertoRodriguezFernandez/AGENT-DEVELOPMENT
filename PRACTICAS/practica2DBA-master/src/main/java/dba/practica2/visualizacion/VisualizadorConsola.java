package dba.practica2.visualizacion;

import dba.practica2.mundo.Mundo;
import dba.practica2.agente.AgenteEstado;

public class VisualizadorConsola {
    private static final String CELDA_LIBRE = "⬜";
    private static final String CELDA_OBSTACULO = "⬛";
    private static final String AGENTE = "🔵";
    private static final String OBJETIVO = "🔴";
    private static final String AGENTE_EN_OBJETIVO = "🟢";

    public static void mostrarMapa(Mundo mundo, AgenteEstado agente, int objetivoX, int objetivoY) {
        System.out.println("\n" + "=".repeat(50));
        System.out.printf("MAPA %dx%d | Agente: (%d,%d) | Energía: %d | Estado: %s%n", 
                         mundo.getColumnas(), mundo.getFilas(),
                         agente.getX(), agente.getY(), agente.getEnergia(),
                         agente.isVivo() ? "VIVO" : "MUERTO");
        System.out.println("=".repeat(50));

        // Mostrar números de columna
        System.out.print("   ");
        for (int x = 0; x < mundo.getColumnas(); x++) {
            System.out.printf("%2d ", x);
        }
        System.out.println();

        // Mostrar el mapa fila por fila
        for (int y = 0; y < mundo.getFilas(); y++) {
            System.out.printf("%2d ", y); // Número de fila
            
            for (int x = 0; x < mundo.getColumnas(); x++) {
                String simbolo;
                
                // Determinar qué mostrar en esta posición
                if (agente.getX() == x && agente.getY() == y) {
                    if (x == objetivoX && y == objetivoY) {
                        simbolo = AGENTE_EN_OBJETIVO; // Agente en el objetivo
                    } else {
                        simbolo = AGENTE; // Posición del agente
                    }
                } else if (x == objetivoX && y == objetivoY) {
                    simbolo = OBJETIVO; // Objetivo
                } else if (mundo.esLibre(x, y)) {
                    simbolo = CELDA_LIBRE; // Celda libre
                } else {
                    simbolo = CELDA_OBSTACULO; // Obstáculo
                }
                
                System.out.print(simbolo + " ");
            }
            System.out.println();
        }

        // Mostrar leyenda
        System.out.println("\nLeyenda:");
        System.out.println(CELDA_LIBRE + " = Celda libre");
        System.out.println(CELDA_OBSTACULO + " = Obstáculo");
        System.out.println(AGENTE + " = Agente");
        System.out.println(OBJETIVO + " = Objetivo");
        System.out.println(AGENTE_EN_OBJETIVO + " = ¡Objetivo alcanzado!");

        // Mostrar distancia al objetivo
        int distancia = Math.abs(agente.getX() - objetivoX) + Math.abs(agente.getY() - objetivoY);
        System.out.printf("Distancia Manhattan al objetivo: %d%n", distancia);
        
        if (agente.getX() == objetivoX && agente.getY() == objetivoY) {
            System.out.println("🎉 ¡OBJETIVO ALCANZADO! 🎉");
        }
        
        System.out.println();
    }

    // Versión simplificada ASCII para compatibilidad
    public static void mostrarMapaASCII(Mundo mundo, AgenteEstado agente, int objetivoX, int objetivoY) {
        System.out.println("\n" + "=".repeat(50));
        System.out.printf("MAPA %dx%d | Agente: (%d,%d) | Energia: %d%n", 
                         mundo.getColumnas(), mundo.getFilas(),
                         agente.getX(), agente.getY(), agente.getEnergia());
        System.out.println("=".repeat(50));

        for (int y = 0; y < mundo.getFilas(); y++) {
            for (int x = 0; x < mundo.getColumnas(); x++) {
                char simbolo;
                
                if (agente.getX() == x && agente.getY() == y) {
                    if (x == objetivoX && y == objetivoY) {
                        simbolo = 'X'; // Agente en objetivo
                    } else {
                        simbolo = 'A'; // Agente
                    }
                } else if (x == objetivoX && y == objetivoY) {
                    simbolo = 'G'; // Goal (objetivo)
                } else if (mundo.esLibre(x, y)) {
                    simbolo = '.'; // Libre
                } else {
                    simbolo = '#'; // Obstáculo
                }
                
                System.out.print(simbolo + " ");
            }
            System.out.println();
        }
        
        System.out.println("Leyenda: . = libre, # = obstáculo, A = agente, G = objetivo, X = ¡objetivo alcanzado!");
        System.out.println();
    }
}
