-- Script para insertar libros desde el archivo gutendex.json a la tabla libros en PostgreSQL

-- Conectar a la base de datos literatura_db
\c literatura_db;

-- Insertar libros con manejo de duplicados usando ON CONFLICT
-- Primero necesitamos obtener los IDs de los autores que ya insertamos

-- Libro: Twenty years after (Alexandre Dumas)
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
SELECT 'Twenty years after', id, 'en', 36984
FROM autores WHERE nombre = 'Dumas, Alexandre'
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;

-- Libro: A history of the Peninsular War (Charles Oman)
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
SELECT 'A history of the Peninsular War, Vol. 5, Oct. 1811-Aug. 31, 1812 : $b Valencia, Ciudad Rodrigo, Badajoz, Salamanca, Madrid', id, 'en', 36548
FROM autores WHERE nombre = 'Oman, Charles'
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;

-- Libro: Crime and Punishment (Fyodor Dostoyevsky)
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
SELECT 'Crime and Punishment', id, 'en', 36481
FROM autores WHERE nombre = 'Dostoyevsky, Fyodor'
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;

-- Libro: Gulliver's Travels (Jonathan Swift)
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
SELECT 'Gulliver''s Travels into Several Remote Regions of the World', id, 'en', 36343
FROM autores WHERE nombre = 'Swift, Jonathan'
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;

-- Libro: My Life — Volume 1 (Richard Wagner)
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
SELECT 'My Life — Volume 1', id, 'en', 34828
FROM autores WHERE nombre = 'Wagner, Richard'
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;

-- Libro: A Modest Proposal (Jonathan Swift)
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
SELECT 'A Modest Proposal: For preventing the children of poor people in Ireland, from being a burden on their parents or country, and for making them beneficial to the publick', id, 'en', 34578
FROM autores WHERE nombre = 'Swift, Jonathan'
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;

-- Libro: Rip Van Winkle (Washington Irving)
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
SELECT 'Rip Van Winkle', id, 'en', 34445
FROM autores WHERE nombre = 'Irving, Washington'
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;

-- Libro: The Eyes Have It (Philip K. Dick)
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
SELECT 'The Eyes Have It', id, 'en', 34254
FROM autores WHERE nombre = 'Dick, Philip K.'
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;

-- Libro: We (Evgenii Ivanovich Zamiatin)
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
SELECT 'We', id, 'en', 33359
FROM autores WHERE nombre = 'Zamiatin, Evgenii Ivanovich'
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;

-- Libro: A passage to India (E. M. Forster)
INSERT INTO libros (titulo, autor_id, idioma, numero_de_descargas) 
SELECT 'A passage to India', id, 'en', 0
FROM autores WHERE nombre = 'Forster, E. M. (Edward Morgan)'
ON CONFLICT (titulo, autor_id) DO UPDATE SET 
  idioma = EXCLUDED.idioma, 
  numero_de_descargas = EXCLUDED.numero_de_descargas;

-- Verificar que los libros se han insertado correctamente
SELECT l.id, l.titulo, a.nombre as autor, l.idioma, l.numero_de_descargas 
FROM libros l
JOIN autores a ON l.autor_id = a.id
ORDER BY l.numero_de_descargas DESC;

-- Nota: Este script inserta los libros encontrados en las primeras entradas del archivo gutendex.json
-- Si deseas insertar más libros, puedes añadir más sentencias INSERT siguiendo el mismo patrón.