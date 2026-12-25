-- =================================================================
-- V2: Datos iniciales de productos
-- Compatible Flyway 9 + Oracle XE 21c (XEPDB1)
-- Reglas: sin COMMIT explicito (Flyway lo gestiona),
--         sin SELECT de verificacion al final
-- =================================================================

-- CUENTAS DE AHORROS
INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CA-001', 'Cuenta de Ahorros Basica', 'CUENTA_AHORROS', 'Cuenta de ahorros tradicional sin cuota de manejo', 1.5, 50000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CA-002', 'Cuenta de Ahorros Premium', 'CUENTA_AHORROS', 'Cuenta de ahorros con beneficios adicionales y mayor rentabilidad', 2.5, 500000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CA-USD-001', 'Cuenta de Ahorros en Dolares', 'CUENTA_AHORROS', 'Cuenta de ahorros en moneda extranjera USD', 0.5, 100, 'USD', 'ACTIVO');

-- CUENTAS CORRIENTES
INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CC-001', 'Cuenta Corriente Personal', 'CUENTA_CORRIENTE', 'Cuenta corriente para personas naturales con chequera', 0.0, 100000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CC-002', 'Cuenta Corriente Empresarial', 'CUENTA_CORRIENTE', 'Cuenta corriente para empresas con multiples beneficios', 0.0, 1000000, 'COP', 'ACTIVO');

-- CDT
INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CDT-90', 'CDT 90 dias', 'CDT', 'Certificado de Deposito a Termino a 90 dias', 8.5, 1000000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CDT-180', 'CDT 180 dias', 'CDT', 'Certificado de Deposito a Termino a 180 dias con mejor tasa', 9.0, 1000000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CDT-USD-90', 'CDT 90 dias en Dolares', 'CDT', 'Certificado de Deposito a Termino en USD a 90 dias', 3.0, 1000, 'USD', 'ACTIVO');

-- TARJETAS DE CREDITO
INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'TC-001', 'Tarjeta de Credito Clasica', 'TARJETA_CREDITO', 'Tarjeta de credito basica con cupo inicial', 24.5, 0, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'TC-002', 'Tarjeta de Credito Gold', 'TARJETA_CREDITO', 'Tarjeta de credito con beneficios y millas', 22.0, 0, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'TC-003', 'Tarjeta de Credito Platinum', 'TARJETA_CREDITO', 'Tarjeta de credito premium con multiples beneficios', 20.0, 0, 'COP', 'ACTIVO');

-- CREDITOS DE CONSUMO
INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CR-001', 'Credito de Libre Inversion', 'CREDITO_CONSUMO', 'Credito de consumo para libre destinacion', 18.5, 1000000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CR-002', 'Credito de Vehiculo', 'CREDITO_CONSUMO', 'Credito especializado para compra de vehiculo nuevo o usado', 16.0, 5000000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CR-003', 'Credito Educativo', 'CREDITO_CONSUMO', 'Credito para financiar estudios superiores', 12.0, 2000000, 'COP', 'ACTIVO');

-- PRODUCTO INACTIVO (para pruebas de escenarios de rechazo)
INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CA-OLD-001', 'Cuenta de Ahorros Antigua', 'CUENTA_AHORROS', 'Producto discontinuado solo para clientes existentes', 1.0, 100000, 'COP', 'INACTIVO');
