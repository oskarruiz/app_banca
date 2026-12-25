# Escenarios de Prueba — Banca Digital

Guía de pruebas funcionales con datos reales de base de datos, organizada
por escenario del `solicitud.md`. Cada escenario incluye la precondición
(estado de los datos), el paso a seguir y el resultado esperado.

**Requisito previo:** `docker compose up -d --build` y todos los
contenedores en estado `healthy` (ver `INSTALAR.md`).

Puedes ejecutar cada escenario con:
- **curl** (ejemplos en este documento)
- **Postman** (colección `postman/app_banca.postman_collection.json`)
- **Frontend** en http://localhost:4200

---

## PARTE 1 — Microservicio de Productos

### E-P01 Registrar un producto nuevo ✅

**Descripción:** Un área comercial registra un nuevo producto en el catálogo.

**Precondición:** No existe el código `CA-003`.

**Petición:**

```bash
curl -s -X POST http://localhost:8081/api/v1/productos \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "CA-003",
    "nombre": "Cuenta de Ahorros Joven",
    "tipo": "CUENTA_AHORROS",
    "descripcion": "Sin cuota de manejo para menores de 28 años",
    "tasaInteresAnual": 2.0,
    "montoMinimo": 30000,
    "moneda": "COP"
  }' | python -m json.tool
```

**Resultado esperado:** HTTP 201

```json
{
  "id": 16,
  "codigo": "CA-003",
  "nombre": "Cuenta de Ahorros Joven",
  "tipo": "CUENTA_AHORROS",
  "tasaInteresAnual": 2.0,
  "montoMinimo": 30000,
  "moneda": "COP",
  "estado": "ACTIVO",
  "fechaCreacion": "..."
}
```

---

### E-P02 Registrar producto con código duplicado ❌

**Descripción:** Verificar que no se puede crear dos productos con el mismo código.

**Precondición:** `CA-001` ya existe (dato semilla).

```bash
curl -s -X POST http://localhost:8081/api/v1/productos \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "CA-001",
    "nombre": "Duplicado",
    "tipo": "CUENTA_AHORROS",
    "tasaInteresAnual": 1.0,
    "montoMinimo": 0,
    "moneda": "COP"
  }' | python -m json.tool
```

**Resultado esperado:** HTTP 409

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Ya existe un producto con el código 'CA-001'"
}
```

---

### E-P03 Registrar producto con tasa fuera de rango ❌

**Descripción:** Verificar validación de tasa entre 0 % y 100 %.

```bash
curl -s -X POST http://localhost:8081/api/v1/productos \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "XX-001",
    "nombre": "Producto inválido",
    "tipo": "CDT",
    "tasaInteresAnual": 150.0,
    "montoMinimo": 100000,
    "moneda": "COP"
  }' | python -m json.tool
```

**Resultado esperado:** HTTP 400

```json
{
  "status": 400,
  "error": "Bad Request",
  "validationErrors": ["La tasa de interés no puede exceder 100%"]
}
```

---

### E-P04 Registrar producto USD en tipo no permitido ❌

**Descripción:** Regla de negocio — USD solo en Cuentas de Ahorro o CDT.

```bash
curl -s -X POST http://localhost:8081/api/v1/productos \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "CR-USD-001",
    "nombre": "Crédito en Dólares (inválido)",
    "tipo": "CREDITO_CONSUMO",
    "tasaInteresAnual": 10.0,
    "montoMinimo": 1000,
    "moneda": "USD"
  }' | python -m json.tool
```

**Resultado esperado:** HTTP 400

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Los productos en USD solo pueden ser Cuentas de Ahorro o CDT"
}
```

---

### E-P05 Consultar producto por código (caché Caffeine) ✅

**Descripción:** La consulta por código es la operación más frecuente; se sirve
desde caché Caffeine tras la primera llamada.

```bash
# Primera llamada: va a Oracle
curl -s http://localhost:8081/api/v1/productos/CA-001 | python -m json.tool

# Segunda llamada: servida desde caché (más rápida)
curl -s http://localhost:8081/api/v1/productos/CA-001 | python -m json.tool
```

**Resultado esperado:** HTTP 200 en ambas llamadas

```json
{
  "codigo": "CA-001",
  "nombre": "Cuenta de Ahorros Básica",
  "tipo": "CUENTA_AHORROS",
  "tasaInteresAnual": 1.5,
  "montoMinimo": 50000,
  "moneda": "COP",
  "estado": "ACTIVO"
}
```

