# 🧩 Etapa 1: Construir el proyecto con Maven
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copiamos los archivos del proyecto
COPY pom.xml .
COPY src ./src

# ⚙️ Construimos el proyecto (sin ejecutar tests)
RUN mvn clean package -DskipTests

# 🧩 Etapa 2: Ejecutar la aplicación Spring Boot
FROM eclipse-temurin:17-jdk
WORKDIR /app

# Copiamos el .jar generado desde la etapa anterior
COPY --from=build /app/target/*.jar app.jar

# Render asigna el puerto en la variable de entorno $PORT
EXPOSE 8080

# ⚙️ Comando de arranque (usa la variable PORT si Render la define)
ENTRYPOINT ["java", "-jar", "app.jar"]
