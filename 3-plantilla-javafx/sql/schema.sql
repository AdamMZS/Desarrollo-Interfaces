-- Se ejecuta solo la primera vez que arranca el contenedor (docker compose up -d).
-- Para empezar de cero: docker compose down -v
CREATE TABLE producto (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    categoria   VARCHAR(20)  NOT NULL,          -- nombre del enum: INFORMATICA, HOGAR, DEPORTE, LIBROS, ALIMENTACION
    precio      DECIMAL(8,2) NOT NULL,
    stock       INT          NOT NULL DEFAULT 0,
    fecha_alta  DATE,
    disponible  BOOLEAN      NOT NULL DEFAULT TRUE,
    descripcion VARCHAR(255)
);

INSERT INTO producto (nombre, categoria, precio, stock, fecha_alta, disponible, descripcion) VALUES
('Portátil 14"',          'INFORMATICA',  749.00,  6, '2026-09-02', TRUE,  '16 GB de RAM y SSD de 512 GB'),
('Ratón inalámbrico',     'INFORMATICA',   19.95, 40, '2026-09-15', TRUE,  NULL),
('Monitor 27"',           'INFORMATICA',  229.00,  3, '2026-10-01', TRUE,  'Panel IPS 1440p'),
('Lámpara de escritorio', 'HOGAR',         34.50, 12, '2026-10-08', TRUE,  NULL),
('Esterilla de yoga',     'DEPORTE',       22.00,  0, '2026-10-20', FALSE, 'Agotada'),
('Balón de fútbol',       'DEPORTE',       15.99, 25, '2026-11-03', TRUE,  NULL),
('Java para todos',       'LIBROS',        39.90,  4, '2026-11-12', TRUE,  'Edición 2026'),
('Café en grano 1 kg',    'ALIMENTACION',  14.25, 30, '2026-12-01', TRUE,  NULL);
