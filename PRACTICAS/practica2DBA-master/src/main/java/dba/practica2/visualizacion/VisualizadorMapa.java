package dba.practica2.visualizacion;

import dba.practica2.mundo.Mundo;
import dba.practica2.agente.AgenteEstado;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VisualizadorMapa extends JFrame {
    private int tamañoCelda; // calculado en base al mapa
    private static final int MAX_ANCHO_PIXELS = 800; // área máxima destinada al mapa
    private static final int MAX_ALTO_PIXELS = 800;
    private static final int MIN_CELDA_PIXELS = 4;   // tamaño mínimo para evitar 0

    private static final Color COLOR_LIBRE = Color.WHITE;
    private static final Color COLOR_OBSTACULO = Color.BLACK;
    private static final Color COLOR_AGENTE = Color.BLUE;
    private static final Color COLOR_OBJETIVO = Color.RED;
    private static final Color COLOR_GRID = Color.GRAY;

    private Mundo mundo;
    private AgenteEstado agente;
    private int objetivoX, objetivoY;
    private JPanel panelMapa;
    private JLabel labelInfo;
    private Timer timer;

    public VisualizadorMapa(Mundo mundo, AgenteEstado agente, int objetivoX, int objetivoY) {
        this.mundo = mundo;
        this.agente = agente;
        this.objetivoX = objetivoX;
        this.objetivoY = objetivoY;
        
        calcularTamañoCelda();
        initializeUI();
        startAutoRefresh();
    }

    private void calcularTamañoCelda() {
        // Calcula un tamaño de celda que permita ver todo el mapa dentro de MAX_ANCHO/ALTO
        int cols = mundo.getColumnas();
        int filas = mundo.getFilas();
        int tamañoPorAncho = Math.max(MIN_CELDA_PIXELS, MAX_ANCHO_PIXELS / Math.max(1, cols));
        int tamañoPorAlto = Math.max(MIN_CELDA_PIXELS, MAX_ALTO_PIXELS / Math.max(1, filas));
        tamañoCelda = Math.min(tamañoPorAncho, tamañoPorAlto);
        // Garantizamos que no exceda 60 para evitar celdas gigantes en mapas pequeños
        tamañoCelda = Math.min(tamañoCelda, 60);
    }

    private void initializeUI() {
        setTitle("Visualizador RTA* - Agente Móvil");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel principal del mapa
        panelMapa = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujarMapa(g);
            }
        };
        
        int ancho = mundo.getColumnas() * tamañoCelda;
        int alto = mundo.getFilas() * tamañoCelda;
        panelMapa.setPreferredSize(new Dimension(ancho, alto));
        panelMapa.setBackground(Color.LIGHT_GRAY);

        // Añadimos el panel dentro de un scroll por si el usuario quiere ampliar ventana
        JScrollPane scroll = new JScrollPane(panelMapa);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        // Panel de información
        labelInfo = new JLabel(getInfoText(), JLabel.CENTER);
        labelInfo.setFont(new Font("Arial", Font.BOLD, 14));
        labelInfo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Layout
        add(scroll, BorderLayout.CENTER);
        add(labelInfo, BorderLayout.NORTH);

        pack();
        setLocationRelativeTo(null);
    }

    private void dibujarMapa(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Dibujar celdas del mapa
        for (int y = 0; y < mundo.getFilas(); y++) {
            for (int x = 0; x < mundo.getColumnas(); x++) {
                int pixelX = x * tamañoCelda;
                int pixelY = y * tamañoCelda;

                // Color de la celda según el tipo
                Color colorCelda = mundo.esLibre(x, y) ? COLOR_LIBRE : COLOR_OBSTACULO;

                // Dibujar celda
                g2d.setColor(colorCelda);
                g2d.fillRect(pixelX, pixelY, tamañoCelda, tamañoCelda);

                // Dibujar borde de la celda
                g2d.setColor(COLOR_GRID);
                g2d.drawRect(pixelX, pixelY, tamañoCelda, tamañoCelda);
            }
        }

        // Dibujar objetivo
        int objPixelX = objetivoX * tamañoCelda;
        int objPixelY = objetivoY * tamañoCelda;
        int margenObj = Math.max(2, tamañoCelda / 6);
        g2d.setColor(COLOR_OBJETIVO);
        g2d.fillOval(objPixelX + margenObj, objPixelY + margenObj, tamañoCelda - 2 * margenObj, tamañoCelda - 2 * margenObj);
        g2d.setColor(Color.DARK_GRAY);
        g2d.drawOval(objPixelX + margenObj, objPixelY + margenObj, tamañoCelda - 2 * margenObj, tamañoCelda - 2 * margenObj);

        // Dibujar agente
        int agentePixelX = agente.getX() * tamañoCelda;
        int agentePixelY = agente.getY() * tamañoCelda;
        int margenAg = Math.max(2, tamañoCelda / 10);
        g2d.setColor(COLOR_AGENTE);
        g2d.fillOval(agentePixelX + margenAg, agentePixelY + margenAg, tamañoCelda - 2 * margenAg, tamañoCelda - 2 * margenAg);
        g2d.setColor(Color.DARK_GRAY);
        g2d.drawOval(agentePixelX + margenAg, agentePixelY + margenAg, tamañoCelda - 2 * margenAg, tamañoCelda - 2 * margenAg);
    }

    private String getInfoText() {
        String estado = agente.isVivo() ? "VIVO" : "MUERTO";
        boolean enObjetivo = (agente.getX() == objetivoX && agente.getY() == objetivoY);
        String objetivo = enObjetivo ? "¡OBJETIVO ALCANZADO!" : "Navegando...";
        return String.format("Agente: (%d, %d) | Energía: %d | Estado: %s | %s | Celda=%dpx",
                            agente.getX(), agente.getY(), agente.getEnergia(), estado, objetivo, tamañoCelda);
    }

    private void startAutoRefresh() {
        timer = new Timer(500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                labelInfo.setText(getInfoText());
                panelMapa.repaint();
                if (!agente.isVivo() || (agente.getX() == objetivoX && agente.getY() == objetivoY)) {
                    timer.stop();
                    String mensaje = !agente.isVivo() ? "El agente ha muerto. Simulación terminada." : "¡Objetivo alcanzado! Simulación completada.";
                    JOptionPane.showMessageDialog(VisualizadorMapa.this, mensaje, "Simulación Finalizada", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        timer.start();
    }

    public void actualizarObjetivo(int nuevoX, int nuevoY) {
        this.objetivoX = nuevoX;
        this.objetivoY = nuevoY;
        repaint();
    }

    public void cerrar() {
        if (timer != null) timer.stop();
        dispose();
    }

    public static VisualizadorMapa mostrar(Mundo mundo, AgenteEstado agente, int objetivoX, int objetivoY) {
        VisualizadorMapa visualizador = new VisualizadorMapa(mundo, agente, objetivoX, objetivoY);
        visualizador.setVisible(true);
        return visualizador;
    }
}
