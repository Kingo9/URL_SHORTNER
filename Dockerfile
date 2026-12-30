FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src src
RUN mvn -B package
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN mkdir data && chown 10001 data
COPY --from=build /build/target/*.jar app.jar
USER 10001
ENTRYPOINT ["java","-Xmx256m","-jar","app.jar"]
