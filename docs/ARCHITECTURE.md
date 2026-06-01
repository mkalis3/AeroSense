# AeroSense Architecture

AeroSense is organized around two layers:

- `com.aerosense.persistence`: MongoDB documents and Spring Data repositories.
- `com.aerosense.application`: REST controllers, boundary DTOs, converters, services, command handling, and JMS messaging.

## Runtime Flow

1. A controller receives a REST request and extracts the invoking user's identity from query parameters.
2. `UserService` resolves the user's role.
3. The relevant service validates the role and request payload.
4. MongoDB stores users, objects, commands, and object relationship IDs.
5. Commands may update target objects directly or enqueue asynchronous object updates through ActiveMQ Artemis.
6. The JMS listener consumes update messages and applies object changes transactionally.

## Domain Model

- `UserEntity`: user identity, role, display name, and avatar.
- `ObjectEntity`: cabin resource such as seat, sensor, regulator, ambient measurement, or attendant call.
- `CommandEntity`: command invocation audit entry.
- `ObjectBoundary`, `UserBoundary`, `CommandBoundary`: API-facing DTOs.

## Infrastructure

Local development uses Docker Compose for MongoDB and ActiveMQ Artemis. Runtime values are provided through environment variables so the same application artifact can run locally, in CI, or in a hosted environment.
