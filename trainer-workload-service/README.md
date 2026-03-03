# Trainer Workload Service

Trainer workload aggregation service built with Spring Boot, Spring Data JPA, H2, Spring Security, 
ActiveMQ message broker and unit tests.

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
- H2
- Spring Boot Actuator + Micrometer + Prometheus
- JUnit 5 + Mockito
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

JUnit 5 + Mockito

---

## Prerequisites

- JDK 21 (or compatible)
- Maven 3.9+
- Lombok (IDE plugin enabled)

---

## Configuration

- Main configuration: src/main/resources/application.properties

## Run

This is a Spring Boot app. You can start it with running TrainerWorkloadServiceApplication class.
