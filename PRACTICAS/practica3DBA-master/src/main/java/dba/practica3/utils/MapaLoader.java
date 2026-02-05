package dba.practica3.utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utilidad para la carga de mapas y coordenadas desde ficheros de texto
 *
 * Proporciona métodos estáticos para:
 *  - cargar un mapa del entorno desde un fichero
 *  - cargar las coordenadas de los renos y de Santa Claus
 *
 */
public class MapaLoader {

    /**
     * Carga un mapa desde un fichero de texto.
     *
     * Cada línea del fichero representa una fila del mapa, y cada carácter una celda.
     *
     * @param ruta ruta al fichero del mapa
     * @return matriz bidimensional de caracteres que representa el mapa
     * @throws IOException si ocurre un error durante la lectura del fichero
     */
    public static char[][] cargarMapa(String ruta) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea;
            List<String> lineas = new ArrayList<>();
            while ((linea = br.readLine()) != null) {
                lineas.add(linea);
            }

            int filas = lineas.size();
            int columnas = lineas.get(0).length();
            char[][] mapa = new char[filas][columnas];

            for (int i = 0; i < filas; i++) {
                for (int j = 0; j < columnas; j++) {
                    mapa[i][j] = lineas.get(i).charAt(j);
                }
            }
            return mapa;
        }
    }


    /**
     * Carga las coordenadas de los renos y de Santa Claus desde un fichero.
     *
     * El fichero debe tener el formato:
     *  - RENO:x,y
     *  - SANTA:x,y
     *
     * @param ruta ruta al fichero de coordenadas
     * @return mapa con dos entradas: "RENOS" y "SANTA", asociadas a listas de coordenadas
     * @throws IOException si ocurre un error durante la lectura del fichero
     */
    public static Map<String, List<int[]>> cargarCoordenadas(String ruta) throws IOException {
        Map<String, List<int[]>> coordenadas = new HashMap<>();
        coordenadas.put("RENOS", new ArrayList<>());
        coordenadas.put("SANTA", new ArrayList<>());

        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split(":");
                String tipo = partes[0];
                String[] coords = partes[1].split(",");
                int x = Integer.parseInt(coords[0]);
                int y = Integer.parseInt(coords[1]);

                if ("RENO".equals(tipo)) {
                    coordenadas.get("RENOS").add(new int[]{x, y});
                } else if ("SANTA".equals(tipo)) {
                    coordenadas.get("SANTA").add(new int[]{x, y});
                }
            }
        }
        return coordenadas;
    }
}
