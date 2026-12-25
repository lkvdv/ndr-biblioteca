-- 1. Autores de ejemplo
INSERT INTO autores (nombre, apellido, nacionalidad) VALUES
('Gabriel', 'García Márquez', 'Colombiana'),
('Mario', 'Vargas Llosa', 'Peruana'),
('Julio', 'Ramón Ribeyro', 'Peruana'),
('Isabel', 'Allende', 'Chilena');

-- 2. Libros de ejemplo
INSERT INTO libros (titulo, isbn, anio_publicacion, copias_totales, copias_disponibles, activo) VALUES
('Cien años de soledad', '978-0307474728', 1967, 5, 5, true),
('La ciudad y los perros', '978-8420471839', 1963, 3, 3, true),
('La palabra del mudo', '978-9972404153', 1973, 4, 4, true),
('La casa de los espíritus', '978-1501117015', 1982, 4, 4, true);

-- 3. Relación libro - autor
INSERT INTO libro_autores (libro_id, autor_id) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4);