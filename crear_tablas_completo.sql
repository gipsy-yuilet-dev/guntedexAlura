-- Para la tabla autores
INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) 
VALUES ('Autor de Ejemplo', 1900, 1980)
ON CONFLICT (nombre) DO NOTHING;

-- Para la tabla libros
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
VALUES ('Título de Ejemplo', 1, 'ES', 1000)
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;-- Para la tabla autores
INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) 
VALUES ('Autor de Ejemplo', 1900, 1980)
ON CONFLICT (nombre) DO NOTHING;

-- Para la tabla libros
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
VALUES ('Título de Ejemplo', 1, 'ES', 1000)
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;-- Script completo para crear las tablas en PostgreSQL para literatura_db
-- Resuelve los errores: "la tabla «libros_autores» no existe" y "no hay restricción única o de exclusión"

-- Conectar a la base de datos
--\c literatura_db;

-- Eliminar tablas si existen para evitar conflictos (opcional, comentar si no se desea eliminar)
-- DROP TABLE IF EXISTS libros CASCADE;
-- DROP TABLE IF EXISTS autores CASCADE;
-- DROP TABLE IF EXISTS libros_autores CASCADE;

-- 1. CREAR LA TABLA AUTORES
CREATE TABLE IF NOT EXISTS autores (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) UNIQUE NOT NULL,
    fecha_nacimiento INTEGER,
    fecha_fallecimiento INTEGER
);

-- 2. CREAR LA TABLA LIBROS
CREATE TABLE IF NOT EXISTS libros (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    autor_id BIGINT,
    idioma VARCHAR(10) NOT NULL,
    numero_de_descargas INTEGER DEFAULT 0,
    CONSTRAINT fk_autor FOREIGN KEY (autor_id) REFERENCES autores(id) ON DELETE SET NULL,
    CONSTRAINT uk_titulo_autor UNIQUE (titulo, autor_id)
);

-- 3. CREAR LA TABLA LIBROS_AUTORES (para relación muchos a muchos si es necesaria)
CREATE TABLE IF NOT EXISTS libros_autores (
    libro_id BIGINT NOT NULL,
    autor_id BIGINT NOT NULL,
    PRIMARY KEY (libro_id, autor_id),
    CONSTRAINT fk_libro FOREIGN KEY (libro_id) REFERENCES libros(id) ON DELETE CASCADE,
    CONSTRAINT fk_autor_rel FOREIGN KEY (autor_id) REFERENCES autores(id) ON DELETE CASCADE
);

-- 4. VERIFICAR QUE LAS TABLAS SE CREARON CORRECTAMENTE
--\d autores;
--\d libros;
--\d libros_autores;

-- 5. INSERTAR DATOS DE EJEMPLO EN AUTORES
INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) 
VALUES 
('Dumas, Alexandre', 1802, 1870),
('Maquet, Auguste', 1813, 1888),
('Oman, Charles', 1860, 1946),
('Dostoyevsky, Fyodor', 1821, 1881),
('Swift, Jonathan', 1667, 1745),
('Austen, Jane', 1775, 1817),
('Dickens, Charles', 1812, 1870),
('Tolstoy, Leo', 1828, 1910),
('Shakespeare, William', 1564, 1616),
('Cervantes Saavedra, Miguel de', 1547, 1616)
ON CONFLICT (nombre) DO NOTHING;

-- 6. INSERTAR DATOS DE EJEMPLO EN LIBROS
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
VALUES
('Twenty years after', (SELECT id FROM autores WHERE nombre = 'Dumas, Alexandre'), 'EN', 36984),
('A history of the Peninsular War', (SELECT id FROM autores WHERE nombre = 'Oman, Charles'), 'EN', 36548),
('Crime and Punishment', (SELECT id FROM autores WHERE nombre = 'Dostoyevsky, Fyodor'), 'EN', 36481),
('Gulliver''s Travels into Several Remote Regions of the World', (SELECT id FROM autores WHERE nombre = 'Swift, Jonathan'), 'EN', 36343),
('Pride and Prejudice', (SELECT id FROM autores WHERE nombre = 'Austen, Jane'), 'EN', 35000),
('Great Expectations', (SELECT id FROM autores WHERE nombre = 'Dickens, Charles'), 'EN', 34500),
('War and Peace', (SELECT id FROM autores WHERE nombre = 'Tolstoy, Leo'), 'EN', 33800),
('Hamlet', (SELECT id FROM autores WHERE nombre = 'Shakespeare, William'), 'EN', 32700),
('Don Quixote', (SELECT id FROM autores WHERE nombre = 'Cervantes Saavedra, Miguel de'), 'ES', 31900),
('Oliver Twist', (SELECT id FROM autores WHERE nombre = 'Dickens, Charles'), 'EN', 30500)
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;

-- 7. INSERTAR DATOS DE EJEMPLO EN LIBROS_AUTORES (si es necesario para relaciones muchos a muchos)
-- Ejemplo: Un libro con múltiples autores
INSERT INTO libros_autores (libro_id, autor_id)
VALUES 
((SELECT id FROM libros WHERE titulo = 'Twenty years after'), 
 (SELECT id FROM autores WHERE nombre = 'Dumas, Alexandre')),
((SELECT id FROM libros WHERE titulo = 'Twenty years after'), 
 (SELECT id FROM autores WHERE nombre = 'Maquet, Auguste'))
ON CONFLICT (libro_id, autor_id) DO NOTHING;

-- 8. COMANDOS ÚTILES PARA CONSULTAR DATOS

-- Consultar todos los libros con sus autores
SELECT l.id, l.titulo, a.nombre as autor, l.idioma, l.numero_de_descargas
FROM libros l
JOIN autores a ON l.autor_id = a.id
ORDER BY l.titulo;

-- Consultar libros con múltiples autores (usando la tabla libros_autores)
SELECT l.titulo, STRING_AGG(a.nombre, ', ') as autores
FROM libros l
JOIN libros_autores la ON l.id = la.libro_id
JOIN autores a ON la.autor_id = a.id
GROUP BY l.titulo
ORDER BY l.titulo;

-- NOTAS IMPORTANTES:
-- 1. Se ha añadido la restricción UNIQUE (titulo, autor_id) en la tabla libros
-- 2. Se ha creado la tabla libros_autores para relaciones muchos a muchos
-- 3. Se han añadido cláusulas ON CONFLICT para manejar duplicados
-- 4. Las claves foráneas tienen ON DELETE CASCADE o SET NULL según corresponda