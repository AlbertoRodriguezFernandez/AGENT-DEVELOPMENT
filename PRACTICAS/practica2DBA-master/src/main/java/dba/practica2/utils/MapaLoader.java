package dba.practica2.utils;

import java.io.*;
import java.util.*;

public class MapaLoader {

    public static int[][] cargarMapa(String ruta) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            int filas = Integer.parseInt(br.readLine().trim());
            int columnas = Integer.parseInt(br.readLine().trim());
            int[][] mapa = new int[filas][columnas];

            for (int i = 0; i < filas; i++) {
                String[] valores = br.readLine().trim().split("\t");
                for (int j = 0; j < columnas; j++) {
                    mapa[i][j] = Integer.parseInt(valores[j]);
                }
            }
            return mapa;
        }
    }
}
