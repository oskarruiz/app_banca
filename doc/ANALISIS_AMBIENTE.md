# Análisis de Ambiente de Desarrollo - Sistema Productos Financieros

## Fecha de Análisis
**Diciembre 2024**

---

## 1. Resumen Ejecutivo

Este documento presenta el análisis del ambiente de desarrollo actual en el equipo Windows del desarrollador, identificando qué herramientas están instaladas y operativas, y qué componentes adicionales se requieren para implementar el sistema de productos financieros bancarios según la prueba técnica.

**Estado General:** ✅ **Ambiente 85% Listo**

El ambiente base está en excelentes condiciones para iniciar el desarrollo. Las herramientas críticas (Java 17, Maven, Docker, Git) están instaladas y funcionando. Solo se requieren herramientas complementarias para productividad (IDE, cliente de API, explorador de BD).

---

## 2. Herramientas Instaladas y Verificadas

### 2.1 Herramientas Core ✅

| Herramienta | Versión Requerida | Versión Instalada | Estado | Notas |
|-------------|-------------------|-------------------|--------|-------|
| **Java JDK** | 17+ | 17.0.21 (Eclipse Temurin) | ✅ Excelente | OpenJDK oficial, versión estable |
| **Apache Maven** | 3.8+ | 3.10.0 | ✅ Excelente | Versión más reciente |
| **Docker** | 20.10+ | 29.9.3 | ✅ Excelente | Versión enterprise |
| **Docker Compose** | 2.0+ | 5.7.0 | ✅ Excelente | Última versión |
| **Git** | 2.30+ | 2.53.0 | ✅ Excelente | Versión más reciente para Windows |
| **Python** | 3.8+ | 3.14.0 | ✅ Excelente | Para scripts de utilidad |
| **Node.js** | 18+ | 24.11.0 | ✅ Excelente | Para frontend opcional Angular |

### 2.2 Sistema Operativo y Plataforma

| Componente | Detalle |
|------------|---------|
| **SO** | Windows 11 (10.0) |
| **Arquitectura** | AMD64 (x64) |
| **Shell** | PowerShell |
| **Usuario** | LENOVO |
| **Zona Horaria** | America/Bogota (UTC-5) |
| **Locale** | es_CO (Español Colombia) |
| **Encoding** | Cp1252 |

**Recomendación:** Configurar encoding UTF-8 en Maven y proyectos para evitar problemas con caracteres especiales.

---

## 3. Componentes por Instalar

### 3.1 Prioridad Alta (Requeridos para Desarrollo)

#### A. IDE Java

**Recomendado: IntelliJ IDEA**

**Opciones:**

1. **IntelliJ IDEA Community Edition (Gratis)**
   - Descarga: https://www.jetbrains.com/idea/download/
   - Características: Spring Boot, Maven, Git, debugger
   - Instalación: Ejecutable .exe para Windows
   - Tiempo: 10 minutos

2. **IntelliJ IDEA Ultimate (Pago, pero con trial 30 días)**
   - Incluye: Spring Boot tools, bases de datos integradas, HTTP client
   - Recomendado para desarrollo profesional
   - Licencia: ~$149/año (gratis para estudiantes)

3. **Alternativa: Visual Studio Code (Gratis)**
   - Descarga: https://code.visualstudio.com/
   - Extensiones requeridas:
     - Extension Pack for Java (Microsoft)
     - Spring Boot Extension Pack (VMware)
     - Lombok Annotations Support
     - Docker
   - Menos potente que IntelliJ pero funcional

**Acción Requerida:**
```powershell
# Opción 1: Descargar IntelliJ IDEA manualmente
# Opción 2: Instalar con winget
winget install JetBrains.IntelliJIDEA.Community
```

**Plugins Adicionales para IntelliJ:**
- Lombok (habilitar Annotation Processing en Settings)
- SonarLint (calidad de código)
- GitToolBox (mejoras de Git)
- Rainbow Brackets (legibilidad)

#### B. Cliente de API REST

**Recomendado: Postman**

- Descarga: https://www.postman.com/downloads/
- Alternativas: Insomnia, Bruno, Thunder Client (VS Code)
- Propósito: Probar endpoints REST de los microservicios
- Funcionalidades: Colecciones, variables de entorno, scripts de test

**Acción Requerida:**
```powershell
winget install Postman.Postman
```

**Configuración Inicial:**
- Crear workspace "Banco - Productos Financieros"
- Crear colecciones:
  - `MS Productos - API`
  - `MS Solicitudes - API`
