// java
package dba.practica3.visualizacion;

import javax.swing.*;
import java.awt.*;
import java.nio.file.*;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * Visualizador gráfico del mapa
 *
 * Dibuja un grid lógico de 100x100 y representa:
 *  - obstáculos / celdas libres
 *  - renos pendientes
 *  - Santa
 *  - el agente (con coordenadas fraccionales para animación)
 *
 */
public class VisualizadorMapa extends JFrame {
    // Forzamos un GRID_SIZE lógico de 100x100
    private static final int GRID_SIZE = 100;
    private static final int MAX_ANCHO_PIXELS = 800;
    private static final int MAX_ALTO_PIXELS = 800;
    // Aumentamos el tamaño mínimo de celda para que visualmente las celdas sean más grandes
    private static final int MIN_CELDA_PIXELS = 10;

    private static final Color COLOR_LIBRE = Color.WHITE;
    private static final Color COLOR_OBSTACULO = Color.BLACK;
    private static final Color COLOR_AGENTE = Color.BLUE;
    private static final Color COLOR_OBJETIVO_RENO = Color.RED;
    private static final Color COLOR_SANTA = Color.GREEN;
    private static final Color COLOR_GRID = Color.GRAY;

    private char[][] mapa;
    // almacena posición del agente en coordenadas lógicas (pueden ser fraccionales para animación)
    private double agenteX, agenteY;
    private int objetivoX, objetivoY;
    private List<int[]> renos;
    private int[] santa;
    // tamaño en pixels de cada celda lógica (se calcula en initializeUI)
    private int cellSize;
    // celdas visitadas (trail)
    private final Set<Long> visited = new HashSet<>();
    // celda actual (resaltada)
    private int currentCellX = -1, currentCellY = -1;

    private JPanel panelMapa;
    private JLabel labelInfo;


    /**
     * Construye el visualizador con un mapa inicial.
     *
     * @param mapa matriz de caracteres del mapa (obstáculos/celdas libres)
     */
    public VisualizadorMapa(char[][] mapa) {
        this.mapa = mapa;
        this.renos = new ArrayList<>();
        this.agenteX = -1.0;
        this.agenteY = -1.0;
        this.objetivoX = -1;
        this.objetivoY = -1;
        this.santa = new int[]{-1, -1};

        // No calculamos tamaño fijo aquí: lo haremos en paintComponent en tiempo de render
        initializeUI();
    }

    /**
     * Inicializa la ventana
     *  - crea el panel y sobrescribe paintComponent para dibujar el mapa
     *  - calcula el tamaño de celda
     */
    private void initializeUI() {
        setTitle("Visualizador de Misión - Rescate de Renos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        panelMapa = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujarMapa(g);
            }
        };

        // Calcular tamaño de celda para que el visualizador muestre un GRID_SIZE x GRID_SIZE lógico
        this.cellSize = Math.max(MIN_CELDA_PIXELS,
                Math.min(MAX_ANCHO_PIXELS / GRID_SIZE, MAX_ALTO_PIXELS / GRID_SIZE));
        int ancho = GRID_SIZE * this.cellSize;
        int alto = GRID_SIZE * this.cellSize;
        panelMapa.setPreferredSize(new Dimension(ancho, alto));

        JScrollPane scroll = new JScrollPane(panelMapa);
        labelInfo = new JLabel("Iniciando...", JLabel.CENTER);
        labelInfo.setFont(new Font("Arial", Font.BOLD, 14));

