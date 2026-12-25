-- ============================================
-- Datos iniciales para pruebas
-- Productos Financieros del Banco
-- ============================================

-- CUENTAS DE AHORROS
INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CA-001', 'Cuenta de Ahorros Básica', 'CUENTA_AHORROS', 
        'Cuenta de ahorros tradicional sin cuota de manejo', 1.5, 50000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CA-002', 'Cuenta de Ahorros Premium', 'CUENTA_AHORROS', 
        'Cuenta de ahorros con beneficios adicionales y mayor rentabilidad', 2.5, 500000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CA-USD-001', 'Cuenta de Ahorros en Dólares', 'CUENTA_AHORROS', 
        'Cuenta de ahorros en moneda extranjera (USD)', 0.5, 100, 'USD', 'ACTIVO');

-- CUENTAS CORRIENTES
INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CC-001', 'Cuenta Corriente Personal', 'CUENTA_CORRIENTE', 
        'Cuenta corriente para personas naturales con chequera', 0.0, 100000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CC-002', 'Cuenta Corriente Empresarial', 'CUENTA_CORRIENTE', 
        'Cuenta corriente para empresas con múltiples beneficios', 0.0, 1000000, 'COP', 'ACTIVO');

-- CDT (Certificados de Depósito a Término)
INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CDT-90', 'CDT 90 días', 'CDT', 
        'Certificado de Depósito a Término a 90 días', 8.5, 1000000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CDT-180', 'CDT 180 días', 'CDT', 
        'Certificado de Depósito a Término a 180 días con mejor tasa', 9.0, 1000000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CDT-USD-90', 'CDT 90 días en Dólares', 'CDT', 
        'Certificado de Depósito a Término en USD a 90 días', 3.0, 1000, 'USD', 'ACTIVO');

-- TARJETAS DE CRÉDITO
INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'TC-001', 'Tarjeta de Crédito Clásica', 'TARJETA_CREDITO', 
        'Tarjeta de crédito básica con cupo inicial', 24.5, 0, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'TC-002', 'Tarjeta de Crédito Gold', 'TARJETA_CREDITO', 
        'Tarjeta de crédito con beneficios y millas', 22.0, 0, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'TC-003', 'Tarjeta de Crédito Platinum', 'TARJETA_CREDITO', 
        'Tarjeta de crédito premium con múltiples beneficios', 20.0, 0, 'COP', 'ACTIVO');

-- CRÉDITOS DE CONSUMO
INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CR-001', 'Crédito de Libre Inversión', 'CREDITO_CONSUMO', 
        'Crédito de consumo para libre destinación', 18.5, 1000000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CR-002', 'Crédito de Vehículo', 'CREDITO_CONSUMO', 
        'Crédito especializado para compra de vehículo nuevo o usado', 16.0, 5000000, 'COP', 'ACTIVO');

INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CR-003', 'Crédito Educativo', 'CREDITO_CONSUMO', 
        'Crédito para financiar estudios superiores', 12.0, 2000000, 'COP', 'ACTIVO');

-- PRODUCTO INACTIVO (para pruebas)
INSERT INTO productos (id, codigo, nombre, tipo, descripcion, tasa_interes_anual, monto_minimo, moneda, estado)
VALUES (productos_seq.NEXTVAL, 'CA-OLD-001', 'Cuenta de Ahorros Antigua', 'CUENTA_AHORROS', 
        'Producto discontinuado - solo para clientes existentes', 1.0, 100000, 'COP', 'INACTIVO');

COMMIT;

-- Verificar inserción
SELECT COUNT(*) AS total_productos FROM productos;
SELECT tipo, COUNT(*) AS cantidad FROM productos GROUP BY tipo;
