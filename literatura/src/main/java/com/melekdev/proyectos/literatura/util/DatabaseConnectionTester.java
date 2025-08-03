package com.melekdev.proyectos.literatura.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilidad para verificar la conexión a la base de datos y diagnosticar problemas
 * Ejecutar esta clase para verificar la conexión a PostgreSQL y el estado de las tablas
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.melekdev.proyectos.literatura"})
public class DatabaseConnectionTester implements CommandLineRunner {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public DatabaseConnectionTester(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    public static void main(String[] args) {
        SpringApplication.run(DatabaseConnectionTester.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("=== Diagnóstico de Conexión a Base de Datos ===\n");
        
        // Verificar conexión a la base de datos
        verificarConexion();
        
        // Verificar tablas existentes
        verificarTablas();
        
        // Verificar datos en las tablas
        verificarDatos();
        
        // Sugerir soluciones
        sugerirSoluciones();
    }
    
    private void verificarConexion() {
        System.out.println("Verificando conexión a la base de datos...");
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("✅ Conexión exitosa a la base de datos:");
            System.out.println("   - URL: " + metaData.getURL());
            System.out.println("   - Usuario: " + metaData.getUserName());
            System.out.println("   - Producto: " + metaData.getDatabaseProductName());
            System.out.println("   - Versión: " + metaData.getDatabaseProductVersion());
        } catch (SQLException e) {
            System.out.println("❌ Error al conectar a la base de datos:");
            System.out.println("   - Mensaje: " + e.getMessage());
            System.out.println("   - Código SQL: " + e.getSQLState());
        }
        System.out.println();
    }
    
    private void verificarTablas() {
        System.out.println("Verificando tablas en la base de datos...");
        List<String> tablas = new ArrayList<>();
        
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet rs = metaData.getTables(null, "public", "%", new String[]{"TABLE"});
            
            while (rs.next()) {
                tablas.add(rs.getString("TABLE_NAME"));
            }
            
            if (tablas.isEmpty()) {
                System.out.println("❌ No se encontraron tablas en el esquema 'public'.");
            } else {
                System.out.println("✅ Tablas encontradas: " + tablas.size());
                for (String tabla : tablas) {
                    System.out.println("   - " + tabla);
                    // Mostrar estructura de la tabla
                    mostrarEstructuraTabla(tabla, connection);
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Error al verificar tablas:");
            System.out.println("   - Mensaje: " + e.getMessage());
        }
        System.out.println();
    }
    
    private void mostrarEstructuraTabla(String tabla, Connection connection) {
        try {
            ResultSet rs = connection.getMetaData().getColumns(null, "public", tabla, "%");
            System.out.println("     Columnas:");
            while (rs.next()) {
                String columna = rs.getString("COLUMN_NAME");
                String tipo = rs.getString("TYPE_NAME");
                System.out.println("       * " + columna + " " + tipo);
            }
        } catch (SQLException e) {
            System.out.println("     ❌ Error al obtener estructura: " + e.getMessage());
        }
    }
    
    private void verificarDatos() {
        System.out.println("Verificando datos en las tablas principales...");
        
        // Verificar datos en la tabla autores
        try {
            Integer countAutores = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM autores", Integer.class);
            if (countAutores != null && countAutores > 0) {
                System.out.println("✅ Tabla 'autores' contiene " + countAutores + " registros.");
                // Mostrar algunos ejemplos
                List<String> autores = jdbcTemplate.queryForList("SELECT nombre FROM autores LIMIT 3", String.class);
                System.out.println("   Ejemplos: " + String.join(", ", autores) + (countAutores > 3 ? "..." : ""));
            } else {
                System.out.println("❌ Tabla 'autores' está vacía.");
            }
        } catch (Exception e) {
            System.out.println("❌ Error al verificar datos en 'autores': " + e.getMessage());
        }
        
        // Verificar datos en la tabla libros
        try {
            Integer countLibros = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM libros", Integer.class);
            if (countLibros != null && countLibros > 0) {
                System.out.println("✅ Tabla 'libros' contiene " + countLibros + " registros.");
                // Mostrar algunos ejemplos
                List<String> libros = jdbcTemplate.queryForList("SELECT titulo FROM libros LIMIT 3", String.class);
                System.out.println("   Ejemplos: " + String.join(", ", libros) + (countLibros > 3 ? "..." : ""));
            } else {
                System.out.println("❌ Tabla 'libros' está vacía.");
            }
        } catch (Exception e) {
            System.out.println("❌ Error al verificar datos en 'libros': " + e.getMessage());
        }
        System.out.println();
    }
    
    private void sugerirSoluciones() {
        System.out.println("=== Recomendaciones ===\n");
        System.out.println("1. Si las tablas no existen o están vacías:");
        System.out.println("   - Ejecuta el script SQL 'importar_datos_gutendex.sql'");
        System.out.println("   - O utiliza la herramienta JsonToSqlApp para importar los datos");
        System.out.println();
        System.out.println("2. Si hay problemas de conexión:");
        System.out.println("   - Verifica que PostgreSQL esté en ejecución en el puerto 5433");
        System.out.println("   - Comprueba las credenciales en application.properties");
        System.out.println("   - Asegúrate de que la base de datos 'literatura_db' exista");
        System.out.println();
        System.out.println("3. Si la aplicación no muestra datos a pesar de que existen en la base de datos:");
        System.out.println("   - Revisa los servicios AutorService y LibroService");
        System.out.println("   - Verifica que los métodos de consulta estén implementados correctamente");
        System.out.println("   - Comprueba que las entidades JPA coincidan con la estructura de la base de datos");
        System.out.println();
        System.out.println("Para más información, consulta el archivo README.md");
    }
}