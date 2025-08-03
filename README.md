# Literatura MelekDev - Aplicación Spring Boot con PostgreSQL

Esta aplicación permite gestionar una base de datos de libros y autores utilizando Spring Boot y PostgreSQL.

## Solución a los problemas de conexión y visualización de datos

### 1. Verificar la conexión a PostgreSQL

Asegúrate de que PostgreSQL esté en ejecución y que puedas conectarte a la base de datos `literatura_db` con las credenciales configuradas en `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/literatura_db
spring.datasource.username=postgres
spring.datasource.password=1234
```

Puedes probar la conexión usando pgAdmin o la línea de comandos:

```bash
psql -h localhost -p 5433 -U postgres -d literatura_db
```

### 2. Importar datos desde guntedex.json

He creado dos soluciones para importar los datos del archivo JSON a la base de datos:

#### Opción 1: Usar el script SQL generado

1. Ejecuta el script SQL `importar_datos_gutendex.sql` en pgAdmin o mediante la línea de comandos:

```bash
psql -h localhost -p 5433 -U postgres -d literatura_db -f importar_datos_gutendex.sql
```

#### Opción 2: Usar la utilidad Java JsonToSqlApp

1. Ejecuta la clase `JsonToSqlApp` desde tu IDE o mediante línea de comandos:

```bash
mvn spring-boot:run -Dspring-boot.run.main-class=com.melekdev.proyectos.literatura.util.JsonToSqlApp
```

2. Sigue las instrucciones en pantalla para importar los datos directamente o generar un nuevo script SQL.

### 3. Verificar la estructura de la base de datos

Asegúrate de que las tablas `autores` y `libros` estén creadas correctamente con las siguientes consultas SQL:

```sql
-- Verificar estructura de la tabla autores
\d autores

-- Verificar estructura de la tabla libros
\d libros

-- Verificar datos en las tablas
SELECT * FROM autores;
SELECT * FROM libros;
```

### 4. Problemas comunes y soluciones

#### La aplicación no muestra datos

1. **Problema de conexión a la base de datos**:
   - Verifica que PostgreSQL esté en ejecución en el puerto 5433
   - Comprueba las credenciales en `application.properties`
   - Revisa los logs de Spring Boot para ver errores de conexión

2. **Tablas vacías o no creadas**:
   - Ejecuta el script SQL o la utilidad Java para importar los datos
   - Verifica que las tablas existan y contengan datos

3. **Problemas con Hibernate**:
   - Asegúrate de que `spring.jpa.hibernate.ddl-auto=update` esté configurado
   - Verifica que las entidades JPA (`Autor.java` y `Libro.java`) coincidan con la estructura de la base de datos

4. **Problemas con los servicios**:
   - Revisa que `AutorService` y `LibroService` estén correctamente implementados
   - Asegúrate de que los métodos para obtener datos estén funcionando

## Uso de la aplicación

### Ejecutar la aplicación principal

```bash
mvn spring-boot:run
```

### Menú de opciones

La aplicación muestra un menú con las siguientes opciones:

1. Buscar libro por título
2. Listar todos los libros
3. Agregar libro
4. Actualizar libro
5. Eliminar libro
6. Buscar autor por nombre
7. Listar todos los autores
8. Agregar autor
9. Actualizar autor
10. Eliminar autor

## Estructura del proyecto

- `model`: Contiene las entidades JPA y records para mapeo de JSON
- `repository`: Interfaces para acceso a datos
- `service`: Servicios para la lógica de negocio
- `controller`: Controladores para la interfaz de usuario
- `util`: Utilidades para importación de datos

## Mejoras implementadas

1. **Utilidad de importación de JSON**: Nueva clase `JsonToSqlConverter` para importar datos desde JSON
2. **Aplicación de línea de comandos**: Nueva clase `JsonToSqlApp` para facilitar la importación
3. **Script SQL optimizado**: Script mejorado para importar datos a PostgreSQL
4. **Documentación detallada**: Este README con instrucciones completas

## Requisitos

- Java 17 o superior
- Maven
- PostgreSQL 12 o superior