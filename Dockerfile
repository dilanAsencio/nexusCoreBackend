FROM maven:3.9.6-eclipse-temurin-17 AS dev

WORKDIR /app

# Copiar el pom.xml y descargar dependencias primero (capa cacheable)
COPY NCA-Backend/pom.xml .

RUN mvn dependency:go-offline

# Copiar el resto del backend
COPY NCA-Backend .

EXPOSE 8080

CMD ["mvn", "spring-boot:run"]