        add(scroll, BorderLayout.CENTER);
        add(labelInfo, BorderLayout.NORTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Dibuja el mapa y todos los elementos (trail, agente, renos, Santa)
     *
     * @param g contexto gráfico de Swing
     */
    private void dibujarMapa(Graphics g) {
        // Dibujar un GRID_SIZE x GRID_SIZE lógico; comprobar primero el mapa local, si existe
        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                boolean obst = false;
                // Comprobar mapa local del visor si está disponible
                try {
                    if (this.mapa != null && y < this.mapa.length && x < this.mapa[0].length) {
                        char c = this.mapa[y][x];
                        obst = (c == 'O' || c == '-' || c == 'X' || c == 'x' || c == '#' || c == '*' || c == '1');
                    } else {
                        // Fallback al manager central
                        obst = dba.practica3.visualizacion.VisualizadorManager.isObstacle(x, y);
                    }
                } catch (Exception ignored) {
                    obst = false;
                }
                // pintar celdas visitadas con color suave
                long key = ((long)x << 32) | (y & 0xffffffffL);
                if (visited.contains(key)) {
                    g.setColor(new Color(173, 216, 230)); // light blue
                } else {
                    g.setColor(obst ? COLOR_OBSTACULO : COLOR_LIBRE);
                }
                g.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
                g.setColor(COLOR_GRID);
                g.drawRect(x * cellSize, y * cellSize, cellSize, cellSize);
                // resaltar celda actual
                if (x == currentCellX && y == currentCellY) {
                    g.setColor(new Color(30, 144, 255, 80)); // semi-transparent dodger blue
                    g.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
                }
            }
        }

        // Dibujar a Santa si está definida
        if (santa != null && santa.length == 2 && santa[0] >= 0 && santa[1] >= 0) {
            g.setColor(COLOR_SANTA);
            g.fillOval(santa[0] * cellSize, santa[1] * cellSize, cellSize, cellSize);
        }

        // Dibujar Renos válidos
        g.setColor(COLOR_OBJETIVO_RENO);
        for (int[] reno : renos) {
            if (reno != null && reno.length == 2 && reno[0] >= 0 && reno[1] >= 0) {
                g.fillOval(reno[0] * cellSize, reno[1] * cellSize, cellSize, cellSize);
            }
        }

