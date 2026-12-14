SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS propietario (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    nombre   VARCHAR(100) NOT NULL,
    telefono VARCHAR(20)  NOT NULL
);

CREATE TABLE IF NOT EXISTS mascota (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    nombre           VARCHAR(60)  NOT NULL,
    especie          VARCHAR(20)  NOT NULL,
    raza             VARCHAR(60),
    fecha_nacimiento DATE,
    peso             DECIMAL(5,2) NOT NULL,
    vacunada         BOOLEAN      NOT NULL DEFAULT FALSE,
    propietario_id   INT          NOT NULL,
    CONSTRAINT fk_mascota_propietario FOREIGN KEY (propietario_id) REFERENCES propietario(id)
);

INSERT INTO propietario (nombre, telefono) VALUES
('Lucía Martín',   '612345678'),
('Javier Ortega',  '623456789'),
('Carmen Ruiz',    '634567890'),
('Andrés Peña',    '645678901');

INSERT INTO mascota (nombre, especie, raza, fecha_nacimiento, peso, vacunada, propietario_id) VALUES
('Toby',   'Perro',  'Beagle',          '2019-04-12', 12.40, TRUE,  1),
('Misha',  'Gato',   'Europeo',         '2021-08-03',  4.10, TRUE,  1),
('Rocky',  'Perro',  'Pastor alemán',   '2016-01-25', 31.00, FALSE, 2),
('Nube',   'Conejo', 'Belier',          '2023-05-30',  1.80, FALSE, 3),
('Simba',  'Gato',   'Maine Coon',      '2020-11-11',  7.60, TRUE,  3),
('Kira',   'Perro',  'Mestiza',         '2022-02-14', 18.20, TRUE,  4),
('Pipo',   'Otro',   'Agapornis',       '2024-03-01',  0.05, FALSE, 4);
