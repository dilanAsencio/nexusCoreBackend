FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace/app

# Install Maven
RUN apk add --no-cache maven

COPY pom.xml .
COPY src src

# Use Maven directly instead of wrapper
RUN mvn clean install -DskipTests

FROM eclipse-temurin:17-jre-alpine
VOLUME /tmp
ARG DEPENDENCY=/workspace/app/target/dependency
RUN mkdir -p /app
COPY --from=build /workspace/app/target/*.jar /app/app.jar
ENTRYPOINT ["java","-jar","/app/app.jar"]