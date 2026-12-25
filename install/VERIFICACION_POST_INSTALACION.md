# Verificación Post-Instalación

Checklist completo para verificar que todos los servicios están funcionando correctamente.

## 1. Estado de los Contenedores

```bash
docker compose ps
```

**Resultado esperado:** Todos los servicios en estado `running` o `healthy`:

```
NAME            STATUS                   PORTS
oracle-db       Up X minutes (healthy)   0.0.0.0:1521->1521/tcp
zookeeper       Up X minutes             0.0.0.0:2181->2181/tcp
kafka           Up X minutes (healthy)   0.0.0.0:9092->9092/tcp
kafka-ui        Up X minutes             0.0.0.0:8080->8080/tcp
ms-productos    Up X minutes (healthy)   0.0.0.0:8081->8081/tcp
ms-solicitudes  Up X minutes (healthy)   0.0.0.0:8082->8082/tcp
frontend        Up X minutes             0.0.0.0:4200->80/tcp
```

✅ **Si todos están UP, continúa con el paso 2.**

❌ **Si alguno no está UP:**
- Ver logs: `docker compose logs <nombre-servicio>`
- Para ms-solicitudes con error de Oracle, ver: `install/SOLUCION_ORACLE_USUARIO.md`

---

## 2. Health Checks de los Microservicios

### MS Productos

```bash
curl http://localhost:8081/actuator/health
```

**Respuesta esperada:**

```json
{
  "status": "UP",
  "components": {
    "db": {"status": "UP"},
    "diskSpace": {"status": "UP"},
    "ping": {"status": "UP"}
  }
}
```

### MS Solicitudes

```bash
curl http://localhost:8082/actuator/health
```

**Respuesta esperada:**

```json
{
  "status": "UP",
  "components": {
    "db": {"status": "UP"},
    "diskSpace": {"status": "UP"},
    "ping": {"status": "UP"}
  }
}
```

✅ **Ambos servicios responden con `"status": "UP"`**

---

## 3. Verificación de Base de Datos

### Conectarse a Oracle

```bash
# Productos
docker exec oracle-db sqlplus PRODUCTOS_USER/ProductosPass123@XEPDB1
```

Ejecutar en SQL*Plus:

```sql
-- Ver tablas creadas
SELECT table_name FROM user_tables;
-- Debe mostrar: PRODUCTOS, FLYWAY_SCHEMA_HISTORY

-- Contar productos
SELECT COUNT(*) FROM productos;
-- Debe mostrar: 15

-- Listar algunos productos
SELECT codigo, nombre, tipo, estado FROM productos WHERE ROWNUM <= 5;

EXIT;
```

```bash
# Solicitudes
docker exec oracle-db sqlplus SOLICITUDES_USER/SolicitudesPass123@XEPDB1
```

Ejecutar en SQL*Plus:

```sql
-- Ver tablas creadas
SELECT table_name FROM user_tables;
-- Debe mostrar: SOLICITUDES, EVENTOS_PROCESADOS, FLYWAY_SCHEMA_HISTORY

-- Contar solicitudes
SELECT COUNT(*) FROM solicitudes;
-- Debe mostrar: 8

-- Listar solicitudes
SELECT id, numero_documento, codigo_producto, estado FROM solicitudes;

EXIT;
```

✅ **Tablas creadas y datos semilla insertados**

---

## 4. API REST de Productos

### Listar productos

```bash
curl http://localhost:8081/api/v1/productos
```

**Debe retornar JSON con array de productos**

### Consultar un producto específico

```bash
curl http://localhost:8081/api/v1/productos/CA-001
```

**Debe retornar:**

```json
{
  "id": 1,
  "codigo": "CA-001",
  "nombre": "Cuenta de Ahorros Básica",
  "tipo": "CUENTA_AHORROS",
  "tasaInteresAnual": 1.5,
  "montoMinimo": 50000.0,
  "moneda": "COP",
  "estado": "ACTIVO"
}
```

### Listar con filtros y paginación

```bash
curl "http://localhost:8081/api/v1/productos?page=0&size=5&tipo=CUENTA_AHORROS&estado=ACTIVO"
```

