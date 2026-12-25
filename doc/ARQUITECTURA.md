# Documento de Arquitectura - Sistema de Productos Financieros

## 1. Información del Proyecto

**Nombre del Proyecto:** Sistema de Gestión de Productos Financieros y Solicitudes  
**Versión:** 1.0.0  
**Fecha:** Diciembre 2024  
**Responsable Técnico:** Líder Técnico Java  
**Propósito:** Digitalizar el catálogo de productos financieros del banco y gestionar las solicitudes de apertura de productos por parte de los clientes.

---

## 2. Resumen Ejecutivo

Este documento describe la arquitectura de un sistema distribuido basado en microservicios para la gestión del catálogo de productos financieros y el procesamiento de solicitudes de apertura. El sistema consta de dos microservicios principales que se comunican mediante REST y mensajería asíncrona (eventos), siguiendo principios de arquitectura hexagonal y patrones de diseño para garantizar escalabilidad, mantenibilidad y resiliencia.

### 2.1 Objetivos del Sistema

- Proporcionar un catálogo centralizado de productos financieros (cuentas de ahorro, cuentas corrientes, CDT, tarjetas de crédito, créditos de consumo)
- Gestionar solicitudes de apertura de productos con validaciones automatizadas
- Garantizar consistencia eventual entre microservicios mediante eventos
- Ofrecer alta disponibilidad y resiliencia ante fallos
- Facilitar el despliegue y escalamiento independiente de servicios

---

## 3. Arquitectura del Sistema

### 3.1 Estilo Arquitectónico

**Arquitectura de Microservicios con Arquitectura Hexagonal (Puertos y Adaptadores)**

#### Justificación:
- **Separación de responsabilidades:** Cada microservicio tiene un contexto delimitado claro
- **Independencia de despliegue:** Los servicios pueden desplegarse y escalarse de forma independiente
- **Tecnología heterogénea:** Permite evolucionar cada servicio con diferentes stacks si es necesario
- **Resiliencia:** Un fallo en un servicio no colapsa todo el sistema
- **Arquitectura Hexagonal:** Facilita testing, desacopla la lógica de negocio de la infraestructura

### 3.2 Vista de Contexto del Sistema

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           SISTEMA BANCARIO                              │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ┌──────────────┐         ┌───────────────────────────────┐           │
│  │   Frontend   │────────▶│       API Gateway             │           │
│  │  (Angular)   │         │  (Spring Cloud Gateway)       │           │
│  │  [Opcional]  │         │                               │           │
│  └──────────────┘         └───────────────┬───────────────┘           │
│                                           │                            │
│                          ┌────────────────┴────────────────┐           │
│                          │                                 │           │
│           ┌──────────────▼──────────────┐  ┌──────────────▼─────────┐ │
│           │   MS Productos              │  │   MS Solicitudes       │ │
│           │   (Puerto: 8081)            │  │   (Puerto: 8082)       │ │
│           │   - Gestión de catálogo     │  │   - Creación solicitud │ │
│           │   - CRUD productos          │  │   - Aprobación         │ │
│           │   - Eventos de desactivación│  │   - Validaciones       │ │
│           └────────┬────────────────────┘  └──────────┬──────────────┘ │
│                    │         ▲                        │       ▲        │
│                    │         │ REST                   │       │        │
│                    │         └────────────────────────┘       │        │
│                    │                                          │        │
│                    │  Eventos (Kafka/RabbitMQ)                │        │
│                    │  Topic: producto.desactivado             │        │
│                    └───────────────┬──────────────────────────┘        │
│                                    │                                   │
│                         ┌──────────▼──────────┐                        │
│                         │  Message Broker      │                        │
│                         │  (Kafka/RabbitMQ)    │                        │
│                         └──────────────────────┘                        │
│                                                                         │
│  ┌──────────────────┐                        ┌──────────────────┐      │
│  │  BD Productos    │                        │  BD Solicitudes  │      │
│  │  (PostgreSQL)    │                        │  (PostgreSQL)    │      │
│  │  Esquema: public │                        │  Esquema: public │      │
│  └──────────────────┘                        └──────────────────┘      │
│                                                                         │
│  ┌──────────────────────────────────────────────────────────────────┐  │
│  │                      Redis Cache (Opcional)                       │  │
│  │                   - Productos frecuentes                          │  │
│  └──────────────────────────────────────────────────────────────────┘  │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

### 3.3 Vista de Contenedores

#### 3.3.1 Microservicio de Productos

**Responsabilidad:** Gestión del catálogo de productos financieros

**Características:**
- Puerto: 8081
- Base de datos: PostgreSQL (esquema productos)
- Caché: Redis/Caffeine para consultas frecuentes
- API REST para operaciones CRUD
- Publicador de eventos cuando se desactiva un producto

**Endpoints principales:**
- `POST /api/v1/productos` - Registrar producto
- `GET /api/v1/productos/{codigo}` - Consultar producto por código
- `GET /api/v1/productos` - Listar productos con filtros y paginación
- `PUT /api/v1/productos/{codigo}` - Actualizar producto
- `PATCH /api/v1/productos/{codigo}/desactivar` - Desactivar producto
- `PATCH /api/v1/productos/{codigo}/activar` - Activar producto

#### 3.3.2 Microservicio de Solicitudes

**Responsabilidad:** Gestión de solicitudes de apertura de productos

**Características:**
- Puerto: 8082
- Base de datos: PostgreSQL (esquema solicitudes)
- Cliente REST para comunicación con MS Productos
- Consumidor de eventos del MS Productos
- Resiliencia con circuit breaker y reintentos

**Endpoints principales:**
- `POST /api/v1/solicitudes` - Crear solicitud
- `PATCH /api/v1/solicitudes/{id}/aprobar` - Aprobar solicitud
- `GET /api/v1/solicitudes/{id}` - Consultar solicitud
- `GET /api/v1/solicitudes/cliente/{documento}` - Listar solicitudes de un cliente

---

## 4. Arquitectura Hexagonal por Microservicio

### 4.1 Capas de la Arquitectura

