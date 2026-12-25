# Guía de Instalación — Banca Digital

Instrucciones paso a paso para levantar localmente el sistema completo:
Oracle, Kafka, ms-productos, ms-solicitudes y el frontend Angular.

**Tiempo estimado primera ejecución:** 15 – 25 minutos  
(descarga de imágenes Docker + compilación interna de Maven y npm)

**Tiempo en ejecuciones siguientes:** 2 – 4 minutos  
(imágenes ya cacheadas, solo arranque de contenedores)

> **✅ Estado:** Sistema completamente funcional. Todos los servicios desplegados y verificados (última actualización: 25/12/2026)

---

## Requisitos previos

| Herramienta | Versión mínima | Verificar |
|---|---|---|
| Git | 2.30 | `git --version` |
| Docker Engine | 24.0 | `docker --version` |
| Docker Compose plugin | 2.0 | `docker compose version` |

No se necesita Java, Maven ni Node instalados: las compilaciones ocurren
dentro de los contenedores (Dockerfiles multi-stage).

Recursos recomendados para Docker:
- **RAM:** 8 GB libres (Oracle XE usa ~2 GB, Kafka ~512 MB, cada microservicio ~512 MB)
- **CPU:** 4 núcleos
- **Disco:** 6 GB libres para imágenes y datos

> **Windows / Mac:** abrir Docker Desktop → Settings → Resources y
> asignar al menos 8 GB de RAM antes de continuar.

---

## ⚠️ Requisito previo en Windows — Puerto 1521

El sistema usa Oracle XE dentro de Docker en el puerto **1521**.

Si tienes **Oracle Database instalado localmente en Windows** (servicio
`OracleServiceXE` o `OracleOraDB21Home1TNSListener`), ese proceso ya
ocupa el puerto 1521 y el contenedor Docker de Oracle no puede arrancar.

**Debes detener los servicios Oracle locales ANTES de levantar Docker:**

```powershell
# PowerShell como Administrador
Stop-Service OracleOraDB21Home1TNSListener -Force
Stop-Service OracleServiceXE              -Force
Stop-Service OracleJobSchedulerXE         -ErrorAction SilentlyContinue
Stop-Service OracleOraDB21Home1MTSRecoveryService -ErrorAction SilentlyContinue
Stop-Service OracleVssWriterXE            -ErrorAction SilentlyContinue
```

Verificar que el puerto quedó libre:

```powershell
netstat -ano | findstr ":1521"
# Si no devuelve nada, el puerto está libre
```

Para restaurar Oracle local cuando termines de probar:

```powershell
Start-Service OracleServiceXE
Start-Service OracleOraDB21Home1TNSListener
```

> Si no tienes Oracle instalado en Windows, omite este paso.

---

## Paso 1 — Clonar el repositorio

```bash
git clone https://github.com/oskarruiz/app_banca.git
cd app_banca
```

Estructura que verás:

```
app_banca/
├── ms-productos/       microservicio del catálogo
├── ms-solicitudes/     microservicio de solicitudes
├── frontend/           aplicación Angular
├── scripts/oracle-init/  script de creación del esquema SOLICITUDES_USER
├── postman/            colección de Postman
├── docker-compose.yml
├── .env.example
└── README.md
```

---

## Paso 2 — Crear el archivo de variables de entorno

```bash
# Linux / Mac
cp .env.example .env

# Windows (PowerShell)
Copy-Item .env.example .env
```

El archivo `.env` ya contiene valores funcionales para desarrollo local.
**No necesitas editarlo** para la primera ejecución.  
Nunca commitees el `.env` real (ya está en `.gitignore`).

Contenido clave del `.env`:

```dotenv
# Oracle
ORACLE_PASSWORD=OraclePassword123
PRODUCTOS_DB_USER=PRODUCTOS_USER
PRODUCTOS_DB_PASSWORD=ProductosPass123
SOLICITUDES_DB_USER=SOLICITUDES_USER
SOLICITUDES_DB_PASSWORD=SolicitudesPass123
PRODUCTOS_DB_URL=jdbc:oracle:thin:@oracle:1521/XE
SOLICITUDES_DB_URL=jdbc:oracle:thin:@oracle:1521/XE

# Kafka
KAFKA_BOOTSTRAP_SERVERS=kafka:29092
KAFKA_TOPIC_PRODUCTO_DESACTIVADO=producto.desactivado

# Puertos expuestos al host
PRODUCTOS_SERVICE_PORT=8081
SOLICITUDES_SERVICE_PORT=8082
FRONTEND_PORT=4200
KAFKA_UI_PORT=8080
```

