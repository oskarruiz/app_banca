# Documentación del Proyecto - Sistema de Productos Financieros

Este directorio contiene toda la documentación técnica del proyecto de gestión de productos financieros para el banco.

---

## 📚 Índice de Documentos

### 1. [solicitud.md](./solicitud.md)
**Descripción:** Documento original de la prueba técnica (convertido desde PDF)

**Contenido:**
- Contexto del proyecto
- Requisitos funcionales de los microservicios
- Requisitos técnicos obligatorios
- Puntos adicionales opcionales
- Criterios de entrega
- Lista de verificación

**Leer:** Primero, para entender el scope completo del proyecto

---

### 2. [ARQUITECTURA.md](./ARQUITECTURA.md)
**Descripción:** Documento técnico completo de arquitectura del sistema (67 KB, 21 secciones)

**Contenido:**
- Resumen ejecutivo y objetivos
- Arquitectura de microservicios con diagramas
- Arquitectura Hexagonal (Puertos y Adaptadores)
- Modelo de datos detallado con DDL
- Comunicación síncrona (REST) y asíncrona (Eventos/Kafka)
- Patrones de diseño aplicados
- Estrategia de seguridad (OAuth 2.0 + JWT)
- Observabilidad (logs, métricas, tracing)
- Estrategia de testing (unitarios, integración, E2E)
- Despliegue con Docker Compose y Kubernetes
- Configuración de depuración paso a paso
- Fases de implementación priorizadas
- Checklist de entrega completo
- Riesgos y mitigaciones
- Decisiones técnicas justificadas

**Leer:** Segundo, como referencia principal durante todo el desarrollo

---

### 3. [ANALISIS_AMBIENTE.md](./ANALISIS_AMBIENTE.md)
**Descripción:** Análisis del ambiente de desarrollo y requisitos técnicos (19 KB, 12 secciones)

**Contenido:**
- ✅ Herramientas instaladas y verificadas
  - Java 17.0.21 (Eclipse Temurin)
  - Maven 3.10.0
  - Docker 29.9.3 + Docker Compose 5.7.0
  - Git 2.53.0
  - Python 3.14.0
  - Node.js 24.11.0
- ⚠️ Componentes pendientes de instalar
  - IntelliJ IDEA Community (IDE recomendado)
  - Postman (testing API REST)
  - DBeaver (explorador de BD, opcional)
- Configuración del proyecto (variables de entorno, Maven, Git)
- Verificación de puertos disponibles
- Checklist completo de preparación (3 horas aprox.)
- Troubleshooting de problemas comunes
- Pasos para primera ejecución

**Leer:** Antes de iniciar el desarrollo, para configurar el ambiente

---

## 🎯 Orden de Lectura Recomendado

```
1. solicitud.md         → Entender QUÉ hay que construir (30 min)
2. ANALISIS_AMBIENTE.md → Preparar el ambiente de desarrollo (2-3 horas)
3. ARQUITECTURA.md      → Entender CÓMO construirlo (1-2 horas de lectura)
4. Comenzar desarrollo  → Seguir fases de implementación (8-10 horas)
```

---

## 🚀 Quick Start

### Si ya leíste la documentación:

```powershell
# 1. Crear archivo de variables de entorno
cp .env.example .env

# 2. Levantar infraestructura base
docker compose up -d postgres-productos postgres-solicitudes kafka zookeeper

# 3. Compilar proyectos (cuando estén creados)
cd ms-productos
mvn clean install

cd ../ms-solicitudes
mvn clean install

# 4. Levantar microservicios
cd ..
docker compose up --build ms-productos ms-solicitudes

# 5. Verificar
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```

### Acceso a servicios:

| Servicio | URL |
|----------|-----|
| MS Productos (API) | http://localhost:8081 |
| MS Solicitudes (API) | http://localhost:8082 |
| MS Productos (Swagger) | http://localhost:8081/swagger-ui.html |
| MS Solicitudes (Swagger) | http://localhost:8082/swagger-ui.html |
| PostgreSQL Productos | localhost:5432 (productos_db) |
| PostgreSQL Solicitudes | localhost:5433 (solicitudes_db) |
| Kafka | localhost:9092 |
| Kafka UI (opcional) | http://localhost:8080 |
| Redis (opcional) | localhost:6379 |

