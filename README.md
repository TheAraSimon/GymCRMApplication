
## Description
**GymYou!**

Small training management service built on pure Spring with in-memory repositories, CSV seeding, and unit tests.

## Features
- In-memory repositories (Map<Long, …>) for Trainee, Trainer, Training
- Services for creating/selecting/updating entities
- Optional CSV seeding via a BeanPostProcessor (CsvSeeder)
- Unit tests with JUnit 5 + Mockito
- Lombok for models and boilerplate reduction

## Prerequisites

- JDK 21 (or compatible)
- Maven 3.9+
- Lombok (IDE plugin enabled)
- (Optional) CSV seed files under src/main/resources/seed/
- Uses slf4j-simple for logging and opencsv for CSV parsing.

##  Configuration

The seeder reads the following properties:

# src/main/resources/application.properties (optional)
app.seed.csv.enabled=true           # enable/disable CSV seeding
app.seed.csv.dir=classpath:/seed/   # where to load CSV from

## Run

This is not a Spring Boot app. You can start it with running the main class **public class GymyouApplication**