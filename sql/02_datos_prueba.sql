-- EcoPrint | Datos ficticios de prueba (C8). Ejecutar DESPUÉS de 01_crear_bd.sql.
USE ecoprint;

INSERT INTO cliente (id, codigo, nombre, correo) VALUES
(1, 'CLI-0001', 'Camila Soto',    'camila.soto@ejemplo.cl'),
(2, 'CLI-0002', 'Matías Rojas',   'matias.rojas@ejemplo.cl'),
(3, 'CLI-0003', 'Valentina Díaz', 'valentina.diaz@ejemplo.cl'),
(4, 'CLI-0004', 'Tomás Fuentes',  'tomas.fuentes@ejemplo.cl');

INSERT INTO orden_impresion (id, codigo, descripcion, cantidad_copias, estado, tipo, cliente_id) VALUES
(1, 'IMP-0001', 'Informe de práctica',        2,  'PENDIENTE',  'DOCUMENTO', 1),  -- $3.000
(2, 'IMP-0002', 'Afiche feria de ciencias',   3,  'EN_PROCESO', 'AFICHE',    2),  -- $12.000
(3, 'IMP-0003', 'Apuntes de cálculo',         5,  'FINALIZADA', 'DOCUMENTO', 1),
(4, 'IMP-0004', 'Afiche liceo abierto',       10, 'PENDIENTE',  'AFICHE',    3),
(5, 'IMP-0005', 'Tesis borrador',             1,  'EN_PROCESO', 'DOCUMENTO', 3),
(6, 'IMP-0006', 'Afiche concierto solidario', 4,  'FINALIZADA', 'AFICHE',    1);

INSERT INTO documento (orden_id, numero_paginas, modalidad) VALUES
(1, 10, 'COLOR'),
(3, 40, 'BLANCO_Y_NEGRO'),
(5, 120, 'BLANCO_Y_NEGRO');

INSERT INTO afiche (orden_id, tamanio, acabado) VALUES
(2, 'A2', 'BRILLANTE'),
(4, 'A3', 'MATE'),
(6, 'A3', 'BRILLANTE');
