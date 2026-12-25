# Índice de Documentación - Sistema Banca Digital

Guía completa de todos los archivos de documentación disponibles en el proyecto.

---

## 📋 Documentación Principal

### [README.md](README.md)
**Descripción completa del sistema**

Contenido:
- Descripción de la solución y decisiones técnicas
- Arquitectura del sistema con diagramas
- Requisitos previos
- Pasos de instalación
- Direcciones y puertos de servicios
- Ejemplos de uso de la API (curl)
- Puntos adicionales implementados
- Supuestos y mejoras futuras
- Diagramas de arquitectura, modelo de datos y secuencia

**Cuándo leer:** Primero, para entender el proyecto completo.

---

## 🚀 Guías de Instalación

### [install/INSTALAR.md](install/INSTALAR.md)
**Guía completa paso a paso**

Contenido:
- Requisitos previos detallados
- Advertencia para Windows (puerto 1521)
- 7 pasos de instalación con comandos exactos
- Gestión de contenedores (stop, start, restart, down)
- Solución de problemas frecuentes
- Datos semilla disponibles
- Arquitectura del sistema levantado

**Cuándo leer:** Antes de instalar por primera vez.

**Tiempo estimado:** 10 minutos de lectura, 15-25 minutos de instalación.

---

### [install/VERIFICACION_POST_INSTALACION.md](install/VERIFICACION_POST_INSTALACION.md)
**Checklist de verificación completo**

Contenido:
- 13 pasos de verificación con comandos específicos
- Verificación de contenedores
- Health checks de microservicios
- Verificación de base de datos
- Pruebas de APIs REST
- Verificación de Kafka
- Verificación de Swagger UI
- Verificación del frontend
- Flujo end-to-end completo
- Verificación de tests automáticos
- Prueba de resiliencia (circuit breaker)
- Revisión de logs
- Checklist final

**Cuándo leer:** Inmediatamente después de instalar, para confirmar que todo funciona.

**Tiempo estimado:** 20-30 minutos completar todas las verificaciones.

---

### [install/SOLUCION_ORACLE_USUARIO.md](install/SOLUCION_ORACLE_USUARIO.md)
**Solución al problema común de privilegios**

Contenido:
- Descripción del problema (ORA-01045)
- Causa raíz del error
- Solución rápida (comando único)
- Solución detallada (privilegio por privilegio)
- Cómo reiniciar el servicio
- Cómo verificar que funciona
- Cómo ver logs
- Prevención futura
- Consultas SQL para verificar privilegios
- Notas adicionales sobre scripts de Oracle

**Cuándo leer:** Si ms-solicitudes falla al arrancar con error de Oracle.

**Tiempo estimado:** 2-3 minutos para solucionar.

---

## 🧪 Guías de Prueba

### [install/ESCENARIOS_PRUEBA.md](install/ESCENARIOS_PRUEBA.md)
**Casos de prueba detallados con comandos**

Contenido:
- Escenarios de productos (crear, consultar, actualizar, listar)
- Escenarios de solicitudes (crear pendiente, rechazada, aprobar)
- Flujo completo de desactivación de producto
- Escenarios de resiliencia (circuit breaker)
- Validaciones de negocio
- Formato de respuestas esperadas

**Cuándo leer:** Para probar el sistema manualmente o preparar demos.

**Tiempo estimado:** 30-45 minutos ejecutar todos los escenarios.

---

### [postman/app_banca.postman_collection.json](postman/app_banca.postman_collection.json)
**Colección de Postman**

Contenido:
- 20+ requests organizados en carpetas
- Variables de entorno (app_banca.postman_environment.json)
- Tests automatizados en algunos endpoints
- Flujo de Kafka en 3 pasos

**Cuándo usar:** Para probar las APIs desde Postman en lugar de curl.

**Tiempo estimado:** 15-20 minutos importar y probar.

---

## 📊 Estado del Sistema

### [install/ESTADO_ACTUAL.md](install/ESTADO_ACTUAL.md)
**Resumen completo del estado del sistema desplegado**

Contenido:
- Resumen ejecutivo de todos los servicios
- Configuración implementada (BD, Kafka, microservicios)
- Funcionalidades verificadas
- Métricas de calidad (tests, cobertura)
- Escenarios de uso probados
- Archivos de documentación disponibles
- Problemas conocidos y soluciones
- Próximas mejoras opcionales
- Conclusión con destacados

