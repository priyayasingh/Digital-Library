FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x ./mvnw

COPY src/ ./src/
RUN ./mvnw --batch-mode package

FROM eclipse-temurin:21-jre

WORKDIR /app
COPY --from=build /workspace/target/digital-library-0.0.1-SNAPSHOT.jar ./app.jar

ENV SQLITE_DB_PATH=/data/digitallibrary.db
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
