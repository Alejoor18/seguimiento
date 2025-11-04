package com.app.estudiante.repository;

import com.app.estudiante.model.Estudiante;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio simple con persistencia en CSV (sin comillas escapadas).
 * Asume que los campos no contienen comas.
 */
public class EstudianteRepository {
    private final Path csvPath;

    public EstudianteRepository(Path csvPath) {
        this.csvPath = csvPath;
        try {
            if (!Files.exists(csvPath.getParent())) {
                Files.createDirectories(csvPath.getParent());
            }
            if (!Files.exists(csvPath)) {
                Files.createFile(csvPath);
                Files.writeString(csvPath, "id,nombre,email,edad\n", StandardCharsets.UTF_8, StandardOpenOption.WRITE);
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo inicializar el archivo CSV", e);
        }
    }

    public List<Estudiante> listar() {
        List<Estudiante> out = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; } // saltar encabezado
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 4) {
                    try {
                        int id = Integer.parseInt(parts[0].trim());
                        String nombre = parts[1].trim();
                        String email = parts[2].trim();
                        int edad = Integer.parseInt(parts[3].trim());
                        out.add(new Estudiante(id, nombre, email, edad));
                    } catch (NumberFormatException nfe) {
                        // Línea corrupta: la ignoramos en silencio
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return out;
    }

    public void guardar(Estudiante e) {
        List<Estudiante> all = listar();
        boolean updated = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == e.getId()) {
                all.set(i, e);
                updated = true;
                break;
            }
        }
        if (!updated) {
            all.add(e);
        }
        escribirTodo(all);
    }

    public void eliminar(int id) {
        List<Estudiante> all = listar();
        all.removeIf(x -> x.getId() == id);
        escribirTodo(all);
    }

    public int nextId() {
        int max = 0;
        for (Estudiante e : listar()) {
            if (e.getId() > max) max = e.getId();
        }
        return max + 1;
    }

    private void escribirTodo(List<Estudiante> list) {
        try (BufferedWriter bw = Files.newBufferedWriter(csvPath, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING)) {
            bw.write("id,nombre,email,edad\n");
            for (Estudiante e : list) {
                bw.write(e.getId() + "," + sanitize(e.getNombre()) + "," + sanitize(e.getEmail()) + "," + e.getEdad());
                bw.write("\n");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String sanitize(String s) {
        if (s == null) return "";
        // Quitamos comas para no romper el CSV simple
        return s.replace(",", " ");
    }
}
