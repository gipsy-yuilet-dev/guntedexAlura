package com.melekdev.proyectos.literatura.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

import java.util.Scanner;

/**
 * Aplicación para convertir datos de JSON a SQL
 * Ejecutar esta clase para importar datos desde guntedex.json a la base de datos
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.melekdev.proyectos.literatura"})
public class JsonToSqlApp implements CommandLineRunner {

    private final JsonToSqlConverter jsonToSqlConverter;

    @Autowired
    public JsonToSqlApp(JsonToSqlConverter jsonToSqlConverter) {
        this.jsonToSqlConverter = jsonToSqlConverter;
    }

    public static void main(String[] args) {
        SpringApplication.run(JsonToSqlApp.class, args);
    }

    @Override
    public void run(String... args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Conversor de JSON a SQL para Literatura ===\n");
        
        String jsonFilePath = "";
        if (args.length > 0) {
            jsonFilePath = args[0];
        } else {
            System.out.print("Ingrese la ruta del archivo JSON (o presione Enter para usar 'guntedex.json'): ");
            jsonFilePath = scanner.nextLine().trim();
            if (jsonFilePath.isEmpty()) {
                jsonFilePath = "guntedex.json";
            }
        }
        
        System.out.println("\nSeleccione una opción:");
        System.out.println("1. Importar datos directamente a la base de datos");
        System.out.println("2. Generar script SQL");
        System.out.println("3. Ambas opciones");
        System.out.print("Opción (1-3): ");
        
        int opcion = 1;
        try {
            opcion = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Opción no válida, se usará la opción 1 por defecto.");
        }
        
        switch (opcion) {
            case 1:
                importarDatos(jsonFilePath);
                break;
            case 2:
                generarScript(jsonFilePath, scanner);
                break;
            case 3:
                importarDatos(jsonFilePath);
                generarScript(jsonFilePath, scanner);
                break;
            default:
                System.out.println("Opción no válida, se usará la opción 1 por defecto.");
                importarDatos(jsonFilePath);
        }
        
        System.out.println("\n¡Proceso completado!");
        scanner.close();
    }
    
    private void importarDatos(String jsonFilePath) {
        System.out.println("\nImportando datos desde " + jsonFilePath + " a la base de datos...");
        int registrosImportados = jsonToSqlConverter.importarDatosDesdeJson(jsonFilePath);
        System.out.println("Se importaron " + registrosImportados + " registros a la base de datos.");
    }
    
    private void generarScript(String jsonFilePath, Scanner scanner) {
        System.out.print("\nIngrese la ruta donde guardar el script SQL (o presione Enter para usar 'importar_datos.sql'): ");
        String sqlOutputPath = scanner.nextLine().trim();
        if (sqlOutputPath.isEmpty()) {
            sqlOutputPath = "importar_datos.sql";
        }
        
        System.out.println("Generando script SQL desde " + jsonFilePath + " en " + sqlOutputPath + "...");
        boolean resultado = jsonToSqlConverter.generarScriptSql(jsonFilePath, sqlOutputPath);
        if (resultado) {
            System.out.println("Script SQL generado correctamente en: " + sqlOutputPath);
        } else {
            System.out.println("Error al generar el script SQL.");
        }
    }
}