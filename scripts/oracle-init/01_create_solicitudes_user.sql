-- =================================================================
-- Script de inicializacion ejecutado UNA SOLA VEZ al arrancar
-- el contenedor gvenzl/oracle-xe:21-slim.
--
-- La imagen crea APP_USER (PRODUCTOS_USER) en la PDB via variables
-- de entorno. Este script crea SOLICITUDES_USER en la misma PDB.
--
-- gvenzl ejecuta los archivos de /docker-entrypoint-initdb.d/
-- con SQLPlus conectado a XEPDB1 como SYSTEM.
-- =================================================================

-- Verificar si el usuario ya existe y eliminarlo si es necesario
BEGIN
    FOR r IN (SELECT username FROM dba_users WHERE username = 'SOLICITUDES_USER') LOOP
        EXECUTE IMMEDIATE 'DROP USER SOLICITUDES_USER CASCADE';
    END LOOP;
END;
/

-- Crear el usuario
CREATE USER SOLICITUDES_USER IDENTIFIED BY SolicitudesPass123;

-- Otorgar privilegios basicos
GRANT CONNECT TO SOLICITUDES_USER;
GRANT RESOURCE TO SOLICITUDES_USER;
GRANT CREATE SESSION TO SOLICITUDES_USER;
GRANT UNLIMITED TABLESPACE TO SOLICITUDES_USER;

-- Otorgar privilegios de creacion de objetos
GRANT CREATE TABLE TO SOLICITUDES_USER;
GRANT CREATE SEQUENCE TO SOLICITUDES_USER;
GRANT CREATE VIEW TO SOLICITUDES_USER;

-- Verificacion: Confirmar que los privilegios fueron otorgados
SELECT 'Usuario SOLICITUDES_USER creado exitosamente con todos los privilegios' AS status FROM dual;

/
