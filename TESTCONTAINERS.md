# ✅ Tests de Integración con Testcontainers

## 📋 Descripción

Este proyecto incluye **tests de integración** utilizando **Testcontainers** que validan el flujo completo de la aplicación con infraestructura real (Oracle y Kafka) ejecutándose en contenedores Docker.

A diferencia de los tests unitarios que usan mocks y H2, estos tests de integración:
- ✅ Levantan un contenedor Oracle XE real
- ✅ Ejecutan migraciones Flyway reales
- ✅ Validan el comportamiento con la base de datos de producción
- ✅ Prueban la publicación/consumo de eventos Kafka

## 🎯 Objetivo

Garantizar que el código funciona correctamente con la infraestructura real, detectando problemas que no se encuentran en tests unitarios:
- Incompatibilidades SQL entre H2 y Oracle
- Problemas de configuración de Flyway
- Errores en transacciones y bloqueos
- Comportamiento real de Kafka con eventos

## 📦 Tests Implementados

### ms-productos

#### 1. `ProductoIntegrationTest` (9 tests)
Tests de integración end-to-end con Oracle real:

| Test | Descripción |
|------|-------------|
| `debeCrearProductoEnOracleReal` | Crea un producto y lo persiste en Oracle |
| `debeConsultarProductoPorCodigoDesdeOracle` | Consulta un producto desde la BD real |
| `debeActualizarProductoEnOracle` | Actualiza un producto en Oracle |
| `debeDesactivarProductoEnOracle` | Desactiva un producto y verifica el estado |
| `debeActivarProductoDesactivadoEnOracle` | Reactiva un producto desactivado |
| `debeListarProductosDesdeOracle` | Lista productos con paginación |
| `debeRechazarProductoConCodigoDuplicado` | Valida constraint UNIQUE en Oracle |
| `debeValidarMonedaUSDSoloEnAhorrosYCDT` | Valida regla de negocio con BD real |

**Contenedor:**
```java
@Container
static OracleContainer oracle = new OracleContainer("gvenzl/oracle-xe:21-slim")
        .withUsername("test_user")
        .withPassword("test_pass")
        .withReuse(true);
```

#### 2. `KafkaIntegrationTest` (1 test)
Tests de integración con Kafka y Oracle:

| Test | Descripción |
|------|-------------|
| `debePublicarEventoKafkaAlDesactivarProducto` | Verifica que al desactivar un producto se publica el evento en Kafka |

**Infraestructura:**
- Oracle Container (para persistir el producto)
- Embedded Kafka (para validar el evento)

### ms-solicitudes

#### 3. `SolicitudIntegrationTest` (8 tests)
Tests de integración end-to-end con Oracle real:

| Test | Descripción |
|------|-------------|
| `debeCrearSolicitudEnOracleReal` | Crea una solicitud y la persiste en Oracle |
| `debeConsultarSolicitudPorIdDesdeOracle` | Consulta una solicitud por ID desde BD real |
| `debeConsultarSolicitudesPorDocumentoDesdeOracle` | Consulta múltiples solicitudes de un cliente |
| `debeAprobarSolicitudPendienteEnOracle` | Aprueba una solicitud y actualiza en Oracle |
| `debeValidarMontoMinimoEnSolicitud` | Valida constraint de monto mínimo |
| `debeValidarCamposObligatorios` | Valida validaciones de Bean Validation |
| `debeGuardarEventoProcesadoEnOracle` | Verifica que la tabla de idempotencia funciona |
| `noDebeAprobarSolicitudYaAprobada` | Valida que no se puede aprobar dos veces |

**Contenedor:**
```java
@Container
static OracleContainer oracle = new OracleContainer("gvenzl/oracle-xe:21-slim")
        .withUsername("test_user")
        .withPassword("test_pass")
        .withReuse(true);
```

## 🚀 Cómo Ejecutar los Tests de Integración

### Prerequisitos

1. **Docker Desktop** debe estar corriendo
2. Conexión a internet (para descargar imágenes Docker la primera vez)
3. Al menos **4GB de RAM disponible** para los contenedores

### Ejecutar Todos los Tests de Integración

```bash
# ms-productos (9 tests de Oracle + 1 test de Kafka)
cd ms-productos
mvn verify -Dtest="*IntegrationTest"

# ms-solicitudes (8 tests de Oracle)
cd ms-solicitudes
mvn verify -Dtest="*IntegrationTest"
```

### Ejecutar Tests Específicos

```bash
# Solo tests de Oracle en ms-productos
mvn test -Dtest=ProductoIntegrationTest

# Solo tests de Kafka en ms-productos
mvn test -Dtest=KafkaIntegrationTest

# Solo tests de Oracle en ms-solicitudes
mvn test -Dtest=SolicitudIntegrationTest
```

### Ejecutar Tests Unitarios e Integración Juntos

```bash
# Ejecuta TODOS los tests (unitarios + integración)
mvn verify
```

## ⚙️ Configuración