---

## Paso 3 — Levantar toda la infraestructura

```bash
docker compose up -d --build
```

Este único comando:
1. Descarga las imágenes de Oracle XE 21c, Kafka, Zookeeper, Kafka UI y nginx.
2. Compila los dos microservicios Java (Maven dentro del contenedor).
3. Compila el frontend Angular (npm dentro del contenedor).
4. Levanta los 7 servicios en la red `app-network`.
5. Oracle crea el esquema `PRODUCTOS_USER` automáticamente al iniciar.
6. El script `scripts/oracle-init/01_create_solicitudes_user.sql` crea el esquema `SOLICITUDES_USER`.
7. Flyway aplica las migraciones V1 y V2 en cada esquema (tablas + datos semilla).

**⚠️ Tiempo de espera:** Oracle tarda entre 60-90 segundos en inicializarse completamente.
Los microservicios esperan a que Oracle esté `healthy` antes de arrancar.

---

## Paso 4 — Otorgar privilegios a SOLICITUDES_USER (IMPORTANTE)

**Este paso previene el error común `ORA-01045` en el primer arranque.**

Espera a que Oracle esté saludable (verificar con `docker compose ps oracle-db`),
luego ejecuta estos comandos:

```bash
# Otorgar todos los privilegios necesarios
docker exec oracle-db bash -c "echo 'GRANT CONNECT, RESOURCE, CREATE SESSION, UNLIMITED TABLESPACE, CREATE TABLE, CREATE SEQUENCE, CREATE VIEW TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"

# Reiniciar ms-solicitudes para que tome los nuevos privilegios
docker compose restart ms-solicitudes
```

Esperar 60 segundos después del reinicio para que el servicio arranque completamente.

> **¿Por qué este paso?** El script de inicialización de Oracle a veces no otorga
> correctamente todos los privilegios en la primera ejecución. Este comando lo garantiza.

### Seguir el progreso en tiempo real (opcional)

Para ver los logs mientras los servicios arrancan:

```bash
# Todos los servicios
docker compose logs -f

# Solo un servicio específico
docker compose logs -f ms-solicitudes
docker compose logs -f ms-productos
docker compose logs -f oracle
```

---

## Paso 5 — Verificar que todos los servicios están activos

```bash
docker compose ps
```

Resultado esperado (todos en estado `healthy` o `running`):

```
NAME            STATUS          PORTS
oracle-db       healthy         0.0.0.0:1521->1521/tcp
zookeeper       running         0.0.0.0:2181->2181/tcp
kafka           healthy         0.0.0.0:9092->9092/tcp
kafka-ui        running         0.0.0.0:8080->8080/tcp
ms-productos    healthy         0.0.0.0:8081->8081/tcp
ms-solicitudes  healthy         0.0.0.0:8082->8082/tcp
frontend        running         0.0.0.0:4200->80/tcp
```

> **Nota:** Oracle puede tardar entre 60 y 90 segundos en completar su
> inicialización antes de que los microservicios puedan conectarse.
> Si `ms-productos` o `ms-solicitudes` reinician los primeros intentos,
> es normal: docker compose los reinicia automáticamente hasta que Oracle
> esté disponible.

Verificar health checks individualmente:

```bash
# MS Productos
curl http://localhost:8081/actuator/health

# MS Solicitudes
curl http://localhost:8082/actuator/health
```

Respuesta esperada:

```json
{ "status": "UP" }
```

---

## Paso 6 — Acceder a los servicios

