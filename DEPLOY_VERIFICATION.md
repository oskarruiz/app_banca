# ✅ Checklist de Verificación de Despliegue

Este documento contiene las pruebas para verificar que el despliegue desde cero funcione correctamente.

## 📋 Pre-requisitos

- ✅ Docker Engine 24+ instalado
- ✅ Docker Compose v2 instalado
- ✅ Git instalado
- ✅ 8 GB RAM libres para Docker
- ✅ 10 GB de espacio en disco

## 🚀 Proceso de Despliegue Desde Cero

### Paso 1: Limpiar ambiente (si existe instalación previa)

```bash
cd app_banca
docker compose down -v
```

**Verificación:** No debe haber contenedores ni volúmenes del proyecto
```bash
docker compose ps  # Debe estar vacío
docker volume ls | grep app_banca  # No debe mostrar volúmenes
```

---

### Paso 2: Levantar infraestructura

```bash
docker compose up -d --build
```

**Verificación (después de 2 minutos):**
```bash
docker compose ps
```

**Resultado esperado:** 6 de 7 servicios UP:
- ✅ oracle-db (healthy)
- ✅ zookeeper (up)
- ✅ kafka (healthy)
- ✅ kafka-ui (up)
- ✅ ms-productos (healthy)
- ✅ frontend (up)
- ⏳ ms-solicitudes (esperando privilegios Oracle)

---

### Paso 3: Otorgar privilegios Oracle

```bash
docker exec oracle-db bash -c "echo 'GRANT CONNECT, RESOURCE, CREATE SESSION, UNLIMITED TABLESPACE, CREATE TABLE, CREATE SEQUENCE, CREATE VIEW TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
```

**Verificación:**
```bash
# Debe mostrar: Grant succeeded.
```

---

### Paso 4: Levantar ms-solicitudes

```bash
docker compose up -d ms-solicitudes
```

**Verificación (después de 30 segundos):**
```bash
docker compose ps
```

**Resultado esperado:** Todos los 7 servicios UP
- ✅ ms-solicitudes (healthy)

---

## 🧪 Pruebas Funcionales

### Test 1: Health Checks

```bash
# MS Productos
curl http://localhost:8081/actuator/health
# Esperado: {"status":"UP"}

# MS Solicitudes
curl http://localhost:8082/actuator/health
# Esperado: {"status":"UP"}
```

✅ **PASS:** Ambos microservicios responden con status UP

---

### Test 2: Consultar Producto (Caché)

```bash
curl http://localhost:8081/api/v1/productos/CA-001
```

**Esperado:**
```json
{
  "codigo": "CA-001",
  "nombre": "Cuenta de Ahorros Básica",
  "tipo": "CUENTA_AHORROS",
  "estado": "ACTIVO",
  "montoMinimo": 50000,
  "moneda": "COP"
}
```

✅ **PASS:** Producto consultado desde base de datos y cacheado

---

### Test 3: Crear Solicitud (REST entre microservicios)

```bash
curl -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "TEST123",
    "codigoProducto": "CA-001",
    "montoInicial": 100000,
    "moneda": "COP"
  }'
```

**Esperado:**
```json
{
  "id": 9,
  "estado": "PENDIENTE",
  "numeroDocumento": "TEST123",
  "codigoProducto": "CA-001"
}
```

✅ **PASS:** 
- ms-solicitudes consultó a ms-productos por REST
- Validó: producto existe, está activo, moneda coincide, monto >= mínimo
- Solicitud creada en estado PENDIENTE

---

### Test 4: Validación de Monto Mínimo (Rechazo)

```bash
curl -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "TEST456",
    "codigoProducto": "CA-001",
    "montoInicial": 10000,
    "moneda": "COP"
  }'
```

**Esperado:**
```json
{
  "estado": "RECHAZADA",
  "motivoRechazo": "El monto inicial no cubre el monto mínimo de apertura"
}
```

✅ **PASS:** Validación de negocio funcionando

---

### Test 5: Evento Kafka - Desactivación de Producto

#### 5.1 Crear solicitud pendiente

```bash
curl -X POST http://localhost:8082/api/v1/solicitudes \
  -H "Content-Type: application/json" \
  -d '{
    "numeroDocumento": "KAFKA999",
    "codigoProducto": "TC-002",
    "montoInicial": 3000000,
    "moneda": "COP"
  }'
```

**Guardar el ID de respuesta** (ejemplo: ID=10)

#### 5.2 Desactivar producto TC-002

```bash
curl -X PATCH http://localhost:8081/api/v1/productos/TC-002/desactivar
```

