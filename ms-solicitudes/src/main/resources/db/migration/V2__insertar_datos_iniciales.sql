-- =================================================================
-- V2: Datos iniciales de solicitudes
-- Compatible Flyway 9 + Oracle XE 21c (XEPDB1)
-- Reglas: sin COMMIT explicito (Flyway lo gestiona)
-- Los codigos de producto referencian los datos del V2 de ms-productos
-- =================================================================

-- APROBADA: cliente 1032456789 - CA-001
INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo, fecha_aprobacion)
VALUES (solicitudes_seq.NEXTVAL, '1032456789', 'CA-001', 200000, 'COP', 'APROBADA', NULL, CURRENT_TIMESTAMP);

-- PENDIENTE: cliente 1032456789 - CDT-90
INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '1032456789', 'CDT-90', 2000000, 'COP', 'PENDIENTE', NULL);

-- PENDIENTE: cliente 79654321 - TC-001
INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '79654321', 'TC-001', 0, 'COP', 'PENDIENTE', NULL);

-- RECHAZADA: producto inactivo
INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '79654321', 'CA-OLD-001', 150000, 'COP', 'RECHAZADA', 'El producto esta inactivo y no admite nuevas solicitudes');

-- RECHAZADA: monto menor al minimo
INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '1029384756', 'CR-001', 500000, 'COP', 'RECHAZADA', 'El monto inicial no cubre el monto minimo de apertura');

-- PENDIENTE: cliente 1029384756 - CA-002
INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '1029384756', 'CA-002', 800000, 'COP', 'PENDIENTE', NULL);

-- PENDIENTE: cliente 5544332211 - CDT-180
INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '5544332211', 'CDT-180', 1500000, 'COP', 'PENDIENTE', NULL);

-- RECHAZADA: moneda distinta al producto
INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '5544332211', 'CC-001', 300000, 'USD', 'RECHAZADA', 'La moneda de la solicitud no coincide con la del producto');
