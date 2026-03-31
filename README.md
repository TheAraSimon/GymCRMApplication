# GymYou Microservices System

Microservice-based training management platform built with Spring Boot, Spring Cloud Netflix Eureka, PostgreSQL, MongoDB and ActiveMQ.
System consists of 3 independent services communicating through REST and messaging.

---

## Services Overview


| Service | Description | Port |
|--------|-------------|------|
| discovery-service | Service registry (Eureka) | 8761 |
| gymyou-service | Core business service (users, trainings, auth) | 8080 |
| trainer-workload-service | Trainer workload aggregation | 8888 |
| PostgreSQL | relational storage for gymyou-service | internal |
| MongoDB | workload storage | internal |
| ActiveMQ | event broker | internal |
| ActiveMQ UI | broker web console | 8161 |

---

## Technology Stack

- Java 21
- Spring Boot 3
- Spring Cloud Netflix Eureka
- Spring Security (JWT)
- Spring Data JPA + Hibernate
- PostgreSQL
- MongoDB
- ActiveMQ
- OpenFeign
- Resilience4j
- Spring Boot Actuator
- Micrometer + Prometheus
- Swagger / OpenAPI
- JUnit 5
- Mockito
- Cucumber
- Docker
- Docker Compose

---

## Prerequisites

Required:

- Docker
- Docker Compose

Optional (for local run without Docker):

- Java 21
- Maven 3.9+

---

## Run the system

Start all services:

docker compose up --build

Run in background:

docker compose up --build -d

Stop:

docker compose down

Stop and remove volumes:

docker compose down -v

---

## Available endpoints

### discovery-service

Eureka dashboard:

http://localhost:8761

---

### gymyou-service

Swagger UI:

http://localhost:8080/swagger-ui/index.html

Health:

http://localhost:8080/actuator/health

Metrics:

http://localhost:8080/actuator/metrics

Prometheus:

http://localhost:8080/actuator/prometheus

---

### trainer-workload-service

Swagger UI:

http://localhost:8888/swagger-ui/index.html

Health:

http://localhost:8888/actuator/health

---

### ActiveMQ UI

http://localhost:8161

default credentials:

admin
admin

---

## Environment configuration

Environment variables are defined in docker-compose.

---

## Inter-service communication

Communication methods:

### REST (Feign)

gymyou-service → trainer-workload-service

GET /api/workload/summary/{username}

---

### Messaging (ActiveMQ)

gymyou-service publishes training events:

- ADD training event
- DELETE training event

trainer-workload-service consumes events and updates monthly summary.

---

## Tests

Run all tests (including integration and component tests):

mvn test -Pall-tests

Run only unit tests:

mvn test

---

## Notes

- discovery-service must start first
- services register automatically in Eureka
- infrastructure runs inside docker network
- PostgreSQL and MongoDB ports are not exposed externally by default
- ActiveMQ UI is exposed for monitoring