-- Script para insertar autores desde el archivo gutendex.json a la tabla autores en PostgreSQL

-- Conectar a la base de datos literatura_db
--\c literatura_db;

-- Insertar autores con manejo de duplicados usando ON CONFLICT
INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES
('Dumas, Alexandre', 1802, 1870) ON CONFLICT (nombre) DO NOTHING;

INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES
('Maquet, Auguste', 1813, 1888) ON CONFLICT (nombre) DO NOTHING;

INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES
('Oman, Charles', 1860, 1946) ON CONFLICT (nombre) DO NOTHING;

INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES
('Dostoyevsky, Fyodor', 1821, 1881) ON CONFLICT (nombre) DO NOTHING;

INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES
('Garnett, Constance', 1861, 1946) ON CONFLICT (nombre) DO NOTHING;

INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES
('Swift, Jonathan', 1667, 1745) ON CONFLICT (nombre) DO NOTHING;

INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES
('Wagner, Richard', 1813, 1883) ON CONFLICT (nombre) DO NOTHING;

INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES
('Irving, Washington', 1783, 1859) ON CONFLICT (nombre) DO NOTHING;

INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES
('Dick, Philip K.', 1928, 1982) ON CONFLICT (nombre) DO NOTHING;

INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES
('Zamiatin, Evgenii Ivanovich', 1884, 1937) ON CONFLICT (nombre) DO NOTHING;

INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES
('Zilboorg, Gregory', 1890, 1959) ON CONFLICT (nombre) DO NOTHING;

INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES
('Forster, E. M. (Edward Morgan)', 1879, 1970) ON CONFLICT (nombre) DO NOTHING;

-- Verificar que los autores se han insertado correctamente
SELECT * FROM autores ORDER BY nombre;

-- Nota: Este script inserta los autores encontrados en las primeras entradas del archivo gutendex.json
-- Si deseas insertar más autores, puedes añadir más sentencias INSERT siguiendo el mismo patrón.