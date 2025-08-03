# Instrucciones para Crear la Tabla libros_autores

Este documento proporciona instrucciones para crear la tabla `libros_autores` en la base de datos PostgreSQL `literatura_db`.

## Requisitos Previos

- PostgreSQL instalado y en ejecución
- Base de datos `literatura_db` creada
- Tablas `libros` y `autores` ya creadas

## Opciones para Crear la Tabla libros_autores

### Opción 1: Usando pgAdmin

1. Abre pgAdmin
2. Conéctate a tu servidor PostgreSQL
3. Selecciona la base de datos `literatura_db`
4. Abre la herramienta de consulta (Query Tool)
5. Copia y pega el contenido del archivo `crear_libros_autores.sql`
6. Ejecuta el script

### Opción 2: Usando la línea de comandos

```bash
psql -h localhost -p 5433 -U postgres -d literatura_db -f crear_libros_autores.sql
```

Cuando se te solicite, ingresa la contraseña para el usuario `postgres`.

## Verificación

Para verificar que la tabla se ha creado correctamente, puedes ejecutar la siguiente consulta:

```sql
SELECT EXISTS (
    SELECT FROM information_schema.tables 
    WHERE table_name = 'libros_autores'
);
```

Si el resultado es `t`, la tabla existe.

## Estructura de la Tabla

La tabla `libros_autores` es una tabla de relación muchos a muchos que permite asociar múltiples autores a un libro y viceversa. Tiene la siguiente estructura:

- `libro_id`: ID del libro (clave foránea a la tabla `libros`)
- `autor_id`: ID del autor (clave foránea a la tabla `autores`)
- La combinación de `libro_id` y `autor_id` forma la clave primaria

## Ejemplos de Uso

Una vez creada la tabla, puedes insertar relaciones entre libros y autores:

```sql
INSERT INTO libros_autores (libro_id, autor_id)
VALUES 
((SELECT id FROM libros WHERE titulo = 'Nombre del Libro'), 
 (SELECT id FROM autores WHERE nombre = 'Nombre del Autor'))
ON CONFLICT (libro_id, autor_id) DO NOTHING;
```

Y consultar libros con sus múltiples autores:

```sql
SELECT l.titulo, STRING_AGG(a.nombre, ', ') as autores
FROM libros l
JOIN libros_autores la ON l.id = la.libro_id
JOIN autores a ON la.autor_id = a.id
GROUP BY l.titulo
ORDER BY l.titulo;
```