### Configuración Dinámica de Properties

Los tests usan `@DynamicPropertySource` para configurar dinámicamente la conexión:

```java
@DynamicPropertySource
static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", oracle::getJdbcUrl);
    registry.add("spring.datasource.username", oracle::getUsername);
    registry.add("spring.datasource.password", oracle::getPassword);
    registry.add("spring.flyway.url", oracle::getJdbcUrl);
    registry.add("spring.flyway.user", oracle::getUsername);
    registry.add("spring.flyway.password", oracle::getPassword);
}
```

### Reutilización de Contenedores

Los contenedores se configuran con `.withReuse(true)` para:
- Reducir tiempo de ejecución en runs consecutivos
- Evitar descargar la imagen Oracle cada vez (1.5 GB)
- Mantener el contenedor entre ejecuciones

Para limpiar contenedores reutilizados:
```bash
docker ps -a | grep testcontainers | awk '{print $1}' | xargs docker rm -f
```

## 📊 Cobertura de Tests

### Total de Tests por Microservicio

| Microservicio | Tests Unitarios | Tests Integración | Total |
|---------------|-----------------|-------------------|-------|
| ms-productos | 42 | 10 | 52 |
| ms-solicitudes | 23 | 8 | 31 |
| **TOTAL** | **65** | **18** | **83** |

### Cobertura JaCoCo

Los tests de integración también contribuyen al reporte de cobertura:

```bash
# Generar reporte incluyendo tests de integración
mvn verify jacoco:report

# Ver reporte
# ms-productos: target/site/jacoco/index.html
# ms-solicitudes: target/site/jacoco/index.html
```

## 🐳 Imágenes Docker Utilizadas

| Imagen | Tamaño | Uso |
|--------|--------|-----|
| `gvenzl/oracle-xe:21-slim` | ~1.5 GB | Base de datos Oracle XE 21c |
| `confluentinc/cp-kafka:latest` | ~600 MB | Broker Kafka (via Testcontainers) |

**Primera ejecución:** Descarga las imágenes (~2.1 GB), tarda aproximadamente 5-10 minutos dependiendo de la conexión.

**Ejecuciones posteriores:** Con reuse activado, los tests tardan ~30-60 segundos.

## ⏱️ Tiempos de Ejecución

| Tipo de Test | Primera Vez | Con Reuse | Sin Reuse |
|--------------|-------------|-----------|-----------|
| Tests unitarios (65) | ~15s | ~15s | ~15s |
| Tests integración (18) | ~5-10 min | ~30-60s | ~3-5 min |
| **Total (83 tests)** | **~6-11 min** | **~1 min** | **~4-6 min** |

## 🔧 Troubleshooting

### Error: "Docker daemon not running"
```
✗ Solución: Iniciar Docker Desktop
```

### Error: "Could not find a valid Docker environment"
```
✗ Solución: Verificar que Docker está en el PATH
docker --version
```

### Error: "Container startup failed"
```
✗ Solución: Aumentar memoria de Docker (Settings > Resources > Memory > 4GB+)
```

### Tests muy lentos
```
✗ Solución: Habilitar reuse de contenedores en testcontainers.properties
# Crear archivo: ~/.testcontainers.properties
testcontainers.reuse.enable=true
```

### Oracle no levanta
```
✗ Solución: La imagen Oracle requiere 2GB RAM mínimo
docker stats  # Verificar recursos disponibles
```

## 📚 Dependencias Maven

```xml
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>testcontainers</artifactId>
    <version>1.19.3</version>
    <scope>test</scope>
</dependency>

<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>1.19.3</version>
    <scope>test</scope>
</dependency>

<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>oracle-xe</artifactId>
    <version>1.19.3</version>
    <scope>test</scope>
</dependency>

<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>kafka</artifactId>
    <version>1.19.3</version>
    <scope>test</scope>
</dependency>
```

## 🎯 Valor Agregado

Los tests de integración con Testcontainers aportan:

1. **Confianza:** El código se prueba con la BD real (Oracle, no H2)
2. **Detección temprana:** Problemas de SQL, transacciones, constraints
3. **CI/CD ready:** Se pueden ejecutar en el pipeline sin infraestructura externa
4. **Documentación viva:** Los tests muestran cómo usar la API con BD real
5. **Regresión:** Detectan cambios que rompen compatibilidad con Oracle

## 🔗 Referencias

- [Testcontainers Documentation](https://www.testcontainers.org/)
- [Testcontainers Oracle Module](https://www.testcontainers.org/modules/databases/oraclexe/)
- [Testcontainers Kafka Module](https://www.testcontainers.org/modules/kafka/)
- [Spring Boot Testing with Testcontainers](https://spring.io/blog/2023/06/23/improved-testcontainers-support-in-spring-boot-3-1)

---

**Implementado el:** 25 de diciembre de 2024  
**Tests totales:** 83 (65 unitarios + 18 integración)  
**Estado:** ✅ Implementado y compilando correctamente
