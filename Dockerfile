FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn package spring-boot:repackage -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /sherlock-home
COPY --from=build /app/target/bot-dc-0.0.1-SNAPSHOT.jar sherlock-home.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "sherlock-home.jar"]