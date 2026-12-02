-- EcoPrint | DSY1102 | Script de creación (MySQL / MariaDB)
-- Ejecutar completo en phpMyAdmin o MySQL Workbench ANTES de abrir la aplicación.
-- ATENCIÓN: borra y vuelve a crear las tablas (útil si ya existía una versión anterior).

CREATE DATABASE IF NOT EXISTS ecoprint
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecoprint;

DROP TABLE IF EXISTS documento;
DROP TABLE IF EXISTS afiche;
DROP TABLE IF EXISTS orden_impresion;
DROP TABLE IF EXISTS cliente;

-- Un cliente puede tener cero o muchas órdenes (C4).
CREATE TABLE cliente (
    id      INT          NOT NULL AUTO_INCREMENT,
    codigo  VARCHAR(8)   NOT NULL,                 -- CLI-0001
    nombre  VARCHAR(100) NOT NULL,
    correo  VARCHAR(100) NOT NULL,
    CONSTRAINT pk_cliente        PRIMARY KEY (id),
    CONSTRAINT uq_cliente_codigo UNIQUE (codigo),
    CONSTRAINT ck_cliente_codigo CHECK (codigo REGEXP '^CLI-[0-9]{4}$')
) ENGINE=InnoDB;

-- Atributos comunes a todas las órdenes (C1). "tipo" indica en qué tabla
-- hija están los datos propios, así el código no necesita JOIN.
CREATE TABLE orden_impresion (
    id              INT          NOT NULL AUTO_INCREMENT,
    codigo          VARCHAR(8)   NOT NULL,         -- IMP-0001 (único entre todos los tipos, C5)
    descripcion     VARCHAR(255) NOT NULL,
    cantidad_copias INT          NOT NULL,
    estado          VARCHAR(12)  NOT NULL DEFAULT 'PENDIENTE',
    tipo            VARCHAR(10)  NOT NULL,
    cliente_id      INT          NOT NULL,         -- cada orden pertenece a un cliente
    CONSTRAINT pk_orden        PRIMARY KEY (id),
    CONSTRAINT uq_orden_codigo UNIQUE (codigo),
    CONSTRAINT fk_orden_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_orden_codigo  CHECK (codigo REGEXP '^IMP-[0-9]{4}$'),
    CONSTRAINT ck_orden_copias  CHECK (cantidad_copias BETWEEN 1 AND 100),
    CONSTRAINT ck_orden_estado  CHECK (estado IN ('PENDIENTE', 'EN_PROCESO', 'FINALIZADA')),
    CONSTRAINT ck_orden_tipo    CHECK (tipo IN ('DOCUMENTO', 'AFICHE'))
) ENGINE=InnoDB;

-- Subtipo Documento: comparte la clave con la orden (herencia por tabla).
CREATE TABLE documento (
    orden_id       INT         NOT NULL,
    numero_paginas INT         NOT NULL,
    modalidad      VARCHAR(15) NOT NULL,
    CONSTRAINT pk_documento PRIMARY KEY (orden_id),
    CONSTRAINT fk_documento_orden FOREIGN KEY (orden_id) REFERENCES orden_impresion (id)
        ON DELETE CASCADE,
    CONSTRAINT ck_documento_paginas   CHECK (numero_paginas BETWEEN 1 AND 500),
    CONSTRAINT ck_documento_modalidad CHECK (modalidad IN ('BLANCO_Y_NEGRO', 'COLOR'))
) ENGINE=InnoDB;

-- Subtipo Afiche.
CREATE TABLE afiche (
    orden_id INT        NOT NULL,
    tamanio  VARCHAR(2) NOT NULL,
    acabado  VARCHAR(10) NOT NULL,
    CONSTRAINT pk_afiche PRIMARY KEY (orden_id),
    CONSTRAINT fk_afiche_orden FOREIGN KEY (orden_id) REFERENCES orden_impresion (id)
        ON DELETE CASCADE,
    CONSTRAINT ck_afiche_tamanio CHECK (tamanio IN ('A3', 'A2')),
    CONSTRAINT ck_afiche_acabado CHECK (acabado IN ('MATE', 'BRILLANTE'))
) ENGINE=InnoDB;
