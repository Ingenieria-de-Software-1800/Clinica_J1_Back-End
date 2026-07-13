# Etapa 1: Compilación (Build)
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

# Copiamos los archivos de configuración de Maven y el código fuente
COPY pom.xml .
COPY src ./src

# Compilamos el proyecto omitiendo los tests para que el despliegue sea más rápido
RUN mvn clean package -DskipTests

# Etapa 2: Producción (Run) - Usamos una imagen muy ligera
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Copiamos únicamente el archivo .jar generado en la etapa anterior
COPY --from=build /app/target/*.jar app.jar

# Exponemos el puerto en el que corre tu Spring Boot
EXPOSE 8081

# Variables de entorno (los valores se inyectan en tiempo de ejecución, no aquí)
ENV JWT_SECRET=""
ENV JWT_EXPIRATION="86400000"

# Comando para ejecutar la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]