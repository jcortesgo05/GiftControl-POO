package Persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;


public class Archivos {
    private static Path carpeta = Paths.get("datos");

    public static void setCarpeta(Path nuevaCarpeta) {
        carpeta = nuevaCarpeta;
    }

    public static Path getCarpeta() {
        return carpeta;
    }

    public static boolean existe(String archivo) {
        return Files.exists(carpeta.resolve(archivo));
    }

    public static void guardar(String archivo, List<? extends Persistible> objetos) throws IOException {
        List<String> lineas = new ArrayList<>();
        for (Persistible p : objetos) {
            lineas.add(p.toCSV());
        }
        guardarLineas(archivo, lineas);
    }

    public static void guardarLineas(String archivo, List<String> lineas) throws IOException {
        Files.createDirectories(carpeta);
        Path destino = carpeta.resolve(archivo);
        Path temporal = carpeta.resolve(archivo + ".tmp");
        Files.write(temporal, lineas, StandardCharsets.UTF_8);
        // Se escribe primero un temporal para no dañar el archivo si algo falla a la mitad.
        Files.move(temporal, destino, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    public static List<String[]> leer(String archivo) throws IOException {
        List<String[]> filas = new ArrayList<>();
        Path origen = carpeta.resolve(archivo);
        if (Files.exists(origen)) {
            for (String linea : Files.readAllLines(origen, StandardCharsets.UTF_8)) {
                if (!linea.isBlank()) {
                    filas.add(linea.split(";", -1));
                }
            }
        }
        return filas;
    }
}
