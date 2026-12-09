CREATE DATABASE IF NOT EXISTS decoracion_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE decoracion_db;

DROP TABLE IF EXISTS ordenes_decoracion;
DROP TABLE IF EXISTS clientes;

CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    codigo     VARCHAR(20)  NOT NULL UNIQUE,
    nombre     VARCHAR(100) NOT NULL,
    correo     VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE ordenes_decoracion (
    id_orden          INT AUTO_INCREMENT PRIMARY KEY,
    codigo            VARCHAR(20)  NOT NULL UNIQUE,
    tipo              VARCHAR(20)  NOT NULL,
    descripcion       VARCHAR(255) NOT NULL,
    cantidad_sectores INT          NOT NULL,
    estado            VARCHAR(20)  NOT NULL,
    id_cliente        INT          NOT NULL,

    metros_cuadrados  DOUBLE       NULL,
    superficie        VARCHAR(20)  NULL,

    material          VARCHAR(20)  NULL,
    acabado           VARCHAR(20)  NULL,

    CONSTRAINT fk_orden_cliente
        FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
        ON DELETE RESTRICT,
    CONSTRAINT chk_tipo
        CHECK (tipo IN ('Pintura', 'Vinilo')),
    CONSTRAINT chk_sectores
        CHECK (cantidad_sectores BETWEEN 1 AND 100),
    CONSTRAINT chk_estado
        CHECK (estado IN ('PENDIENTE', 'EN_PROCESO', 'FINALIZADA')),
    CONSTRAINT chk_metros
        CHECK (metros_cuadrados IS NULL OR (metros_cuadrados BETWEEN 1 AND 500)),
    CONSTRAINT chk_superficie
        CHECK (superficie IS NULL OR superficie IN ('Lisa', 'Rugosa')),
    CONSTRAINT chk_material
        CHECK (material IS NULL OR material IN ('Papel', 'PVC')),
    CONSTRAINT chk_acabado
        CHECK (acabado IS NULL OR acabado IN ('Mate', 'Brillante'))
);

-- Datos ficticios de prueba (incluye ejemplos de calculo seccion 4)
INSERT INTO clientes (codigo, nombre, correo) VALUES
('ENT-0001', 'Estudio Norte Ficticio', 'contacto@estudionorte.cl'),
('ENT-0002', 'Cafe Mural Sur', 'ventas@cafemuralsur.cl'),
('ENT-0003', 'Galeria Andina Demo', 'hola@galeriaandina.cl');

INSERT INTO ordenes_decoracion
(codigo, tipo, descripcion, cantidad_sectores, estado, id_cliente, metros_cuadrados, superficie, material, acabado)
VALUES
('MUR-0001', 'Pintura', 'Mural fachada acceso principal', 2, 'PENDIENTE', 1, 10, 'Rugosa', NULL, NULL),
('MUR-0002', 'Vinilo', 'Grafica decorativa sala de reuniones', 3, 'EN_PROCESO', 2, NULL, NULL, 'PVC', 'Brillante'),
('MUR-0003', 'Pintura', 'Pasillo interior tono pastel', 1, 'FINALIZADA', 3, 20, 'Lisa', NULL, NULL);
