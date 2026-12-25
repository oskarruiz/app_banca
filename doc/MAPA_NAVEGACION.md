# 🗺️ Mapa de Navegación - Documentación del Proyecto

## Guía Visual para Encontrar Información Rápidamente

---

## 📍 ¿Dónde Estoy?

Estás en: `c:\proyectos\app_banca\doc\MAPA_NAVEGACION.md`

Este documento te ayuda a navegar toda la documentación del proyecto.

---

## 🎯 Navegación por Objetivo

### 1️⃣ Quiero Empezar RÁPIDO (15 min)

```
📄 INICIO_RAPIDO.md (raíz)
   ↓
   ├─→ Qué hay en el proyecto
   ├─→ Qué está listo
   ├─→ Qué falta instalar
   └─→ Primeros pasos
```

**Ruta:** `../INICIO_RAPIDO.md`

---

### 2️⃣ Quiero Entender QUÉ Construir (30 min)

```
📄 doc/solicitud.md
   ↓
   ├─→ Contexto del proyecto
   ├─→ Requisitos funcionales
   │   ├─ MS Productos
   │   └─ MS Solicitudes
   ├─→ Reglas de negocio
   ├─→ Requisitos técnicos obligatorios
   ├─→ Puntos adicionales (opcionales)
   └─→ Criterios de entrega
```

**Ruta:** `./solicitud.md`

---

### 3️⃣ Quiero Entender CÓMO Construirlo (1-2 horas)

```
📄 doc/ARQUITECTURA.md (67 KB, 21 secciones)
   ↓
   ├─→ Sección 1-3: Resumen y Objetivos
   ├─→ Sección 4: Arquitectura Hexagonal
   │      ├─ Vista de contexto
   │      ├─ Vista de contenedores
   │      └─ Capas (Dominio, Aplicación, Adaptadores)
   ├─→ Sección 5: Modelo de Datos
   │      ├─ BD Productos (DDL)
   │      └─ BD Solicitudes (DDL)
   ├─→ Sección 6: Comunicación
   │      ├─ REST (síncrona)
   │      └─ Kafka (asíncrona)
   ├─→ Sección 7: Patrones de Diseño
   ├─→ Sección 8-9: Seguridad y Observabilidad
   ├─→ Sección 10: Despliegue (Docker Compose)
   ├─→ Sección 11: Testing
   │      ├─ Estrategia (pirámide)
   │      ├─ Tests unitarios
   │      ├─ Tests de integración
   │      └─ Cobertura
   ├─→ Sección 13: Configuración de Debugging
   │      ├─ Debug local (IntelliJ, VS Code)
   │      └─ Debug remoto (Docker)
   ├─→ Sección 14: Requisitos Técnicos
   ├─→ Sección 15: Estrategia de Implementación
   │      └─ Fases 1-6 (8-10 horas)
   └─→ Apéndice A: Checklist de Entrega
```

**Ruta:** `./ARQUITECTURA.md`

**Secciones clave por tarea:**
- **Implementar dominio:** Sección 4.2
- **Crear APIs REST:** Secciones 3.3 y 4.2
- **Configurar BD:** Sección 5
- **Implementar eventos:** Sección 6.2
- **Agregar tests:** Sección 11
- **Configurar debug:** Sección 13
- **Priorizar features:** Sección 15.2

---

### 4️⃣ Quiero Configurar Mi Ambiente (1-2 horas)