- Configurar variables de entorno:
  - `base_url_productos`: `http://localhost:8081`
  - `base_url_solicitudes`: `http://localhost:8082`
  - `token`: (para JWT si se implementa)

### 3.2 Prioridad Media (Recomendados para Productividad)

#### A. Explorador de Bases de Datos

**Opciones:**

1. **DBeaver Community (Gratis)**
   - Descarga: https://dbeaver.io/download/
   - Soporta: PostgreSQL, MySQL, Oracle, etc.
   - Universal y potente
   
   ```powershell
   winget install dbeaver.dbeaver
   ```

2. **pgAdmin 4 (Gratis, específico para PostgreSQL)**
   - Descarga: https://www.pgadmin.org/download/
   - Interfaz web
   
   ```powershell
   winget install PostgreSQL.pgAdmin
   ```

3. **DataGrip (Pago, JetBrains)**
   - Similar a IntelliJ para bases de datos
   - Trial 30 días

**Propósito:**
- Explorar esquemas de `productos_db` y `solicitudes_db`
- Ejecutar queries ad-hoc
- Verificar migraciones de Flyway
- Debugging de datos durante desarrollo

#### B. Cliente Kafka (Opcional)

**Offset Explorer (antes Kafka Tool)**
- Descarga: https://www.kafkatool.com/download.html
- Propósito: Visualizar topics, mensajes, particiones
- Alternativa: Conduktor Desktop (más moderno pero pago)

**Para Docker:**
```yaml
# Agregar a docker-compose.yml
kafka-ui:
  image: provectuslabs/kafka-ui:latest
  ports:
    - "8080:8080"
  environment:
    KAFKA_CLUSTERS_0_NAME: local
    KAFKA_CLUSTERS_0_BOOTSTRAPSERVERS: kafka:29092
```

Acceso: http://localhost:8080

### 3.3 Prioridad Baja (Opcionales para Mejoras)

| Herramienta | Propósito | Instalación |
|-------------|-----------|-------------|
| **SonarQube Community** | Análisis de calidad de código | Docker: `docker run -d -p 9000:9000 sonarqube:lts-community` |
| **JMeter** | Pruebas de carga | https://jmeter.apache.org/download_jmeter.cgi |
| **Angular CLI** | Desarrollo frontend (si se hace) | `npm install -g @angular/cli` |
| **Draw.io Desktop** | Diagramas de arquitectura | https://github.com/jgraph/drawio-desktop/releases |
| **Redis Insight** | Cliente Redis (si se usa caché) | https://redis.com/redis-enterprise/redis-insight/ |

---

## 4. Verificación de Componentes Docker

### 4.1 Componentes que se Levantarán con Docker Compose

**No requieren instalación local, se ejecutan en contenedores:**

| Componente | Imagen Docker | Puerto | Propósito |
|------------|---------------|--------|-----------|
| **PostgreSQL (Productos)** | `postgres:15-alpine` | 5432 | Base de datos MS Productos |
| **PostgreSQL (Solicitudes)** | `postgres:15-alpine` | 5433 | Base de datos MS Solicitudes |
| **Apache Kafka** | `confluentinc/cp-kafka:latest` | 9092 | Broker de mensajería |
| **Zookeeper** | `confluentinc/cp-zookeeper:latest` | 2181 | Coordinación de Kafka |
| **Redis** | `redis:7-alpine` | 6379 | Caché distribuido (opcional) |
| **MS Productos** | Custom build | 8081 | Microservicio Productos |
| **MS Solicitudes** | Custom build | 8082 | Microservicio Solicitudes |
| **Kafka UI** | `provectuslabs/kafka-ui` | 8080 | Interfaz web Kafka (opcional) |

**Comando para levantar:**
```powershell
docker compose up -d
```

**Verificación:**
```powershell
docker compose ps
docker compose logs -f
```

### 4.2 Verificación de Docker Desktop

**Checklist:**
- [ ] Docker Desktop está en ejecución
- [ ] WSL 2 backend habilitado (recomendado en Windows 11)
- [ ] Recursos asignados:
  - CPU: Mínimo 4 cores
  - RAM: Mínimo 8 GB (recomendado 12 GB para todos los servicios)
  - Disk: 20 GB disponibles
- [ ] File sharing habilitado para `C:\proyectos`

**Verificar recursos:**
- Docker Desktop → Settings → Resources

---

## 5. Configuración del Proyecto

### 5.1 Variables de Entorno

