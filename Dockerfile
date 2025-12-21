# 1. ETAPA DE CONSTRUCCIÓN (BUILD)
# Cambiamos '17' por '21' para que soporte tu versión de Java
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY . .
# Damos permisos al ejecutable mvnw y construimos el .jar
RUN chmod +x mvnw
RUN ./mvnw clean package -DskipTests

# 2. ETAPA DE EJECUCIÓN (RUN)
# También usamos la versión 21 aquí para correr la app
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# Copiamos el .jar generado en el paso anterior
COPY --from=build /app/target/*.jar app.jar
# Exponemos el puerto 8080
EXPOSE 8080
# Comando para iniciar la app
ENTRYPOINT ["java", "-jar", "app.jar"]