-- =====================================================================
-- EcoPrint - Sistema de gestión de órdenes de impresión (Caso 17)
-- Script de creación de la base de datos y datos ficticios de prueba
-- Compatible con MariaDB 10.2.1+ (XAMPP) y MySQL 8.0.16+
-- (en versiones anteriores los CHECK se ignoran sin dar error)
--
-- Modelo: una tabla cliente y una tabla orden_impresion.
-- Los subtipos (Documento y Afiche) se guardan en orden_impresion,
-- diferenciados por la columna discriminadora "tipo". Las columnas de
-- cada subtipo quedan en NULL cuando no corresponden, y los CHECK
-- garantizan que cada fila sea coherente con su tipo.
--
-- Normalización:
--  * 1FN: todos los atributos son atómicos.
--  * 2FN: todas las claves primarias son de una sola columna.
--  * 3FN: nombre y correo del cliente viven solo en cliente; la orden
--    los referencia por cliente_id (sin datos repetidos).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS ecoprint
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE ecoprint;

DROP TABLE IF EXISTS orden_impresion;
DROP TABLE IF EXISTS cliente;

-- ---------------------------------------------------------------------
-- Tabla cliente (C4): código único CLI-0001, nombre y correo obligatorios
-- ---------------------------------------------------------------------
CREATE TABLE cliente (
                         id         INT          NOT NULL AUTO_INCREMENT,
                         codigo     VARCHAR(8)   NOT NULL,
                         nombre     VARCHAR(100) NOT NULL,
                         correo     VARCHAR(120) NOT NULL,
                         CONSTRAINT pk_cliente        PRIMARY KEY (id),
                         CONSTRAINT uq_cliente_codigo UNIQUE (codigo),
                         CONSTRAINT ck_cliente_codigo CHECK (codigo REGEXP '^CLI-[0-9]{4}$'),
    CONSTRAINT ck_cliente_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT ck_cliente_correo CHECK (
        correo REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+[.][A-Za-z]{2,}$')
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Tabla orden_impresion (C1, C5, C6, C7)
-- Un cliente tiene cero o muchas órdenes; cada orden, exactamente un cliente.
-- ---------------------------------------------------------------------
CREATE TABLE orden_impresion (
                                 id              INT          NOT NULL AUTO_INCREMENT,
                                 codigo          VARCHAR(8)   NOT NULL,
                                 tipo            VARCHAR(10)  NOT NULL,
                                 descripcion     VARCHAR(200) NOT NULL,
                                 cantidad_copias INT          NOT NULL,
                                 estado          VARCHAR(12)  NOT NULL DEFAULT 'PENDIENTE',
                                 cliente_id      INT          NOT NULL,
    -- columnas propias de Documento
                                 numero_paginas  INT          NULL,
                                 modalidad       VARCHAR(15)  NULL,
    -- columnas propias de Afiche
                                 tamanio         VARCHAR(2)   NULL,
                                 acabado         VARCHAR(10)  NULL,
                                 CONSTRAINT pk_orden        PRIMARY KEY (id),
                                 CONSTRAINT uq_orden_codigo UNIQUE (codigo),
                                 CONSTRAINT fk_orden_cliente FOREIGN KEY (cliente_id)
                                     REFERENCES cliente (id)
                                     ON UPDATE CASCADE
                                     ON DELETE RESTRICT,
                                 CONSTRAINT ck_orden_codigo      CHECK (codigo REGEXP '^IMP-[0-9]{4}$'),
    CONSTRAINT ck_orden_tipo        CHECK (tipo IN ('DOCUMENTO', 'AFICHE')),
    CONSTRAINT ck_orden_descripcion CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
    CONSTRAINT ck_orden_copias      CHECK (cantidad_copias BETWEEN 1 AND 100),
    CONSTRAINT ck_orden_estado      CHECK (estado IN ('PENDIENTE', 'EN_PROCESO', 'FINALIZADA')),
    CONSTRAINT ck_orden_subtipo     CHECK (
        (tipo = 'DOCUMENTO'
            AND numero_paginas IS NOT NULL AND numero_paginas BETWEEN 1 AND 500
            AND modalidad      IS NOT NULL AND modalidad IN ('BLANCO_Y_NEGRO', 'COLOR')
            AND tamanio IS NULL
            AND acabado IS NULL)
        OR
        (tipo = 'AFICHE'
            AND tamanio IS NOT NULL AND tamanio IN ('A3', 'A2')
            AND acabado IS NOT NULL AND acabado IN ('MATE', 'BRILLANTE')
            AND numero_paginas IS NULL
            AND modalidad IS NULL)
    )
) ENGINE = InnoDB;

-- Nota: un CHECK que evalúa a NULL se considera cumplido en SQL, por eso
-- ck_orden_subtipo exige IS NOT NULL en las columnas obligatorias de cada tipo.
--
-- La regla R2 (máximo 5 órdenes por cliente) se controla en la aplicación
-- con: SELECT COUNT(*) FROM orden_impresion WHERE cliente_id = ?
--      [AND id <> ?  al editar]

-- ---------------------------------------------------------------------
-- Datos ficticios de prueba
-- ---------------------------------------------------------------------
INSERT INTO cliente (codigo, nombre, correo) VALUES
                                                 ('CLI-0001', 'Ana Pérez',    'ana.perez@correo.cl'),
                                                 ('CLI-0002', 'Bruno Soto',   'bruno.soto@correo.cl'),
                                                 ('CLI-0003', 'Carla Rojas',  'carla.rojas@correo.cl');

-- CLI-0001: los dos ejemplos de cálculo del caso (IMP-0001 = $3.000, IMP-0002 = $12.000)
INSERT INTO orden_impresion
(codigo, tipo, descripcion, cantidad_copias, estado, cliente_id,
 numero_paginas, modalidad, tamanio, acabado)
VALUES
    ('IMP-0001', 'DOCUMENTO', 'Informe de prácticas',       2, 'PENDIENTE',  1, 10,   'COLOR',          NULL, NULL),
    ('IMP-0002', 'AFICHE',    'Afiche feria de ciencias',   3, 'EN_PROCESO', 1, NULL, NULL,            'A2', 'BRILLANTE');

-- CLI-0002: ya tiene 5 órdenes (todos los estados) para probar el rechazo de R2
INSERT INTO orden_impresion
(codigo, tipo, descripcion, cantidad_copias, estado, cliente_id,
 numero_paginas, modalidad, tamanio, acabado)
VALUES
    ('IMP-0003', 'DOCUMENTO', 'Apuntes de cálculo',         5, 'PENDIENTE',  2, 120,  'BLANCO_Y_NEGRO', NULL, NULL),
    ('IMP-0004', 'AFICHE',    'Afiche campaña de reciclaje',10,'EN_PROCESO', 2, NULL, NULL,            'A3', 'MATE'),
    ('IMP-0005', 'DOCUMENTO', 'Manual de usuario',           1, 'FINALIZADA', 2, 45,   'COLOR',          NULL, NULL),
    ('IMP-0006', 'AFICHE',    'Afiche concierto',            4, 'FINALIZADA', 2, NULL, NULL,            'A2', 'MATE'),
    ('IMP-0007', 'DOCUMENTO', 'Guía de laboratorio',         8, 'PENDIENTE',  2, 30,   'BLANCO_Y_NEGRO', NULL, NULL);

-- CLI-0003: sin órdenes (para probar clientes sin pedidos)