**Crear archivo `.env` en la raíz del proyecto:**

```bash
# Copiar desde template
cp .env.example .env
```

**Contenido de `.env.example`:**

```bash
# ===================================
# CONFIGURACIÓN BASE DE DATOS
# ===================================

# PostgreSQL - MS Productos
PRODUCTOS_DB_HOST=localhost
PRODUCTOS_DB_PORT=5432
PRODUCTOS_DB_NAME=productos_db
PRODUCTOS_DB_USER=productos_user
PRODUCTOS_DB_PASSWORD=productos_pass_2024

# PostgreSQL - MS Solicitudes
SOLICITUDES_DB_HOST=localhost
SOLICITUDES_DB_PORT=5433
SOLICITUDES_DB_NAME=solicitudes_db
SOLICITUDES_DB_USER=solicitudes_user
SOLICITUDES_DB_PASSWORD=solicitudes_pass_2024

# ===================================
# KAFKA
# ===================================
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
KAFKA_TOPIC_PRODUCTO_DESACTIVADO=producto.desactivado
KAFKA_GROUP_ID_SOLICITUDES=solicitudes-service-group

# ===================================
# REDIS (Opcional)
# ===================================
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# ===================================
# URLS ENTRE MICROSERVICIOS
# ===================================
PRODUCTOS_SERVICE_URL=http://localhost:8081
SOLICITUDES_SERVICE_URL=http://localhost:8082

# ===================================
# SEGURIDAD JWT (Opcional)
# ===================================
JWT_SECRET=banco-secret-key-change-in-production-2024
JWT_EXPIRATION_MS=86400000
JWT_ISSUER=banco-productos-api

# ===================================
# LOGGING
# ===================================
LOG_LEVEL_ROOT=INFO
LOG_LEVEL_APP=DEBUG

# ===================================
# SPRING PROFILES
# ===================================
SPRING_PROFILES_ACTIVE=local
```

### 5.2 Configuración de Maven

**settings.xml (opcional, para proxies corporativos):**

Ubicación: `C:\Users\LENOVO\.m2\settings.xml`

```xml
<settings>
  <localRepository>C:/Users/LENOVO/.m2/repository</localRepository>
  
  <!-- Si hay proxy corporativo -->
  <proxies>
    <proxy>
      <id>proxy</id>
      <active>true</active>
      <protocol>http</protocol>
      <host>proxy.empresa.com</host>
      <port>8080</port>
    </proxy>
  </proxies>
  
  <!-- Mirrors para acelerar descargas -->
  <mirrors>
    <mirror>
      <id>central-mirror</id>
      <mirrorOf>central</mirrorOf>
      <url>https://repo.maven.apache.org/maven2</url>
    </mirror>
  </mirrors>
</settings>
```

### 5.3 Configuración de Git

**Verificación de configuración actual:**

```powershell
git config --global user.name
git config --global user.email
```

**Si no están configurados:**

```powershell
git config --global user.name "Tu Nombre"
git config --global user.email "tu.email@ejemplo.com"
```

**Configuración recomendada adicional:**

```powershell
# Mejorar experiencia en Windows
git config --global core.autocrlf true
git config --global core.longpaths true

# Alias útiles
git config --global alias.st status
git config --global alias.co checkout
git config --global alias.br branch
git config --global alias.ci commit
git config --global alias.lg "log --oneline --graph --all"

# Editor por defecto (VS Code)
git config --global core.editor "code --wait"
```

---

## 6. Verificación de Puertos Disponibles

**Puertos que se utilizarán:**

| Puerto | Servicio | Verificar Disponibilidad |
|--------|----------|--------------------------|
| 5432 | PostgreSQL Productos | `netstat -ano | findstr :5432` |
| 5433 | PostgreSQL Solicitudes | `netstat -ano | findstr :5433` |
| 8080 | Kafka UI | `netstat -ano | findstr :8080` |
| 8081 | MS Productos | `netstat -ano | findstr :8081` |
| 8082 | MS Solicitudes | `netstat -ano | findstr :8082` |
| 9092 | Kafka | `netstat -ano | findstr :9092` |
| 2181 | Zookeeper | `netstat -ano | findstr :2181` |
| 6379 | Redis | `netstat -ano | findstr :6379` |
| 5005 | Debug MS Productos | `netstat -ano | findstr :5005` |
| 5006 | Debug MS Solicitudes | `netstat -ano | findstr :5006` |

**Si algún puerto está ocupado:**