**Esperado:**
```json
{
  "codigo": "TC-002",
  "estado": "INACTIVO"
}
```

#### 5.3 Esperar procesamiento asíncrono (10 segundos)

```bash
sleep 10
```

#### 5.4 Consultar solicitud

```bash
curl http://localhost:8082/api/v1/solicitudes/10
```

**Esperado:**
```json
{
  "id": 10,
  "estado": "RECHAZADA",
  "motivoRechazo": "producto desactivado"
}
```

✅ **PASS:** 
- Evento publicado por ms-productos a Kafka
- Evento consumido por ms-solicitudes
- Solicitudes pendientes rechazadas automáticamente
- Idempotencia: evento registrado en tabla EVENTOS_PROCESADOS

---

### Test 6: Frontend Angular

```bash
curl -I http://localhost:4200
```

**Esperado:**
```
HTTP/1.1 200 OK
Content-Type: text/html
```

Acceder en navegador: http://localhost:4200

✅ **PASS:** Frontend Angular desplegado y funcional

---

### Test 7: Kafka UI

Acceder en navegador: http://localhost:8080

**Verificar:**
- ✅ Cluster "local" visible
- ✅ Topic "producto.desactivado" existe
- ✅ Topic tiene mensajes (al menos 1)
- ✅ Consumer group "solicitudes-service-group" activo

✅ **PASS:** Kafka funcionando y monitoreado

---

### Test 8: Swagger UI

**MS Productos:** http://localhost:8081/swagger-ui.html  
**MS Solicitudes:** http://localhost:8082/swagger-ui.html

✅ **PASS:** Documentación OpenAPI accesible

---

## 📊 Resumen de Verificación

| Test | Componente | Estado |
|------|-----------|--------|
| 1 | Health checks | ✅ |
| 2 | Consulta producto (caché) | ✅ |
| 3 | Crear solicitud (REST) | ✅ |
| 4 | Validación monto mínimo | ✅ |
| 5 | Evento Kafka | ✅ |
| 6 | Frontend Angular | ✅ |
| 7 | Kafka UI | ✅ |
| 8 | Swagger UI | ✅ |

---

## 🔍 Verificación de Logs

### Ver logs de publicación Kafka

```bash
docker compose logs ms-productos | grep "Publicando evento"
docker compose logs ms-productos | grep "Evento publicado exitosamente"
```

### Ver logs de consumo Kafka

```bash
docker compose logs ms-solicitudes | grep "Evento recibido"
docker compose logs ms-solicitudes | grep "solicitudes pendientes rechazadas"
docker compose logs ms-solicitudes | grep "Evento.*procesado"
```

### Ver migraciones Flyway

```bash
docker compose logs ms-productos | grep "Flyway"
docker compose logs ms-solicitudes | grep "Flyway"
```

**Esperado:** 
- ms-productos: 2 migraciones ejecutadas
- ms-solicitudes: 2 migraciones ejecutadas

---

## ✅ Criterios de Éxito

El despliegue es exitoso si:

1. ✅ Todos los 7 servicios están UP
2. ✅ 4 servicios están healthy (oracle, kafka, ms-productos, ms-solicitudes)
3. ✅ Todos los 8 tests funcionales pasan
4. ✅ Comunicación REST entre microservicios funciona
5. ✅ Comunicación por eventos Kafka funciona
6. ✅ Frontend Angular es accesible
7. ✅ Swagger UI muestra la documentación

---

## 🐛 Troubleshooting

### Oracle no inicia

```bash
docker compose logs oracle-db --tail=50
docker compose restart oracle-db
```

### ms-solicitudes con error ORA-01045

```bash
# Re-aplicar privilegios
docker exec oracle-db bash -c "echo 'GRANT ALL PRIVILEGES TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
docker compose restart ms-solicitudes
```

### Kafka no publica eventos

```bash
# Verificar configuración
docker compose logs ms-productos | grep "Kafka"

# Verificar topic
docker compose exec kafka kafka-topics --list --bootstrap-server localhost:9092
```

### Frontend muestra nginx por defecto

```bash
# Reconstruir frontend
docker compose build frontend
docker compose up -d frontend
```

---

## 📝 Notas

- **Tiempo total de despliegue:** 10-15 minutos (primera vez)
- **Tiempo siguientes despliegues:** 2-3 minutos (caché Docker)
- **Recursos:** 8 GB RAM, 10 GB disco
- **Sistema verificado en:** Windows 11, Docker Desktop 4.x
- **Fecha:** 25 de diciembre de 2026

---

**Estado:** ✅ Despliegue desde cero verificado y funcional