```
┌───────────────────────────────────────────────────────────────────────┐
│                        CAPA DE PRESENTACIÓN                           │
│  ┌─────────────────────────────────────────────────────────────────┐  │
│  │  REST Controllers (Adaptadores de Entrada)                      │  │
│  │  - ProductoController                                           │  │
│  │  - SolicitudController                                          │  │
│  │  - Validaciones con Bean Validation                            │  │
│  │  - Manejo de excepciones global (ControllerAdvice)             │  │
│  │  - DTOs de entrada/salida                                      │  │
│  └─────────────────────────────────────────────────────────────────┘  │
└───────────────────────────────┬───────────────────────────────────────┘
                                │
┌───────────────────────────────▼───────────────────────────────────────┐
│                       CAPA DE APLICACIÓN                              │
│  ┌─────────────────────────────────────────────────────────────────┐  │
│  │  Casos de Uso (Puertos de Entrada)                             │  │
│  │  - CrearProductoUseCase                                         │  │
│  │  - ConsultarProductoUseCase                                     │  │
│  │  - CrearSolicitudUseCase                                        │  │
│  │  - AprobarSolicitudUseCase                                      │  │
│  │  - Orquestación de lógica de negocio                           │  │
│  └─────────────────────────────────────────────────────────────────┘  │
└───────────────────────────────┬───────────────────────────────────────┘
                                │
┌───────────────────────────────▼───────────────────────────────────────┐
│                        CAPA DE DOMINIO                                │
│  ┌─────────────────────────────────────────────────────────────────┐  │
│  │  Entidades de Dominio (Lógica de Negocio)                      │  │
│  │  - Producto (con validaciones de negocio)                      │  │
│  │  - Solicitud (con estados y transiciones)                      │  │
│  │  - Value Objects (Moneda, TipoProducto, EstadoSolicitud)       │  │
│  │  - Excepciones de dominio                                      │  │
│  │  - Interfaces de puertos (RepositoryPort, EventPublisherPort)  │  │
│  └─────────────────────────────────────────────────────────────────┘  │
└───────────────────────────────┬───────────────────────────────────────┘
                                │
┌───────────────────────────────▼───────────────────────────────────────┐
│                     CAPA DE INFRAESTRUCTURA                           │
│  ┌─────────────────────────────────────────────────────────────────┐  │
│  │  Adaptadores de Salida                                          │  │
│  │  - JPA Repositories (implementan RepositoryPort)                │  │
│  │  - Kafka/RabbitMQ Producers/Consumers                           │  │
│  │  - REST Clients (Feign/WebClient)                               │  │
│  │  - Cache Adapters (Redis/Caffeine)                              │  │
│  │  - Mappers (Entity ↔ Domain Model)                              │  │
│  └─────────────────────────────────────────────────────────────────┘  │
└───────────────────────────────────────────────────────────────────────┘
```

### 4.2 Estructura de Paquetes

```
ms-productos/
├── src/main/java/com/banco/productos/
│   ├── domain/
│   │   ├── model/
│   │   │   ├── Producto.java
│   │   │   ├── TipoProducto.java (enum)
│   │   │   ├── Moneda.java (enum)
│   │   │   └── EstadoProducto.java (enum)
│   │   ├── port/
│   │   │   ├── in/
│   │   │   │   ├── CrearProductoUseCase.java
│   │   │   │   ├── ConsultarProductoUseCase.java
│   │   │   │   └── DesactivarProductoUseCase.java
│   │   │   └── out/
│   │   │       ├── ProductoRepositoryPort.java
│   │   │       └── EventPublisherPort.java
│   │   └── exception/
│   │       ├── ProductoNotFoundException.java
│   │       └── BusinessValidationException.java
│   ├── application/
│   │   └── service/
│   │       ├── ProductoService.java
│   │       └── ProductoCacheService.java
│   ├── adapter/
│   │   ├── in/
│   │   │   ├── rest/
│   │   │   │   ├── ProductoController.java
│   │   │   │   ├── dto/
│   │   │   │   │   ├── ProductoRequestDTO.java
│   │   │   │   │   └── ProductoResponseDTO.java
│   │   │   │   └── mapper/
│   │   │   │       └── ProductoMapper.java
│   │   │   └── exception/
│   │   │       └── GlobalExceptionHandler.java
│   │   └── out/
│   │       ├── persistence/
│   │       │   ├── ProductoJpaAdapter.java
│   │       │   ├── entity/
│   │       │   │   └── ProductoEntity.java
│   │       │   └── repository/
│   │       │       └── ProductoJpaRepository.java
│   │       ├── messaging/
│   │       │   └── KafkaEventPublisher.java
│   │       └── cache/
│   │           └── RedisCacheAdapter.java
│   └── config/
│       ├── KafkaConfig.java
│       ├── CacheConfig.java
│       └── OpenApiConfig.java
└── src/main/resources/
    ├── application.yml
    └── db/migration/
        └── V1__crear_tabla_productos.sql

ms-solicitudes/
├── src/main/java/com/banco/solicitudes/
│   ├── domain/
│   │   ├── model/
│   │   │   ├── Solicitud.java
│   │   │   ├── EstadoSolicitud.java (enum)
│   │   │   └── MotivoRechazo.java (enum)
│   │   ├── port/
│   │   │   ├── in/
│   │   │   │   ├── CrearSolicitudUseCase.java
│   │   │   │   └── AprobarSolicitudUseCase.java
│   │   │   └── out/
│   │   │       ├── SolicitudRepositoryPort.java
│   │   │       └── ProductoClientPort.java
│   │   └── exception/
│   │       ├── SolicitudNotFoundException.java
│   │       └── ProductoNoDisponibleException.java
│   ├── application/
│   │   └── service/
│   │       ├── SolicitudService.java
│   │       └── ValidacionService.java
│   ├── adapter/
│   │   ├── in/
│   │   │   ├── rest/
│   │   │   │   ├── SolicitudController.java
│   │   │   │   └── dto/
│   │   │   └── messaging/
│   │   │       └── ProductoDesactivadoListener.java
│   │   └── out/
│   │       ├── persistence/
│   │       │   ├── SolicitudJpaAdapter.java
│   │       │   └── repository/
│   │       │       └── SolicitudJpaRepository.java
│   │       └── http/
│   │           └── ProductoRestClient.java
│   └── config/
│       ├── KafkaConfig.java
│       ├── Resilience4jConfig.java
│       └── FeignConfig.java
└── src/main/resources/
    ├── application.yml
    └── db/migration/
        └── V1__crear_tabla_solicitudes.sql
```

---

## 5. Modelo de Datos

### 5.1 Base de Datos: MS Productos

```sql
-- Tabla: productos
CREATE TABLE productos (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(50) UNIQUE NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    tipo VARCHAR(50) NOT NULL, -- CUENTA_AHORROS, CUENTA_CORRIENTE, CDT, TARJETA_CREDITO, CREDITO_CONSUMO
    descripcion TEXT,
    tasa_interes_anual DECIMAL(5,2) NOT NULL CHECK (tasa_interes_anual BETWEEN 0 AND 100),
    monto_minimo DECIMAL(15,2) NOT NULL CHECK (monto_minimo >= 0),
    moneda VARCHAR(3) NOT NULL, -- COP, USD
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO', -- ACTIVO, INACTIVO
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0, -- Para optimistic locking
    
    CONSTRAINT chk_productos_moneda_tipo CHECK (
        (moneda = 'USD' AND tipo IN ('CUENTA_AHORROS', 'CDT')) 
        OR moneda = 'COP'
    )
);

CREATE INDEX idx_productos_codigo ON productos(codigo);
CREATE INDEX idx_productos_tipo_estado ON productos(tipo, estado);
CREATE INDEX idx_productos_estado ON productos(estado);
```

