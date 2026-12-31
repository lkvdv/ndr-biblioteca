-- 1. Autores de ejemplo
INSERT INTO autores (nombre, apellido, nacionalidad) VALUES
('Gabriel', 'García Márquez', 'Colombiana'),
('Mario', 'Vargas Llosa', 'Peruana'),
('Julio', 'Ramón Ribeyro', 'Peruana'),
('Isabel', 'Allende', 'Chilena');

-- 2. Libros de ejemplo
INSERT INTO libros (titulo, isbn, anio_publicacion, copias_totales, copias_disponibles, sinopsis, activo) VALUES
('Cien años de soledad', '978-0307474728', 1967, 5, 5, 'La historia de siete generaciones de la familia Buendía en el pueblo ficticio de Macondo, entre la realidad y lo mágico.', true),
('La ciudad y los perros', '978-8420471839', 1963, 3, 3, 'Relato sobre la dura vida, la disciplina y la violencia que enfrentan los jóvenes cadetes en el Colegio Militar Leoncio Prado de Lima.', true),
('La palabra del mudo', '978-9972404153', 1973, 4, 4, 'Antología de cuentos de Julio Ramón Ribeyro que retrata con realismo la vida cotidiana y las frustraciones de los sectores marginados de Lima.', true),
('La casa de los espíritus', '978-1501117015', 1982, 4, 4, 'Crónica familiar de los Trueba a lo largo de cuatro generaciones, marcada por el amor, lo sobrenatural y los cambios políticos en Chile.', true);


-- 3. Relación libro - autor
INSERT INTO libro_autores (libro_id, autor_id) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4);