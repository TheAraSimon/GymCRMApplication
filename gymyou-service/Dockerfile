FROM maven:3.9.14-eclipse-temurin-21 AS builder
LABEL authors="arasimon"

WORKDIR /build
COPY . .

RUN mvn -pl gymyou-service -am clean package -DskipTests -B


FROM eclipse-temurin:21-jre

WORKDIR /app
COPY --from=builder /build/gymyou-service/target/gymyou-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]