**Cuándo leer:** Para conocer el estado actual y qué se ha implementado.

**Última actualización:** 25/12/2026 04:20 AM

---

### [DESPLIEGUE_COMPLETADO.md](DESPLIEGUE_COMPLETADO.md)
**Resumen del despliegue exitoso**

Contenido:
- Resumen del despliegue del 25/12/2026
- Problemas resueltos durante el despliegue
- Estado de todos los servicios
- Base de datos y migraciones
- Kafka configurado
- Endpoints disponibles
- Funcionalidades implementadas
- Diagrama del sistema completo

**Cuándo leer:** Para conocer los detalles del despliegue actual.

---

### [RELEASE_NOTES.md](RELEASE_NOTES.md)
**Notas de versión 1.0.0**

Contenido:
- Funcionalidades principales de cada componente
- Validaciones implementadas
- Características técnicas
- Métricas (tests, cobertura, endpoints)
- Arquitectura
- Tecnologías utilizadas
- Problemas conocidos
- Instrucciones de deployment
- Roadmap de versiones futuras

**Cuándo leer:** Para conocer qué incluye esta versión y qué viene después.

---

## 🏗️ Arquitectura y Diseño

### [doc/](doc/)
**Análisis y diseño previo**

Contenido:
- Análisis de requisitos original
- Decisiones de diseño exploratorias
- Diagramas preliminares

**Nota:** Algunas referencias a PostgreSQL en estos documentos son exploratorias.
La implementación final usa Oracle XE 21c como se documenta en el README.md.

**Cuándo leer:** Para entender el proceso de diseño y análisis previo.

---

## 🐳 Configuración de Infraestructura

### [docker-compose.yml](docker-compose.yml)
**Definición de servicios Docker**

Contenido:
- Configuración de 7 servicios
- Dependencias entre servicios
- Variables de entorno
- Puertos expuestos
- Healthchecks
- Volúmenes persistentes
- Red Docker

**Cuándo revisar:** Si necesitas modificar la configuración de algún servicio.

---

### [.env.example](.env.example)
**Plantilla de variables de entorno**

Contenido:
- Variables de Oracle (passwords, URLs)
- Variables de Kafka
- Puertos de servicios
- Configuración de logging
- Configuración de Resilience4j
- Configuración de caché

**Cuándo usar:** Copiar como `.env` antes de levantar el sistema.

---

### [scripts/oracle-init/01_create_solicitudes_user.sql](scripts/oracle-init/01_create_solicitudes_user.sql)
**Script de inicialización de Oracle**

Contenido:
- Creación del usuario SOLICITUDES_USER
- Grants de privilegios necesarios
- Notas sobre ejecución automática

**Cuándo revisar:** Si hay problemas con privilegios de Oracle.

---

## 💻 Código Fuente

### ms-productos/
**Microservicio de productos**

Estructura:
- `src/main/java/com/banco/productos/`
  - `domain/` - Modelos y lógica de negocio
  - `application/` - Casos de uso
  - `adapter/` - Adaptadores (REST, JPA, Kafka)
  - `config/` - Configuración Spring
- `src/main/resources/`
  - `application.yml` - Configuración principal
  - `application-docker.yml` - Configuración para Docker
  - `db/migration/` - Scripts Flyway
- `src/test/` - Tests unitarios
- `Dockerfile` - Multi-stage build
- `pom.xml` - Dependencias Maven

**Tests:** 41 tests en `src/test/java/`

---

### ms-solicitudes/
**Microservicio de solicitudes**

Estructura:
- `src/main/java/com/banco/solicitudes/`
  - `domain/` - Modelos y lógica de negocio
  - `application/` - Casos de uso
  - `adapter/` - Adaptadores (REST, JPA, Kafka, HTTP)
  - `config/` - Configuración Spring
- `src/main/resources/`
  - `application.yml` - Configuración principal
  - `application-docker.yml` - Configuración para Docker
  - `db/migration/` - Scripts Flyway
- `src/test/` - Tests unitarios
- `Dockerfile` - Multi-stage build
- `pom.xml` - Dependencias Maven

