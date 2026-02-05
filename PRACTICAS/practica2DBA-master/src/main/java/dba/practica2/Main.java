package dba.practica2;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentController;
import jade.wrapper.ContainerController;
import dba.practica2.mundo.Mundo;
import dba.practica2.entorno.Entorno;
import dba.practica2.agente.*;
import dba.practica2.utils.MapaLoader;
import dba.practica2.visualizacion.VisualizadorMapa;

public class Main {
    public static void main(String[] args) throws Exception {
        // Determinar qué mapa cargar
        String nombreMapa = "mapWithComplexObstacle1.txt"; // Por defecto
        
        // Si se proporciona un tercer argumento, usarlo como nombre del mapa
        if (args.length >= 3) {
            nombreMapa = args[2];
            // Añadir extensión .txt si no la tiene
            if (!nombreMapa.endsWith(".txt")) {
                nombreMapa += ".txt";
            }
            System.out.println("[MAIN] Cargando mapa personalizado: " + nombreMapa);
        } else {
            System.out.println("[MAIN] Usando mapa por defecto: " + nombreMapa);
        }
        
        // Cargar el mapa especificado
        int[][] mapa = MapaLoader.cargarMapa("src/main/resources/" + nombreMapa);
        Mundo mundo = new Mundo(mapa);

        // Valores por defecto de estado inicial
        int startX = 0;
        int startY = 0;
        int energiaInicial = 1000;

        // Configurar el objetivo desde argumentos o usar valores por defecto
        int objetivoX;
        int objetivoY;
        int modoRTA = 1; // Por defecto, usa el primer mejor (RTA* clásico)
        
        if (args.length >= 2) {
            // Si se proporcionan argumentos, usarlos
            try {
                objetivoX = Integer.parseInt(args[0]);
                objetivoY = Integer.parseInt(args[1]);
                System.out.println("[MAIN] Objetivo configurado desde argumentos: (" + objetivoX + ", " + objetivoY + ")");
                
                // Validar que el objetivo esté dentro de los límites
                if (objetivoX < 0 || objetivoX >= mundo.getColumnas() || 
                    objetivoY < 0 || objetivoY >= mundo.getFilas()) {
                    System.err.println("[ERROR] Objetivo fuera de los límites del mapa. Usando esquina inferior derecha.");
                    objetivoX = mundo.getColumnas() - 1;
                    objetivoY = mundo.getFilas() - 1;
                }
                
                // Advertir si el objetivo no es libre
                if (!mundo.esLibre(objetivoX, objetivoY)) {
                    System.err.println("[ADVERTENCIA] El objetivo (" + objetivoX + ", " + objetivoY + ") no es una celda libre!");
                }
            } catch (NumberFormatException e) {
                System.err.println("[ERROR] Los argumentos deben ser números enteros. Usando esquina inferior derecha.");
                objetivoX = mundo.getColumnas() - 1;
                objetivoY = mundo.getFilas() - 1;
            }
        } else {
            // Usar esquina inferior derecha por defecto
            objetivoX = mundo.getColumnas() - 1;
            objetivoY = mundo.getFilas() - 1;
            System.out.println("[MAIN] Usando objetivo por defecto (esquina inferior derecha)");
        }
        
        // Configurar el modo RTA* (cuarto parámetro)
        if (args.length >= 4) {
            try {
                modoRTA = Integer.parseInt(args[3]);
                if (modoRTA != 1 && modoRTA != 2) {
                    System.err.println("[ADVERTENCIA] Modo RTA* debe ser 1 o 2. Usando modo 1 (primer mejor)");
                    modoRTA = 1;
                }
            } catch (NumberFormatException e) {
                System.err.println("[ERROR] El modo RTA* debe ser un número entero (1 o 2). Usando modo 1.");
                modoRTA = 1;
            }
        }
        
        // Configurar posición inicial y energía (quinto, sexto y séptimo parámetros)
        if (args.length >= 7) {
            try {
                startX = Integer.parseInt(args[4]);
                startY = Integer.parseInt(args[5]);
                energiaInicial = Integer.parseInt(args[6]);

                // Validaciones
                if (startX < 0 || startX >= mundo.getColumnas() || startY < 0 || startY >= mundo.getFilas()) {
                    System.err.println("[ADVERTENCIA] Posición inicial fuera de límites. Usando (0,0).");
                    startX = 0; startY = 0;
                } else if (!mundo.esLibre(startX, startY)) {
                    System.err.println("[ADVERTENCIA] La posición inicial ("+startX+","+startY+") no es libre. Usando (0,0).");
                    startX = 0; startY = 0;
                }
                if (energiaInicial <= 0) {
                    System.err.println("[ADVERTENCIA] Energía inicial debe ser > 0. Usando 1000.");
                    energiaInicial = 1000;
                }
            } catch (NumberFormatException e) {
                System.err.println("[ADVERTENCIA] x0, y0 y energía deben ser enteros. Usando (0,0) y 1000.");
                startX = 0; startY = 0; energiaInicial = 1000;
            }
        }

        Entorno entorno = new Entorno(mundo);
        AgenteEstado estado = new AgenteEstado(startX, startY, energiaInicial);

        System.out.println("[MAIN] Dimensiones del mapa: " + mundo.getColumnas() + "x" + mundo.getFilas());
        System.out.println("[MAIN] Posición inicial del agente: ("+startX+", "+startY+")");
        System.out.println("[MAIN] Energía inicial del agente: " + energiaInicial);
        System.out.println("[MAIN] Objetivo establecido en: (" + objetivoX + ", " + objetivoY + ")");
        System.out.println("[MAIN] Objetivo es libre: " + mundo.esLibre(objetivoX, objetivoY));
        System.out.println("[MAIN] Modo RTA*: " + (modoRTA == 1 ? "Primer mejor (RTA* clásico)" : "Segundo mejor (LRTA*)"));
        System.out.println();
        System.out.println("[MAIN] === USO ===");
        System.out.println("[MAIN] java -cp \"target/classes:lib/jade.jar\" dba.practica2.Main [objetivoX] [objetivoY] [nombreMapa] [modoRTA] [xInicial] [yInicial] [energia]");
        System.out.println("[MAIN]   modoRTA: 1=primer mejor (defecto), 2=segundo mejor");
        System.out.println("[MAIN]   xInicial, yInicial y energia son opcionales; por defecto (0,0) y 1000");
        System.out.println();
        System.out.println("[MAIN] === EJEMPLOS ===");
        System.out.println("[MAIN] # Sin argumentos (mapa por defecto, objetivo esquina, modo 1, inicio (0,0), energía 1000):");
        System.out.println("[MAIN]   java -cp \"target/classes:lib/jade.jar\" dba.practica2.Main");
        System.out.println();
        System.out.println("[MAIN] # Con objetivo personalizado:");
        System.out.println("[MAIN]   java -cp \"target/classes:lib/jade.jar\" dba.practica2.Main 5 5");
        System.out.println();
        System.out.println("[MAIN] # Con objetivo y mapa personalizado:");
        System.out.println("[MAIN]   java -cp \"target/classes:lib/jade.jar\" dba.practica2.Main 9 9 mapWithoutObstacle");
        System.out.println();
        System.out.println("[MAIN] # Con modo LRTA* (segundo mejor):");
        System.out.println("[MAIN]   java -cp \"target/classes:lib/jade.jar\" dba.practica2.Main 9 7 mapWithDiagonalWall 2");
        System.out.println();
        System.out.println("[MAIN] # Con inicio y energía personalizados:");
        System.out.println("[MAIN]   java -cp \"target/classes:lib/jade.jar\" dba.practica2.Main 9 7 mapWithDiagonalWall 2 0 0 500");
        System.out.println();
        System.out.println("[MAIN] === MAPAS DISPONIBLES ===");
        System.out.println("[MAIN]   - mapTestAntonio");
        System.out.println("[MAIN]   - mapWithoutObstacle");
        System.out.println("[MAIN]   - mapWithHorizontalWall");
        System.out.println("[MAIN]   - mapWithVerticalWall");
        System.out.println("[MAIN]   - mapWithDiagonalWall");
        System.out.println("[MAIN]   - mapWithComplexObstacle1");
        System.out.println("[MAIN]   - mapWithComplexObstacle2");
        System.out.println("[MAIN]   - mapWithComplexObstacle3");
        System.out.println("[MAIN]   - mapWithComplexObstacle4");
        System.out.println();

        // Crear y mostrar visualizador gráfico con el objetivo correcto
        try {
            VisualizadorMapa visualizador = VisualizadorMapa.mostrar(mundo, estado, objetivoX, objetivoY);
        } catch (Exception e) {
            // Silencioso si falla la visualización gráfica
        }

        // Configurar JADE
        Runtime rt = Runtime.instance();
        Profile p = new ProfileImpl();
        p.setParameter(Profile.GUI, "false");
        ContainerController cc = rt.createMainContainer(p);

        // Pasar entorno, estado, mundo, las coordenadas del objetivo Y el modo RTA* al agente
        Object[] argumentos = new Object[]{entorno, estado, mundo, objetivoX, objetivoY, modoRTA};
        AgentController ag = cc.createNewAgent("AgenteRTA", AgenteMovil.class.getName(), argumentos);
        ag.start();
    }
}
