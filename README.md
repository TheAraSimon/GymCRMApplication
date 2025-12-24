# GymYou

Training management service built with Spring Boot, Spring Security (JWT), Spring Data JPA + Hibernate,
PostgreSQL / H2, Spring Boot Actuator (Health & Metrics) and unit tests.

---

## Description

GymYou manages:

- Trainees
- Trainers
- Trainings
- Authentication & Authorization

Domain features:

- Trainee / Trainer profiles with inheritance from a common `UserEntity`
- Many-to-many relation between Trainee and Trainer
- Trainings linked to both Trainee and Trainer
- Username & password generation service
- JWT-based authentication with Spring Security
- Token revocation (blacklist)
- Brute-force protection for login
- Optional data seeding for dev profile

---

## Main Technologies

- Java 21
- Spring Boot 3
- Spring Web (REST)
- Spring Security 6 (JWT, Filters, AuthenticationManager)
- Spring Data JPA + Hibernate
- PostgreSQL (dev / prod)
- H2 (local / tests)
- Spring Boot Actuator + Micrometer + Prometheus
- JUnit 5 + Mockito
- Lombok
- SLF4J + Logback
- Swagger and OpenAPI

---

## Features

- **Persistence**
    - JPA entities: `UserEntity`, `TraineeEntity`, `TrainerEntity`, `TrainingEntity`
    - Inheritance strategy: `JOINED` for users
    - Relations:
        - `TraineeEntity` ↔ `TrainerEntity`: `@ManyToMany`
        - `TraineeEntity` ↔ `TrainingEntity`: `@OneToMany`
        - `TrainerEntity` ↔ `TrainingEntity`: `@OneToMany`
- **Repositories**
    - Spring Data JPA repositories for Trainee, Trainer, Training, User
    - Custom queries for:
        - Finding trainers not assigned to a specific trainee
        - Filtering trainings by username and optional criteria (dates, names, type)
- **Services**
    - Trainee & Trainer services with the required business logic
    - Training services with:
        - Creating a training
        - Getting trainee/trainer trainings by username and filter
    - UserAuthenticationService and UserService to authenticate generic user / trainee / trainer
- **Init file for database**
    - File with init data for developer profile
    - Controlled by application properties
- **Testing**
    - Unit tests for:
        - Controller
        - Exception
        - Security
        - Service layer
    - JUnit 5, Mockito
- **Observability (Actuator + Prometheus)**
    - Spring Boot Actuator is enabled:
        - /actuator/health (with details)
        - /actuator/metrics
        - /actuator/prometheus
    - Micrometer + Prometheus:
        - Standard JVM / HTTP / datasource metrics
        - Custom business metrics (e.g. number of users, trainings, etc.)
    - Custom health indicators (e.g. database health, domain-specific checks).
- **UserAuthenticationService**
    - Login with AuthenticationManager
    - JWT generation
    - Logout with token revocation
    - Login failure tracking
    - Brute-force lockout handling
    - Stateless authentication
    - JWT signed with HS256
    - Centralized JwtAuthenticationFilter
    - SecurityContext populated per request

---

## Features

- Services for creating/selecting/updating entities
- Unit tests with JUnit 5 + Mockito
- Lombok for models and boilerplate reduction
- Trainee / Trainer profiles with inheritance from a common `UserEntity`
- Many-to-many relation between Trainee and Trainer
- Trainings linked to both Trainee and Trainer
- Username & password generation service
- Authentication layer

## Prerequisites

- JDK 21 (or compatible)
- Maven 3.9+
- Lombok (IDE plugin enabled)
- PostgreSQL: running locally or in Docker
- Apache Tomcat 10.1+ / 11+** (Jakarta Servlet 5/6) for running the REST API

---

## Configuration

## Profiles & Environments

The application uses Spring profiles:

- **`local`**
    - H2 in-memory DB
    - Used for local development
    - H2 Console available at `/h2-console`
- **`dev`**
    - PostgreSQL running in Docker
    - Schema and data initialized via `schema.sql` + `data.sql`
- **`prod`**
    - PostgreSQL for production/staging
    - Configuration is expected via external properties / environment variables

### Database Setup. Start PostgreSQL (example for dev profile, Docker)

```bash
docker run --name gymyou-postgres \
  -e POSTGRES_USER=gymyou_dev \
  -e POSTGRES_PASSWORD=gymyou_dev_password \
  -e POSTGRES_DB=gymyou \
  -p 5432:5432 \
  -d postgres:16
```

### Properties

All relevant properties are in:
src/main/resources/application.properties

### Init file for dev profile

spring.sql.init.mode=always # enable/disable init data

---

## Actuator, Health & Metrics

Health: GET http://localhost:8080/actuator/health
Metrics list: GET http://localhost:8080/actuator/metrics
Prometheus: GET http://localhost:8080/actuator/prometheus

---

## Run

This is a Spring Boot app. You can start it with running GymyouApplication class.