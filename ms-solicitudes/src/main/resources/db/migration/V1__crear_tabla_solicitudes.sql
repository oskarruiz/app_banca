-- =====================================================
-- Tablas del microservicio de solicitudes
-- =====================================================

CREATE SEQUENCE solicitudes_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE solicitudes (
    id NUMBER(19) PRIMARY KEY,
    numero_documento VARCHAR2(50) NOT NULL,
    codigo_producto VARCHAR2(50) NOT NULL,
    monto_inicial NUMBER(15,2) NOT NULL,
    moneda VARCHAR2(3) NOT NULL,
    estado VARCHAR2(20) NOT NULL DEFAULT 'PENDIENTE',
    motivo_rechazo VARCHAR2(500),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    fecha_aprobacion TIMESTAMP,
    version NUMBER(19) DEFAULT 0 NOT NULL,

    CONSTRAINT chk_solicitudes_monto CHECK (monto_inicial >= 0),
    CONSTRAINT chk_solicitudes_moneda CHECK (moneda IN ('COP', 'USD')),
    CONSTRAINT chk_solicitudes_estado CHECK (estado IN ('PENDIENTE', 'APROBADA', 'RECHAZADA')),
    CONSTRAINT chk_solicitudes_rechazo CHECK (
        (estado = 'RECHAZADA' AND motivo_rechazo IS NOT NULL)
        OR estado IN ('PENDIENTE', 'APROBADA')
    )
);

-- Regla de negocio a nivel BD: un cliente no puede tener dos
-- solicitudes PENDIENTES del mismo producto (índice único condicionado;
-- cuando la solicitud deja de estar pendiente, la expresión es NULL y
-- no restringe).
CREATE UNIQUE INDEX uq_solicitud_pendiente ON solicitudes (
    CASE WHEN estado = 'PENDIENTE'
         THEN numero_documento || '|' || codigo_producto
    END
);

CREATE INDEX idx_solicitudes_documento ON solicitudes(numero_documento);
CREATE INDEX idx_solicitudes_producto ON solicitudes(codigo_producto);
CREATE INDEX idx_solicitudes_estado ON solicitudes(estado);

COMMENT ON TABLE solicitudes IS 'Solicitudes de apertura de productos financieros';
COMMENT ON COLUMN solicitudes.estado IS 'PENDIENTE, APROBADA o RECHAZADA';
COMMENT ON COLUMN solicitudes.motivo_rechazo IS 'Motivo cuando la solicitud queda rechazada';

-- =====================================================
-- Tabla de eventos procesados: idempotencia del consumidor
-- Kafka (el mismo evento recibido dos veces no duplica efectos).
-- =====================================================
CREATE TABLE eventos_procesados (
    event_id VARCHAR2(100) PRIMARY KEY,
    tipo_evento VARCHAR2(100),
    fecha_procesamiento TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

COMMENT ON TABLE eventos_procesados IS 'Eventos Kafka ya procesados (idempotencia del consumidor)';
