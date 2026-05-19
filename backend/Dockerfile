FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY core/pom.xml core/
COPY runner/pom.xml runner/
COPY chaos-chess/pom.xml chaos-chess/
COPY daily-cat/pom.xml daily-cat/

RUN mvn -B dependency:go-offline

COPY core/src core/src
COPY runner/src runner/src
COPY chaos-chess/src chaos-chess/src
COPY daily-cat/src daily-cat/src

RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

COPY --from=build /app/runner/target/runner-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]