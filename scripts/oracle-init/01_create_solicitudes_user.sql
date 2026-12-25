-- Se ejecuta una sola vez al inicializar el contenedor de Oracle.
-- El usuario PRODUCTOS_USER lo crea la imagen gvenzl vía APP_USER;
-- aquí se crea el segundo esquema independiente del microservicio
-- de solicitudes (una base de datos lógica por microservicio).

CREATE USER SOLICITUDES_USER IDENTIFIED BY "SolicitudesPass123";

GRANT CONNECT, RESOURCE, UNLIMITED TABLESPACE TO SOLICITUDES_USER;
