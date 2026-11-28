FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY payment-service/pom.xml ./pom.xml
COPY payment-service/src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/payment-service-0.0.1-SNAPSHOT.jar /app/app.jar
EXPOSE 8085
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
