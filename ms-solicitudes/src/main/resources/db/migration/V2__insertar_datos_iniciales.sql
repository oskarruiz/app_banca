-- =====================================================
-- Datos iniciales de solicitudes (referencian los códigos
-- de productos sembrados en el microservicio de productos)
-- =====================================================

INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo, fecha_aprobacion)
VALUES (solicitudes_seq.NEXTVAL, '1032456789', 'CA-001', 200000, 'COP', 'APROBADA', NULL, CURRENT_TIMESTAMP);

INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '1032456789', 'CDT-90', 2000000, 'COP', 'PENDIENTE', NULL);

INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '79654321', 'TC-001', 0, 'COP', 'PENDIENTE', NULL);

INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '79654321', 'CA-OLD-001', 150000, 'COP', 'RECHAZADA', 'Producto inactivo');

INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '1029384756', 'CR-001', 500000, 'COP', 'RECHAZADA', 'El monto inicial no cubre el monto mínimo de apertura');

INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '1029384756', 'CA-002', 800000, 'COP', 'PENDIENTE', NULL);

INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '5544332211', 'CDT-180', 1500000, 'COP', 'PENDIENTE', NULL);

INSERT INTO solicitudes (id, numero_documento, codigo_producto, monto_inicial, moneda, estado, motivo_rechazo)
VALUES (solicitudes_seq.NEXTVAL, '5544332211', 'CC-001', 300000, 'COP', 'RECHAZADA', 'La moneda de la solicitud no coincide con la del producto');

COMMIT;