```
📄 doc/ANALISIS_AMBIENTE.md (19 KB, 12 secciones)
   ↓
   ├─→ Sección 2: Herramientas Instaladas ✅
   │      ├─ Java 17.0.21 ✅
   │      ├─ Maven 3.10.0 ✅
   │      ├─ Docker 29.9.3 ✅
   │      └─ Git 2.53.0 ✅
   ├─→ Sección 3: Por Instalar ⚠️
   │      ├─ IntelliJ IDEA (20 min)
   │      ├─ Postman (5 min)
   │      └─ DBeaver (10 min, opcional)
   ├─→ Sección 4: Componentes Docker
   ├─→ Sección 5: Configuración del Proyecto
   │      ├─ Variables de entorno (.env)
   │      ├─ Maven (settings.xml)
   │      └─ Git config
   ├─→ Sección 6: Verificación de Puertos
   ├─→ Sección 7: Checklist de Preparación
   │      ├─ Instalación (1-2h)
   │      ├─ Configuración (30min)
   │      └─ Primera ejecución (30min)
   └─→ Sección 8: Problemas Comunes y Soluciones
          ├─ Docker
          ├─ Maven
          ├─ Java
          ├─ Kafka
          └─ PostgreSQL
```

**Ruta:** `./ANALISIS_AMBIENTE.md`

---

### 5️⃣ Quiero Ver la Estructura del Código (15 min)

```
📄 doc/ESTRUCTURA_PROYECTO.md (19 KB)
   ↓
   ├─→ Estructura actual (documentación)
   ├─→ Estructura futura (post-implementación)
   │      ├─ ms-productos/
   │      │   └─ Arquitectura hexagonal completa
   │      └─ ms-solicitudes/
   │          └─ Arquitectura hexagonal completa
   ├─→ Métricas del proyecto
   ├─→ Próximos pasos
   └─→ Checklist de estado
```

**Ruta:** `./ESTRUCTURA_PROYECTO.md`

---

### 6️⃣ Quiero Una Vista General (10 min)

```
📄 doc/RESUMEN_EJECUTIVO.md (18 KB)
   ↓
   ├─→ Estado del proyecto
   ├─→ Documentación generada
   ├─→ Arquitectura del sistema
   ├─→ Tecnologías seleccionadas
   ├─→ Requisitos del negocio
   ├─→ Ambiente de desarrollo
   ├─→ Plan de implementación (6 fases)
   ├─→ Modelo de datos
   ├─→ Estrategia de testing
   ├─→ Riesgos y mitigaciones
   ├─→ Decisiones técnicas
   ├─→ Criterios de éxito
   ├─→ Próximos pasos inmediatos
   └─→ Métricas del proyecto
```

**Ruta:** `./RESUMEN_EJECUTIVO.md`

---

### 7️⃣ Quiero Ver el Índice Completo

```
📄 doc/README.md (7 KB)
   ↓
   ├─→ Índice de todos los documentos
   ├─→ Orden de lectura recomendado
   ├─→ Quick start
   ├─→ Acceso a servicios
   └─→ Checklist pre-desarrollo
```

**Ruta:** `./README.md`

---

## 🎓 Rutas de Aprendizaje

### 🟢 Ruta Principiante (Si no conoces microservicios)

```
1. INICIO_RAPIDO.md              (15 min)   ← Entender qué hay
2. RESUMEN_EJECUTIVO.md          (10 min)   ← Vista general
3. solicitud.md                  (30 min)   ← Requisitos
4. ARQUITECTURA.md - Sección 3-4 (45 min)   ← Conceptos básicos
5. ANALISIS_AMBIENTE.md          (1 hora)   ← Configurar ambiente
6. ESTRUCTURA_PROYECTO.md        (15 min)   ← Ver organización
7. ARQUITECTURA.md - Completo    (1 hora)   ← Profundizar

TOTAL: ~4 horas de lectura
```

### 🟡 Ruta Intermedia (Si conoces Spring Boot)

```
1. INICIO_RAPIDO.md              (10 min)   ← Qué hay
2. solicitud.md                  (20 min)   ← Requisitos
3. ARQUITECTURA.md - Sección 5-6 (30 min)   ← Modelo y comunicación
4. ARQUITECTURA.md - Sección 11  (20 min)   ← Testing
5. ARQUITECTURA.md - Sección 15  (15 min)   ← Fases de implementación
6. ANALISIS_AMBIENTE.md - Sec 7  (30 min)   ← Checklist

TOTAL: ~2 horas de lectura
```

### 🔴 Ruta Experta (Si tienes experiencia en microservicios)