✅ **API REST de productos funcionando**

---

## 5. API REST de Solicitudes

### Listar solicitudes de un cliente

```bash
curl http://localhost:8082/api/v1/solicitudes/cliente/1032456789
```

**Debe retornar array con 2 solicitudes (1 APROBADA, 1 PENDIENTE)**

### Consultar solicitud específica

```bash
curl http://localhost:8082/api/v1/solicitudes/1
```

**Debe retornar:**

```json
{
  "id": 1,
  "numeroDocumento": "1032456789",
  "codigoProducto": "CA-001",
  "montoInicial": 200000.0,
  "moneda": "COP",
  "estado": "APROBADA",
  "fechaAprobacion": "2026-12-25T..."
}
```

✅ **API REST de solicitudes funcionando**

---

## 6. Kafka

### Verificar tópico creado

```bash
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list
```

**Debe mostrar:** `producto.desactivado`

### Ver configuración del tópico

```bash
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --describe --topic producto.desactivado
```

### Kafka UI (Interfaz Web)

Abrir navegador: http://localhost:8080

- Verificar que aparece el cluster `local`
- Ver el tópico `producto.desactivado`
- Confirmar 3 particiones

✅ **Kafka funcionando y tópico creado**

---

## 7. Consumidor de Kafka en ms-solicitudes

Verificar en logs que el consumidor está conectado:

```bash
docker compose logs ms-solicitudes | grep -i "kafka\|consumer\|partition"
```

**Buscar estas líneas:**

```
Subscribed to topic(s): producto.desactivado
Successfully joined group with generation Generation{...}
partitions assigned: [producto.desactivado-0, producto.desactivado-1, producto.desactivado-2]
```

✅ **Consumidor Kafka conectado y listo**

---

## 8. Swagger UI

### MS Productos

Abrir navegador: http://localhost:8081/swagger-ui.html

Verificar endpoints disponibles:
- GET /api/v1/productos
- GET /api/v1/productos/{codigo}
- POST /api/v1/productos
- PUT /api/v1/productos/{codigo}
- PATCH /api/v1/productos/{codigo}/desactivar
- PATCH /api/v1/productos/{codigo}/activar

### MS Solicitudes

Abrir navegador: http://localhost:8082/swagger-ui.html

Verificar endpoints disponibles:
- GET /api/v1/solicitudes/{id}
- GET /api/v1/solicitudes/cliente/{numeroDocumento}
- POST /api/v1/solicitudes
- PATCH /api/v1/solicitudes/{id}/aprobar

✅ **Documentación OpenAPI disponible**

---

## 9. Frontend Angular

Abrir navegador: http://localhost:4200

Verificar:
- ✅ Página carga sin errores
- ✅ Tabla de productos se muestra con datos
- ✅ Filtros funcionan (tipo, estado, búsqueda)
- ✅ Paginación funciona
- ✅ Formulario de solicitud está disponible
- ✅ Formulario de registro de producto está disponible

**Probar flujo básico:**
1. Buscar un producto (ej: "Ahorros")
2. Ver detalles de un producto
3. Crear una solicitud con un documento de prueba
4. Consultar solicitudes por documento

✅ **Frontend funcionando completamente**

---

## 10. Flujo End-to-End: Desactivación de Producto

Este es el flujo completo que demuestra la comunicación entre todos los componentes.

### Paso 1: Verificar solicitudes pendientes

```bash
curl http://localhost:8082/api/v1/solicitudes/cliente/1032456789
```

Anotar las solicitudes en estado `PENDIENTE` del documento 1032456789.

### Paso 2: Desactivar un producto que tiene solicitudes pendientes

```bash
curl -X PATCH http://localhost:8081/api/v1/productos/CDT-90/desactivar
```

**Respuesta esperada:** 200 OK

### Paso 3: Verificar que se publicó el evento en Kafka

Ir a Kafka UI: http://localhost:8080
- Topics → `producto.desactivado`
- Ver mensajes → Debe aparecer un evento reciente con `codigoProducto: "CDT-90"`

### Paso 4: Verificar que ms-solicitudes consumió el evento

