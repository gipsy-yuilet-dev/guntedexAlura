-- Script completo para crear la base de datos literatura_db
-- Compatible con las entidades JPA de Spring Boot

-- 1. CREAR BASE DE DATOS (ejecutar como postgres admin)
-- CREATE DATABASE literatura_db
--     WITH
--     OWNER = postgres
--     ENCODING = 'UTF8'
--     LC_COLLATE = 'Spanish_Spain.1252'
--     LC_CTYPE = 'Spanish_Spain.1252'
--     LOCALE_PROVIDER = 'libc'
--     TABLESPACE = pg_default
--     CONNECTION LIMIT = -1
--     IS_TEMPLATE = False;

-- 2. CONECTARSE A literatura_db ANTES DE EJECUTAR LO SIGUIENTE

-- Eliminar tablas si existen (para recrear limpiamente)
DROP TABLE IF EXISTS libros CASCADE;
DROP TABLE IF EXISTS autores CASCADE;

-- Crear tabla autores (coincide con entidad JPA Autor)
CREATE TABLE autores (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) UNIQUE NOT NULL,
    fecha_nacimiento INTEGER,
    fecha_fallecimiento INTEGER
);

-- Crear tabla libros (coincide con entidad JPA Libro)
CREATE TABLE libros (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(255) UNIQUE NOT NULL,
    autor_id BIGINT REFERENCES autores(id),
    idioma VARCHAR(50),
    numero_de_descargas INTEGER
);

-- Insertar datos de ejemplo compatibles
INSERT INTO autores (nombre, fecha_nacimiento, fecha_fallecimiento) VALUES 
('Gabriel García Márquez', 1927, 2014),
('Jorge Luis Borges', 1899, 1986),
('Octavio Paz', 1914, 1998),
('Mario Vargas Llosa', 1936, NULL),
('Isabel Allende', 1942, NULL)
ON CONFLICT (nombre) DO NOTHING;

-- Verificar creación
SELECT 'Autores creados:' as info, count(*) as total FROM autores;
SELECT 'Libros creados:' as info, count(*) as total FROM libros;

-- Mostrar estructura
\d autores;
\d libros;
