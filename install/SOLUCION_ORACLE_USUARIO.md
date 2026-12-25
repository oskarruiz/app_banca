# Solución: Error de privilegios de Oracle en ms-solicitudes

## Problema

Al levantar el sistema por primera vez, el contenedor `ms-solicitudes` puede fallar con este error:

```
ORA-01045: user SOLICITUDES_USER lacks CREATE SESSION privilege; logon denied
```

## Causa

El script de inicialización `scripts/oracle-init/01_create_solicitudes_user.sql` que debería ejecutarse automáticamente al crear el contenedor de Oracle por primera vez, en algunas ocasiones no otorga todos los privilegios necesarios al usuario `SOLICITUDES_USER`.

## Solución Rápida

Ejecutar los siguientes comandos para otorgar los privilegios manualmente:

### Opción 1: Un solo comando (recomendado)

```bash
docker exec oracle-db bash -c "echo 'GRANT CONNECT, RESOURCE, CREATE SESSION, UNLIMITED TABLESPACE, CREATE TABLE, CREATE SEQUENCE, CREATE VIEW TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
```

### Opción 2: Privilegio por privilegio

```bash
docker exec oracle-db bash -c "echo 'GRANT CONNECT TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
docker exec oracle-db bash -c "echo 'GRANT RESOURCE TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
docker exec oracle-db bash -c "echo 'GRANT CREATE SESSION TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
docker exec oracle-db bash -c "echo 'GRANT UNLIMITED TABLESPACE TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
docker exec oracle-db bash -c "echo 'GRANT CREATE TABLE TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
docker exec oracle-db bash -c "echo 'GRANT CREATE SEQUENCE TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
docker exec oracle-db bash -c "echo 'GRANT CREATE VIEW TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
```

## Reiniciar ms-solicitudes

Después de otorgar los privilegios, reiniciar el servicio:

```bash
docker compose restart ms-solicitudes
```

## Verificar que funciona

Esperar 60 segundos y verificar el estado:

```bash
docker compose ps ms-solicitudes
```

Debe mostrar `STATUS: Up X minutes (healthy)`

Verificar el health endpoint:

```bash
curl http://localhost:8082/actuator/health
```

Debe responder:

```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "Oracle",
        "validationQuery": "isValid()"
      }
    }
  }
}
```

## Ver logs del servicio

```bash
docker compose logs --tail=50 ms-solicitudes
```

Buscar estas líneas que indican arranque exitoso:

```
INFO  o.f.core.internal.command.DbMigrate - Migrating schema "SOLICITUDES_USER" to version "1 - crear tabla solicitudes"
INFO  o.f.core.internal.command.DbMigrate - Migrating schema "SOLICITUDES_USER" to version "2 - insertar datos iniciales"
INFO  o.f.core.internal.command.DbMigrate - Successfully applied 2 migrations to schema "SOLICITUDES_USER"
INFO  c.b.s.SolicitudesApplication - Started SolicitudesApplication in 13.367 seconds
INFO  o.s.k.l.KafkaMessageListenerContainer - solicitudes-service-group: partitions assigned
```

## Prevención (opcional)

Si vas a destruir y recrear los contenedores con `docker compose down -v`, puedes editar el script de inicialización para asegurarte de que incluya todos los privilegios:

Editar `scripts/oracle-init/01_create_solicitudes_user.sql` y verificar que tenga:

```sql
CREATE USER SOLICITUDES_USER IDENTIFIED BY SolicitudesPass123;

GRANT CONNECT            TO SOLICITUDES_USER;
GRANT RESOURCE           TO SOLICITUDES_USER;
GRANT UNLIMITED TABLESPACE TO SOLICITUDES_USER;
GRANT CREATE SESSION     TO SOLICITUDES_USER;
GRANT CREATE TABLE       TO SOLICITUDES_USER;
GRANT CREATE SEQUENCE    TO SOLICITUDES_USER;
GRANT CREATE VIEW        TO SOLICITUDES_USER;

/
```

El delimitador `/` al final es importante para que Oracle ejecute el último statement.

## Verificar usuario y privilegios en Oracle

Conectarse a Oracle:

```bash
docker exec -it oracle-db sqlplus system/OraclePassword123@XEPDB1
```

Consultar privilegios otorgados:

```sql
SELECT * FROM dba_sys_privs WHERE grantee = 'SOLICITUDES_USER';
SELECT * FROM dba_role_privs WHERE grantee = 'SOLICITUDES_USER';
EXIT;
```

## Notas adicionales

- Este problema solo ocurre con `SOLICITUDES_USER` porque es creado por un script customizado en `docker-entrypoint-initdb.d/`.
- `PRODUCTOS_USER` no tiene este problema porque la imagen `gvenzl/oracle-xe` lo crea automáticamente con la variable de entorno `APP_USER` y le otorga todos los privilegios necesarios.
- Los scripts en `/docker-entrypoint-initdb.d/` solo se ejecutan la **primera vez** que se crea el contenedor. Si ya existe el volumen de datos, no se vuelven a ejecutar.
- Para forzar la re-ejecución: `docker compose down -v` (borra todo) y luego `docker compose up -d --build`.
