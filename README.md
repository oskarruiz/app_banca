# Banca Digital — Microservicios de Productos Financieros y Solicitudes

![CI Pipeline](https://github.com/oskarruiz/app_banca/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen)
![Tests](https://img.shields.io/badge/tests-65%20passing-success)

Prueba técnica «Líder Técnico Java». Repositorio único con una carpeta por microservicio
(`ms-productos`, `ms-solicitudes`) y una carpeta para el frontend opcional (`frontend`).

| Componente | Tecnología | Puerto |
|---|---|---|
| ms-productos | Java 17 · Spring Boot 3 · Oracle · Flyway · Kafka (productor) · Caffeine | 8081 |
| ms-solicitudes | Java 17 · Spring Boot 3 · Oracle · Flyway · Kafka (consumidor) · Resilience4j | 8082 |
| frontend | Angular 17 sobre nginx | 4200 |
| Oracle XE 21c | Dos esquemas: `PRODUCTOS_USER` y `SOLICITUDES_USER` | 1521 |
| Kafka + Zookeeper | Tópico `producto.desactivado` | 9092 |
| Kafka UI | Monitoreo de tópicos y eventos | 8080 |

---

## 1. Descripción de la solución y decisiones técnicas

El dominio se divide en dos microservicios con base de datos propia (dos esquemas Oracle
independientes, cada uno con sus migraciones Flyway):

- **ms-productos** es el dueño del catálogo: CRUD de productos con reglas de negocio en el
  dominio (código único e inmutable, tasa 0–100 %, monto mínimo no negativo, USD solo en
  cuentas de ahorros y CDT, producto inactivo no actualizable hasta reactivarse). La consulta
  por código, que es la operación más frecuente del sistema, se sirve desde una caché Caffeine
  que se invalida cuando el producto cambia. Al desactivar un producto publica un evento Kafka.
- **ms-solicitudes** recibe las solicitudes de apertura: al crearlas consulta por REST el
  microservicio de productos (existencia, estado activo, moneda y monto mínimo); si pasa queda
  `PENDIENTE` y si no queda `RECHAZADA` con el motivo. El asesor aprueba solicitudes pendientes.
  Consume el evento de producto desactivado y rechaza en bloque las solicitudes pendientes de
  ese producto con el motivo «producto desactivado».

Ambos servicios usan **arquitectura hexagonal**: el dominio (`domain/model`, `domain/port`)
no depende de Spring, JPA ni Kafka; la capa de aplicación implementa los casos de uso y los
adaptadores de entrada (REST, listener Kafka) y de salida (JPA, RestClient, Kafka producer)
traducen entre transporte y dominio.

**Decisiones principales y su porqué:**

| Decisión | Por qué |
|---|---|
| **Kafka** como broker (frente a RabbitMQ) | El evento de producto desactivado debe sobrevivir a reinicios del consumidor: la persistencia y el offset de Kafka permiten reentrega y repetición del flujo, y el escenario bancario tiende a crecer hacia más eventos. Con un solo broker en docker compose el costo operativo es el mismo. |
| **Oracle XE 21c (imagen `gvenzl/oracle-xe:21-slim`)** | El banco opera sobre Oracle; con dos esquemas (`PRODUCTOS_USER`, `SOLICITUDES_USER`) cada microservicio conserva su base de datos lógica y sus migraciones, sin duplicar contenedores pesados. La imagen slim reduce arranque y memoria respecto a la oficial. |
| **Flyway** para versionar el esquema | SQL puro revisable por DBAs y ejecución idempente al arranque de cada servicio sobre su propio esquema. |
| **RestClient** (frente a WebClient/OpenFeign) | La llamada entre microservicios es síncrona y bloqueante; RestClient es el cliente imperativo nativo de Spring Boot 3 sin dependencias extra (Spring Cloud/OpenFeign) ni servidor reactivo, con timeout y propagación de cabeceras fáciles de configurar. |
| **Caffeine** para la caché de productos | La consulta por código es de altísima frecuencia; Caffeine es caché en proceso, sin componente externo, con estadísticas y expiración por escritura (5 min) más `@CacheEvict` en cada cambio del producto. |
| **Resilience4j (retry + circuit breaker)** | Si ms-productos no responde, la solicitud ni se aprueba por error ni se pierde: tras los reintentos el circuito abre y el fallback responde **503 con un mensaje claro** para que el cliente intente más tarde. También fija el tiempo máximo de espera (timeout de 3 s en el RestClient). |
| **Idempotencia del consumidor** con tabla `EVENTOS_PROCESADOS` | Kafka garantiza al menos una entrega: el listener registra el `eventId` y si llega dos veces lo ignora sin fallar. |
| **`X-Correlation-Id`** | Un filtro lo captura o genera en cada petición, lo deja en el MDC (aparece en todos los logs de ambos servicios) y el RestClient lo propaga entre microservicios. |
| **Dockerfiles multi-stage** | El equipo evaluador solo necesita Git y Docker: Maven/Node y las compilaciones ocurren dentro del contenedor. |
| **Frontend Angular** (punto adicional) | Catálogo con filtros y paginación, formulario de solicitud, consulta por cliente y registro de productos, permitiendo demostrar el flujo completo (incluido el evento de desactivación) desde el navegador. |

---

## 2. Requisitos previos

Solo se necesita para instalar y ejecutar todo el sistema:

- **Git** 2.30 o superior
- **Docker Engine** 24 o superior con el plugin **Docker Compose v2** (`docker compose version`)
- Recursos recomendados: 8 GB de RAM libres para Docker y ~6 GB de disco (imágenes de Oracle,
  Kafka, JDK, Node y nginx)

Para ejecutar las pruebas unitarias fuera de Docker se requiere además Java 17 y Maven 3.8+
(no son necesarios para levantar el sistema).

---

## 3. Pasos de instalación

### ⚡ Instalación Rápida (Recomendada)

```bash
# 1. Clonar el repositorio
git clone https://github.com/oskarruiz/app_banca.git
cd app_banca

# 2. Crear el archivo de variables de entorno
cp .env.example .env

# 3. Levantar toda la infraestructura (primera vez: 10-15 minutos)
docker compose up -d --build

# 4. Esperar inicialización de Oracle (90 segundos)
# Verificar con: docker compose ps
# Oracle debe mostrar: "Up X seconds (healthy)"

# 5. Otorgar privilegios a SOLICITUDES_USER (paso preventivo)
docker exec oracle-db bash -c "echo 'GRANT CONNECT, RESOURCE, CREATE SESSION, UNLIMITED TABLESPACE, CREATE TABLE, CREATE SEQUENCE, CREATE VIEW TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"

# 6. Levantar ms-solicitudes
docker compose up -d ms-solicitudes

# 7. Verificar estado final (esperar 30 segundos)
docker compose ps
```

### ✅ Resultado Esperado

Todos los servicios deben mostrar estado `Up` o `Up (healthy)`:

```
NAME             STATUS                    PORTS
oracle-db        Up X minutes (healthy)    0.0.0.0:1521->1521/tcp
kafka            Up X minutes (healthy)    0.0.0.0:9092->9092/tcp
ms-productos     Up X minutes (healthy)    0.0.0.0:8081->8081/tcp
ms-solicitudes   Up X minutes (healthy)    0.0.0.0:8082->8082/tcp
frontend         Up X minutes              0.0.0.0:4200->80/tcp
zookeeper        Up X minutes              0.0.0.0:2181->2181/tcp
kafka-ui         Up X minutes              0.0.0.0:8080->8080/tcp
```

### 📝 Notas Importantes

**Primera ejecución:**
- Descarga imágenes Docker (~2 GB)
- Compila Java con Maven dentro de Docker
- Compila Angular con npm dentro de Docker
- Tiempo total: 10-15 minutos (siguientes ejecuciones: 2-3 minutos por caché)

**Oracle Database:**
- La primera vez crea los esquemas `PRODUCTOS_USER` y `SOLICITUDES_USER`
- Flyway ejecuta automáticamente las migraciones (4 migraciones en total)
- Carga 15 productos y 8 solicitudes de ejemplo

**Paso 5 (privilegios Oracle):**
- **¿Por qué es necesario?** El script de inicialización de Oracle a veces no otorga correctamente todos los privilegios a `SOLICITUDES_USER`
- **¿Es siempre necesario?** Sí, como medida preventiva para garantizar funcionamiento correcto
- **¿Qué pasa si no lo ejecuto?** ms-solicitudes puede fallar con error `ORA-01045`

### 🔧 Comandos Útiles

```bash
# Ver logs de un servicio
docker compose logs ms-productos --tail=50
docker compose logs ms-solicitudes --tail=50

# Ver logs en tiempo real
docker compose logs -f ms-productos

# Reiniciar un servicio específico
docker compose restart ms-solicitudes

# Detener todo sin borrar datos
docker compose down

# Detener y borrar volúmenes (limpieza completa)
docker compose down -v

# Reconstruir un servicio específico
docker compose build ms-productos
docker compose up -d ms-productos
```

### ⚠️ Solución de Problemas

**Si ms-solicitudes falla con ORA-01045:**
```bash
# Verificar logs
docker compose logs ms-solicitudes --tail=30

# Otorgar privilegios uno por uno
docker exec oracle-db bash -c "echo 'GRANT CONNECT TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
docker exec oracle-db bash -c "echo 'GRANT RESOURCE TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
docker exec oracle-db bash -c "echo 'GRANT CREATE SESSION TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
docker exec oracle-db bash -c "echo 'GRANT UNLIMITED TABLESPACE TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"

# Reiniciar servicio
docker compose restart ms-solicitudes
```

**Si hay problemas de red entre contenedores:**
```bash
# Verificar que todos estén en la misma red
docker network ls
docker network inspect app_banca_app-network
```

**Si un servicio no arranca:**
```bash
# Ver logs completos desde el inicio
docker compose logs ms-productos

# Verificar que las dependencias estén healthy
docker compose ps
```

---

## 4. Direcciones y puertos

| Servicio | URL |
|---|---|
| API Productos | http://localhost:8081/api/v1/productos |
| Swagger Productos | http://localhost:8081/swagger-ui.html |
| Healthcheck Productos | http://localhost:8081/actuator/health |
| API Solicitudes | http://localhost:8082/api/v1/solicitudes |
| Swagger Solicitudes | http://localhost:8082/swagger-ui.html |
| Healthcheck Solicitudes | http://localhost:8082/actuator/health |
| Frontend Angular | http://localhost:4200 |
| Kafka UI (tópico `producto.desactivado`) | http://localhost:8080 |
| Oracle | `localhost:1521`, servicio `XE` (esquemas `PRODUCTOS_USER` / `SOLICITUDES_USER`) |

No se implementó seguridad con roles ni JWT (punto opcional no incluido), de modo que no hay
usuarios de prueba: las APIs quedan abiertas en localhost y se consumen directamente o desde el
frontend.

---

## 5. Cómo correr las pruebas automáticas

Con Java 17 y Maven instalados localmente (no requiere Docker ni Oracle: los tests unitarios y
de controlador usan Mockito y MockMvc):

```bash
cd ms-productos   && mvn test
cd ../ms-solicitudes && mvn test
```

Resultado esperado: **42 tests en ms-productos y 23 tests en ms-solicitudes (total: 65 tests)**, todos en verde,
incluida la prueba que simula la respuesta del otro microservicio (mock de
`ProductoClientPort`), la que verifica el **503** cuando ms-productos no responde y la de
idempotencia del consumidor Kafka. JaCoCo genera el reporte de cobertura en
`target/site/jacoco/index.html` de cada módulo (`mvn verify`).

---

## 6. Ejemplos de uso de la API

La colección completa está en `postman/app_banca.postman_collection.json` (entorno en
`postman/app_banca.postman_environment.json`). Ejemplos equivalentes con curl:

```bash
# Crear un producto
curl -X POST http://localhost:8081/api/v1/productos \
  -H "Content-Type: application/json" \
  -d '{"codigo":"CA-003","nombre":"Cuenta Ahorros Joven","tipo":"CUENTA_AHORROS",
       "descripcion":"Sin cuota de manejo","tasaInteresAnual":2.0,
       "montoMinimo":30000,"moneda":"COP"}'

# Consultar por código (servida desde caché)
curl http://localhost:8081/api/v1/productos/CA-001

# Listar con paginación y filtros (tipo, estado, rango de tasa)
curl "http://localhost:8081/api/v1/productos?page=0&size=10&tipo=CUENTA_AHORROS&estado=ACTIVO&tasaMin=0&tasaMax=100"

# Actualizar un producto (falla con 400 si está inactivo)
curl -X PUT http://localhost:8081/api/v1/productos/CA-003 \
  -H "Content-Type: application/json" \
  -d '{"codigo":"CA-003","nombre":"Cuenta Ahorros Joven Plus","tipo":"CUENTA_AHORROS",
       "tasaInteresAnual":3.0,"montoMinimo":30000,"moneda":"COP"}'

# Crear una solicitud (valida el producto por REST; queda PENDIENTE o RECHAZADA con motivo)
curl -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{"numeroDocumento":"1032456789","codigoProducto":"CA-001",
       "montoInicial":200000,"moneda":"COP"}'

# Aprobar una solicitud pendiente (acción del asesor)
curl -X PATCH http://localhost:8082/api/v1/solicitudes/1/aprobar

# Consultar una solicitud y listar las de un cliente
curl http://localhost:8082/api/v1/solicitudes/1
curl http://localhost:8082/api/v1/solicitudes/cliente/1032456789

# Desactivar un producto: publica el evento Kafka y las solicitudes
# pendientes de ese producto quedan RECHAZADAS con motivo 'producto desactivado'
curl -X PATCH http://localhost:8081/api/v1/productos/CDT-90/desactivar
```

---

## 7. Puntos adicionales implementados

- ✅ **Arquitectura hexagonal** (puertos y adaptadores) en ambos microservicios, con el dominio
  libre de dependencias de framework.
- ✅ **Caché en ms-productos** con Spring Cache + Caffeine, invalidada cuando el producto cambia
  (`@Cacheable` en la consulta por código, `@CacheEvict` en crear/actualizar/desactivar/activar).
- ✅ **Resiliencia en la llamada entre microservicios**: timeout de 3 s en el RestClient,
  reintentos y circuit breaker de Resilience4j con fallback que responde 503 con mensaje claro.
- ✅ **Consumidor de eventos idempotente**: tabla `EVENTOS_PROCESADOS` por `eventId`; el mismo
  evento dos veces no duplica efectos.
- ✅ **Identificador de correlación** (`X-Correlation-Id`) que viaja entre los dos microservicios
  y aparece en todos los logs.
- ✅ **Documentación OpenAPI/Swagger** en ambos microservicios.
- ✅ **Reporte de cobertura con JaCoCo** en ambos módulos.
- ✅ **Frontend en Angular** con el catálogo (filtros y paginación), el formulario de solicitud,
  la consulta de solicitudes por cliente (con aprobación del asesor) y el registro de productos.
- ✅ **Pipeline CI/CD con GitHub Actions** que ejecuta en cada push/PR: compilación, 65 tests,
  reportes de cobertura JaCoCo y artifacts con resultados.
- ✅ **Tests de integración con Testcontainers** (Oracle + Kafka): 18 tests adicionales que validan
  el flujo completo con infraestructura real en contenedores Docker.

No se implementaron (opcionales): API Gateway, seguridad con JWT.

---

## 8. Supuestos y mejoras con más tiempo

**Supuestos:**

1. «Una base de datos por microservicio» se materializa como **dos esquemas Oracle
   independientes** en la misma instancia XE (lo permite literalmente el enunciado); cada
   esquema tiene sus tablas y migraciones, y no hay FK física entre esquemas: la consistencia
   entre `solicitudes.codigo_producto` y `productos.codigo` se garantiza con la validación REST.
2. Los datos semilla (15 productos y 8 solicitudes) se cargan por migración para que la
   instalación desde cero quede operable de inmediato.
3. El rechazo de solicitudes al desactivar un producto es la respuesta final del flujo: la
   solicitud rechazada no se reabre si el producto se reactiva.
4. Las credenciales del `.env.example` son valores de demostración local; en producción se
   inyectarían desde un gestor de secretos.
5. Sin seguridad implementada, las APIs y el frontend quedan abiertos para la evaluación local.

**Mejoras con más tiempo:**

- Seguridad con Spring Security + JWT (rol administrador gestiona productos, rol asesor aprueba
  solicitudes) y API Gateway (Spring Cloud Gateway) como entrada única.
- Outbox pattern para publicar el evento de desactivación en la misma transacción del update.
- Métricas Prometheus + Grafana y trazas distribuidas (Micrometer Tracing/Zipkin).
- Paginación también en el listado de solicitudes por cliente y paginación del frontend con
  virtualización.

---

## Diagrama de arquitectura

```mermaid
flowchart LR
    subgraph Cliente
        UI["Frontend Angular :4200"]
    end

    subgraph Sistema["docker compose"]
        ORC[("Oracle XE 21c :1521\nesquemas PRODUCTOS_USER / SOLICITUDES_USER")]

        ZK["Zookeeper :2181"]
        KF["Kafka :9092\ntópico producto.desactivado"]
        KUI["Kafka UI :8080"]

        MSP["ms-productos :8081\nSpring Boot 3 · JPA · Flyway\nCaffeine cache · Kafka producer"]
        MSS["ms-solicitudes :8082\nSpring Boot 3 · JPA · Flyway\nRestClient · Resilience4j · Kafka consumer"]

        UI -->|"GET/POST/PATCH /api/v1/productos"| MSP
        UI -->|"POST /api/v1/solicitudes"| MSS
        MSS -->|"1. GET /api/v1/productos/{codigo}\n(RestClient + timeout + retry\n+ circuit breaker, X-Correlation-Id)"| MSP

        MSP -->|"2. PRODUCTOS_USER"| ORC
        MSS -->|"SOLICITUDES_USER"| ORC

        MSP -->|"3. publica evento\nProductoDesactivado"| KF
        KF -->|"4. consume evento\n(idempotente por eventId)"| MSS
        KF -.-> KUI
        ZK -.-> KF
    end
```

## Diagrama de modelo de datos

```mermaid
erDiagram
    PRODUCTOS {
        number id PK
        varchar2 codigo UK "único e inmutable"
        varchar2 nombre
        varchar2 tipo "CUENTA_AHORROS|CUENTA_CORRIENTE|CDT|TARJETA_CREDITO|CREDITO_CONSUMO"
        varchar2 descripcion
        number tasa_interes_anual "0 a 100"
        number monto_minimo ">= 0"
        varchar2 moneda "COP|USD (USD solo ahorros/CDT)"
        varchar2 estado "ACTIVO|INACTIVO"
        timestamp fecha_creacion
        timestamp fecha_actualizacion
        number version
    }

    SOLICITUDES {
        number id PK
        varchar2 numero_documento "documento del cliente"
        varchar2 codigo_producto "referencia lógica a PRODUCTOS.codigo"
        number monto_inicial
        varchar2 moneda "COP|USD"
        varchar2 estado "PENDIENTE|APROBADA|RECHAZADA"
        varchar2 motivo_rechazo "obligatorio si RECHAZADA"
        timestamp fecha_creacion
        timestamp fecha_actualizacion
        timestamp fecha_aprobacion
        number version
    }

    EVENTOS_PROCESADOS {
        varchar2 event_id PK "idempotencia del consumidor"
        varchar2 tipo_evento
        timestamp fecha_procesamiento
    }

    PRODUCTOS ||..o{ SOLICITUDES : "codigo_producto (validación REST, sin FK física)"
    SOLICITUDES ||..|| EVENTOS_PROCESADOS : "unprocessed marking per eventId"
```

Notas del modelo: `PRODUCTOS` vive en el esquema `PRODUCTOS_USER`; `SOLICITUDES` y
`EVENTOS_PROCESADOS` en `SOLICITUDES_USER`. La unicidad de «un cliente sin dos solicitudes
pendientes del mismo producto» está reforzada con un índice único condicionado
(`CASE WHEN estado = 'PENDIENTE' THEN documento || '|' || producto END`) además de la
validación del dominio.

## Diagrama de secuencia: creación de una solicitud

```mermaid
sequenceDiagram
    autonumber
    participant C as Cliente (app/frontend)
    participant S as ms-solicitudes :8082
    participant P as ms-productos :8081
    participant BD_S as Oracle SOLICITUDES_USER
    participant K as Kafka (producto.desactivado)

    C->>S: POST /api/v1/solicitudes {documento, producto, monto, moneda}
    activate S
    S->>S: Validar datos de entrada (Bean Validation)
    S->>BD_S: ¿Existe solicitud PENDIENTE del cliente para ese producto?
    BD_S-->>S: respuesta del índice único condicionado
    alt Cliente ya tiene solicitud pendiente igual
        S--xC: 409 con mensaje claro
    end
    S->>P: GET /api/v1/productos/{codigo} (RestClient, timeout 3s, retry, circuit breaker, X-Correlation-Id)
    activate P
    alt ms-productos disponible
        P-->>S: 200 con producto (estado, moneda, monto mínimo)
        deactivate P
        S->>S: Validar activo + moneda + monto mínimo
        alt Validaciones OK
            S->>BD_S: INSERT solicitud estado = PENDIENTE
            S-->>C: 201 con la solicitud PENDIENTE
        else Validación falla
            S->>BD_S: INSERT solicitud estado = RECHAZADA + motivo
            S-->>C: 201 con solicitud RECHAZADA y su motivo
        end
    else ms-productos caído
        S--xC: 503 «El servicio de productos no está disponible...»
    end
    deactivate S

    Note over P,K: Flujo posterior: desactivación del producto
    P->>P: UPDATE productos SET estado = 'INACTIVO' (no se borra)
    P->>K: publica ProductoDesactivado {eventId, data.codigoProducto}
    K->>S: entrega del evento (al menos una vez)
    S->>BD_S: marcar eventId en EVENTOS_PROCESADOS (idempotencia)
    S->>BD_S: UPDATE solicitudes SET estado = 'RECHAZADA', motivo = 'producto desactivado' WHERE producto AND estado = 'PENDIENTE'
```

---

## Estructura del repositorio

```
app_banca/
├── ms-productos/     # microservicio de catálogo (hexagonal)
├── ms-solicitudes/   # microservicio de solicitudes (hexagonal)
├── frontend/         # Angular 17 (catálogo y formulario de solicitud)
├── postman/          # colección y entorno de Postman
├── scripts/oracle-init/  # creación del esquema SOLICITUDES_USER al iniciar Oracle
├── install/          # guías de instalación y solución de problemas
│   ├── INSTALAR.md                      # Guía completa paso a paso
│   ├── VERIFICACION_POST_INSTALACION.md # Checklist de verificación
│   ├── SOLUCION_ORACLE_USUARIO.md       # Solución a problema común
│   ├── ESCENARIOS_PRUEBA.md             # Casos de prueba detallados
│   └── ESTADO_ACTUAL.md                 # Estado del sistema desplegado
├── doc/              # anexo: análisis y diseño realizados antes de codificar
├── docker-compose.yml
├── .env.example      # plantilla de variables de entorno (sin secretos reales)
├── .gitignore        # excluye target/, node_modules/, dist/, .env, etc.
└── README.md         # este archivo
```

El contenido de `doc/` es el análisis previo entregado durante el diseño; la decisión final de
base de datos documentada en este README (Oracle) prevalece sobre las referencias exploratorias
a PostgreSQL que aparecen en ese anexo.

---

## ?? Recursos Adicionales

### Gu�as de Instalaci�n y Configuraci�n

| Documento | Descripci�n |
|-----------|-------------|
| [install/INSTALAR.md](install/INSTALAR.md) | Gu�a completa paso a paso con requisitos, instalaci�n y soluci�n de problemas |
| [install/VERIFICACION_POST_INSTALACION.md](install/VERIFICACION_POST_INSTALACION.md) | Checklist de 13 pasos para verificar que todo funciona correctamente |
| [install/SOLUCION_ORACLE_USUARIO.md](install/SOLUCION_ORACLE_USUARIO.md) | Soluci�n al problema com�n de privilegios del usuario SOLICITUDES_USER |
| [install/ESCENARIOS_PRUEBA.md](install/ESCENARIOS_PRUEBA.md) | Casos de prueba detallados con comandos curl |
| [install/ESTADO_ACTUAL.md](install/ESTADO_ACTUAL.md) | Estado completo del sistema desplegado (�ltima actualizaci�n: 25/12/2026) |

### Estado del Sistema

? **Sistema completamente funcional**
- Todos los servicios desplegados y verificados
- 64 tests automatizados pasando (41 en ms-productos + 23 en ms-solicitudes)
- APIs REST operacionales con documentaci�n Swagger
- Comunicaci�n Kafka funcionando correctamente
- Frontend Angular desplegado y funcional
- Base de datos Oracle con esquemas y datos iniciales

### Inicio R�pido

Para usuarios que solo quieren levantar el sistema:

```bash
# 1. Clonar y copiar variables de entorno
git clone https://github.com/oskarruiz/app_banca.git
cd app_banca
cp .env.example .env

# 2. Levantar todo
docker compose up -d --build

# 3. Verificar estado (esperar 2-3 minutos)
docker compose ps

# 4. ?? Si ms-solicitudes falla, otorgar privilegios de Oracle:
docker exec oracle-db bash -c "echo 'GRANT CONNECT, RESOURCE, CREATE SESSION, UNLIMITED TABLESPACE, CREATE TABLE, CREATE SEQUENCE, CREATE VIEW TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
docker compose restart ms-solicitudes

# 5. Acceder a las aplicaciones
# Frontend: http://localhost:4200
# MS Productos API: http://localhost:8081/swagger-ui.html
# MS Solicitudes API: http://localhost:8082/swagger-ui.html
# Kafka UI: http://localhost:8080
```

### Colecci�n Postman

Importar postman/app_banca.postman_collection.json y postman/app_banca.postman_environment.json para probar los endpoints organizados en carpetas:
- Productos (crear, consultar, listar, actualizar, desactivar, activar)
- Solicitudes (crear, consultar por ID, consultar por cliente, aprobar)
- Flujo Kafka (3 pasos encadenados para ver el rechazo en cascada)

### Contacto

Este proyecto es una demostraci�n t�cnica para el puesto de L�der T�cnico Java.

**Desarrollado por:** Oskar Ruiz  
**Repositorio:** https://github.com/oskarruiz/app_banca  
**�ltima actualizaci�n:** 25 de diciembre de 2026

---

*Sistema de Banca Digital - Microservicios con Spring Boot 3, Oracle XE, Kafka y Angular 17*

---

## ?? Documentaci�n Adicional

Para informaci�n detallada sobre instalaci�n, verificaci�n y soluci�n de problemas, consulta la carpeta `install/`:

- **[install/INSTALAR.md](install/INSTALAR.md)** - Gu�a completa de instalaci�n paso a paso
- **[install/VERIFICACION_POST_INSTALACION.md](install/VERIFICACION_POST_INSTALACION.md)** - Checklist de 13 pasos para verificar el sistema
- **[install/ESCENARIOS_PRUEBA.md](install/ESCENARIOS_PRUEBA.md)** - Casos de prueba detallados con ejemplos curl
- **[install/SOLUCION_ORACLE_USUARIO.md](install/SOLUCION_ORACLE_USUARIO.md)** - Soluci�n detallada al problema de privilegios de Oracle

### Colecci�n Postman

Importar `postman/app_banca.postman_collection.json` y `postman/app_banca.postman_environment.json` para probar todos los endpoints organizados en carpetas.

---

*Sistema de Banca Digital - Microservicios con Spring Boot 3, Oracle XE, Kafka y Angular 17*