### 5.2 Base de Datos: MS Solicitudes

```sql
-- Tabla: solicitudes
CREATE TABLE solicitudes (
    id BIGSERIAL PRIMARY KEY,
    numero_documento VARCHAR(50) NOT NULL,
    codigo_producto VARCHAR(50) NOT NULL,
    monto_inicial DECIMAL(15,2) NOT NULL CHECK (monto_inicial >= 0),
    moneda VARCHAR(3) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE', -- PENDIENTE, APROBADA, RECHAZADA
    motivo_rechazo VARCHAR(500),
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_aprobacion TIMESTAMP,
    aprobado_por VARCHAR(100),
    version BIGINT NOT NULL DEFAULT 0,
    
    CONSTRAINT uq_solicitud_cliente_producto UNIQUE (numero_documento, codigo_producto, estado),
    CONSTRAINT chk_solicitud_estado CHECK (
        (estado = 'RECHAZADA' AND motivo_rechazo IS NOT NULL) 
        OR estado IN ('PENDIENTE', 'APROBADA')
    )
);

CREATE INDEX idx_solicitudes_documento ON solicitudes(numero_documento);
CREATE INDEX idx_solicitudes_producto ON solicitudes(codigo_producto);
CREATE INDEX idx_solicitudes_estado ON solicitudes(estado);
CREATE INDEX idx_solicitudes_fecha ON solicitudes(fecha_creacion DESC);

-- Tabla: auditoria_solicitudes (opcional pero recomendada)
CREATE TABLE auditoria_solicitudes (
    id BIGSERIAL PRIMARY KEY,
    solicitud_id BIGINT NOT NULL REFERENCES solicitudes(id),
    estado_anterior VARCHAR(20),
    estado_nuevo VARCHAR(20) NOT NULL,
    usuario VARCHAR(100),
    fecha_cambio TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observaciones TEXT
);
```

### 5.3 Diagrama de Modelo de Datos

```
┌─────────────────────────────────────────┐
│          MS PRODUCTOS - BD              │
├─────────────────────────────────────────┤
│  PRODUCTOS                              │
│  ─────────────────────────────          │
│  • id (PK)                              │
│  • codigo (UK)                          │
│  • nombre                               │
│  • tipo                                 │
│  • descripcion                          │
│  • tasa_interes_anual                   │
│  • monto_minimo                         │
│  • moneda                               │
│  • estado                               │
│  • fecha_creacion                       │
│  • fecha_actualizacion                  │
│  • version                              │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│        MS SOLICITUDES - BD              │
├─────────────────────────────────────────┤
│  SOLICITUDES                            │
│  ─────────────────────────────           │
│  • id (PK)                              │
│  • numero_documento                     │
│  • codigo_producto (FK lógica)          │
│  • monto_inicial                        │
│  • moneda                               │
│  • estado                               │
│  • motivo_rechazo                       │
│  • fecha_creacion                       │
│  • fecha_actualizacion                  │
│  • fecha_aprobacion                     │
│  • aprobado_por                         │
│  • version                              │
│  ─────────────────────────────           │
│                                         │
│  AUDITORIA_SOLICITUDES                  │
│  ─────────────────────────────           │
│  • id (PK)                              │
│  • solicitud_id (FK)                    │
│  • estado_anterior                      │
│  • estado_nuevo                         │
│  • usuario                              │
│  • fecha_cambio                         │
│  • observaciones                        │
└─────────────────────────────────────────┘

Nota: No hay FK física entre solicitudes.codigo_producto 
y productos.codigo porque están en bases de datos separadas.
La consistencia se mantiene mediante validaciones REST.
```

---

## 6. Comunicación entre Microservicios

### 6.1 Comunicación Síncrona (REST)

**Escenario:** Creación de Solicitud

```
Cliente                 MS Solicitudes              MS Productos
   │                          │                           │
   │  POST /solicitudes       │                           │
   ├─────────────────────────▶│                           │
   │                          │   GET /productos/{codigo} │
   │                          ├──────────────────────────▶│
   │                          │                           │
   │                          │   200 OK + Producto       │
   │                          │◀──────────────────────────┤
   │                          │                           │
   │                          │  Validaciones:            │
   │                          │  - Producto activo        │
   │                          │  - Moneda coincide        │
   │                          │  - Monto >= monto_minimo  │
   │                          │                           │
   │  201 Created             │                           │
   │◀─────────────────────────┤                           │
   │                          │                           │
```

**Configuración de Resiliencia (Resilience4j):**

```yaml
resilience4j:
  circuitbreaker:
    instances:
      productoService:
        failureRateThreshold: 50
        waitDurationInOpenState: 30s
        slidingWindowSize: 10
        minimumNumberOfCalls: 5
        
  retry:
    instances:
      productoService:
        maxAttempts: 3
        waitDuration: 500ms
        retryExceptions:
          - java.net.ConnectException
          - java.net.SocketTimeoutException
          
  timelimiter:
    instances:
      productoService:
        timeoutDuration: 3s
```

### 6.2 Comunicación Asíncrona (Eventos)

**Escenario:** Desactivación de Producto

```
Admin              MS Productos          Kafka/RabbitMQ      MS Solicitudes
  │                      │                      │                   │
  │  PATCH /desactivar   │                      │                   │
  ├─────────────────────▶│                      │                   │
  │                      │                      │                   │
  │                      │  Actualizar BD       │                   │
  │                      │  estado = INACTIVO   │                   │
  │                      │                      │                   │
  │  200 OK              │   Publicar evento    │                   │
  │◀─────────────────────┤  producto.desactivado│                   │
  │                      ├─────────────────────▶│                   │
  │                      │                      │   Consumir evento │
  │                      │                      ├──────────────────▶│
  │                      │                      │                   │
  │                      │                      │   Actualizar      │
  │                      │                      │   solicitudes     │
  │                      │                      │   pendientes      │
  │                      │                      │                   │
```

**Estructura del Evento:**

```json
{
  "eventId": "uuid",
  "eventType": "ProductoDesactivado",
  "timestamp": "2024-12-16T10:30:00Z",
  "version": "1.0",
  "data": {
    "codigoProducto": "PROD-001",
    "nombreProducto": "Cuenta de Ahorros Premium",
    "fechaDesactivacion": "2024-12-16T10:30:00Z",
    "motivo": "Producto discontinuado"
  },
  "metadata": {
    "correlationId": "abc-123",
    "usuarioResponsable": "admin@banco.com"
  }
}
```

