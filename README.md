# AeroSense

AeroSense is a Spring Boot backend for managing aircraft cabin comfort objects, sensor readings, regulators, user roles, and command execution. It exposes REST APIs backed by MongoDB and uses ActiveMQ Artemis for asynchronous object updates.

## Features

- Role-based user management for admins, operators, and end users
- Cabin object catalog with search by alias, type, and status
- Parent-child object relationships for seats, sensors, and regulators
- Command execution for device restart, regulator activation, seat tracking, ambient measurements, temperature updates, and attendant calls
- Asynchronous object updates through JMS
- OpenAPI UI through Springdoc
- Unit and web-layer tests for services and controllers

## Tech Stack

- Java 21
- Spring Boot 3.4
- MongoDB
- ActiveMQ Artemis
- Gradle
- JUnit 5, Mockito, Spring MVC Test, Testcontainers dependencies

## Project Structure

```text
src/main/java/com/aerosense
├── Application.java
├── application   REST controllers, services, DTOs, converters, commands, and messaging
└── persistence   MongoDB entities and repositories

src/test/java/com/aerosense/application
└── unit and controller tests
```

## Running Locally

Start the infrastructure:

```bash
docker compose up -d
```

Run the service with the development profile:

```bash
SPRING_PROFILES_ACTIVE=dev ./gradlew bootRun
```

On Windows:

```powershell
$env:SPRING_PROFILES_ACTIVE = "dev"
.\gradlew.bat bootRun
```

The API starts on `http://localhost:8084`.

OpenAPI UI is available at:

```text
http://localhost:8084/swagger-ui/index.html
```

## Configuration

Runtime values are configured through environment variables:

| Variable | Default |
| --- | --- |
| `PORT` | `8084` |
| `AEROSENSE_MONGODB_URI` | `mongodb://aerosense:aerosense-local@localhost:27017/aerosense?authSource=admin` |
| `AEROSENSE_ARTEMIS_URL` | `tcp://localhost:61616` |
| `AEROSENSE_ARTEMIS_USER` | `aerosense` |
| `AEROSENSE_ARTEMIS_PASSWORD` | `aerosense-local` |
| `AEROSENSE_MESSAGE_TARGET` | `aerosense.object-updates` |
| `AEROSENSE_CORS_ALLOWED_ORIGINS` | `http://localhost:3000` |

## Tests

```bash
./gradlew test
python scripts/check_project.py
```

The GitHub Actions workflow runs the same checks on every push and pull request.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [QA Notes](docs/QA.md)

## API Overview

Main resource groups:

- `/users`
- `/objects`
- `/commands`
- `/admin`

The controllers use query parameters for the invoking user's system ID and email so that service-layer role checks remain explicit.