```
1. solicitud.md                  (15 min)   ← Requisitos
2. RESUMEN_EJECUTIVO.md          (10 min)   ← Vista general
3. ARQUITECTURA.md - Sec 4-7     (30 min)   ← Diseño técnico
4. ARQUITECTURA.md - Sec 15      (10 min)   ← Implementación

TOTAL: ~1 hora de lectura
Luego: Ir directo a codificar
```

---

## 🔍 Búsqueda Rápida por Tema

### Docker y Despliegue
- **Docker Compose:** ARQUITECTURA.md - Sección 10.1
- **Dockerfile:** ARQUITECTURA.md - Sección 10.2
- **Troubleshooting Docker:** ANALISIS_AMBIENTE.md - Sección 8.1
- **Puertos:** ANALISIS_AMBIENTE.md - Sección 6

### Base de Datos
- **Modelo de datos:** ARQUITECTURA.md - Sección 5
- **Scripts DDL:** ARQUITECTURA.md - Secciones 5.1 y 5.2
- **Flyway:** ARQUITECTURA.md - Sección 10 y 14.2
- **Conexión a BD:** ANALISIS_AMBIENTE.md - Sección 4

### Comunicación
- **REST:** ARQUITECTURA.md - Sección 6.1
- **Kafka:** ARQUITECTURA.md - Sección 6.2
- **Resiliencia:** ARQUITECTURA.md - Secciones 6.1 y 7.3
- **Eventos:** ARQUITECTURA.md - Sección 6.2

### Testing
- **Estrategia:** ARQUITECTURA.md - Sección 11
- **Tests unitarios:** ARQUITECTURA.md - Sección 11.2
- **Tests de integración:** ARQUITECTURA.md - Sección 11.3
- **Testcontainers:** ARQUITECTURA.md - Sección 11.3
- **Cobertura (JaCoCo):** ARQUITECTURA.md - Sección 11.4

### Debugging
- **Debug local:** ARQUITECTURA.md - Sección 13.1
- **Debug remoto:** ARQUITECTURA.md - Sección 13.2
- **Logging:** ARQUITECTURA.md - Sección 13.3

### Configuración
- **Variables de entorno:** ANALISIS_AMBIENTE.md - Sección 5.1
- **Maven:** ANALISIS_AMBIENTE.md - Sección 5.2
- **Git:** ANALISIS_AMBIENTE.md - Sección 5.3
- **Spring profiles:** ARQUITECTURA.md - Sección 10.1

### Arquitectura
- **Hexagonal:** ARQUITECTURA.md - Sección 4
- **Patrones de diseño:** ARQUITECTURA.md - Sección 7
- **Decisiones técnicas:** ARQUITECTURA.md - Sección 17
- **Microservicios:** ARQUITECTURA.md - Sección 3

### Implementación
- **Fases del proyecto:** ARQUITECTURA.md - Sección 15.1
- **Priorización:** ARQUITECTURA.md - Sección 15.2
- **Checklist:** ARQUITECTURA.md - Apéndice A
- **Dependencias Maven:** ARQUITECTURA.md - Sección 14.2

---

## 📚 Tabla de Contenido Completa

### Documentos en Raíz

| Documento | Tamaño | Propósito | Tiempo Lectura |
|-----------|--------|-----------|----------------|
| **README.md** | 14 KB | Punto de entrada | 10 min |
| **INICIO_RAPIDO.md** | 12 KB | Guía de inicio rápido | 15 min |

### Documentos en /doc

| Documento | Tamaño | Propósito | Tiempo Lectura |
|-----------|--------|-----------|----------------|
| **README.md** | 7 KB | Índice de documentación | 5 min |
| **solicitud.md** | 9 KB | Requisitos originales | 30 min |
| **ARQUITECTURA.md** | 66 KB | Diseño técnico (21 secciones) | 1-2 horas |
| **ANALISIS_AMBIENTE.md** | 19 KB | Configuración ambiente | 30 min |
| **ESTRUCTURA_PROYECTO.md** | 19 KB | Visualización estructura | 15 min |
| **RESUMEN_EJECUTIVO.md** | 19 KB | Vista de alto nivel | 10 min |
| **MAPA_NAVEGACION.md** | Este doc | Guía de navegación | 10 min |

