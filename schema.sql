CREATE DATABASE IF NOT EXISTS ecoprint CHARACTER SET utf8mb4;
USE ecoprint;

CREATE TABLE IF NOT EXISTS cliente (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(8)   NOT NULL UNIQUE,   -- CLI-0001
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS orden_impresion (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    codigo          VARCHAR(8)   NOT NULL UNIQUE,   -- IMP-0001
    descripcion     VARCHAR(255) NOT NULL,
    cantidad_copias INT          NOT NULL,
    estado          VARCHAR(20)  NOT NULL,          -- PENDIENTE | EN_PROCESO | FINALIZADA
    cliente_id      INT          NOT NULL,
    tipo            VARCHAR(20)  NOT NULL,          -- DOCUMENTO | AFICHE
    numero_paginas  INT          NULL,
    modalidad       VARCHAR(20)  NULL,              -- BLANCO_Y_NEGRO | COLOR
    tamanio         VARCHAR(5)   NULL,              -- A3 | A2
    acabado         VARCHAR(20)  NULL,              -- MATE | BRILLANTE
    FOREIGN KEY (cliente_id) REFERENCES cliente(id)
);