```bash
docker compose logs --tail=20 ms-solicitudes | grep -i "desactivado\|rechazada"
```

**Debe mostrar logs de procesamiento del evento**

### Paso 5: Verificar que las solicitudes se rechazaron

```bash
curl http://localhost:8082/api/v1/solicitudes/cliente/1032456789
```

La solicitud pendiente de CDT-90 debe ahora estar en estado `RECHAZADA` con motivo:
`"El producto CDT-90 ha sido desactivado y no admite nuevas solicitudes"`

### Paso 6: Verificar idempotencia

```bash
docker exec oracle-db sqlplus SOLICITUDES_USER/SolicitudesPass123@XEPDB1 <<EOF
SELECT event_id, tipo_evento FROM eventos_procesados ORDER BY fecha_procesamiento DESC;
EXIT;
EOF
```

Debe mostrar el `eventId` del evento procesado.

✅ **Flujo completo funcionando: REST → Kafka → Consumer → Base de datos**

---

## 11. Pruebas Automáticas

```bash
# MS Productos (41 tests)
cd ms-productos
mvn test

# MS Solicitudes (23 tests)
cd ../ms-solicitudes
mvn test
```

**Resultado esperado:**

```
[INFO] Tests run: 41, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 23, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

✅ **Todas las pruebas pasando**

---

## 12. Resiliencia (Circuit Breaker)

### Simular caída de ms-productos

```bash
docker compose stop ms-productos
```

### Intentar crear una solicitud

```bash
curl -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "1234567890",
    "codigoProducto": "CA-001",
    "montoInicial": 100000,
    "moneda": "COP"
  }'
```

**Respuesta esperada:** HTTP 503 con mensaje:

```json
{
  "timestamp": "...",
  "status": 503,
  "error": "Service Unavailable",
  "message": "El servicio de productos no está disponible. Por favor intente más tarde.",
  "path": "/api/v1/solicitudes"
}
```

### Reiniciar ms-productos

```bash
docker compose start ms-productos
```

Esperar 30 segundos y volver a intentar la solicitud. Debe funcionar.

✅ **Circuit breaker y manejo de errores funcionando**

---

## 13. Logs Centralizados

Ver logs de todos los servicios en tiempo real:

```bash
docker compose logs -f
```

Ver logs de un servicio específico:

```bash
docker compose logs -f ms-solicitudes
docker compose logs -f ms-productos
docker compose logs -f oracle
```

Buscar errores en todos los logs:

```bash
docker compose logs | grep -i "error\|exception\|failed"
```

✅ **Sin errores en logs**

---

## Checklist Final

- ✅ Todos los contenedores están UP y healthy
- ✅ MS Productos responde en :8081 con status UP
- ✅ MS Solicitudes responde en :8082 con status UP
- ✅ Oracle tiene 2 esquemas con tablas y datos
- ✅ APIs REST responden correctamente
- ✅ Kafka tópico `producto.desactivado` existe
- ✅ Consumidor Kafka conectado y escuchando
- ✅ Swagger UI accesible en ambos servicios
- ✅ Frontend carga y muestra datos
- ✅ Flujo end-to-end de desactivación funciona
- ✅ 64 tests automáticos pasando (41 + 23)
- ✅ Circuit breaker responde con 503 cuando ms-productos no está disponible

---

## 🎉 Sistema Completamente Verificado

Si todos los checks están en ✅, el sistema está completamente funcional y listo para usar.

### Próximos pasos sugeridos:

1. Importar colección Postman: `postman/app_banca.postman_collection.json`
2. Explorar escenarios de prueba: `install/ESCENARIOS_PRUEBA.md`
3. Revisar arquitectura y decisiones: Sección del README.md
4. Ejecutar reportes de cobertura: `mvn verify` en cada microservicio

### Documentación adicional:

- `install/INSTALAR.md` - Guía completa de instalación
- `install/SOLUCION_ORACLE_USUARIO.md` - Solución a problema común de Oracle
- `install/ESCENARIOS_PRUEBA.md` - Casos de prueba detallados
- `README.md` - Documentación completa del sistema