**Configuración de Kafka:**

```yaml
# MS Productos (Producer)
spring:
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
      acks: all
      retries: 3
      
# MS Solicitudes (Consumer)
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: solicitudes-service
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.springframework.kafka.support.serializer.JsonDeserializer
      enable-auto-commit: false
      properties:
        spring.json.trusted.packages: "com.banco.*"
    listener:
      ack-mode: manual
```

### 6.3 Idempotencia en Consumidores

Para evitar procesar el mismo evento dos veces:

```java
@Service
public class ProductoDesactivadoListener {
    
    @KafkaListener(topics = "producto.desactivado")
    public void handleProductoDesactivado(
            @Payload EventoProductoDesactivado evento,
            Acknowledgment ack) {
        
        // 1. Verificar si ya fue procesado
        if (eventoProcesado(evento.getEventId())) {
            log.info("Evento {} ya procesado, ignorando", evento.getEventId());
            ack.acknowledge();
            return;
        }
        
        // 2. Procesar en transacción
        try {
            solicitudService.rechazarSolicitudesPorProductoDesactivado(
                evento.getData().getCodigoProducto()
            );
            
            // 3. Marcar como procesado
            registrarEventoProcesado(evento.getEventId());
            
            // 4. Confirmar
            ack.acknowledge();
            
        } catch (Exception e) {
            log.error("Error procesando evento {}", evento.getEventId(), e);
            // No hacer ack, se volverá a procesar
        }
    }
}
```

---

## 7. Patrones de Diseño Aplicados

### 7.1 Patrones Arquitectónicos

| Patrón | Ubicación | Propósito |
|--------|-----------|-----------|
| **Hexagonal (Puertos y Adaptadores)** | Ambos microservicios | Separar lógica de negocio de infraestructura |
| **API Gateway** | Entrada al sistema | Punto único de entrada, enrutamiento, seguridad |
| **Database per Service** | Cada microservicio | Independencia de datos entre servicios |
| **Event-Driven** | Comunicación asíncrona | Desacoplamiento temporal entre servicios |
| **CQRS (ligero)** | MS Productos | Separar operaciones de lectura (con caché) de escritura |

### 7.2 Patrones de Diseño (GoF)

| Patrón | Implementación | Beneficio |
|--------|----------------|-----------|
| **Repository** | ProductoRepositoryPort, SolicitudRepositoryPort | Abstracción del acceso a datos |
| **Adapter** | ProductoJpaAdapter, KafkaEventPublisher | Adaptar interfaces externas al dominio |
| **Strategy** | Validadores de producto según tipo | Validaciones específicas por tipo de producto |
| **Factory** | ProductoFactory | Creación de productos según reglas de negocio |
| **Builder** | DTOs y entidades complejas | Construcción clara de objetos |
| **Template Method** | Validadores abstractos | Reutilizar flujo de validación |
| **Observer** | Eventos de Kafka | Notificación reactiva de cambios |
| **Singleton** | Servicios de Spring | Instancia única de servicios |

### 7.3 Patrones de Resiliencia

| Patrón | Implementación | Configuración |
|--------|----------------|---------------|
| **Circuit Breaker** | Resilience4j en llamadas REST | Fallo rápido ante servicios caídos |
| **Retry** | Resilience4j | 3 reintentos con backoff exponencial |
| **Timeout** | Resilience4j TimeLimiter | 3 segundos máximo por llamada |
| **Bulkhead** | Thread pool separado | Aislamiento de recursos |
| **Cache-Aside** | Spring Cache + Redis | Reducir carga en BD y latencia |
| **Fallback** | Respuestas por defecto | Degradación elegante |

---

## 8. Seguridad

### 8.1 Autenticación y Autorización (OAuth 2.0 + JWT)

```
┌────────────┐           ┌─────────────┐          ┌──────────────┐
│   Cliente  │──Login───▶│ Auth Server │─Token───▶│  API Gateway │
└────────────┘           │  (Keycloak/ │          └──────┬───────┘
                         │   Auth0)    │                 │
                         └─────────────┘                 │
                                                         │
                                        ┌────────────────┴────────────┐
                                        │                             │
                                   ┌────▼─────┐              ┌───────▼──────┐
                                   │    MS    │              │      MS      │
                                   │ Productos│              │ Solicitudes  │
                                   └──────────┘              └──────────────┘
```

**Roles y Permisos:**

| Rol | Permisos |
|-----|----------|
| **ADMIN** | CRUD completo de productos, ver todas las solicitudes |
| **ASESOR** | Ver productos, aprobar/rechazar solicitudes |
| **CLIENTE** | Ver productos activos, crear solicitudes propias, ver solicitudes propias |

**Configuración Spring Security:**

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/api/v1/productos/**").hasAnyRole("ADMIN", "ASESOR")
                .requestMatchers(HttpMethod.POST, "/api/v1/solicitudes").hasRole("CLIENTE")
                .requestMatchers(HttpMethod.PATCH, "/api/v1/solicitudes/*/aprobar").hasRole("ASESOR")
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
            .csrf(csrf -> csrf.disable());
        
        return http.build();
    }
}
```

### 8.2 Seguridad de Datos

- **Encriptación en tránsito:** TLS 1.3 para todas las comunicaciones HTTP
- **Encriptación en reposo:** Encriptación de volúmenes de base de datos
- **Secretos:** Variables de entorno, nunca en código
- **Validación de entrada:** Bean Validation en todos los endpoints
- **SQL Injection:** Consultas parametrizadas (JPA)
- **CORS:** Configurado según dominios permitidos

---

## 9. Observabilidad

### 9.1 Logging

**Estándar de Logs:**
- Formato: JSON estructurado
- Nivel: INFO para operaciones normales, ERROR para excepciones
- Incluir: correlationId, timestamp, service, method, userId

**Ejemplo:**
```json
{
  "timestamp": "2024-12-16T10:30:00.123Z",
  "level": "INFO",
  "service": "ms-productos",
  "correlationId": "abc-123",
  "userId": "user@banco.com",
  "method": "ProductoService.crear",
  "message": "Producto creado exitosamente",
  "productCode": "PROD-001"
}
```

**Stack de Logging:**
- Logback/Log4j2
- Logstash (agregación)
- Elasticsearch (almacenamiento)
- Kibana (visualización)

### 9.2 Métricas

**Spring Boot Actuator + Micrometer + Prometheus**

Métricas clave:
- `http.server.requests` - Latencia y tasa de peticiones HTTP
- `jvm.memory.used` - Uso de memoria
- `hikaricp.connections.active` - Conexiones de BD activas
- `resilience4j.circuitbreaker.state` - Estado del circuit breaker
- `cache.gets` / `cache.evictions` - Performance de caché
- Métricas custom de negocio (solicitudes creadas/día, productos por tipo)

### 9.3 Tracing Distribuido

**Spring Cloud Sleuth + Zipkin**

- Propagación automática de `traceId` y `spanId`
- Visualización de flujos completos end-to-end
- Identificación de cuellos de botella

### 9.4 Health Checks

```yaml
management:
  endpoint:
    health:
      show-details: always
  health:
    circuitbreakers:
      enabled: true
    db:
      enabled: true
    diskspace:
      enabled: true