**Total:** 7 documentos, ~153 KB, ~130 páginas

---

## 🗂️ Índice de ARQUITECTURA.md (67 KB)

Navegación rápida del documento más grande:

```
1.  Información del Proyecto
2.  Resumen Ejecutivo
3.  Arquitectura del Sistema
    3.1 Estilo Arquitectónico
    3.2 Vista de Contexto
    3.3 Vista de Contenedores
4.  Arquitectura Hexagonal
    4.1 Capas
    4.2 Estructura de Paquetes
5.  Modelo de Datos
    5.1 BD MS Productos
    5.2 BD MS Solicitudes
    5.3 Diagramas
6.  Comunicación entre Microservicios
    6.1 Síncrona (REST)
    6.2 Asíncrona (Kafka)
    6.3 Idempotencia
7.  Patrones de Diseño
    7.1 Arquitectónicos
    7.2 GoF
    7.3 Resiliencia
8.  Seguridad
9.  Observabilidad
10. Despliegue y DevOps
11. Testing ⭐
12. Documentación de API
13. Configuración de Depuración ⭐
14. Requisitos Técnicos ⭐
15. Estrategia de Implementación ⭐
16. Riesgos y Mitigaciones
17. Decisiones Técnicas Clave
18. Mejoras Futuras
19. Glosario
20. Referencias
21. Contacto y Soporte

Apéndice A: Checklist de Entrega ⭐
```

⭐ = Secciones más consultadas

---

## 🎯 Flujos de Trabajo Comunes

### Flujo 1: "Voy a Comenzar a Desarrollar Hoy"

```
1. INICIO_RAPIDO.md                 ← 15 min
2. solicitud.md                     ← 30 min
3. ANALISIS_AMBIENTE.md - Sec 7     ← 30 min (checklist)
4. Instalar herramientas            ← 35 min
5. ARQUITECTURA.md - Sec 15         ← 15 min (fases)
6. Comenzar Fase 1                  ← Codificar

TOTAL: 2 horas de preparación + desarrollo
```

### Flujo 2: "Estoy Implementando un Microservicio"

```
Mientras codifico, consultar:

1. ARQUITECTURA.md - Sec 4.2        ← Estructura de paquetes
2. ARQUITECTURA.md - Sec 5          ← Modelo de datos
3. ARQUITECTURA.md - Sec 11         ← Tests
4. ARQUITECTURA.md - Sec 13         ← Debug
5. ANALISIS_AMBIENTE.md - Sec 8     ← Troubleshooting

Referencia constante: arquitectura hexagonal
```

### Flujo 3: "Tengo un Error"

```
1. ANALISIS_AMBIENTE.md - Sec 8     ← Problemas comunes
2. Buscar en Stack Overflow
3. Revisar logs: docker compose logs
4. Consultar documentación específica según error
```

### Flujo 4: "Voy a Entregar el Proyecto"

```
1. ARQUITECTURA.md - Apéndice A     ← Checklist completo
2. Verificar cada item
3. Crear diagramas
4. Escribir README de entrega
5. Preparar colección Postman
6. Verificar `docker compose up`
```

---

## 🔗 Enlaces Rápidos Externos

