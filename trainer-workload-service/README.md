# Trainer workload service

Trainer workload aggregation service built with Spring Boot, Spring Data JPA, H2, Spring Security
OpenFeign (internal auth validation), Resilience4j Circuit Breaker and unit tests.

---

## Description

Trainer Workload Service is responsible for tracking and aggregating trainers’ monthly
workload based on training events received from external services.

Domain features:

- Consumes training ADD / DELETE events
- Maintains monthly aggregated workload (total minutes)
- Stores workload grouped by:
    - Trainer
    - Year
    - Month
- Provides summary API grouped by year with monthly breakdown
- Validates incoming internal requests via token introspection service
- Resilient communication with auth service (CircuitBreaker)
- Centralized global exception handling

---

## Main Technologies

- Java 21
- Spring Boot 3
- Spring Web (REST)
- Spring Data JPA + Hibernate
- H2
- OpenFeign (internal auth validation)
- Resilience4j (CircuitBreaker)
- Spring Boot Actuator + Micrometer + Prometheus
- JUnit 5 + Mockito
- Lombok
- SLF4J + Logback
- Swagger / OpenAPI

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
    - Endpoint: POST /api/workload/events
    - Supported actions:
        - ADD
        - DELETE
    - Logic:
        - Creates trainer if not exists
        - Updates trainer profile data
        - Aggregates minutes per (year, month)
        - Prevents negative total minutes

- **Summary API**
    - Endpoint: GET /api/workload/summary/{username}
    - Returns:
        - Trainer info
        - Year-based grouped monthly summaries

- **Internal Security**
    - Token validation via GymyouTokenValidationClient
    - Uses:
        - TokenIntrospectionService
        - Circuit breaker fallback
    - Handles:
        - Unauthorized (401)
        - Auth service unavailable (503)

- **Resilience**
    - Resilience4j CircuitBreaker:
        - Protects external auth validation
        - Fallback throws ServiceUnavailableAuthException

- **Testing**
    - Unit tests for:
        - Service layer
        - Controllers
        - Exception handler
        - Token introspection
    - JUnit 5 + Mockito

## Prerequisites

- JDK 21 (or compatible)
- Maven 3.9+
- Lombok (IDE plugin enabled)

## Configuration

- Main configuration: src/main/resources/application.properties

## Run

This is a Spring Boot app. You can start it with running TrainerWorkloadServiceApplication class.
