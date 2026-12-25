-- =================================================================
-- Script de inicializacion de Oracle ejecutado UNA SOLA VEZ
-- al arrancar el contenedor gvenzl/oracle-xe:21-slim.
--
-- La imagen crea automaticamente APP_USER (= PRODUCTOS_USER) en la PDB
-- mediante las variables de entorno APP_USER / APP_USER_PASSWORD.
-- Este script crea el segundo esquema SOLICITUDES_USER en la misma PDB.
--
-- La imagen gvenzl ejecuta los scripts de /docker-entrypoint-initdb.d/
-- conectada a la PDB (XEPDB1) como SYSTEM, por lo que no es necesario
-- cambiar de contenedor ni usar ALTER SESSION SET CONTAINER.
-- =================================================================

CREATE USER SOLICITUDES_USER IDENTIFIED BY "SolicitudesPass123";

GRANT CONNECT TO SOLICITUDES_USER;
GRANT RESOURCE TO SOLICITUDES_USER;
GRANT UNLIMITED TABLESPACE TO SOLICITUDES_USER;
GRANT CREATE SESSION TO SOLICITUDES_USER;
GRANT CREATE TABLE TO SOLICITUDES_USER;
GRANT CREATE SEQUENCE TO SOLICITUDES_USER;
GRANT CREATE INDEX TO SOLICITUDES_USER;
GRANT CREATE VIEW TO SOLICITUDES_USER;
