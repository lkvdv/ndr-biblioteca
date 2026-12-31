CREATE TABLE autores (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    nacionalidad VARCHAR(60) NOT NULL
);

CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(255) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT true,
    fecha_registro DATE NOT NULL
);

CREATE TABLE libros (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    anio_publicacion INTEGER NOT NULL,
    copias_totales INTEGER NOT NULL,
    copias_disponibles INTEGER NOT NULL,
    sinopsis VARCHAR(1000),
    activo BOOLEAN NOT NULL DEFAULT true
);

CREATE TABLE libro_autores (
    libro_id BIGINT NOT NULL,
    autor_id BIGINT NOT NULL,
    PRIMARY KEY (libro_id, autor_id),
    CONSTRAINT fk_libro_autores_libro FOREIGN KEY (libro_id) REFERENCES libros(id),
    CONSTRAINT fk_libro_autores_autor FOREIGN KEY (autor_id) REFERENCES autores(id)
);

CREATE TABLE prestamos (
    id BIGSERIAL PRIMARY KEY,
    fecha_prestamo DATE NOT NULL,
    fecha_limite DATE NOT NULL,
    fecha_devolucion DATE,
    estado_prestamo VARCHAR(255) NOT NULL,
    renovaciones INTEGER NOT NULL DEFAULT 0,
    usuario_id BIGINT NOT NULL,
    libro_id BIGINT NOT NULL,
    CONSTRAINT fk_prestamos_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT fk_prestamos_libro FOREIGN KEY (libro_id) REFERENCES libros(id)
);