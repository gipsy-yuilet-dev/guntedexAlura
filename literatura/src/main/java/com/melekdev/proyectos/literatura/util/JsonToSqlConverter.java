package com.melekdev.proyectos.literatura.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.melekdev.proyectos.literatura.model.Autor;
import com.melekdev.proyectos.literatura.model.AutorRecord;
import com.melekdev.proyectos.literatura.model.Idioma;
import com.melekdev.proyectos.literatura.model.Libro;
import com.melekdev.proyectos.literatura.model.LibroRecord;
import com.melekdev.proyectos.literatura.service.AutorService;
import com.melekdev.proyectos.literatura.service.LibroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Utilidad para convertir datos de JSON a SQL e importarlos a la base de datos
 */
@Component
public class JsonToSqlConverter {

    private final AutorService autorService;
    private final LibroService libroService;
    private final ObjectMapper objectMapper;

    @Autowired
    public JsonToSqlConverter(AutorService autorService, LibroService libroService, ObjectMapper objectMapper) {
        this.autorService = autorService;
        this.libroService = libroService;
        this.objectMapper = objectMapper;
    }

    /**
     * Importa datos desde un archivo JSON a la base de datos
     * @param jsonFilePath Ruta del archivo JSON
     * @return Número de registros importados
     */
    public int importarDatosDesdeJson(String jsonFilePath) {
        try {
            String jsonContent = new String(Files.readAllBytes(Paths.get(jsonFilePath)));
            JsonNode rootNode = objectMapper.readTree(jsonContent);
            
            // Procesar el JSON y extraer libros y autores
            List<Map<String, Object>> librosData = procesarJsonGutendex(rootNode);
            int registrosImportados = 0;
            
            // Importar cada libro y su autor a la base de datos
            for (Map<String, Object> libroData : librosData) {
                String titulo = (String) libroData.get("titulo");
                String nombreAutor = (String) libroData.get("autor");
                Integer fechaNacimiento = (Integer) libroData.get("fechaNacimiento");
                Integer fechaFallecimiento = (Integer) libroData.get("fechaFallecimiento");
                String idioma = (String) libroData.get("idioma");
                Integer descargas = (Integer) libroData.get("descargas");
                
                // Verificar si el libro ya existe
                Optional<Libro> libroExistente = libroService.obtenerLibroPorNombre(titulo);
                if (libroExistente.isPresent()) {
                    System.out.println("El libro '" + titulo + "' ya existe en la base de datos.");
                    continue;
                }
                
                // Buscar o crear el autor
                Autor autor;
                Optional<Autor> autorExistente = autorService.obtenerAutorPorNombre(nombreAutor);
                if (autorExistente.isPresent()) {
                    autor = autorExistente.get();
                } else {
                    autor = new Autor();
                    autor.setNombre(nombreAutor);
                    autor.setFechaNacimiento(fechaNacimiento);
                    autor.setFechaFallecimiento(fechaFallecimiento);
                    autorService.guardarAutor(autor);
                    System.out.println("Autor creado: " + nombreAutor);
                }
                
                // Crear y guardar el libro
                Libro libro = new Libro();
                libro.setTitulo(titulo);
                libro.setAutor(autor);
                libro.setIdioma(Idioma.stringToEnum(idioma));
                libro.setNumeroDeDescargas(descargas);
                libroService.guardarLibro(libro);
                
                System.out.println("Libro importado: " + titulo);
                registrosImportados++;
            }
            
            return registrosImportados;
        } catch (IOException e) {
            System.err.println("Error al importar datos desde JSON: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }
    
    /**
     * Genera un script SQL a partir de un archivo JSON
     * @param jsonFilePath Ruta del archivo JSON
     * @param sqlOutputPath Ruta donde se guardará el script SQL
     * @return true si se generó correctamente, false en caso contrario
     */
    public boolean generarScriptSql(String jsonFilePath, String sqlOutputPath) {
        try {
            String jsonContent = new String(Files.readAllBytes(Paths.get(jsonFilePath)));
            JsonNode rootNode = objectMapper.readTree(jsonContent);
            
            // Procesar el JSON y extraer libros y autores
            List<Map<String, Object>> librosData = procesarJsonGutendex(rootNode);
            
            // Generar el script SQL
            try (PrintWriter writer = new PrintWriter(new FileWriter(sqlOutputPath))) {
                writer.println("-- Script generado automáticamente para importar datos de guntedex.json");
                writer.println("-- Tablas: autores y libros");
                writer.println();
                writer.println("-- Conectar a la base de datos");
                writer.println("\\c literatura_db;");
                writer.println();
                writer.println("-- Desactivar restricciones de clave foránea temporalmente");
                writer.println("SET session_replication_role = 'replica';");
                writer.println();
                
                // Mapeo para evitar duplicados de autores
                Map<String, Map<String, Object>> autoresMap = new HashMap<>();
                for (Map<String, Object> libroData : librosData) {
                    String nombreAutor = (String) libroData.get("autor");
                    if (!autoresMap.containsKey(nombreAutor) && nombreAutor != null) {
                        Map<String, Object> autorData = new HashMap<>();
                        autorData.put("nombre", nombreAutor);
                        autorData.put("fechaNacimiento", libroData.get("fechaNacimiento"));
                        autorData.put("fechaFallecimiento", libroData.get("fechaFallecimiento"));
                        autoresMap.put(nombreAutor, autorData);
                    }
                }
                
                // Generar INSERT para autores
                writer.println("-- Insertar autores");
                writer.println("INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES");
                int autorCount = 0;
                for (Map.Entry<String, Map<String, Object>> entry : autoresMap.entrySet()) {
                    Map<String, Object> autorData = entry.getValue();
                    String nombre = (String) autorData.get("nombre");
                    Integer fechaNacimiento = (Integer) autorData.get("fechaNacimiento");
                    Integer fechaFallecimiento = (Integer) autorData.get("fechaFallecimiento");
                    
                    writer.print("('" + nombre.replace("'", "''") + "', ");
                    writer.print(fechaNacimiento != null ? fechaNacimiento : "NULL");
                    writer.print(", ");
                    writer.print(fechaFallecimiento != null ? fechaFallecimiento : "NULL");
                    writer.print(")");
                    
                    autorCount++;
                    if (autorCount < autoresMap.size()) {
                        writer.println(",");
                    } else {
                        writer.println(";");
                    }
                }
                writer.println();
                
                // Generar INSERT para libros
                writer.println("-- Insertar libros");
                writer.println("-- Nota: Asegúrate de que los autores ya estén insertados y los IDs sean correctos");
                writer.println("INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) VALUES");
                int libroCount = 0;
                for (Map<String, Object> libroData : librosData) {
                    String titulo = (String) libroData.get("titulo");
                    String nombreAutor = (String) libroData.get("autor");
                    String idioma = (String) libroData.get("idioma");
                    Integer descargas = (Integer) libroData.get("descargas");
                    
                    writer.print("('" + titulo.replace("'", "''") + "', ");
                    writer.print("(SELECT id FROM autores WHERE nombre = '" + nombreAutor.replace("'", "''") + "' LIMIT 1), ");
                    writer.print("'" + idioma + "', ");
                    writer.print(descargas != null ? descargas : 0);
                    writer.print(")");
                    
                    libroCount++;
                    if (libroCount < librosData.size()) {
                        writer.println(",");
                    } else {
                        writer.println(";");
                    }
                }
                writer.println();
                
                writer.println("-- Restaurar restricciones de clave foránea");
                writer.println("SET session_replication_role = 'origin';");
                writer.println();
                writer.println("-- Verificar datos insertados");
                writer.println("SELECT a.id, a.nombre, a.fecha_nacimiento, a.fecha_fallecimiento, ");
                writer.println("       l.id, l.titulo, l.idioma, l.numero_de_descargas");
                writer.println("FROM autores a");
                writer.println("LEFT JOIN libros l ON a.id = l.autor_id");
                writer.println("ORDER BY a.id, l.id;");
            }
            
            System.out.println("Script SQL generado correctamente en: " + sqlOutputPath);
            return true;
        } catch (IOException e) {
            System.err.println("Error al generar script SQL: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Procesa el JSON de Gutendex y extrae la información de libros y autores
     * @param rootNode Nodo raíz del JSON
     * @return Lista de mapas con la información de cada libro
     */
    private List<Map<String, Object>> procesarJsonGutendex(JsonNode rootNode) {
        List<Map<String, Object>> resultado = new ArrayList<>();
        
        // El JSON de Gutendex tiene una estructura particular que debemos procesar
        if (rootNode.isArray()) {
            // Saltamos los primeros elementos que son metadatos
            for (int i = 2; i < rootNode.size(); i++) {
                JsonNode item = rootNode.get(i);
                
                // Verificar si es un libro (tiene el campo "results" con un número)
                if (item.has("results") && item.get("results").isNumber()) {
                    Map<String, Object> libroData = new HashMap<>();
                    
                    // Extraer datos del libro
                    if (item.has("Column5")) libroData.put("titulo", item.get("Column5").asText());
                    if (item.has("Column6")) libroData.put("autor", item.get("Column6").asText());
                    if (item.has("Column7")) libroData.put("fechaNacimiento", item.get("Column7").isNumber() ? item.get("Column7").asInt() : null);
                    if (item.has("Column8")) libroData.put("fechaFallecimiento", item.get("Column8").isNumber() ? item.get("Column8").asInt() : null);
                    if (item.has("Column15")) libroData.put("idioma", item.get("Column15").asText().toUpperCase());
                    if (item.has("Column30")) libroData.put("descargas", item.get("Column30").asInt());
                    
                    // Solo agregar si tiene título y autor
                    if (libroData.containsKey("titulo") && libroData.containsKey("autor")) {
                        resultado.add(libroData);
                    }
                }
            }
        }
        
        return resultado;
    }
}