### Documentación Oficial
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Apache Kafka](https://kafka.apache.org/documentation/)
- [Docker Compose](https://docs.docker.com/compose/)
- [Flyway](https://flywaydb.org/documentation/)
- [Resilience4j](https://resilience4j.readme.io/)
- [Testcontainers](https://testcontainers.com/)

### Tutoriales Recomendados
- [Baeldung - Spring Boot](https://www.baeldung.com/spring-boot)
- [Baeldung - Kafka](https://www.baeldung.com/spring-kafka)
- [Microservices Patterns](https://microservices.io/patterns/)

---

## 📌 Bookmarks Recomendados

Si estás en el navegador o IDE, marca estas páginas:

**Inicio:**
- `app_banca/INICIO_RAPIDO.md`
- `app_banca/doc/README.md`

**Consulta frecuente:**
- `app_banca/doc/ARQUITECTURA.md` (Secciones 4, 5, 11, 13, 15)
- `app_banca/doc/ANALISIS_AMBIENTE.md` (Secciones 7, 8)

**Referencia rápida:**
- `app_banca/doc/MAPA_NAVEGACION.md` (este archivo)
- `app_banca/doc/RESUMEN_EJECUTIVO.md`

---

## 🧭 Navegación por Estado del Proyecto

### Estado Actual: Documentación Completa ✅

**Tienes acceso a:**
- ✅ Todos los documentos de diseño
- ✅ Guías de configuración
- ✅ Checklists completos
- ✅ Estrategias de implementación

**Próximo estado: Ambiente Configurado**

**Cuando llegues ahí, consulta:**
- ARQUITECTURA.md - Sección 15 (Fases de implementación)
- ANALISIS_AMBIENTE.md - Sección 7.3 (Primera ejecución)

**Luego: Desarrollo en Curso**

**Cuando estés ahí, consulta:**
- ARQUITECTURA.md - Sección 4 (Hexagonal)
- ARQUITECTURA.md - Sección 11 (Testing)
- ESTRUCTURA_PROYECTO.md (Estructura de código)

**Finalmente: Pre-Entrega**

**Cuando llegues ahí, consulta:**
- ARQUITECTURA.md - Apéndice A (Checklist)
- solicitud.md - Sección 3 (README de entrega)

---

## 💡 Consejos de Navegación

### Lectura en Pantalla
- Usa el outline/índice del editor (VS Code, IntelliJ)
- Busca con Ctrl+F para encontrar términos específicos
- Los emojis ayudan a identificar secciones rápidamente

### Lectura Impresa
- Imprime solo las secciones que necesites
- ARQUITECTURA.md es muy largo (55 páginas)
- Recomendado imprimir: solicitud.md + RESUMEN_EJECUTIVO.md

### En el IDE
- Abre documentos en split view
- Ten ARQUITECTURA.md abierto mientras codificas
- Usa bookmarks para secciones frecuentes

---

## ✅ Checklist de Navegación

Antes de comenzar a codificar, verifica que has leído:

- [ ] INICIO_RAPIDO.md (entender el proyecto)
- [ ] solicitud.md (requisitos completos)
- [ ] RESUMEN_EJECUTIVO.md (vista general)
- [ ] ARQUITECTURA.md - Sección 4 (arquitectura hexagonal)
- [ ] ARQUITECTURA.md - Sección 5 (modelo de datos)
- [ ] ARQUITECTURA.md - Sección 15 (implementación)
- [ ] ANALISIS_AMBIENTE.md - Sección 7 (checklist ambiente)

**Si marcaste todo:** ¡Listo para codificar! 🚀

---

## 🆘 Si Te Pierdes

**¿No encuentras algo?**

1. **Vuelve a este archivo** (MAPA_NAVEGACION.md)
2. **Busca en "Búsqueda Rápida por Tema"** (sección anterior)
3. **Consulta doc/README.md** (índice general)

**¿Demasiada información?**

→ Ve a **INICIO_RAPIDO.md** para un overview de 15 minutos

**¿Necesitas profundizar?**

→ Ve a **ARQUITECTURA.md** para diseño completo

---

**Fin del Mapa de Navegación**

**Próximos pasos:**
1. Si es tu primera vez: [INICIO_RAPIDO.md](../INICIO_RAPIDO.md)
2. Si quieres contexto: [RESUMEN_EJECUTIVO.md](./RESUMEN_EJECUTIVO.md)
3. Si vas a implementar: [ARQUITECTURA.md](./ARQUITECTURA.md)

---

**Versión:** 1.0  
**Creado:** 24 de Diciembre de 2024  
**Propósito:** Facilitar la navegación de la documentación  
**Actualización:** Según evolucione el proyecto
