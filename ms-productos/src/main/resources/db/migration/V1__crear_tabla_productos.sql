-- ============================================
-- Tabla: PRODUCTOS
-- Descripción: Catálogo de productos financieros
-- ============================================

CREATE SEQUENCE productos_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE productos (
    id NUMBER(19) PRIMARY KEY,
    codigo VARCHAR2(50) NOT NULL UNIQUE,
    nombre VARCHAR2(200) NOT NULL,
    tipo VARCHAR2(50) NOT NULL,
    descripcion VARCHAR2(1000),
    tasa_interes_anual NUMBER(5,2) NOT NULL,
    monto_minimo NUMBER(15,2) NOT NULL,
    moneda VARCHAR2(3) NOT NULL,
    estado VARCHAR2(20) NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version NUMBER(19) DEFAULT 0 NOT NULL,
    
    CONSTRAINT chk_productos_tasa CHECK (tasa_interes_anual BETWEEN 0 AND 100),
    CONSTRAINT chk_productos_monto CHECK (monto_minimo >= 0),
    CONSTRAINT chk_productos_tipo CHECK (tipo IN ('CUENTA_AHORROS', 'CUENTA_CORRIENTE', 'CDT', 'TARJETA_CREDITO', 'CREDITO_CONSUMO')),
    CONSTRAINT chk_productos_moneda CHECK (moneda IN ('COP', 'USD')),
    CONSTRAINT chk_productos_estado CHECK (estado IN ('ACTIVO', 'INACTIVO')),
    CONSTRAINT chk_productos_moneda_tipo CHECK (
        (moneda = 'USD' AND tipo IN ('CUENTA_AHORROS', 'CDT')) 
        OR moneda = 'COP'
    )
);

-- Índices para optimizar consultas
CREATE INDEX idx_productos_codigo ON productos(codigo);
CREATE INDEX idx_productos_tipo ON productos(tipo);
CREATE INDEX idx_productos_estado ON productos(estado);
CREATE INDEX idx_productos_tipo_estado ON productos(tipo, estado);
CREATE INDEX idx_productos_tasa ON productos(tasa_interes_anual);

-- Trigger para actualizar fecha_actualizacion automáticamente
CREATE OR REPLACE TRIGGER trg_productos_updated
BEFORE UPDATE ON productos
FOR EACH ROW
BEGIN
    :NEW.fecha_actualizacion := CURRENT_TIMESTAMP;
END;
/

-- Comentarios en la tabla
COMMENT ON TABLE productos IS 'Catálogo de productos financieros del banco';
COMMENT ON COLUMN productos.codigo IS 'Código único del producto (inmutable)';
COMMENT ON COLUMN productos.tipo IS 'Tipo de producto financiero';
COMMENT ON COLUMN productos.tasa_interes_anual IS 'Tasa de interés anual en porcentaje (0-100)';
COMMENT ON COLUMN productos.monto_minimo IS 'Monto mínimo requerido para apertura';
COMMENT ON COLUMN productos.moneda IS 'Moneda del producto (COP o USD)';
COMMENT ON COLUMN productos.estado IS 'Estado del producto (ACTIVO o INACTIVO)';
COMMENT ON COLUMN productos.version IS 'Versión para optimistic locking';