```

Endpoints:
- `/actuator/health` - Estado general
- `/actuator/health/liveness` - Para Kubernetes liveness probe
- `/actuator/health/readiness` - Para Kubernetes readiness probe

---

## 10. Despliegue y DevOps

### 10.1 Estrategia de Despliegue

**Docker Compose (Desarrollo y Testing)**

```yaml
version: '3.8'

services:
  postgres-productos:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: productos_db
      POSTGRES_USER: productos_user
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    ports:
      - "5432:5432"
    volumes:
      - postgres-productos-data:/var/lib/postgresql/data

  postgres-solicitudes:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: solicitudes_db
      POSTGRES_USER: solicitudes_user
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    ports:
      - "5433:5432"
    volumes:
      - postgres-solicitudes-data:/var/lib/postgresql/data

  zookeeper:
    image: confluentinc/cp-zookeeper:latest
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181

  kafka:
    image: confluentinc/cp-kafka:latest
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:29092,PLAINTEXT_HOST://localhost:9092
      KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: PLAINTEXT:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT
      KAFKA_INTER_BROKER_LISTENER_NAME: PLAINTEXT
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"

  ms-productos:
    build: ./ms-productos
    ports:
      - "8081:8081"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres-productos:5432/productos_db
      SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:29092
      SPRING_REDIS_HOST: redis
    depends_on:
      - postgres-productos
      - kafka
      - redis

  ms-solicitudes:
    build: ./ms-solicitudes
    ports:
      - "8082:8082"
    environment:
      SPRING_PROFILES_ACTIVE: docker
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres-solicitudes:5432/solicitudes_db
      SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:29092
      PRODUCTOS_SERVICE_URL: http://ms-productos:8081
    depends_on:
      - postgres-solicitudes
      - kafka
      - ms-productos

volumes:
  postgres-productos-data:
  postgres-solicitudes-data:
```

### 10.2 CI/CD Pipeline

**GitHub Actions / GitLab CI**

Fases:
1. **Build:** Compilar con Maven, ejecutar tests unitarios
2. **Test:** Tests de integración con Testcontainers
3. **Quality:** SonarQube (cobertura > 80%, sin bugs críticos)
4. **Security:** OWASP Dependency Check, Trivy scan de imágenes
5. **Package:** Crear imágenes Docker, push a registry
6. **Deploy:** Desplegar en entorno según rama (dev/staging/prod)

```yaml
# .github/workflows/ci-cd.yml (ejemplo simplificado)
name: CI/CD Pipeline

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

jobs:
  build-and-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      
      - name: Build and Test MS Productos
        run: |
          cd ms-productos
          mvn clean verify
      
      - name: Build and Test MS Solicitudes
        run: |
          cd ms-solicitudes
          mvn clean verify
      
      - name: Upload Coverage to Codecov
        uses: codecov/codecov-action@v3
      
      - name: Build Docker Images
        run: |
          docker build -t banco/ms-productos:${{ github.sha }} ./ms-productos
          docker build -t banco/ms-solicitudes:${{ github.sha }} ./ms-solicitudes
      
      - name: Push to Registry
        if: github.ref == 'refs/heads/main'
        run: |
          echo "${{ secrets.DOCKER_PASSWORD }}" | docker login -u "${{ secrets.DOCKER_USERNAME }}" --password-stdin
          docker push banco/ms-productos:${{ github.sha }}
          docker push banco/ms-solicitudes:${{ github.sha }}
```

### 10.3 Kubernetes (Producción)

**Recursos por Microservicio:**
- Deployment: 2-3 réplicas
- Service: ClusterIP
- HorizontalPodAutoscaler: CPU > 70%
- ConfigMap: Configuración no sensible
- Secret: Credenciales de BD, tokens
- Ingress: Enrutamiento externo

---

## 11. Testing

### 11.1 Estrategia de Pruebas

```
┌─────────────────────────────────────────────────────────────┐
│                    Pirámide de Testing                      │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│                        ▲                                    │
│                       ╱ ╲   E2E (5%)                        │
│                      ╱   ╲  - Postman/Newman               │
│                     ╱─────╲ - Selenium (si hay frontend)   │
│                    ╱       ╲                                │
│                   ╱         ╲                               │
│                  ╱───────────╲ Integración (15%)           │
│                 ╱   Testcon-  ╲ - Testcontainers           │
│                ╱    tainers    ╲ - MockMvc                 │
│               ╱─────────────────╲ - @SpringBootTest        │
│              ╱                   ╲                          │
│             ╱                     ╲                         │
│            ╱───────────────────────╲ Unitarias (80%)       │
│           ╱     JUnit + Mockito     ╲ - Dominio            │
│          ╱                           ╲ - Servicios         │
│         ╱─────────────────────────────╲ - Mappers          │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 11.2 Tests Unitarios

**Cobertura objetivo: > 80%**

```java
// Ejemplo: Test de dominio
@Test
void deberiaRechazarProductoUSDEnCreditoConsumo() {
    // Given
    var producto = Producto.builder()
        .codigo("PROD-001")
        .tipo(TipoProducto.CREDITO_CONSUMO)
        .moneda(Moneda.USD)
        .build();
    
    // When & Then
    assertThatThrownBy(() -> producto.validar())
        .isInstanceOf(BusinessValidationException.class)
        .hasMessageContaining("USD solo permitido en Cuentas de Ahorro o CDT");
}

// Ejemplo: Test de servicio con mocks
@Test
void deberiaCrearSolicitudCuandoProductoEsValido() {
    // Given
    var request = new CrearSolicitudRequest("123456", "PROD-001", 100000, Moneda.COP);
    var producto = crearProductoValido();
    
    when(productoClient.consultarProducto("PROD-001")).thenReturn(producto);
    when(solicitudRepository.existeSolicitudPendiente("123456", "PROD-001")).thenReturn(false);
    
    // When
    var resultado = solicitudService.crear(request);
    
    // Then
    assertThat(resultado.getEstado()).isEqualTo(EstadoSolicitud.PENDIENTE);
    verify(solicitudRepository).guardar(any(Solicitud.class));
}
```

### 11.3 Tests de Integración

