CREATE TABLE libros (
    id SERIAL PRIMARY KEY,
    titulo VARCHAR(255) UNIQUE NOT NULL,
    autor_id INTEGER REFERENCES autores(id),
    idioma VARCHAR(50),
    numero_de_descargas INTEGER
);



