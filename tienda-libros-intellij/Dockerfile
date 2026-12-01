FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Primero solo el pom: Docker reutiliza la cache de dependencias si no cambia
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
# Los tests de integracion necesitan MySQL, por eso no corren dentro de la imagen
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]