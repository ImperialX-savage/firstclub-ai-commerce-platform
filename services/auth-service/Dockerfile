FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml /workspace/pom.xml
COPY services /workspace/services
RUN mvn -pl services/auth-service -am package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S firstclub && adduser -S firstclub -G firstclub
COPY --from=build /workspace/services/auth-service/target/*.jar app.jar
USER firstclub
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
