-- Tabla que usa EquipoJdbcDAO (BD "ad" en localhost:3307, ver DataSourceFactory).
-- En MySQL sobre Linux/Docker el nombre de la tabla distingue mayúsculas: tiene que ser "Equipo".
CREATE TABLE IF NOT EXISTS Equipo (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(100) NOT NULL,
    categoria  VARCHAR(50)  NOT NULL,
    disponible BOOLEAN      NOT NULL DEFAULT TRUE
);

INSERT INTO Equipo (nombre, categoria, disponible) VALUES
('Teclado Logitech K120', 'Keyboard', TRUE),
('Portátil Lenovo T14',   'Laptop',   TRUE),
('Monitor Dell 24"',      'Monitor',  FALSE),
('Impresora HP 2710',     'Printer',  TRUE);