---

## 📊 Estado del Proyecto

**Fase actual:** Documentación completa ✅  
**Siguiente fase:** Configuración del ambiente de desarrollo  
**Después:** Fase 1 - Configuración base (proyectos Maven, Docker, BD)

**Progreso estimado:**
- [x] Análisis de requisitos
- [x] Diseño de arquitectura
- [x] Verificación de ambiente
- [ ] Configuración de proyectos base
- [ ] Desarrollo MS Productos
- [ ] Desarrollo MS Solicitudes
- [ ] Comunicación REST
- [ ] Comunicación por eventos
- [ ] Testing
- [ ] Features opcionales
- [ ] Documentación de entrega

---

## 📝 Notas Importantes

### Supuestos Tomados

1. **Kafka vs RabbitMQ:** Se eligió Kafka por su mejor throughput y persistencia de eventos
2. **Flyway vs Liquibase:** Se eligió Flyway por simplicidad y sintaxis SQL pura
3. **OpenFeign para comunicación REST:** Por su sintaxis declarativa y fácil integración con Resilience4j
4. **Caffeine primero, Redis después:** Caché local primero, distribuido si se escala

### Decisiones de Arquitectura

- **Arquitectura Hexagonal:** Para separar lógica de negocio de infraestructura
- **Database per Service:** Cada microservicio tiene su propia BD
- **Event-Driven:** Para desacoplamiento temporal entre servicios
- **Circuit Breaker:** Para resiliencia ante fallos de servicios externos

### Métricas de Calidad Objetivo

- **Cobertura de tests:** > 80%
- **Tiempo de respuesta API:** < 500ms (p95)
- **Disponibilidad:** > 99.5%
- **Sin vulnerabilidades críticas:** OWASP Dependency Check

---

## 🔗 Referencias Rápidas

### Documentación Externa

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Apache Kafka](https://kafka.apache.org/documentation/)
- [Resilience4j](https://resilience4j.readme.io/)
- [Testcontainers](https://testcontainers.com/)
- [Flyway](https://flywaydb.org/documentation/)

### Patrones y Best Practices

- [Microservices Patterns](https://microservices.io/patterns/)
- [Cloud Design Patterns](https://learn.microsoft.com/en-us/azure/architecture/patterns/)
- [REST API Design](https://restfulapi.net/)

---

## 📞 Soporte

Si tienes dudas durante el desarrollo:

1. **Revisar sección de Troubleshooting** en ANALISIS_AMBIENTE.md
2. **Consultar Checklist** correspondiente en ARQUITECTURA.md
3. **Stack Overflow:** Buscar error específico
4. **Contactar al equipo:** [correo o canal especificado por el banco]

---

## 📄 Versionado de Documentos

| Documento | Versión | Fecha | Cambios |
|-----------|---------|-------|---------|
| solicitud.md | 1.0 | Dic 2024 | Conversión desde PDF original |
| ARQUITECTURA.md | 1.0 | Dic 2024 | Versión inicial completa |
| ANALISIS_AMBIENTE.md | 1.0 | Dic 2024 | Verificación inicial de ambiente |
| README.md | 1.0 | Dic 2024 | Índice de documentación |

---

## ✅ Checklist Pre-Desarrollo

Antes de escribir la primera línea de código, asegúrate de:

- [ ] Haber leído los 3 documentos principales
- [ ] Entender claramente los requisitos obligatorios vs opcionales
- [ ] Tener el ambiente configurado (IDE, Postman, Docker)
- [ ] Poder levantar la infraestructura base (PostgreSQL + Kafka)
- [ ] Tener claridad sobre la arquitectura hexagonal
- [ ] Saber cómo debuggear paso a paso
- [ ] Conocer la estrategia de testing

**Una vez completado este checklist, estás listo para comenzar el desarrollo.**

---

**Última actualización:** Diciembre 2024  
**Responsable:** Equipo de Desarrollo  
**Próxima revisión:** Post-implementación
