FROM maven:3.9.14-eclipse-temurin-21 AS builder
LABEL authors="arasimon"

WORKDIR /build
COPY . .

RUN mvn -pl trainer-workload-service -am clean package -DskipTests -B

FROM eclipse-temurin:21-jre

WORKDIR /app
COPY --from=builder /build/trainer-workload-service/target/trainer-workload-service-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8888

ENTRYPOINT ["java", "-jar", "/app/app.jar"]