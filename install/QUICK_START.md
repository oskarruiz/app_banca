# Quick Start - Sistema Banca Digital

Guía rápida de 5 minutos para levantar el sistema completo.

---

## ✅ Pre-requisitos

- Docker Engine 24.0+
- Docker Compose 2.0+
- 8 GB RAM libre
- 6 GB espacio en disco

---

## 🚀 Instalación en 7 Pasos

### 1. Clonar y preparar

```bash
git clone https://github.com/oskarruiz/app_banca.git
cd app_banca
cp .env.example .env
```

### 2. Levantar todo

```bash
docker compose up -d --build
```

⏱️ **Primera vez:** 15-20 minutos (descarga y compilación)  
⏱️ **Siguientes veces:** 2-3 minutos

### 3. Esperar que Oracle esté healthy

```bash
# Verificar cada 10 segundos
docker compose ps oracle-db
```

Esperar hasta ver: `Up X seconds (healthy)`

⏱️ **Tiempo estimado:** 60-90 segundos

### 4. Otorgar privilegios a SOLICITUDES_USER ⭐ IMPORTANTE

```bash
docker exec oracle-db bash -c "echo 'GRANT CONNECT, RESOURCE, CREATE SESSION, UNLIMITED TABLESPACE, CREATE TABLE, CREATE SEQUENCE, CREATE VIEW TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
```

**Resultado esperado:**
```
Grant succeeded.
Grant succeeded.
...
```

### 5. Reiniciar ms-solicitudes

```bash
docker compose restart ms-solicitudes
```

⏱️ **Esperar:** 60 segundos para que arranque

### 6. Verificar que todo está UP

```bash
docker compose ps
```

**Resultado esperado:** 7 servicios UP (5 con status healthy)

```
NAME            STATUS
oracle-db       Up (healthy)
kafka           Up (healthy)
ms-productos    Up (healthy)
ms-solicitudes  Up (healthy)
zookeeper       Up
kafka-ui        Up
frontend        Up
```

### 7. Probar el sistema

```bash
# Health check de ms-productos
curl http://localhost:8081/actuator/health

# Health check de ms-solicitudes
curl http://localhost:8082/actuator/health

# Listar productos
curl http://localhost:8081/api/v1/productos

# Consultar solicitudes de un cliente
curl http://localhost:8082/api/v1/solicitudes/cliente/1032456789
```

---

## 🌐 URLs de Acceso

| Servicio | URL |
|----------|-----|
| **Frontend** | http://localhost:4200 |
| **API Productos** | http://localhost:8081/swagger-ui.html |
| **API Solicitudes** | http://localhost:8082/swagger-ui.html |
| **Kafka UI** | http://localhost:8080 |

---

## ⚠️ Troubleshooting Rápido

### ms-solicitudes no arranca o falla

```bash
# Ver logs
docker compose logs ms-solicitudes --tail=50

# Si aparece error ORA-01045, ejecutar:
docker exec oracle-db bash -c "echo 'GRANT CREATE SESSION TO SOLICITUDES_USER;' | sqlplus -s system/OraclePassword123@XEPDB1"
docker compose restart ms-solicitudes
```

### Puerto 1521 ocupado (Windows)

Si tienes Oracle instalado localmente:

```powershell
# PowerShell como Administrador
Stop-Service OracleServiceXE -Force
Stop-Service OracleOraDB21Home1TNSListener -Force
```

### Ver logs en tiempo real

```bash
# Todos los servicios
docker compose logs -f

# Un servicio específico
docker compose logs -f ms-solicitudes
```

### Reiniciar todo

```bash
# Detener
docker compose down

# Levantar de nuevo (sin reconstruir)
docker compose up -d

# Si hiciste cambios en código, reconstruir
docker compose up -d --build
```

### Limpiar todo y empezar de cero

```bash
# ⚠️ CUIDADO: Esto borra los datos de Oracle y Kafka
docker compose down -v
docker compose up -d --build
# Luego repetir pasos 3-7
```

---

## 📚 Documentación Completa

Para más detalles, consulta:

- **[README.md](../README.md)** - Visión general y arquitectura
- **[INSTALAR.md](INSTALAR.md)** - Guía completa paso a paso
- **[VERIFICACION_POST_INSTALACION.md](VERIFICACION_POST_INSTALACION.md)** - Checklist de 13 puntos
- **[ESCENARIOS_PRUEBA.md](ESCENARIOS_PRUEBA.md)** - Casos de uso con ejemplos curl

---

## ✅ Checklist Rápido

- [ ] Docker y Docker Compose instalados
- [ ] 8 GB RAM libre
- [ ] Puerto 1521 libre (no Oracle local corriendo)
- [ ] `.env` creado desde `.env.example`
- [ ] `docker compose up -d --build` ejecutado
- [ ] Oracle healthy (60-90 seg)
- [ ] Privilegios otorgados a SOLICITUDES_USER
- [ ] ms-solicitudes reiniciado
- [ ] 7 servicios UP
- [ ] APIs responden correctamente

---

## 🎯 Siguiente Paso

Una vez que todo esté UP:

1. Abrir **http://localhost:4200** (Frontend)
2. O abrir **http://localhost:8081/swagger-ui.html** (API Productos)
3. O importar **postman/app_banca.postman_collection.json** en Postman

---

**¿Problemas?** Consulta [SOLUCION_ORACLE_USUARIO.md](SOLUCION_ORACLE_USUARIO.md)

**Tiempo total:** 20-25 minutos primera vez, 5 minutos siguientes veces
