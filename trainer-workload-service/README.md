# Trainer Workload Service

Trainer workload aggregation service built with Spring Boot, Spring Data JPA, MongoDB, Spring Security,
ActiveMQ message broker, unit tests, integration tests and component tests with Cucumber.

---

## Description

Trainer Workload Service is responsible for tracking and aggregating trainers’ monthly
workload based on training events received from external services.

Domain features:

- Consumes training **ADD / DELETE events**
- Maintains monthly aggregated workload (total minutes)
- Stores workload grouped by:
    - Trainer
    - Year
    - Month
- Provides summary API grouped by year with monthly breakdown
- Validates incoming internal requests via api key
- Resilient communication with auth service (CircuitBreaker)
- Centralized global exception handling

---

## Main Technologies

- Java 21
- Spring Boot 3
- Spring Web (REST)
- Spring Data JPA + Hibernate
- MongoDB
- Spring Boot Actuator + Micrometer + Prometheus
- JUnit 5 + Mockito + Cucumber
- Lombok
- SLF4J + Logback
- Swagger / OpenAPI
- ActiveMQ

---

## Features

- **Persistence**
    - Entities:
        - TrainerEntity
        - TrainerMonthlySummaryEntity
    - Relationships:
        - TrainerEntity → One-to-many → TrainerMonthlySummaryEntity
          Monthly aggregation model:
        - Unique combination of (trainer, year, month)
        - Stores total training minutes

- **Event Processing**

Trainer workload is updated based on **training events received from other services**.

Supported actions:

- `ADD`
- `DELETE`

Processing logic:

- Creates trainer if not exists
- Updates trainer profile data
- Aggregates minutes per `(year, month)`
- Prevents negative total minutes

Events contain:

- trainer username
- trainer first name
- trainer last name
- trainer active status
- training date
- training duration
- action type (`ADD` / `DELETE`)

---

- **Summary API**
    - Endpoint: GET /api/workload/summary/{username}
    - Returns:
        - Trainer info
        - Year-based grouped monthly summaries

---

- **Testing**

Unit tests for:

- Service layer
- Controllers
- Exception handler
- Security / API key validation

Integration tests with Cucumber

Component tests with Cucumber

JUnit 5 + Mockito + Cucumber

---

## Prerequisites

- JDK 21 (or compatible)
- Maven 3.9+
- Lombok (IDE plugin enabled)

---

## Configuration

### Eureka (Service Discovery)

Trainer Workload Service registers itself in Discovery Service.

### Database Setup. Start MongoDB (example for running as docker container is below)

```bash
docker run -d \
  --name mongodb \
  -p 27017:27017 \
  -e MONGO_INITDB_ROOT_USERNAME=trainer_workload \
  -e MONGO_INITDB_ROOT_PASSWORD=trainer_workload_password \
  mongo
```

### Start ActiveMQ message broker

### Properties

All relevant properties are in:
src/main/resources/application.properties

### Testing

If only unit test should be run, enter the command below:

mvn -pl trainer-workload-service test

If unit, integration and component test should be run:

mvn -pl trainer-workload-service test -Pall-tests

## Run

This is a Spring Boot app. You can start it with running TrainerWorkloadServiceApplication class.