        // Dibujar Agente si está definido (clamp si fuera de rango)
        if (agenteX >= 0 || agenteY >= 0) {
            // posicion fraccional -> calcular pixel usando fracción
            double axf = agenteX;
            double ayf = agenteY;
            // clamp lógico a 0..GRID_SIZE-1
            double axClamped = Math.max(0.0, Math.min(GRID_SIZE - 1, axf));
            double ayClamped = Math.max(0.0, Math.min(GRID_SIZE - 1, ayf));
            g.setColor(COLOR_AGENTE);
            int px = (int)Math.round(axClamped * cellSize);
            int py = (int)Math.round(ayClamped * cellSize);
            // Dibujar un óvalo más pequeño que la celda para que se vea movimiento
            int size = (int)Math.max(1, cellSize * 0.8);
            // Centrar el óvalo dentro de la celda para que el movimiento se perciba alineado
            int offset = (cellSize - size) / 2;
            g.fillOval(px + offset, py + offset, size, size);
        }
    }


    /**
     * Texto de estado para la etiqueta superior.
     *
     * @return String formateado con posición, objetivo y renos restantes
     */
    private String getInfoText() {
        return String.format("Agente: (%.2f, %.2f) | Objetivo: (%d, %d) | Renos restantes: %d",
                agenteX, agenteY, objetivoX, objetivoY, renos.size());
    }

    /**
     * Actualiza el estado mostrado por el visor y fuerza un repaint
     *
     * - Guarda la posición del agente
     * - Redondea a celda entera para
     *    marcar la celda actual
     *    guardar la traza en visite
     *
     * @param agX posición X del agente (puede ser fraccional)
     * @param agY posición Y del agente (puede ser fraccional)
     * @param objX objetivo X (-1 si no aplica)
     * @param objY objetivo Y (-1 si no aplica)
     * @param renos lista de renos a dibujar
     * @param santa coordenadas {x,y} de Santa
     */
    public void actualizar(double agX, double agY, int objX, int objY, List<int[]> renos, int[] santa) {
         this.agenteX = agX;
         this.agenteY = agY;
         // registrar celda actual y trail
         // Usar round para que la traza coincida con el centro de la celda y no marque diagonales
         int cx = (int)Math.round(agX);
         int cy = (int)Math.round(agY);
         if (cx >= 0 && cy >= 0 && cx < GRID_SIZE && cy < GRID_SIZE) {
             currentCellX = cx; currentCellY = cy;
             visited.add(((long)cx << 32) | (cy & 0xffffffffL));
         }
        this.objetivoX = objX;
        this.objetivoY = objY;
        this.renos = new ArrayList<>(renos);
        this.santa = (santa != null) ? new int[]{santa[0], santa[1]} : new int[]{-1, -1};
        labelInfo.setText(getInfoText());
        panelMapa.repaint();
    }

    /**
     * Sustituye el mapa actual por uno nuevo y repinta
     *
     * Normalmente lo llama VisualizadorManager cuando se carga el mapa o cambia
     *
     * @param nuevoMapa matriz del mapa
     */
    public synchronized void setMapa(char[][] nuevoMapa) {
        if (nuevoMapa == null) return;
        this.mapa = nuevoMapa;
        // Recalcular preferred size en base a GRID_SIZE y cellSize
        int ancho = GRID_SIZE * this.cellSize;
        int alto = GRID_SIZE * this.cellSize;
        panelMapa.setPreferredSize(new Dimension(ancho, alto));
        panelMapa.revalidate();
        panelMapa.repaint();
    }

    /**
     * Actualiza la lista de renos que se dibuja en pantalla
     *
     * @param nuevosRenos lista de coordenadas {x,y}
     */
    public synchronized void setRenos(java.util.List<int[]> nuevosRenos) {
        if (nuevosRenos == null) return;
        this.renos = new ArrayList<>();
        for (int[] r : nuevosRenos) {
            if (r != null && r.length >= 2) this.renos.add(new int[]{r[0], r[1]});
        }
        panelMapa.repaint();
    }

    // --- Utilidades de carga y main ---

    /**
     * Carga un mapa desde fichero de texto y lo convierte a matriz de chars
     *
     * - Ignora líneas vacías
     * - Elimina '\r'
     * - Rellena con '.' las columnas faltantes si hay líneas más cortas
     *
     * @param ruta ruta del fichero del mapa
     * @return matriz de caracteres del mapa
     * @throws IOException si no se puede leer el fichero o está vacío
     */
    private static char[][] cargarMapaDesdeArchivo(String ruta) throws IOException {
        List<String> lineasRaw = Files.readAllLines(Paths.get(ruta));
        List<String> lineas = new ArrayList<>();
        int maxCols = 0;

        // Normaliza: quita `\r`, ignora líneas vacías y espacios de cola
        for (String l : lineasRaw) {
            if (l == null) continue;
            String limpia = l.replace("\r", "");
            if (limpia.trim().isEmpty()) continue; // salta líneas vacías
            // no hacemos trim() completo para no perder obstáculos, solo recortamos espacios al final
            int end = limpia.length();
            while (end > 0 && Character.isWhitespace(limpia.charAt(end - 1))) end--;
            limpia = limpia.substring(0, end);
            lineas.add(limpia);
            maxCols = Math.max(maxCols, limpia.length());
        }

        if (lineas.isEmpty()) throw new IOException("Mapa vacío");

        char[][] grid = new char[lineas.size()][maxCols];
        for (int y = 0; y < lineas.size(); y++) {
            String linea = lineas.get(y);
            for (int x = 0; x < maxCols; x++) {
                char c = (x < linea.length()) ? linea.charAt(x) : '.'; // rellena faltantes como libre
                grid[y][x] = c;
            }
        }
        return grid;
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                String ruta = (args != null && args.length > 0)
                        ? args[0]
                        : "src/main/resources/100x100-conObstaculos.txt";
                char[][] mapa = cargarMapaDesdeArchivo(ruta);
                VisualizadorMapa visor = new VisualizadorMapa(mapa);
                // Posiciones demo opcionales
                visor.actualizar(2, 2, 10, 10, List.of(new int[]{5, 5}, new int[]{15, 20}), new int[]{30, 30});
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Error cargando mapa: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