---

### E-P06 Consultar producto inexistente ❌

```bash
curl -s http://localhost:8081/api/v1/productos/XX-999 | python -m json.tool
```

**Resultado esperado:** HTTP 404

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Producto con código 'XX-999' no encontrado"
}
```

---

### E-P07 Listar productos con paginación y filtros ✅

**Descripción:** Verificar paginación y los tres filtros (tipo, estado, rango de tasa).

```bash
# Solo cuentas de ahorros activas
curl -s "http://localhost:8081/api/v1/productos?tipo=CUENTA_AHORROS&estado=ACTIVO&page=0&size=5" \
  | python -m json.tool

# CDTs con tasa mayor al 8%
curl -s "http://localhost:8081/api/v1/productos?tipo=CDT&tasaMin=8&page=0&size=10" \
  | python -m json.tool

# Todos los productos (semilla: 15 registros)
curl -s "http://localhost:8081/api/v1/productos?page=0&size=20" | python -m json.tool
```

**Resultado esperado (cuentas de ahorros activas):** HTTP 200

```json
{
  "content": [
    { "codigo": "CA-001", "estado": "ACTIVO", "tipo": "CUENTA_AHORROS" },
    { "codigo": "CA-002", "estado": "ACTIVO", "tipo": "CUENTA_AHORROS" },
    { "codigo": "CA-USD-001", "estado": "ACTIVO", "tipo": "CUENTA_AHORROS" }
  ],
  "totalElements": 3,
  "totalPages": 1
}
```

> Nota: `CA-OLD-001` (INACTIVO) no aparece al filtrar por `estado=ACTIVO`.

---

### E-P08 Actualizar un producto activo ✅

```bash
curl -s -X PUT http://localhost:8081/api/v1/productos/CA-003 \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "CA-003",
    "nombre": "Cuenta de Ahorros Joven Plus",
    "tipo": "CUENTA_AHORROS",
    "descripcion": "Beneficios extendidos para jóvenes",
    "tasaInteresAnual": 3.0,
    "montoMinimo": 30000,
    "moneda": "COP"
  }' | python -m json.tool
```

**Resultado esperado:** HTTP 200 con el producto actualizado.

> Verifica también que la caché se invalidó: consultar `CA-003` tras el update
> devuelve la tasa nueva (3.0 %) y no la anterior (2.0 %).

---

### E-P09 Intentar actualizar un producto inactivo ❌

**Precondición:** `CA-OLD-001` está `INACTIVO` (dato semilla).

```bash
curl -s -X PUT http://localhost:8081/api/v1/productos/CA-OLD-001 \
  -H "Content-Type: application/json" \
  -d '{
    "codigo": "CA-OLD-001",
    "nombre": "Nombre nuevo (no debería guardarse)",
    "tipo": "CUENTA_AHORROS",
    "tasaInteresAnual": 2.0,
    "montoMinimo": 100000,
    "moneda": "COP"
  }' | python -m json.tool
```

**Resultado esperado:** HTTP 400

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "No se puede actualizar un producto inactivo. Debe reactivarlo primero con el endpoint PATCH /productos/CA-OLD-001/activar"
}
```

---

### E-P10 Desactivar un producto activo ✅

**Descripción:** Un área comercial descontinúa un producto. El sistema publica
un evento Kafka y el microservicio de solicitudes rechaza las solicitudes pendientes.

**Precondición:** `CDT-90` está `ACTIVO`. La solicitud `id=2` del cliente `1032456789`
está `PENDIENTE` para `CDT-90` (dato semilla).

**Paso 1 — Verificar solicitud pendiente:**

```bash
curl -s http://localhost:8082/api/v1/solicitudes/2 | python -m json.tool
```

Respuesta:

```json
{ "id": 2, "codigoProducto": "CDT-90", "estado": "PENDIENTE" }
```

**Paso 2 — Desactivar el producto:**

```bash
curl -s -X PATCH http://localhost:8081/api/v1/productos/CDT-90/desactivar \
  | python -m json.tool
```

Respuesta esperada: HTTP 200

```json
{
  "codigo": "CDT-90",
  "estado": "INACTIVO"
}
```

