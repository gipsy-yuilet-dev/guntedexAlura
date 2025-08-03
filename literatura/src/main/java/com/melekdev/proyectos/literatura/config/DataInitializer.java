package com.melekdev.proyectos.literatura.config;

import com.melekdev.proyectos.literatura.util.JsonToSqlConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

/**
 * Configuración para inicializar datos en la aplicación
 * Esta clase se encarga de cargar datos iniciales desde el archivo JSON
 * cuando la aplicación se inicia, si la base de datos está vacía.
 */
@Configuration
public class DataInitializer {

    private final JsonToSqlConverter jsonToSqlConverter;

    @Autowired
    public DataInitializer(JsonToSqlConverter jsonToSqlConverter) {
        this.jsonToSqlConverter = jsonToSqlConverter;
    }

    /**
     * Bean que se ejecuta al iniciar la aplicación para cargar datos iniciales
     * @return CommandLineRunner que carga los datos
     */
    @Bean
    @Order(1) // Se ejecuta antes que otros CommandLineRunner
    public CommandLineRunner initData() {
        return args -> {
            System.out.println("Verificando si es necesario cargar datos iniciales...");
            
            // Ruta al archivo JSON (relativa o absoluta)
            String jsonFilePath = "guntedex.json";
            
            // Intentar importar datos si el archivo existe
            try {
                int registrosImportados = jsonToSqlConverter.importarDatosDesdeJson(jsonFilePath);
                if (registrosImportados > 0) {
                    System.out.println("Se importaron " + registrosImportados + " registros desde " + jsonFilePath);
                } else {
                    System.out.println("No fue necesario importar datos o no se encontró el archivo " + jsonFilePath);
                }
            } catch (Exception e) {
                System.err.println("Error al importar datos iniciales: " + e.getMessage());
                // No lanzamos la excepción para permitir que la aplicación continúe
            }
        };
    }
}