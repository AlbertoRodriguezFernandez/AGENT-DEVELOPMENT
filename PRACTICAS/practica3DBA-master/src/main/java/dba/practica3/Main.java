// java
package dba.practica3;

import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentController;
import jade.wrapper.ContainerController;

import javax.swing.SwingUtilities;
import dba.practica3.visualizacion.VisualizadorMapa;
import dba.practica3.visualizacion.VisualizadorManager;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {
        // Determinar tipo de mapa según argumentos
        boolean conObstaculos = false; // por defecto, sin obstáculos
        if (args != null) {
            for (String a : args) {
                if ("--con-obstaculos".equalsIgnoreCase(a) || "-con".equalsIgnoreCase(a)) {
                    conObstaculos = true;
                }
                if ("--sin-obstaculos".equalsIgnoreCase(a) || "-sin".equalsIgnoreCase(a)) {
                    conObstaculos = false;
                }
            }
        }

        // Elegir paths según el tipo de mapa
        String mapaPath = conObstaculos
                ? "src/main/resources/100x100-conObstaculos.txt"
                : "src/main/resources/100x100-sinObstaculos.txt";
        String coordenadasPath = "src/main/resources/Coordenadas.txt"; // se mantiene, aunque no se parsea estructurado aún

        // Configurar renos del visualizador según el mapa elegido
        VisualizadorManager.configurarRenosParaMapa(conObstaculos);
        // Informar por consola para depuración
        System.out.println("[Main] Usando mapa " + (conObstaculos ? "CON obstaculos" : "SIN obstaculos"));

        // Cargar mapa para el visor
        final char[][] mapa;
        try {
            mapa = cargarMapaDesdeArchivo(mapaPath);
        } catch (IOException e) {
            System.err.println("Error cargando mapa: " + e.getMessage());
            return;
        }

        // Registrar mapa en el manager
        VisualizadorManager.setMapa(mapa);

        // Crear visor
        SwingUtilities.invokeLater(() -> {
            try {
                VisualizadorMapa visor = new VisualizadorMapa(mapa);
                VisualizadorManager.setVisor(visor);
                visor.actualizar(
                        -1, -1,
                        -1, -1,
                        VisualizadorManager.getRemainingRenos(0),
                        VisualizadorManager.getSantaPos()
                );
            } catch (Exception e) {
                System.err.println("Error inicializando visor: " + e.getMessage());
            }
        });

        // Arrancar JADE y agentes
        try {
            Runtime rt = Runtime.instance();
            Profile p = new ProfileImpl();
            p.setParameter(Profile.GUI, "true");
            ContainerController mainContainer = rt.createMainContainer(p);

            AgentController elfo = mainContainer.createNewAgent(
                    "elfo",
                    "dba.practica3.agente.AgenteElfoTraductor",
                    null
            );

            AgentController santa = mainContainer.createNewAgent(
                    "santa",
                    "dba.practica3.agente.AgenteSantaClaus",
                    null
            );

            // Pasar flag de obstáculos a Rudolph para que use el mismo conjunto de renos que el visualizador
            AgentController rudolph = mainContainer.createNewAgent(
                    "rudolph",
                    "dba.practica3.agente.AgenteRudolph",
                    new Object[]{Boolean.valueOf(conObstaculos)}
            );

            AgentController buscador = mainContainer.createNewAgent(
                    "buscador",
                    "dba.practica3.agente.AgenteBuscador",
                    null
            );

            santa.start();
            rudolph.start();
            try { Thread.sleep(350); } catch (InterruptedException ignored) {}
            elfo.start();
            try { Thread.sleep(200); } catch (InterruptedException ignored) {}
            buscador.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Método para cargar el mapa desde el archivo
    private static char[][] cargarMapaDesdeArchivo(String ruta) throws IOException {
        List<String> lineasRaw = Files.readAllLines(Paths.get(ruta));
        List<String> lineas = new ArrayList<>();

        for (String l : lineasRaw) {
            if (l == null) continue;
            String limpia = l.replace("\r", "").trim();
            if (limpia.isEmpty()) continue;
            lineas.add(limpia);
        }

        if (lineas.isEmpty()) {
            throw new IOException("Mapa vacío");
        }

        int startIndex = 0;
        if (lineas.size() >= 2) {
            try {
                Integer.parseInt(lineas.get(0));
                Integer.parseInt(lineas.get(1));
                startIndex = 2;
            } catch (NumberFormatException ignored) {
            }
        }

        boolean numericTokens = false;
        for (int i = startIndex; i < Math.min(lineas.size(), startIndex + 3); i++) {
            String[] tokens = lineas.get(i).split("\\s+");
            if (tokens.length > 1) {
                boolean allInt = true;
                for (String t : tokens) {
                    try {
                        Integer.parseInt(t);
                    } catch (NumberFormatException e) {
                        allInt = false;
                        break;
                    }
                }
                if (allInt) {
                    numericTokens = true;
                    break;
                }
            }
        }

        if (numericTokens) {
            List<int[]> filasTokens = new ArrayList<>();
            int maxCols = 0;
            for (int i = startIndex; i < lineas.size(); i++) {
                String[] tokens = lineas.get(i).split("\\s+");
                int[] row = new int[tokens.length];
                for (int j = 0; j < tokens.length; j++) {
                    try {
                        row[j] = Integer.parseInt(tokens[j]);
                    } catch (NumberFormatException e) {
                        row[j] = 0;
                    }
                }
                filasTokens.add(row);
                maxCols = Math.max(maxCols, row.length);
            }
            int filas = filasTokens.size();
            int gridRows = filas;
            int gridCols = maxCols;
            char[][] grid = new char[gridRows][gridCols];
            for (int y = 0; y < gridRows; y++) {
                for (int x = 0; x < gridCols; x++) {
                    grid[y][x] = '.';
                }
            }
            for (int y = 0; y < filasTokens.size(); y++) {
                int[] row = filasTokens.get(y);
                for (int x = 0; x < row.length; x++) {
                    if (row[x] == -1) {
                        grid[y][x] = 'O';
                    } else {
                        grid[y][x] = '.';
                    }
                }
            }
            return grid;
        }

        int maxCols = 0;
        for (String l : lineas) {
            maxCols = Math.max(maxCols, l.length());
        }
        char[][] grid = new char[lineas.size()][maxCols];
        for (int y = 0; y < lineas.size(); y++) {
            String linea = lineas.get(y);
            for (int x = 0; x < maxCols; x++) {
                char c = (x < linea.length()) ? linea.charAt(x) : '.';
                grid[y][x] = c;
            }
        }
        return grid;
    }
}
