# =============================================================================
# StockFlow API - Dockerfile multi-stage
# Stage 1: build da aplicação com Maven (imagem só usada para compilar)
# Stage 2: imagem final, enxuta, apenas com o JRE e o artefato gerado
# =============================================================================

# ---------- Stage 1: Build ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copia primeiro o pom.xml para aproveitar cache de dependências do Docker
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Stage 2: Runtime ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S stockflow && adduser -S stockflow -G stockflow
USER stockflow

COPY --from=build /app/target/stockflow-api.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
