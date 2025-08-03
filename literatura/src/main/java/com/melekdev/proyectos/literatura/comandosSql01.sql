-- Insertar datos
INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento)
VALUES ('Gabriel García Márquez', 1927, 2014);

-- Consultar datos
SELECT * FROM autores;

-- Consultar con condición
SELECT * FROM autores WHERE nombre = 'Gabriel García Márquez';

-- Actualizar datos
UPDATE autores SET fecha_fallecimiento = 2014 WHERE nombre = 'Gabriel García Márquez';

-- Eliminar datos
DELETE FROM autores WHERE nombre = 'Gabriel García Márquez';

