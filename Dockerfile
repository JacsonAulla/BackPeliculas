# --- ETAPA 1: Construcción (Build) ---
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copiamos solo el archivo de dependencias primero para aprovechar la caché
COPY pom.xml .
# Descargamos dependencias (esto hace que las siguientes builds sean rápidas)
RUN mvn dependency:go-offline

# Copiamos el código fuente
COPY src ./src
# Compilamos el proyecto sin ejecutar los tests (para ahorrar tiempo en el despliegue)
RUN mvn clean package -DskipTests

# --- ETAPA 2: Ejecución (Run) ---
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app

# Copiamos el .jar generado en la etapa anterior
COPY --from=build /app/target/*.jar app.jar

# Exponemos el puerto 8080
EXPOSE 8080

# Comando para iniciar la app
ENTRYPOINT ["java", "-jar", "app.jar"]