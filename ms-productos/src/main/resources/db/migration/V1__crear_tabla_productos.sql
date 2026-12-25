-- =================================================================
-- V1: Tabla PRODUCTOS
-- Compatible Flyway 9 + Oracle XE 21c (XEPDB1)
-- Reglas: sin bloques PL/SQL, sin COMMIT explicito,
--         sin SELECT de verificacion, sin indices duplicados
--         (PRIMARY KEY y UNIQUE ya crean su propio indice en Oracle)
-- =================================================================

CREATE SEQUENCE productos_seq
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

CREATE TABLE productos (
    id                  NUMBER(19)   NOT NULL,
    codigo              VARCHAR2(50) NOT NULL,
    nombre              VARCHAR2(200) NOT NULL,
    tipo                VARCHAR2(50) NOT NULL,
    descripcion         VARCHAR2(1000),
    tasa_interes_anual  NUMBER(5,2)  NOT NULL,
    monto_minimo        NUMBER(15,2) NOT NULL,
    moneda              VARCHAR2(3)  NOT NULL,
    estado              VARCHAR2(20) DEFAULT 'ACTIVO' NOT NULL,
    fecha_creacion      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    fecha_actualizacion TIMESTAMP    DEFAULT CURRENT_TIMESTAMP NOT NULL,
    version             NUMBER(19)   DEFAULT 0 NOT NULL
);

ALTER TABLE productos ADD CONSTRAINT pk_productos
    PRIMARY KEY (id);

ALTER TABLE productos ADD CONSTRAINT uq_productos_codigo
    UNIQUE (codigo);

ALTER TABLE productos ADD CONSTRAINT chk_productos_tasa
    CHECK (tasa_interes_anual >= 0 AND tasa_interes_anual <= 100);

ALTER TABLE productos ADD CONSTRAINT chk_productos_monto
    CHECK (monto_minimo >= 0);

ALTER TABLE productos ADD CONSTRAINT chk_productos_tipo
    CHECK (tipo IN ('CUENTA_AHORROS','CUENTA_CORRIENTE','CDT','TARJETA_CREDITO','CREDITO_CONSUMO'));

ALTER TABLE productos ADD CONSTRAINT chk_productos_moneda
    CHECK (moneda IN ('COP','USD'));

ALTER TABLE productos ADD CONSTRAINT chk_productos_estado
    CHECK (estado IN ('ACTIVO','INACTIVO'));

ALTER TABLE productos ADD CONSTRAINT chk_productos_moneda_tipo
    CHECK ((moneda = 'USD' AND tipo IN ('CUENTA_AHORROS','CDT')) OR moneda = 'COP');

-- Indices adicionales (pk y uq ya tienen el suyo propio en Oracle)
CREATE INDEX idx_productos_tipo     ON productos(tipo);
CREATE INDEX idx_productos_estado   ON productos(estado);
CREATE INDEX idx_productos_tipo_est ON productos(tipo, estado);
CREATE INDEX idx_productos_tasa     ON productos(tasa_interes_anual);
