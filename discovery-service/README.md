# Discovery Service

Service registry built with Spring Cloud Netflix Eureka for microservice discovery and registration.

---

## Description

Discovery Service acts as a centralized service registry for all microservices in the ecosystem.

Responsibilities:
- Service registration
- Service discovery
- Health-based instance visibility
- Enables client-side load balancing
- Supports dynamic scaling of services
- This service does not contain business logic.

---

## Main Technologies

- Java 21
- Spring Boot 3
- Spring Web (REST)
- Spring Cloud Netflix Eureka Server

---

## Features

- Eureka Server dashboard
- Instance registration & heartbeat monitoring
- Self-preservation mode (configurable)
- Health-aware service registry

---

## Configuration

- Main configuration: src/main/resources/application.properties

---

## Dashboard

Follow the link: http://localhost:8761

## Run

This is a Spring Boot app. You can start it with running DiscoveryServiceApplication class.

## Notes

- This service must be started before other microservices.
- Other services depend on it for registration and discovery.
