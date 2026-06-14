# ===== Etapa 1: compilacion =====
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
# Descarga dependencias (capa cacheable)
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests clean package

# ===== Etapa 2: ejecucion =====
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/plantillas-0.0.1-SNAPSHOT.jar app.jar
# Render inyecta la variable PORT
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
