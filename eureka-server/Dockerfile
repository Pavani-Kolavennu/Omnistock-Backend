FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY eureka-server/pom.xml ./pom.xml
COPY eureka-server/src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/eureka-server-0.0.1-SNAPSHOT.jar /app/app.jar
EXPOSE 8761
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
