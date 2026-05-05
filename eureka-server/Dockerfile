FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests clean package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/target/eureka-server-0.0.1-SNAPSHOT.jar ./eureka-server.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "./eureka-server.jar"]
