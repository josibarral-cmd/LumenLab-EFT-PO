-- SOLO PARA PRÁCTICA. Atención: este script BORRA la base lumenlab si ya existe.
DROP DATABASE IF EXISTS lumenlab;
CREATE DATABASE lumenlab CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE lumenlab;

CREATE TABLE organizacion (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    contacto VARCHAR(120) NOT NULL
);

CREATE TABLE orden (
    codigo CHAR(8) NOT NULL PRIMARY KEY,
    id_organizacion INT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    descripcion VARCHAR(180) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'RECIBIDA',
    gramos DECIMAL(10,2) NULL,
    horas INT NULL,
    centimetros DECIMAL(10,2) NULL,
    espesor DECIMAL(10,2) NULL,
    CONSTRAINT fk_orden_organizacion FOREIGN KEY (id_organizacion) REFERENCES organizacion(id),
    CONSTRAINT ck_tipo CHECK (tipo IN ('IMPRESION_3D', 'CORTE_LASER')),
    CONSTRAINT ck_estado CHECK (estado IN ('RECIBIDA','EN_PRODUCCION','FINALIZADA')),
    CONSTRAINT ck_codigo CHECK (codigo REGEXP '^ORD-[0-9]{4}$')
);

-- Datos completamente ficticios.
INSERT INTO organizacion(nombre, contacto) VALUES
('Centro Educativo Nube', 'prueba@nube.invalid'),
('Colectivo Alfa', 'prueba@alfa.invalid');