**Paso 3 — Verificar en Kafka UI** (http://localhost:8080):

- Tópico: `producto.desactivado`
- Mensaje publicado con `eventId` único y `data.codigoProducto = "CDT-90"`

**Paso 4 — Verificar que la solicitud fue rechazada** (esperar 2-3 segundos para
que el consumidor Kafka procese el evento):

```bash
curl -s http://localhost:8082/api/v1/solicitudes/2 | python -m json.tool
```

Resultado esperado:

```json
{
  "id": 2,
  "codigoProducto": "CDT-90",
  "estado": "RECHAZADA",
  "motivoRechazo": "producto desactivado"
}
```

---

### E-P11 Reactivar un producto inactivo ✅

```bash
curl -s -X PATCH http://localhost:8081/api/v1/productos/CDT-90/activar \
  | python -m json.tool
```

**Resultado esperado:** HTTP 200 con `"estado": "ACTIVO"`.

> Las solicitudes que quedaron `RECHAZADA` por producto desactivado
> **no se reaabren** al reactivar el producto (supuesto documentado en el README).

---

## PARTE 2 — Microservicio de Solicitudes

### E-S01 Crear solicitud que queda PENDIENTE ✅

**Descripción:** El cliente envía una solicitud válida. El microservicio consulta
ms-productos por REST, valida existencia, estado activo, moneda y monto mínimo.

**Precondición:** `CA-001` activo, monto mínimo 50.000 COP.

```bash
curl -s -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "8012345678",
    "codigoProducto": "CA-001",
    "montoInicial": 200000,
    "moneda": "COP"
  }' | python -m json.tool
```

**Resultado esperado:** HTTP 201

```json
{
  "id": 9,
  "numeroDocumento": "8012345678",
  "codigoProducto": "CA-001",
  "montoInicial": 200000,
  "moneda": "COP",
  "estado": "PENDIENTE",
  "motivoRechazo": null
}
```

---

### E-S02 Crear solicitud rechazada: monto menor al mínimo ❌

**Precondición:** `CA-002` tiene monto mínimo 500.000 COP. El cliente envía 100.000.

```bash
curl -s -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "8012345678",
    "codigoProducto": "CA-002",
    "montoInicial": 100000,
    "moneda": "COP"
  }' | python -m json.tool
```

**Resultado esperado:** HTTP 201 (la solicitud se crea pero queda rechazada)

```json
{
  "estado": "RECHAZADA",
  "motivoRechazo": "El monto inicial no cubre el monto mínimo de apertura"
}
```

---

### E-S03 Crear solicitud rechazada: moneda distinta al producto ❌

**Precondición:** `CA-001` es en COP. El cliente envía la solicitud en USD.

```bash
curl -s -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "8012345678",
    "codigoProducto": "CA-001",
    "montoInicial": 1000,
    "moneda": "USD"
  }' | python -m json.tool
```

**Resultado esperado:** HTTP 201

```json
{
  "estado": "RECHAZADA",
  "motivoRechazo": "La moneda de la solicitud no coincide con la del producto"
}
```

---

### E-S04 Crear solicitud rechazada: producto inactivo ❌

**Precondición:** `CA-OLD-001` está `INACTIVO` (dato semilla).

```bash
curl -s -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "9900001111",
    "codigoProducto": "CA-OLD-001",
    "montoInicial": 150000,
    "moneda": "COP"
  }' | python -m json.tool
```

**Resultado esperado:** HTTP 201

```json
{
  "estado": "RECHAZADA",
  "motivoRechazo": "El producto está inactivo y no admite nuevas solicitudes"
}
```

---

### E-S05 Crear solicitud rechazada: producto inexistente ❌

```bash
curl -s -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "9900001111",
    "codigoProducto": "XX-999",
    "montoInicial": 100000,
    "moneda": "COP"
  }' | python -m json.tool
```

**Resultado esperado:** HTTP 400

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "El producto con código 'XX-999' no existe"
}
```

---

### E-S06 Regla: un cliente no puede tener dos solicitudes pendientes del mismo producto ❌

**Precondición:** El cliente `1032456789` ya tiene la solicitud `id=2` en estado
`PENDIENTE` para `CDT-90` (dato semilla; verificar antes que no haya sido rechazada
por el escenario E-P10).

> Si ya ejecutaste E-P10, primero reactiva CDT-90 (E-P11) y crea una nueva
> solicitud pendiente para ese cliente y producto.

```bash
# Crear primera solicitud pendiente
curl -s -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "7700112233",
    "codigoProducto": "CC-001",
    "montoInicial": 200000,
    "moneda": "COP"
  }' | python -m json.tool