| Servicio | URL |
|---|---|
| **Frontend Angular** | http://localhost:4200 |
| **API Productos** | http://localhost:8081/api/v1/productos |
| **Swagger Productos** | http://localhost:8081/swagger-ui.html |
| **API Solicitudes** | http://localhost:8082/api/v1/solicitudes |
| **Swagger Solicitudes** | http://localhost:8082/swagger-ui.html |
| **Kafka UI** (ver tópicos y eventos) | http://localhost:8080 |
| **Oracle** | `localhost:1521` servicio `XE`, usuarios `PRODUCTOS_USER` / `SOLICITUDES_USER` |

---

## Paso 7 — Cargar la colección Postman (opcional)

1. Abrir Postman.
2. **Import** → seleccionar `postman/app_banca.postman_collection.json`.
3. **Import** → seleccionar `postman/app_banca.postman_environment.json`.
4. Activar el entorno **"Banca Digital - Local"** en la esquina superior derecha.
5. Ejecutar las carpetas en orden:  
   - **Productos** → crear, consultar, listar, actualizar, desactivar  
   - **Solicitudes** → crear (pendiente y rechazadas), aprobar, consultar  
   - **Flujo de evento Kafka** → 3 pasos encadenados para ver el rechazo en cascada

---

## Paso 8 — Ejecutar las pruebas automáticas

Requiere Java 17 y Maven instalados localmente:

```bash
# MS Productos (41 tests)
cd ms-productos
mvn test

# MS Solicitudes (23 tests)
cd ../ms-solicitudes
mvn test

# Reporte de cobertura JaCoCo (se genera en target/site/jacoco/index.html)
mvn verify
```

---

## Gestión de contenedores

### Detener sin borrar datos

```bash
docker compose stop
```

### Volver a iniciar (sin reconstruir)

```bash
docker compose start
```

### Reiniciar y reconstruir imágenes (tras cambios en el código)

```bash
docker compose up -d --build
```

### Detener y eliminar contenedores (conserva volúmenes / datos Oracle)

```bash
docker compose down
```

### Eliminar todo: contenedores, redes y volúmenes de datos

```bash
docker compose down -v
```

> ⚠️ El flag `-v` borra los datos de Oracle y Kafka.
> La próxima vez que arranques volverá a ejecutar las migraciones Flyway.

### Ver logs con marca de tiempo

```bash
docker compose logs -f --timestamps ms-productos
```

### Conectarse a Oracle desde la terminal

```bash
# Abrir SQLPlus dentro del contenedor
docker exec -it oracle-db sqlplus PRODUCTOS_USER/ProductosPass123@XE

# Esquema de solicitudes
docker exec -it oracle-db sqlplus SOLICITUDES_USER/SolicitudesPass123@XE
```

---

## Solución de problemas frecuentes

### Oracle no levanta o queda en estado `starting`

```bash
docker compose logs oracle | tail -30
```

Causas habituales:
- **Poca memoria:** aumentar RAM en Docker Desktop a 8 GB.
- **Puerto 1521 ocupado:** cambiar `1521:1521` por `1522:1521` en `docker-compose.yml` y
  actualizar las URLs JDBC en `.env`.
- **Volumen corrupto:** `docker compose down -v` y volver a arrancar.

### Microservicio no conecta a Oracle

Los microservicios esperan a que Oracle esté `healthy`. Si el healthcheck tarda,
los servicios reinician automáticamente. Verificar con:

```bash
docker compose logs ms-productos | grep -i "flyway\|datasource\|started"
```

Mensaje de inicio correcto:

```
Flyway - Migrating schema "PRODUCTOS_USER" to version 1
Flyway - Migrating schema "PRODUCTOS_USER" to version 2
Started ProductosApplication in 12.3 seconds
```

### Kafka no está disponible

```bash
docker compose logs kafka | tail -20
docker compose restart zookeeper kafka
```

### Puerto 8081 u 8082 ya en uso

Editar `.env` y cambiar los puertos:

```dotenv
PRODUCTOS_SERVICE_PORT=8091
SOLICITUDES_SERVICE_PORT=8092
```

Y volver a levantar:

```bash
docker compose up -d
```

### El frontend muestra "Error al cargar productos"

Los microservicios configuran CORS para aceptar peticiones desde cualquier origen en
localhost. Verificar que `ms-productos` esté `healthy` antes de usar el frontend:

```bash
curl http://localhost:8081/actuator/health
```

---

## Datos semilla disponibles al iniciar

### Productos (esquema PRODUCTOS_USER)

| Código | Nombre | Tipo | Moneda | Tasa | Monto mínimo | Estado |
|---|---|---|---|---|---|---|
| CA-001 | Cuenta de Ahorros Básica | CUENTA_AHORROS | COP | 1.5% | 50.000 | ACTIVO |
| CA-002 | Cuenta de Ahorros Premium | CUENTA_AHORROS | COP | 2.5% | 500.000 | ACTIVO |
| CA-USD-001 | Cuenta de Ahorros en Dólares | CUENTA_AHORROS | USD | 0.5% | 100 | ACTIVO |
| CC-001 | Cuenta Corriente Personal | CUENTA_CORRIENTE | COP | 0.0% | 100.000 | ACTIVO |
| CC-002 | Cuenta Corriente Empresarial | CUENTA_CORRIENTE | COP | 0.0% | 1.000.000 | ACTIVO |
| CDT-90 | CDT 90 días | CDT | COP | 8.5% | 1.000.000 | ACTIVO |
| CDT-180 | CDT 180 días | CDT | COP | 9.0% | 1.000.000 | ACTIVO |
| CDT-USD-90 | CDT 90 días en Dólares | CDT | USD | 3.0% | 1.000 | ACTIVO |
| TC-001 | Tarjeta de Crédito Clásica | TARJETA_CREDITO | COP | 24.5% | 0 | ACTIVO |
| TC-002 | Tarjeta de Crédito Gold | TARJETA_CREDITO | COP | 22.0% | 0 | ACTIVO |
| TC-003 | Tarjeta de Crédito Platinum | TARJETA_CREDITO | COP | 20.0% | 0 | ACTIVO |
| CR-001 | Crédito de Libre Inversión | CREDITO_CONSUMO | COP | 18.5% | 1.000.000 | ACTIVO |
| CR-002 | Crédito de Vehículo | CREDITO_CONSUMO | COP | 16.0% | 5.000.000 | ACTIVO |
| CR-003 | Crédito Educativo | CREDITO_CONSUMO | COP | 12.0% | 2.000.000 | ACTIVO |
| CA-OLD-001 | Cuenta de Ahorros Antigua | CUENTA_AHORROS | COP | 1.0% | 100.000 | **INACTIVO** |

### Solicitudes (esquema SOLICITUDES_USER)

| Id | Documento | Producto | Monto | Estado | Motivo rechazo |
|---|---|---|---|---|---|
| 1 | 1032456789 | CA-001 | 200.000 COP | APROBADA | — |
| 2 | 1032456789 | CDT-90 | 2.000.000 COP | PENDIENTE | — |
| 3 | 79654321 | TC-001 | 0 COP | PENDIENTE | — |
| 4 | 79654321 | CA-OLD-001 | 150.000 COP | RECHAZADA | Producto inactivo |
| 5 | 1029384756 | CR-001 | 500.000 COP | RECHAZADA | El monto inicial no cubre el monto mínimo de apertura |
| 6 | 1029384756 | CA-002 | 800.000 COP | PENDIENTE | — |
| 7 | 5544332211 | CDT-180 | 1.500.000 COP | PENDIENTE | — |
| 8 | 5544332211 | CC-001 | 300.000 COP | RECHAZADA | La moneda de la solicitud no coincide con la del producto |

---

## Arquitectura del sistema levantado

```
http://localhost:4200    ←  Frontend Angular (nginx)
         │
         ├── http://localhost:8081   ←  ms-productos  (Spring Boot 3)
         │            │                     │
         │       Caffeine cache        Oracle :1521
         │       Kafka producer        esquema PRODUCTOS_USER
         │
         └── http://localhost:8082   ←  ms-solicitudes (Spring Boot 3)
                      │                     │
              RestClient → 8081       Oracle :1521
              Resilience4j            esquema SOLICITUDES_USER
              Kafka consumer

http://localhost:8080    ←  Kafka UI
http://localhost:9092    ←  Kafka (interno: kafka:29092)
```
