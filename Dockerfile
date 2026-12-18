# ==============================================================================
# GitVet — Dockerfile multi-stage (Java 17 + Spring Boot 3.3.5 CLI)
# ==============================================================================

# Estagio 1: build Maven
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Baixa dependencias antes de copiar o codigo para aproveitar cache de camadas
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Compila e empacota o JAR executavel
COPY src ./src
RUN mvn -B clean package -DskipTests

# Estagio 2: runtime enxuto sem usuario root
FROM eclipse-temurin:17-jre
WORKDIR /app

ENV LANG=C.UTF-8 \
    LC_ALL=C.UTF-8

RUN groupadd --system gitvet && useradd --system --gid gitvet gitvet \
    && mkdir -p /app/data \
    && chown -R gitvet:gitvet /app

COPY --from=build /app/target/gitvet-1.0.0.jar /app/app.jar

USER gitvet

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
