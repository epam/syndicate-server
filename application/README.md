# application

## Purpose

Spring Boot application module — the main entry point that assembles all other modules into a runnable server.

## Responsibilities

- Bootstraps the Spring Boot application context.
- Aggregates dependencies on all internal modules (integration, management, maestro-ai, reporting, dao, etc.).
- Packages as an executable JAR (`syndicate-server-application.jar`).

## Key Dependencies

| Module | Role |
|--------|------|
| `integration` | REST API layer and request processing |
| `maestro-ai` | AI/bot functionality |
| `repository-mongodb` | MongoDB persistence |
| `reporting` | Email and reporting features |
| `vault` | Secret management |
| `chef` | Infrastructure provisioning |

## Build & Run

```bash
# Build
mvn clean package -pl application -am

# Run
java -jar application/target/syndicate-server-application.jar
```

See [docker/](../docker/) for containerized setup.