```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Testcontainers
class ProductoIntegrationTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");
    
    @Container
    static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:latest"));
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void deberiaComunicarseEntreServicios() {
        // Given: Crear producto en MS Productos
        var productoRequest = new ProductoRequestDTO(/*...*/);
        var productoResponse = restTemplate.postForEntity("/api/v1/productos", productoRequest, ProductoResponseDTO.class);
        
        // When: Crear solicitud en MS Solicitudes
        var solicitudRequest = new SolicitudRequestDTO(/*...*/);
        var solicitudResponse = restTemplate.postForEntity("/api/v1/solicitudes", solicitudRequest, SolicitudResponseDTO.class);
        
        // Then
        assertThat(solicitudResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }
}
```

### 11.4 Cobertura de Código

**Configuración JaCoCo:**

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.11</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
        <execution>
            <id>jacoco-check</id>
            <goals>
                <goal>check</goal>
            </goals>
            <configuration>
                <rules>
                    <rule>
                        <element>PACKAGE</element>
                        <limits>
                            <limit>
                                <counter>LINE</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>0.80</minimum>
                            </limit>
                        </limits>
                    </rule>
                </rules>
            </configuration>
        </execution>
    </executions>
</plugin>
```

---

## 12. Documentación de API

### 12.1 OpenAPI/Swagger

**Configuración:**

```java
@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("API de Productos Financieros")
                .version("1.0.0")
                .description("API REST para gestión de productos y solicitudes")
                .contact(new Contact()
                    .name("Equipo de Desarrollo")
                    .email("dev@banco.com")))
            .components(new Components()
                .addSecuritySchemes("bearer-jwt", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")));
    }
}
```

**Endpoints documentados:**
- Swagger UI: http://localhost:8081/swagger-ui.html
- OpenAPI JSON: http://localhost:8081/v3/api-docs

---

## 13. Configuración de Depuración

### 13.1 Debug Local (IntelliJ IDEA / Eclipse / VS Code)

**Configuración de Run/Debug para MS Productos:**

1. **IntelliJ IDEA:**
   - Run → Edit Configurations
   - Add New → Spring Boot
   - Main class: `com.banco.productos.ProductosApplication`
   - VM options: `-Dspring.profiles.active=local -Xdebug`
   - Environment variables: `DB_PASSWORD=local;KAFKA_BOOTSTRAP_SERVERS=localhost:9092`
   - Working directory: `$PROJECT_DIR$/ms-productos`
   - Puerto de debug: 5005

2. **VS Code (.vscode/launch.json):**

```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "type": "java",
            "name": "Debug MS Productos",
            "request": "launch",
            "mainClass": "com.banco.productos.ProductosApplication",
            "projectName": "ms-productos",
            "args": "--spring.profiles.active=local",
            "env": {
                "DB_PASSWORD": "local",
                "KAFKA_BOOTSTRAP_SERVERS": "localhost:9092"
            },
            "vmArgs": "-Xdebug",
            "port": 5005
        },
        {
            "type": "java",
            "name": "Debug MS Solicitudes",
            "request": "launch",
            "mainClass": "com.banco.solicitudes.SolicitudesApplication",
            "projectName": "ms-solicitudes",
            "args": "--spring.profiles.active=local",
            "env": {
                "DB_PASSWORD": "local",
                "KAFKA_BOOTSTRAP_SERVERS": "localhost:9092",
                "PRODUCTOS_SERVICE_URL": "http://localhost:8081"
            },
            "vmArgs": "-Xdebug",
            "port": 5006
        }
    ]
}
```

### 13.2 Debug Remoto (Docker)

**Dockerfile con soporte para debug:**

```dockerfile
FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

COPY target/ms-productos-1.0.0.jar app.jar

# Puerto de la aplicación y puerto de debug
EXPOSE 8081 5005

# Habilitar debug remoto
ENV JAVA_TOOL_OPTIONS="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"

ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Docker Compose con debug:**

```yaml
ms-productos:
  build: ./ms-productos
  ports:
    - "8081:8081"
    - "5005:5005"  # Puerto de debug
  environment:
    JAVA_TOOL_OPTIONS: "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"
```

**Conectar desde IDE:**
- IntelliJ: Run → Attach to Process → Remote JVM Debug
- Host: localhost, Puerto: 5005

### 13.3 Logging para Depuración

**application-local.yml:**

```yaml
logging:
  level:
    root: INFO
    com.banco: DEBUG
    org.springframework.web: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
    org.springframework.kafka: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
```

---

## 14. Requisitos Técnicos del Ambiente

### 14.1 Software Requerido

#### Instalado ✅

| Software | Versión Requerida | Versión Instalada | Estado |
|----------|-------------------|-------------------|--------|
| **Java JDK** | 17+ | 17.0.21 (Temurin) | ✅ OK |
| **Maven** | 3.8+ | 3.10.0 | ✅ OK |
| **Docker** | 20.10+ | 29.9.3 | ✅ OK |
| **Docker Compose** | 2.0+ | 5.7.0 | ✅ OK |
| **Git** | 2.30+ | 2.53.0 | ✅ OK |
| **Python** | 3.8+ | 3.14.0 | ✅ OK |
| **Node.js** | 18+ (opcional) | 24.11.0 | ✅ OK (para frontend) |

#### Por Instalar / Verificar ⚠️

| Componente | Instalación | Propósito | Prioridad |
|------------|-------------|-----------|-----------|
| **PostgreSQL Client** | `winget install PostgreSQL.PostgreSQL` o incluido en Docker | Administración de BD | Media (opcional, se usa vía Docker) |
| **Postman / Insomnia** | https://www.postman.com/downloads/ | Testing de API | Alta |
| **IDE (IntelliJ IDEA)** | https://www.jetbrains.com/idea/download/ | Desarrollo y debug | Alta |
| **DBeaver / pgAdmin** | https://dbeaver.io/download/ | Exploración de BD | Media |
| **Lombok Plugin** | Via IDE Marketplace | Anotaciones de Lombok | Alta |

### 14.2 Dependencias Maven (por microservicio)

**MS Productos - pom.xml (principales):**