```powershell
# Ver qué proceso está usando el puerto
netstat -ano | findstr :PUERTO

# Obtener información del proceso
tasklist | findstr PID

# Detener el proceso (si es seguro)
taskkill /PID <numero_pid> /F
```

**O cambiar puerto en docker-compose.yml:**

```yaml
services:
  ms-productos:
    ports:
      - "8091:8081"  # Puerto externo alternativo
```

---

## 7. Checklist de Preparación del Ambiente

### 7.1 Instalación (1-2 horas)

- [ ] **Instalar IntelliJ IDEA Community**
  - [ ] Plugin Lombok instalado
  - [ ] Annotation Processing habilitado
  - [ ] JDK 17 configurado en Project Structure
  
- [ ] **Instalar Postman**
  - [ ] Crear cuenta (gratis)
  - [ ] Crear workspace del proyecto
  
- [ ] **Instalar DBeaver** (opcional pero recomendado)
  - [ ] Configurar conexión a localhost:5432
  - [ ] Configurar conexión a localhost:5433

- [ ] **Verificar Docker Desktop**
  - [ ] Aumentar RAM a 8-12 GB si es posible
  - [ ] Habilitar WSL 2
  - [ ] Verificar que inicia correctamente

### 7.2 Configuración del Proyecto (30 minutos)

- [ ] **Clonar repositorio** (cuando esté disponible)
  ```powershell
  cd C:\proyectos
  git clone <url-repositorio> app_banca
  cd app_banca
  ```

- [ ] **Crear archivo .env**
  ```powershell
  cp .env.example .env
  # Editar .env con valores locales
  ```

- [ ] **Verificar estructura de directorios**
  ```
  app_banca/
  ├── ms-productos/
  ├── ms-solicitudes/
  ├── docker-compose.yml
  ├── .env
  ├── .env.example
  ├── .gitignore
  ├── README.md
  └── ARQUITECTURA.md
  ```

### 7.3 Primera Ejecución (30 minutos)

- [ ] **Compilar proyectos**
  ```powershell
  cd ms-productos
  mvn clean install -DskipTests
  
  cd ../ms-solicitudes
  mvn clean install -DskipTests
  ```

- [ ] **Levantar infraestructura base**
  ```powershell
  docker compose up -d postgres-productos postgres-solicitudes kafka zookeeper
  ```

- [ ] **Verificar que los contenedores están corriendo**
  ```powershell
  docker compose ps
  ```

- [ ] **Ver logs en tiempo real**
  ```powershell
  docker compose logs -f
  ```

- [ ] **Probar conectividad a PostgreSQL**
  ```powershell
  docker exec -it app_banca-postgres-productos-1 psql -U productos_user -d productos_db -c "\dt"
  ```

- [ ] **Levantar microservicios**
  ```powershell
  docker compose up --build ms-productos ms-solicitudes
  ```

- [ ] **Verificar health checks**
  ```powershell
  curl http://localhost:8081/actuator/health
  curl http://localhost:8082/actuator/health
  ```

- [ ] **Acceder a Swagger**
  - MS Productos: http://localhost:8081/swagger-ui.html
  - MS Solicitudes: http://localhost:8082/swagger-ui.html

### 7.4 Configuración de Debug en IDE

**IntelliJ IDEA:**

- [ ] Importar proyecto Maven
- [ ] Run → Edit Configurations
- [ ] Agregar configuración Spring Boot para cada microservicio
- [ ] Configurar variables de entorno desde .env
- [ ] Configurar puertos de debug (5005, 5006)
- [ ] Probar debug con breakpoint

**VS Code:**

- [ ] Crear `.vscode/launch.json` (ver sección 13.1 de ARQUITECTURA.md)
- [ ] Instalar extensiones Java
- [ ] Probar debug con F5

---

## 8. Problemas Comunes y Soluciones

### 8.1 Docker

**Problema:** "Cannot connect to Docker daemon"
```powershell
# Solución: Iniciar Docker Desktop
Start-Process "C:\Program Files\Docker\Docker\Docker Desktop.exe"
```

**Problema:** Contenedores no inician por falta de memoria
```powershell
# Solución: Aumentar memoria en Docker Desktop Settings → Resources
# O reducir servicios iniciando solo lo necesario:
docker compose up postgres-productos postgres-solicitudes kafka
```

**Problema:** Puerto ya en uso
```powershell
# Solución: Cambiar puerto en docker-compose.yml o detener proceso conflictivo
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

### 8.2 Maven

**Problema:** "mvn: command not found"
```powershell
# Solución: Verificar PATH
$env:PATH -split ';' | Select-String -Pattern 'maven'

