# GymYou

Small training management service built on pure Spring with Spring Data JPA + Hibernate, PostgreSQL, CSV seeding, and
unit tests.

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
- Optional CSV-based initial data seeding

---

## Main Technologies

- Java 21
- Spring Core (Java config)
- Spring Web MVC (no Spring Boot)
- Spring Data JPA + Hibernate
- PostgreSQL
- JUnit 5 + Mockito
- Lombok
- OpenCSV
- SLF4J (simple logger)
- Packaged as **WAR** for deployment to **Apache Tomcat** (Jakarta Servlet 6+)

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
- **CSV seeding**
    - `CsvSeeder` is a `BeanPostProcessor` that:
        - At context startup reads CSV files (trainees/trainers/trainings)
        - Calls corresponding services to insert data
    - Controlled by application properties
- **Testing**
    - Unit tests for:
        - Service layer
        - Username/password generator
        - CsvSeeder behavior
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
- Optional CSV-based initial data seeding

## Prerequisites

- JDK 21 (or compatible)
- Maven 3.9+
- Lombok (IDE plugin enabled)
- PostgreSQL: running locally or in Docker
- Apache Tomcat 10.1+ / 11+** (Jakarta Servlet 5/6) for running the REST API

Optional but recommended:

- CSV seed files in `src/main/resources/seed/`:
    - `trainees.csv`
    - `trainers.csv`
    - `trainings.csv`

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

### Create schema

The schema is defined in:
src/main/resources/schema.sql

Go to the project root:

```bash
psql -h localhost -p 5432 -U gymyouuser -d gymyou \
-f src/main/resources/schema.sql
```

Then enter the password (if password is changed in properties - change it here as well): gymyoupassword

### Properties

All relevant properties are in:
src/main/resources/application.properties

### CSV seeding

app.seed.csv.enabled=true # enable/disable CSV seeding
app.seed.csv.dir=classpath:/seed/ # where to load CSV from

### Database

db.url=jdbc:postgresql://localhost:5432/gymyou
db.username=gymyouuser
db.password=gymyoupassword

### Building the WAR

- Create WAR file mvn clean package (in target folder you will see target/gymyou-0.0.1-SNAPSHOT.war)
- Create the copy of WAS file with better naming using command below:
  cp target/gymyou-0.0.1-SNAPSHOT.war target/gymyou.war
- Move the WAR to Tomcat folder.
  For example the folder for MAC is: /opt/homebrew/opt/tomcat/libexec
  Folder for applications in Tomcat is here: /opt/homebrew/opt/tomcat/libexec/webapps
  Copy the file to that directory: cp target/gymyou.war /opt/homebrew/opt/tomcat/libexec/webapps/

---

## Run

This is not a Spring Boot app. You can start it with running the server as service via terminal:
/opt/homebrew/opt/tomcat/bin/catalina run