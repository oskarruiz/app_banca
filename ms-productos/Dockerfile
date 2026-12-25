# ============================================
# Stage 1: Build (compila dentro de Docker,
# para que el equipo evaluador no necesite Java/Maven)
# ============================================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Copiar primero el pom para cachear dependencias
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copiar código y compilar (sin tests: se ejecutan aparte)
COPY src ./src
RUN mvn clean package -DskipTests -B

# ============================================
# Stage 2: Runtime (imagen con glibc para Snappy/Kafka)
# ============================================
FROM eclipse-temurin:17-jre
WORKDIR /app

# curl para el healthcheck de docker compose
RUN apt-get update && \
    apt-get install -y --no-install-recommends curl && \
    rm -rf /var/lib/apt/lists/*

# Usuario no privilegiado
RUN groupadd -r spring && useradd -r -g spring spring
USER spring:spring

COPY --from=build /build/target/*.jar app.jar

EXPOSE 8081

ENV JAVA_OPTS="-Xms256m -Xmx512m -Dfile.encoding=UTF-8"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