```xml
<dependencies>
    <!-- Spring Boot -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
    
    <!-- Base de datos -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
    </dependency>
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-core</artifactId>
    </dependency>
    
    <!-- Kafka -->
    <dependency>
        <groupId>org.springframework.kafka</groupId>
        <artifactId>spring-kafka</artifactId>
    </dependency>
    
    <!-- Cache -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-cache</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    <!-- O Caffeine como alternativa -->
    <dependency>
        <groupId>com.github.ben-manes.caffeine</groupId>
        <artifactId>caffeine</artifactId>
    </dependency>
    
    <!-- Resiliencia -->
    <dependency>
        <groupId>io.github.resilience4j</groupId>
        <artifactId>resilience4j-spring-boot3</artifactId>
    </dependency>
    
    <!-- Documentación -->
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>2.3.0</version>
    </dependency>
    
    <!-- Seguridad (opcional) -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
    </dependency>
    
    <!-- Utilidades -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    <dependency>
        <groupId>org.mapstruct</groupId>
        <artifactId>mapstruct</artifactId>
        <version>1.5.5.Final</version>
    </dependency>
    
    <!-- Testing -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.kafka</groupId>
        <artifactId>spring-kafka-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>postgresql</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>kafka</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

**MS Solicitudes - pom.xml (principales):**

Similar al MS Productos, más:

```xml
<!-- Clientes REST -->
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
<!-- O RestClient / WebClient -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webflux</artifactId>
</dependency>
```

### 14.3 Configuración del Entorno de Desarrollo

**Variables de Entorno (.env.example):**

```bash
# Base de datos - MS Productos
PRODUCTOS_DB_HOST=localhost
PRODUCTOS_DB_PORT=5432
PRODUCTOS_DB_NAME=productos_db
PRODUCTOS_DB_USER=productos_user
PRODUCTOS_DB_PASSWORD=changeme

# Base de datos - MS Solicitudes
SOLICITUDES_DB_HOST=localhost
SOLICITUDES_DB_PORT=5433
SOLICITUDES_DB_NAME=solicitudes_db
SOLICITUDES_DB_USER=solicitudes_user
SOLICITUDES_DB_PASSWORD=changeme

# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
KAFKA_TOPIC_PRODUCTO_DESACTIVADO=producto.desactivado

# Redis (opcional)
REDIS_HOST=localhost
REDIS_PORT=6379

# URLs entre servicios
PRODUCTOS_SERVICE_URL=http://localhost:8081
SOLICITUDES_SERVICE_URL=http://localhost:8082

# Seguridad JWT (opcional)
JWT_SECRET=your-secret-key-change-in-production
JWT_EXPIRATION=86400000

