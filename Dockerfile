# Etapa de compilación: usar imagen de Maven con JDK 25
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /src
COPY . .
RUN mvn clean package -DskipTests

# Etapa de ejecución: usar imagen ligera de JRE 25
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /src/target/*.jar /app/app.jar
ENTRYPOINT ["sh", "-c", "java -jar /app/app.jar --server.port=${PORT:-8080}"]