# → 201 PENDIENTE

# Intentar crear otra solicitud pendiente del mismo cliente y producto
curl -s -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "7700112233",
    "codigoProducto": "CC-001",
    "montoInicial": 300000,
    "moneda": "COP"
  }' | python -m json.tool
```

**Resultado esperado (segunda llamada):** HTTP 409

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "El cliente con documento '7700112233' ya tiene una solicitud pendiente del producto 'CC-001'"
}
```

---

### E-S07 Aprobar una solicitud pendiente (acción del asesor) ✅

**Precondición:** Solicitud `id=3` del cliente `79654321` para `TC-001` está `PENDIENTE`
(dato semilla).

```bash
curl -s -X PATCH http://localhost:8082/api/v1/solicitudes/3/aprobar \
  | python -m json.tool
```

**Resultado esperado:** HTTP 200

```json
{
  "id": 3,
  "codigoProducto": "TC-001",
  "estado": "APROBADA",
  "fechaAprobacion": "..."
}
```

---

### E-S08 Intentar aprobar una solicitud ya aprobada ❌

**Precondición:** La solicitud `id=1` ya está `APROBADA` (dato semilla).

```bash
curl -s -X PATCH http://localhost:8082/api/v1/solicitudes/1/aprobar \
  | python -m json.tool
```

**Resultado esperado:** HTTP 409

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Solo se pueden aprobar solicitudes en estado PENDIENTE. Estado actual: APROBADA"
}
```

---

### E-S09 Consultar una solicitud por identificador ✅

```bash
curl -s http://localhost:8082/api/v1/solicitudes/1 | python -m json.tool
```

**Resultado esperado:** HTTP 200

```json
{
  "id": 1,
  "numeroDocumento": "1032456789",
  "codigoProducto": "CA-001",
  "montoInicial": 200000,
  "moneda": "COP",
  "estado": "APROBADA"
}
```

---

### E-S10 Consultar solicitud inexistente ❌

```bash
curl -s http://localhost:8082/api/v1/solicitudes/999 | python -m json.tool
```

**Resultado esperado:** HTTP 404

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Solicitud con id '999' no encontrada"
}
```

---

### E-S11 Listar todas las solicitudes de un cliente ✅

**Precondición:** El cliente `1032456789` tiene las solicitudes `id=1` y `id=2`
(datos semilla).

```bash
curl -s http://localhost:8082/api/v1/solicitudes/cliente/1032456789 \
  | python -m json.tool
```

**Resultado esperado:** HTTP 200 — arreglo con 2 solicitudes ordenadas por fecha
descendente.

```json
[
  { "id": 2, "codigoProducto": "CDT-90", "estado": "PENDIENTE" },
  { "id": 1, "codigoProducto": "CA-001",  "estado": "APROBADA"  }
]
```

---

## PARTE 3 — Comunicación entre Microservicios

### E-C01 Flujo REST al crear solicitud ✅

**Descripción:** Al crear una solicitud, ms-solicitudes llama internamente a
ms-productos para validar existencia, estado, moneda y monto mínimo.

**Verificación por logs** (con correlationId):

```bash
# Terminal 1 — logs de ms-solicitudes
docker compose logs -f ms-solicitudes | grep -i "consultando\|producto\|correlationId"

# Terminal 2 — crear la solicitud
curl -s -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -H "X-Correlation-Id: test-flujo-rest-001" \
  -d '{
    "numeroDocumento": "5500667788",
    "codigoProducto": "CDT-180",
    "montoInicial": 1500000,
    "moneda": "COP"
  }' | python -m json.tool
```

En los logs verás el mismo `correlationId` viajando de ms-solicitudes a ms-productos.

---

### E-C02 Flujo de evento Kafka al desactivar un producto ✅

**Descripción:** Al desactivar un producto, ms-productos publica el evento
`ProductoDesactivado`. ms-solicitudes lo consume y rechaza en bloque las
solicitudes pendientes de ese producto.

**Precondición:** Crear primero solicitudes pendientes para `CDT-180`:

```bash
# Crear solicitud 1 pendiente para CDT-180
curl -s -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "1111222233",
    "codigoProducto": "CDT-180",
    "montoInicial": 1500000,
    "moneda": "COP"
  }' | python -m json.tool

# Crear solicitud 2 pendiente para CDT-180
curl -s -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "4444555566",
    "codigoProducto": "CDT-180",
    "montoInicial": 2000000,
    "moneda": "COP"
  }' | python -m json.tool
```

**Desactivar CDT-180 (publica evento Kafka):**

```bash
curl -s -X PATCH http://localhost:8081/api/v1/productos/CDT-180/desactivar \
  | python -m json.tool
```

**Esperar 2-3 segundos** y verificar que las solicitudes fueron rechazadas:

```bash
curl -s http://localhost:8082/api/v1/solicitudes/cliente/1111222233 \
  | python -m json.tool

curl -s http://localhost:8082/api/v1/solicitudes/cliente/4444555566 \
  | python -m json.tool
```

**Resultado esperado (ambos clientes):**

```json
[
  {
    "codigoProducto": "CDT-180",
    "estado": "RECHAZADA",
    "motivoRechazo": "producto desactivado"
  }
]
```

**Verificar el evento en Kafka UI** (http://localhost:8080):

1. Click en el tópico `producto.desactivado`.
2. Ver el mensaje con `eventId`, `eventType: "ProductoDesactivado"` y
   `data.codigoProducto: "CDT-180"`.

---

### E-C03 Idempotencia del consumidor Kafka ✅

**Descripción:** El mismo evento procesado dos veces no duplica efectos.

**Después del escenario E-C02**, verificar que las solicitudes solo cambiaron una vez
consultando la tabla `EVENTOS_PROCESADOS` en Oracle:

```bash
docker exec -it oracle-db sqlplus SOLICITUDES_USER/SolicitudesPass123@XE <<'EOF'
SELECT event_id, tipo_evento, fecha_procesamiento
FROM eventos_procesados
ORDER BY fecha_procesamiento DESC
FETCH FIRST 5 ROWS ONLY;
EXIT;
EOF
```

**Resultado esperado:** Un único registro con el `eventId` del evento de `CDT-180`.
Si Kafka reentregara el evento, el listener detectaría que ya fue procesado y lo
ignoraría sin rechazar las solicitudes una segunda vez.

---

### E-C04 Resiliencia: 503 cuando ms-productos no responde ✅

**Descripción:** Si ms-productos no está disponible, la solicitud no se aprueba
por error ni se pierde en silencio: el cliente recibe una respuesta clara (503).

**Pasos:**

```bash
# 1. Detener ms-productos
docker compose stop ms-productos

# 2. Intentar crear una solicitud (el circuit breaker abre tras 3 reintentos)
curl -s -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "9900001111",
    "codigoProducto": "CA-001",
    "montoInicial": 200000,
    "moneda": "COP"
  }' | python -m json.tool
```

**Resultado esperado:** HTTP 503 (después de ~10 segundos de reintentos)

```json
{
  "status": 503,
  "error": "Service Unavailable",
  "message": "El servicio de productos no está disponible en este momento. Por favor, intente nuevamente en unos minutos."
}
```

```bash
# 3. Verificar estado del circuit breaker
curl -s http://localhost:8082/actuator/health | python -m json.tool
```

Verás el circuit breaker en estado `OPEN`.

```bash
# 4. Restaurar ms-productos
docker compose start ms-productos

# 5. Esperar ~30 segundos a que el circuit breaker pase a HALF_OPEN y luego a CLOSED
# Verificar health nuevamente
curl -s http://localhost:8082/actuator/health | python -m json.tool

# 6. Crear la solicitud exitosamente (circuit cerrado)
curl -s -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "9900001111",
    "codigoProducto": "CA-001",
    "montoInicial": 200000,
    "moneda": "COP"
  }' | python -m json.tool
```

---

## PARTE 4 — Verificación directa en Base de Datos Oracle

Consultas útiles para validar el estado de los datos tras los escenarios.

### Conectarse a Oracle

```bash
# Esquema de productos
docker exec -it oracle-db sqlplus PRODUCTOS_USER/ProductosPass123@XE

# Esquema de solicitudes
docker exec -it oracle-db sqlplus SOLICITUDES_USER/SolicitudesPass123@XE
```

### Consultas clave

```sql
-- Ver todos los productos con su estado
SELECT codigo, nombre, tipo, moneda, estado, tasa_interes_anual
FROM productos
ORDER BY tipo, codigo;

-- Ver solicitudes con su estado (en el esquema SOLICITUDES_USER)
SELECT id, numero_documento, codigo_producto, monto_inicial,
       moneda, estado, motivo_rechazo
FROM solicitudes
ORDER BY fecha_creacion DESC;

-- Verificar solicitudes PENDIENTES (candidatas a rechazar si se desactiva el producto)
SELECT id, numero_documento, codigo_producto
FROM solicitudes
WHERE estado = 'PENDIENTE';

-- Ver eventos Kafka procesados (idempotencia)
SELECT event_id, tipo_evento, fecha_procesamiento
FROM eventos_procesados
ORDER BY fecha_procesamiento DESC;

-- Contar solicitudes por estado
SELECT estado, COUNT(*) AS total
FROM solicitudes
GROUP BY estado;

-- Verificar la regla de unicidad de solicitudes pendientes
-- (no debería devolver duplicados si las reglas están bien)
SELECT numero_documento, codigo_producto, COUNT(*) AS cantidad
FROM solicitudes
WHERE estado = 'PENDIENTE'
GROUP BY numero_documento, codigo_producto
HAVING COUNT(*) > 1;
```

---

## PARTE 5 — Resumen de escenarios cubiertos por los tests automáticos

Los tests unitarios (JUnit 5 + Mockito) cubren los siguientes escenarios
programáticamente, sin necesidad de Docker ni Oracle:

### ms-productos (42 tests)

| Clase de test | Escenarios cubiertos |
|---|---|
| `ProductoTest` | Código nulo/vacío → excepción, tasa fuera de rango (0 y 100 límites), monto negativo, USD en tipos inválidos (parametrizado), USD en tipos válidos (parametrizado), actualizar producto inactivo → excepción, transiciones activo/inactivo |
| `ProductoServiceTest` | Crear producto con estado ACTIVO, rechazar código duplicado (nunca llama al repo), actualizar campos sin cambiar el código, rechazar actualización de producto inactivo, desactivar y publicar evento Kafka, no publicar evento si ya estaba inactivo, activar producto inactivo |
| `ProductoControllerTest` | POST 201, POST 400 tasa inválida, POST 409 código duplicado, GET 200, GET 404 inexistente, GET listado paginado, PUT 400 producto inactivo, PATCH desactivar 200, PATCH activar 200 |

### ms-solicitudes (23 tests)

| Clase de test | Escenarios cubiertos |
|---|---|
| `SolicitudServiceTest` | **Simula ms-productos:** solicitud PENDIENTE, rechazada por producto inactivo, rechazada por moneda distinta, rechazada por monto bajo el mínimo, rechazar duplicado (409), producto no encontrado (400); aprobar PENDIENTE, rechazar aprobar no-PENDIENTE (409), solicitud no encontrada (404); listar por cliente; rechazar pendientes en bloque (evento Kafka) |
| `SolicitudControllerTest` | POST 201 PENDIENTE, POST 201 RECHAZADA con motivo, **POST 503 con mensaje claro** cuando ms-productos no responde, POST 409 duplicado, PATCH aprobar 200, PATCH aprobar 404, GET por id 200, GET lista por cliente |
| `ProductoDesactivadoListenerTest` | Procesar evento y rechazar solicitudes, **ignorar evento duplicado (idempotencia)**, descartar evento inválido sin fallar |

---

## Orden recomendado para la demostración en la entrevista

1. **Mostrar el catálogo** en http://localhost:4200 — resaltar filtros y paginación.
2. **Crear una solicitud** en el frontend para `CA-001` (queda PENDIENTE).
3. **Crear una solicitud inválida** (monto bajo) — mostrar el motivo de rechazo claro.
4. **Desactivar `CA-001`** — abrir http://localhost:8080 (Kafka UI) y mostrar el evento
   publicado en tiempo real; luego refrescar las solicitudes y ver el rechazo en cascada.
5. **Aprobar** una solicitud pendiente desde "Mis solicitudes" en el frontend.
6. **Detener `ms-productos`** (`docker compose stop ms-productos`), intentar crear una
   solicitud y mostrar el 503 con mensaje claro; luego reiniciarlo.
7. **Ejecutar `mvn test`** en ms-solicitudes y señalar el test que simula la respuesta del
   microservicio de productos (`SolicitudServiceTest`) y el de idempotencia Kafka.