# Logging
LOG_LEVEL=DEBUG
```

### 14.4 Checklist de Configuración Pre-Desarrollo

- [ ] **Clonar repositorio:** `git clone <repo-url>`
- [ ] **Verificar Java 17:** `java -version`
- [ ] **Verificar Maven:** `mvn -version`
- [ ] **Verificar Docker:** `docker --version` y `docker compose version`
- [ ] **Instalar IDE** (IntelliJ IDEA Community o Ultimate)
- [ ] **Instalar Lombok Plugin** en IDE
- [ ] **Instalar Postman** para testing de API
- [ ] **Crear archivo .env** copiando .env.example
- [ ] **Levantar infraestructura base:**
  ```bash
  cd app_banca
  docker compose up -d postgres-productos postgres-solicitudes kafka redis
  ```
- [ ] **Verificar conectividad a BD:**
  ```bash
  docker exec -it <postgres-container> psql -U productos_user -d productos_db
  ```
- [ ] **Compilar proyectos:**
  ```bash
  cd ms-productos && mvn clean install -DskipTests
  cd ../ms-solicitudes && mvn clean install -DskipTests
  ```
- [ ] **Ejecutar tests:**
  ```bash
  cd ms-productos && mvn test
  cd ../ms-solicitudes && mvn test
  ```
- [ ] **Levantar microservicios:**
  ```bash
  docker compose up --build
  ```
- [ ] **Verificar health checks:**
  - http://localhost:8081/actuator/health
  - http://localhost:8082/actuator/health
- [ ] **Acceder a Swagger:**
  - http://localhost:8081/swagger-ui.html
  - http://localhost:8082/swagger-ui.html

---

## 15. Estrategia de Implementación

### 15.1 Fases del Proyecto

#### Fase 1: Configuración Base (1-2 horas)
- [ ] Crear estructura de proyectos Maven multi-módulo
- [ ] Configurar dependencias base en pom.xml
- [ ] Configurar Docker Compose con PostgreSQL y Kafka
- [ ] Crear scripts de BD con Flyway
- [ ] Configurar profiles de Spring (local, docker, test)

#### Fase 2: MS Productos - Core (2-3 horas)
- [ ] Implementar modelo de dominio (Producto, enums)
- [ ] Crear repositorio JPA
- [ ] Implementar casos de uso (CRUD)
- [ ] Crear REST controllers
- [ ] Validaciones de negocio
- [ ] Tests unitarios

#### Fase 3: MS Solicitudes - Core (2-3 horas)
- [ ] Implementar modelo de dominio (Solicitud)
- [ ] Crear repositorio JPA
- [ ] Implementar casos de uso
- [ ] Cliente REST para MS Productos
- [ ] Validaciones con llamada a MS Productos
- [ ] Tests unitarios

#### Fase 4: Comunicación por Eventos (1-2 horas)
- [ ] Configurar Kafka producers y consumers
- [ ] Publicar evento en desactivación de producto
- [ ] Consumir evento en MS Solicitudes
- [ ] Implementar idempotencia
- [ ] Tests de integración con Testcontainers

#### Fase 5: Features Opcionales (2-3 horas)
- [ ] Implementar caché (Redis/Caffeine)
- [ ] Configurar Resilience4j (circuit breaker, retry, timeout)
- [ ] Agregar Spring Security + JWT
- [ ] Configurar Swagger/OpenAPI
- [ ] API Gateway con Spring Cloud Gateway

#### Fase 6: Testing y Documentación (1-2 horas)
- [ ] Tests de integración completos
- [ ] Cobertura > 80% con JaCoCo
- [ ] Crear diagramas (arquitectura, secuencia, BD)
- [ ] Escribir README completo
- [ ] Preparar colección Postman
- [ ] Probar instalación desde cero

### 15.2 Prioridades por Requisito

| Requisito | Prioridad | Esfuerzo | Notas |
|-----------|-----------|----------|-------|
| CRUD Productos | 🔴 Alta | 2h | Base fundamental |
| CRUD Solicitudes | 🔴 Alta | 2h | Base fundamental |
| Comunicación REST | 🔴 Alta | 1h | Obligatorio |
| Comunicación Eventos | 🔴 Alta | 2h | Obligatorio |
| Tests JUnit + Mockito | 🔴 Alta | 2h | Obligatorio |
| Docker Compose | 🔴 Alta | 1h | Obligatorio |
| Flyway/Liquibase | 🔴 Alta | 1h | Obligatorio |
| Validaciones negocio | 🔴 Alta | 1h | Obligatorio |
| Manejo errores | 🔴 Alta | 1h | Obligatorio |
| Arquitectura Hexagonal | 🟡 Media | 1h | Opcional alto valor |
| Caché | 🟡 Media | 1h | Opcional alto valor |
| Resilience4j | 🟡 Media | 1h | Opcional alto valor |
| Idempotencia eventos | 🟡 Media | 1h | Opcional alto valor |
| API Gateway | 🟡 Media | 1h | Opcional |
| Spring Security + JWT | 🟢 Baja | 2h | Opcional |
| Swagger | 🟢 Baja | 0.5h | Opcional fácil |
| Tests Testcontainers | 🟡 Media | 1h | Opcional alto valor |
| JaCoCo | 🟢 Baja | 0.5h | Opcional fácil |
| Pipeline CI/CD | 🟢 Baja | 1h | Opcional |
| Frontend Angular | 🟢 Baja | 4h | Opcional |

---

## 16. Riesgos y Mitigaciones

| Riesgo | Probabilidad | Impacto | Mitigación |
|--------|--------------|---------|------------|
| **Kafka no levanta en Docker** | Media | Alto | Usar RabbitMQ como alternativa más ligera |
| **Problemas con Testcontainers en Windows** | Media | Medio | Verificar Docker Desktop, usar perfiles Maven para skip tests si es necesario |
| **Sobrecarga de features opcionales** | Alta | Medio | Priorizar requisitos obligatorios, dejar opcionales para el final |
| **Incompatibilidad Java 17 con librerías** | Baja | Alto | Usar Spring Boot 3.2+ que soporta Java 17-21 |
| **Tiempo insuficiente** | Media | Alto | Seguir estrictamente las fases, entregar MVP funcional aunque falten opcionales |
| **Errores en comunicación REST** | Media | Alto | Implementar reintentos y circuit breaker desde el inicio |
| **Pérdida de eventos Kafka** | Baja | Alto | Configurar acks=all, idempotencia en consumer |

---

## 17. Decisiones Técnicas Clave

### 17.1 Kafka vs RabbitMQ

**Decisión: Kafka**

**Justificación:**
- Mayor throughput y escalabilidad
- Persistencia de eventos (replay capability)
- Mejor para arquitecturas event-driven
- Estándar en microservicios bancarios

**Tradeoffs:**
- Más complejo de configurar
- Mayor overhead para volúmenes pequeños

### 17.2 Flyway vs Liquibase

**Decisión: Flyway**

**Justificación:**
- Sintaxis SQL pura, más simple
- Integración nativa con Spring Boot
- Suficiente para este proyecto

### 17.3 RestClient vs WebClient vs OpenFeign

**Decisión: OpenFeign**

**Justificación:**
- Código más limpio (interfaces declarativas)
- Integración con Resilience4j
- Fácil de mockear en tests

**Alternativa:** WebClient si se requiere reactividad completa

### 17.4 Redis vs Caffeine para Caché

**Decisión: Caffeine primero, Redis opcional**

**Justificación:**
- Caffeine: local, sin dependencias externas, suficiente para comenzar
- Redis: distribuido, necesario solo si se escala a múltiples instancias

---

## 18. Mejoras Futuras

### 18.1 Corto Plazo
- Saga pattern para transacciones distribuidas complejas
- Event sourcing para auditoría completa
- WebSockets para notificaciones en tiempo real
- GraphQL como capa de agregación

### 18.2 Mediano Plazo
- Service Mesh (Istio) para observabilidad avanzada
- Kubernetes + Helm para orquestación
- Implementar CQRS completo con read models separados
- Multi-tenancy para diferentes entidades del banco

### 18.3 Largo Plazo
- Migrar a arquitectura reactiva completa (Spring WebFlux)
- Implementar machine learning para detección de fraude en solicitudes
- Blockchain para trazabilidad de transacciones críticas

---

## 19. Glosario

| Término | Definición |
|---------|------------|
| **CDT** | Certificado de Depósito a Término |
| **Circuit Breaker** | Patrón que previene llamadas a servicios fallidos |
| **Idempotencia** | Capacidad de procesar la misma petición múltiples veces con el mismo resultado |
| **Saga** | Patrón para transacciones distribuidas |
| **Event Sourcing** | Almacenar estado como secuencia de eventos |
| **CQRS** | Command Query Responsibility Segregation |
| **Optimistic Locking** | Control de concurrencia mediante versionado |

---

## 20. Referencias

### Documentación Oficial
- Spring Boot: https://spring.io/projects/spring-boot
- Spring Cloud: https://spring.io/projects/spring-cloud
- Resilience4j: https://resilience4j.readme.io/
- Apache Kafka: https://kafka.apache.org/documentation/
- Testcontainers: https://www.testcontainers.org/

### Libros Recomendados
- "Building Microservices" - Sam Newman
- "Designing Data-Intensive Applications" - Martin Kleppmann
- "Clean Architecture" - Robert C. Martin

### Patrones
- Microservices Patterns: https://microservices.io/patterns/
- Cloud Design Patterns: https://learn.microsoft.com/en-us/azure/architecture/patterns/

---

## 21. Contacto y Soporte

**Equipo de Desarrollo**
- Email: dev@banco.com
- Slack: #equipo-productos-digitales
- Wiki: https://wiki.banco.com/productos-financieros

**Revisión del Documento**
- Versión: 1.0.0
- Última actualización: Diciembre 2024
- Próxima revisión: Post-implementación

---

## Apéndice A: Checklist de Entrega

### Código
- [ ] Repositorio Git con commits frecuentes y mensajes descriptivos
- [ ] Código sigue estándares de Java (Checkstyle, SpotBugs)
- [ ] No hay credenciales en el código
- [ ] .gitignore configurado (target/, .env, etc.)
- [ ] Código compilable sin warnings

### Testing
- [ ] Tests unitarios > 80% cobertura
- [ ] Tests de integración con Testcontainers
- [ ] Todos los tests pasan: `mvn clean verify`
- [ ] Reporte de cobertura JaCoCo generado

### Despliegue
- [ ] `docker compose up` levanta todo el sistema
- [ ] Health checks responden OK
- [ ] Bases de datos inicializadas con Flyway
- [ ] Kafka/RabbitMQ funcionando correctamente

### Documentación
- [ ] README.md completo con 8 secciones
- [ ] Diagramas incluidos (arquitectura, BD, secuencia)
- [ ] Colección Postman con ejemplos
- [ ] .env.example con todas las variables
- [ ] Decisiones técnicas documentadas
- [ ] Supuestos y limitaciones descritos

### API
- [ ] Swagger accesible en /swagger-ui.html
- [ ] Endpoints REST funcionando según especificación
- [ ] Validaciones de negocio implementadas
- [ ] Manejo de errores con códigos HTTP correctos
- [ ] Paginación en listados

### Comunicación
- [ ] REST entre microservicios funcionando
- [ ] Eventos Kafka publicándose y consumiéndose
- [ ] Resiliencia implementada (circuit breaker, retry)
- [ ] Idempotencia en consumidores de eventos

### Seguridad (si se implementó)
- [ ] JWT funcionando
- [ ] Roles y permisos configurados
- [ ] Endpoints protegidos según rol

---

**Fin del Documento de Arquitectura**
