-- Script para verificar y crear la tabla libros_autores si no existe

-- Verificar si la tabla libros_autores existe
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM information_schema.tables WHERE table_name = 'libros_autores') THEN
        -- Crear la tabla libros_autores para relación muchos a muchos
        CREATE TABLE libros_autores (
            libro_id BIGINT NOT NULL,
            autor_id BIGINT NOT NULL,
            PRIMARY KEY (libro_id, autor_id),
            CONSTRAINT fk_libro FOREIGN KEY (libro_id) REFERENCES libros(id) ON DELETE CASCADE,
            CONSTRAINT fk_autor_rel FOREIGN KEY (autor_id) REFERENCES autores(id) ON DELETE CASCADE
        );
        
        RAISE NOTICE 'La tabla libros_autores ha sido creada exitosamente.';
    ELSE
        RAISE NOTICE 'La tabla libros_autores ya existe.';
    END IF;
END
$$;

-- Verificar la estructura de la tabla libros_autores
\d libros_autores;

-- Insertar datos de ejemplo en libros_autores (si es necesario para relaciones muchos a muchos)
-- Ejemplo: Un libro con múltiples autores
INSERT INTO libros_autores (libro_id, autor_id)
VALUES 
((SELECT id FROM libros WHERE titulo = 'Twenty years after'), 
 (SELECT id FROM autores WHERE nombre = 'Dumas, Alexandre')),
((SELECT id FROM libros WHERE titulo = 'Twenty years after'), 
 (SELECT id FROM autores WHERE nombre = 'Maquet, Auguste'))
ON CONFLICT (libro_id, autor_id) DO NOTHING;

-- Consultar libros con múltiples autores (usando la tabla libros_autores)
SELECT l.titulo, STRING_AGG(a.nombre, ', ') as autores
FROM libros l
JOIN libros_autores la ON l.id = la.libro_id
JOIN autores a ON la.autor_id = a.id
GROUP BY l.titulo
ORDER BY l.titulo;