**Tests:** 23 tests en `src/test/java/`

---

### frontend/
**Aplicación Angular**

Estructura:
- `src/app/`
  - `components/` - Componentes Angular
  - `services/` - Servicios para APIs
  - `models/` - Interfaces TypeScript
- `src/environments/` - Configuración por ambiente
- `Dockerfile` - Build y nginx
- `package.json` - Dependencias npm

---

## 📖 Orden de Lectura Sugerido

### Para Instalación Inicial:
1. [README.md](README.md) - Visión general
2. [install/INSTALAR.md](install/INSTALAR.md) - Pasos de instalación
3. [install/VERIFICACION_POST_INSTALACION.md](install/VERIFICACION_POST_INSTALACION.md) - Verificar instalación
4. [install/SOLUCION_ORACLE_USUARIO.md](install/SOLUCION_ORACLE_USUARIO.md) - Si hay problemas con Oracle

### Para Pruebas y Demos:
1. [install/ESCENARIOS_PRUEBA.md](install/ESCENARIOS_PRUEBA.md) - Casos de prueba
2. Importar [postman/app_banca.postman_collection.json](postman/app_banca.postman_collection.json)
3. Abrir Swagger UI: http://localhost:8081/swagger-ui.html

### Para Revisión Técnica:
1. [README.md](README.md) - Arquitectura y decisiones
2. [RELEASE_NOTES.md](RELEASE_NOTES.md) - Funcionalidades implementadas
3. [install/ESTADO_ACTUAL.md](install/ESTADO_ACTUAL.md) - Estado completo
4. Revisar código en `ms-productos/` y `ms-solicitudes/`
5. Ejecutar tests: `mvn test`

### Para Troubleshooting:
1. [install/VERIFICACION_POST_INSTALACION.md](install/VERIFICACION_POST_INSTALACION.md) - Checklist
2. [install/SOLUCION_ORACLE_USUARIO.md](install/SOLUCION_ORACLE_USUARIO.md) - Problema más común
3. [install/INSTALAR.md](install/INSTALAR.md) - Sección "Solución de problemas"
4. Revisar logs: `docker compose logs <servicio>`

---

## 🔍 Búsqueda Rápida

### Necesito saber cómo...

**Instalar el sistema:**
→ [install/INSTALAR.md](install/INSTALAR.md)

**Verificar que funciona:**
→ [install/VERIFICACION_POST_INSTALACION.md](install/VERIFICACION_POST_INSTALACION.md)

**Solucionar error de Oracle:**
→ [install/SOLUCION_ORACLE_USUARIO.md](install/SOLUCION_ORACLE_USUARIO.md)

**Probar las APIs:**
→ [install/ESCENARIOS_PRUEBA.md](install/ESCENARIOS_PRUEBA.md)

**Entender la arquitectura:**
→ [README.md](README.md) - Secciones de arquitectura y diagramas

**Ver qué está implementado:**
→ [install/ESTADO_ACTUAL.md](install/ESTADO_ACTUAL.md)

**Conocer las tecnologías:**
→ [RELEASE_NOTES.md](RELEASE_NOTES.md) - Sección de tecnologías

**Ejecutar los tests:**
→ [README.md](README.md) - Sección "Cómo correr las pruebas automáticas"

**Usar Postman:**
→ Importar [postman/app_banca.postman_collection.json](postman/app_banca.postman_collection.json)

**Cambiar configuración:**
→ [.env.example](.env.example) y [docker-compose.yml](docker-compose.yml)

---

## 📞 Soporte

Si después de revisar toda la documentación aún tienes dudas:

1. Revisar logs: `docker compose logs <servicio>`
2. Verificar estado: `docker compose ps`
3. Consultar health: `curl http://localhost:8081/actuator/health`
4. Buscar en esta documentación usando índice

---

## 📊 Estadísticas de Documentación

- **Archivos de documentación:** 10
- **Guías de instalación/configuración:** 4
- **Guías de prueba:** 2
- **Documentos de estado:** 3
- **Colecciones Postman:** 1
- **Scripts SQL:** 2
- **Total de páginas:** ~50 páginas (aproximado)

---

**Última actualización del índice:** 25 de diciembre de 2026  
**Versión del sistema:** 1.0.0
