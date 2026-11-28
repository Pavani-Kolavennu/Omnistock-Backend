FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY api-gateway/pom.xml ./pom.xml
COPY api-gateway/src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/api-gateway-0.0.1-SNAPSHOT.jar /app/app.jar
EXPOSE 8080
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
