# GymYou

Small training management service built on pure Spring with Spring Data JPA + Hibernate, PostgreSQL,
SQL-based initial data seeding (`data.sql`), and unit tests.

---

## Description

GymYou manages:

- Trainees
- Trainers
- Trainings

Domain features:

- Trainee / Trainer profiles with inheritance from a common `UserEntity`
- Many-to-many relation between Trainee and Trainer
- Trainings linked to both Trainee and Trainer
- Username & password generation service
- Authentication layer (Trainee / Trainer / generic User)
- Optional SQL-based initial data seeding via `data.sql`

---

## Main Technologies

- Java 21
- Spring Core (Java config)
- Spring Data JPA + Hibernate
- PostgreSQL
- JUnit 5 + Mockito
- Lombok
- SLF4J (simple logger)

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
    - Trainee & Trainer services split into:
        - `*ServiceWithoutPassword` – pure business logic
        - `*ServiceImpl` – decorator, that adds authentication and delegates
    - Training services with:
        - Creating a training
        - Getting trainee/trainer trainings by username and filter
    - `UserAuthenticationService` to authenticate generic user / trainee / trainer
- **SQL-based initial data (`data.sql`)**
    - Schema is created automatically by Hibernate (`hibernate.hbm2ddl.auto`, e.g. `create`)
    - Optional initial data is loaded from `src/main/resources/data.sql`
    - Seeding is controlled by an application property (e.g. `app.db.init.enabled=true/false`)

- **Testing**
    - Unit tests for:
        - Service layer
        - Username/password generator
    - JUnit 5, Mockito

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
- Optional SQL-based initial data seeding via `data.sql`

## Prerequisites

- JDK 21 (or compatible)
- Maven 3.9+
- Lombok (IDE plugin enabled)
- PostgreSQL: running locally or in Docker

Optional but recommended:

- Customize initial data in `src/main/resources/data.sql` if you need predefined users/trainees/trainers/trainings.

---

## Configuration

### Database Setup. Start PostgreSQL (example via Docker)

```bash
docker run --name gymyou-postgres \
  -e POSTGRES_USER=gymyouuser \
  -e POSTGRES_PASSWORD=gymyoupassword \
  -e POSTGRES_DB=gymyou \
  -p 5432:5432 \
  -d postgres:16
```

### Properties

All relevant properties are in:
src/main/resources/application.properties

### Database

db.url=jdbc:postgresql://localhost:5432/gymyou
db.username=gymyouuser
db.password=gymyoupassword

---

## Run

This is not a Spring Boot app. You can start it with running the main class **public class GymyouApplication**