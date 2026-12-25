-- =================================================================
-- V1: Tablas del microservicio de solicitudes
-- Compatible Flyway 9 + Oracle XE 21c (XEPDB1)
-- Reglas: sin bloques PL/SQL, sin COMMIT explicito,
--         DECODE() en indice funcional es DDL puro (OK en Oracle)
-- =================================================================

CREATE SEQUENCE solicitudes_seq
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

CREATE TABLE solicitudes (
    id                  NUMBER(19)   NOT NULL,
    numero_documento    VARCHAR2(50) NOT NULL,
    codigo_producto     VARCHAR2(50) NOT NULL,
    monto_inicial       NUMBER(15,2) NOT NULL,
    moneda              VARCHAR2(3)  NOT NULL,
    estado              VARCHAR2(20) DEFAULT 'PENDIENTE' NOT NULL,
    motivo_rechazo      VARCHAR2(500),
    fecha_creacion      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    fecha_actualizacion TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    fecha_aprobacion    TIMESTAMP,
    version             NUMBER(19)   DEFAULT 0 NOT NULL
);

ALTER TABLE solicitudes ADD CONSTRAINT pk_solicitudes
    PRIMARY KEY (id);

ALTER TABLE solicitudes ADD CONSTRAINT chk_solicitudes_monto
    CHECK (monto_inicial >= 0);

ALTER TABLE solicitudes ADD CONSTRAINT chk_solicitudes_moneda
    CHECK (moneda IN ('COP','USD'));

ALTER TABLE solicitudes ADD CONSTRAINT chk_solicitudes_estado
    CHECK (estado IN ('PENDIENTE','APROBADA','RECHAZADA'));

-- Indice funcional con DECODE: Oracle devuelve NULL para filas no PENDIENTES.
-- NULL nunca viola unicidad en Oracle, por lo que solo aplica a PENDIENTES.
-- Es DDL puro sin PL/SQL: compatible con Flyway.
CREATE UNIQUE INDEX uq_solicitud_pendiente ON solicitudes
    (DECODE(estado, 'PENDIENTE', numero_documento || '|' || codigo_producto, NULL));

CREATE INDEX idx_solicitudes_documento ON solicitudes(numero_documento);
CREATE INDEX idx_solicitudes_producto  ON solicitudes(codigo_producto);
CREATE INDEX idx_solicitudes_estado    ON solicitudes(estado);

-- =================================================================
-- Tabla de idempotencia del consumidor Kafka
-- =================================================================

CREATE TABLE eventos_procesados (
    event_id            VARCHAR2(100) NOT NULL,
    tipo_evento         VARCHAR2(100),
    fecha_procesamiento TIMESTAMP     DEFAULT CURRENT_TIMESTAMP NOT NULL
);

ALTER TABLE eventos_procesados ADD CONSTRAINT pk_eventos
    PRIMARY KEY (event_id);