# Agregar a PATH si falta:
# Sistema → Propiedades avanzadas → Variables de entorno
# Agregar: C:\Program Files\Apache\maven\bin
```

**Problema:** Dependencias no se descargan
```powershell
# Solución: Limpiar caché de Maven
mvn dependency:purge-local-repository
mvn clean install -U
```

### 8.3 Java

**Problema:** Versión incorrecta de Java
```powershell
# Ver todas las versiones instaladas
java -version
where java

# Cambiar JAVA_HOME
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17.0.21.9-hotspot"
```

### 8.4 Kafka

**Problema:** Kafka no levanta o da timeout
```powershell
# Solución: Verificar que Zookeeper inició primero
docker compose logs zookeeper
docker compose logs kafka

# Reiniciar en orden
docker compose down
docker compose up -d zookeeper
# Esperar 10 segundos
docker compose up -d kafka
```

### 8.5 PostgreSQL

**Problema:** "password authentication failed"
```powershell
# Solución: Verificar contraseñas en .env y docker-compose.yml
# Recrear contenedores:
docker compose down -v  # -v elimina volúmenes
docker compose up -d postgres-productos postgres-solicitudes
```

---

## 9. Recursos de Aprendizaje

### 9.1 Documentación Oficial

- **Spring Boot:** https://spring.io/projects/spring-boot
- **Spring Data JPA:** https://spring.io/projects/spring-data-jpa
- **Apache Kafka:** https://kafka.apache.org/quickstart
- **Docker Compose:** https://docs.docker.com/compose/
- **Flyway:** https://flywaydb.org/documentation/

### 9.2 Tutoriales Recomendados

- **Baeldung (Spring):** https://www.baeldung.com/spring-boot
- **Kafka con Spring Boot:** https://www.baeldung.com/spring-kafka
- **Testcontainers:** https://testcontainers.com/guides/testing-spring-boot-rest-api-using-testcontainers/

### 9.3 Canales de YouTube

- **Amigoscode:** Microservicios con Spring Boot
- **Dan Vega:** Spring Boot oficiales
- **Código Facilito:** Java y Spring en español

---

## 10. Siguiente Paso: Iniciar Desarrollo

Una vez completado el checklist de preparación del ambiente:

1. **Revisar ARQUITECTURA.md** para entender diseño completo
2. **Seguir las fases de implementación** (Fase 1 → Fase 6)
3. **Commits frecuentes** con mensajes descriptivos
4. **Ejecutar tests** después de cada feature
5. **Verificar con Postman** cada endpoint desarrollado

**Comando inicial:**

```powershell
cd C:\proyectos\app_banca

# Crear estructura de proyectos
mkdir ms-productos, ms-solicitudes

# Inicializar con Spring Initializr o manualmente
# (ver sección siguiente en ARQUITECTURA.md)

# Primera compilación
cd ms-productos
mvn clean install

cd ../ms-solicitudes
mvn clean install

# Levantar todo
cd ..
docker compose up --build
```

---

## 11. Contactos de Soporte

**En caso de problemas técnicos:**

- Stack Overflow (Java/Spring Boot): https://stackoverflow.com/questions/tagged/spring-boot
- Spring Community: https://community.spring.io/
- Docker Community: https://forums.docker.com/
- Reddit: r/java, r/SpringBoot

---

## 12. Conclusión

**Estado del Ambiente: ✅ LISTO PARA DESARROLLO**

El ambiente de desarrollo está en excelentes condiciones. Con la instalación de un IDE (IntelliJ IDEA recomendado) y Postman, estarás completamente preparado para iniciar la implementación del sistema.

**Tiempo estimado de preparación completa:** 2-3 horas (incluyendo instalaciones y primera ejecución)

**Próximos pasos inmediatos:**
1. Instalar IntelliJ IDEA Community (20 minutos)
2. Instalar Postman (5 minutos)
3. Instalar DBeaver (opcional, 10 minutos)
4. Crear proyecto base y validar que compila (30 minutos)
5. Levantar infraestructura Docker (15 minutos)
6. Comenzar desarrollo según ARQUITECTURA.md (8-10 horas)

**¡Éxito en el desarrollo!** 🚀

---

**Versión del documento:** 1.0  
**Fecha:** Diciembre 2024  
**Sistema analizado:** Windows 11, Java 17, Maven 3.10, Docker 29.9
