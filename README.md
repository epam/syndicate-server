# M3 Syndicate Server

**M3 Syndicate Server** is the core backend service of the M3 platform — a multi-cloud management and automation system. It provides a unified REST API for cloud resource management, Terraform-based infrastructure provisioning, AI-powered assistant integration, email reporting, and more.

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Modules](#modules)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [Running with Docker](#running-with-docker)
- [Building from Source](#building-from-source)
- [API](#api)
- [License](#license)

---

## Overview

M3 Syndicate Server is a Spring Boot 3 application (Java 21) that acts as the orchestration backbone of the Maestro3 platform. Key capabilities include:

- **Multi-cloud resource management** — integrations with AWS, Azure, and other cloud providers via the M3 SDK.
- **Terraform infrastructure provisioning** — support for template-based and stack-based deployments using the M3 Terraform Engine.
- **AI-powered assistant (Maestro AI)** — Microsoft Teams bot integration with OpenAI/Azure AI backends, Jira and Confluence connectors.
- **Reporting & Email** — FreeMarker-based email templating with S3-backed template storage and rate-limited mail dispatch.
- **Secret management** — HashiCorp Vault integration for secure credential storage.
- **File management** — S3-compatible object storage via MinIO or AWS S3.
- **Job scheduling** — background job and schedule engine for async task execution.
- **JWT authentication** — token-based auth flow with a dedicated `/auth/login` endpoint.

---

## Architecture

The server follows a modular Maven multi-module structure. All modules share a common parent POM and are versioned together. Runtime dependencies are resolved via a managed BOM declared in the root POM.

```
m3-syndicate-server
├── application          # Spring Boot entry point, assembles all modules
├── integration          # API layer — controllers, DTOs, request/response models
├── management           # Business logic — service layer
├── entity               # Domain model — JPA/MongoDB entities
├── dao                  # Data access abstraction
│   ├── repository       # Repository interfaces
│   └── repository-mongodb  # MongoDB implementations
├── utils                # Shared utilities
├── reporting            # Email rendering and dispatch (FreeMarker + S3)
├── file-management      # File storage abstraction
│   ├── file-manager     # Core file manager interface
│   └── s3               # AWS S3 / MinIO implementation
├── secret-management    # Secret storage abstraction
│   ├── secret-manager   # Core secret manager interface
│   └── vault            # HashiCorp Vault implementation
└── maestro-ai           # AI assistant sub-system
    ├── core             # AI core services
    ├── external-api     # External AI API clients
    ├── redis            # Redis-backed session/cache
    ├── teams-integration  # Microsoft Teams bot
    └── atlassian-integration
        ├── jira         # Jira connector
        └── confluence   # Confluence connector
```

---

## Modules

| Module | Description |
|---|---|
| `application` | Runnable Spring Boot JAR; wires all modules together |
| `integration` | REST controllers and API contract definitions |
| `management` | Core business logic and service orchestration |
| `entity` | MongoDB document models and domain entities |
| `dao/repository` | Repository abstractions |
| `dao/repository-mongodb` | MongoDB-backed repository implementations |
| `utils` | Common utilities shared across modules |
| `reporting` | Email template rendering (FreeMarker) and mail sending |
| `file-management/file-manager` | File storage interface |
| `file-management/s3` | S3/MinIO storage implementation |
| `secret-management/secret-manager` | Secret storage interface |
| `secret-management/vault` | HashiCorp Vault implementation |
| `maestro-ai/core` | AI orchestration services |
| `maestro-ai/external-api` | External AI API integrations |
| `maestro-ai/redis` | Redis session management for AI flows |
| `maestro-ai/teams-integration` | Microsoft Teams bot (Bot Framework) |
| `maestro-ai/atlassian-integration/jira` | Jira integration |
| `maestro-ai/atlassian-integration/confluence` | Confluence integration |

---

## Prerequisites

| Requirement | Version |
|---|---|
| Java | 21+ |
| Maven | 3.8+ |
| Docker & Docker Compose | 20+ |
| MongoDB | 6+ |
| RabbitMQ | 3.x |
| HashiCorp Vault | 1.15+ |
| Redis (redis-stack) | 7.4+ |
| S3-compatible storage | MinIO or AWS S3 |

---

## Getting Started

### Clone the repository

```bash
git clone <repository-url>
cd m3-syndicate-server
```

### Build the project

```bash
mvn clean install -DskipTests
```

The runnable JAR is produced at:

```
application/target/syndicate-server-application.jar
```

---

## Configuration

The application is configured via environment variables and `application.properties`. The most important properties are listed below.

### Core

| Property | Description | Default |
|---|---|---|
| `server.servlet.context-path` | Base API context path | `/maestro/api` |
| `build.version` | Application version (injected at build time) | `@project.version@` |
| `environment.component` | Logical component name | _(empty)_ |

### Microsoft Teams Bot

| Property | Description |
|---|---|
| `ms.teams.bot.app.id` | Microsoft App ID for the Teams bot |
| `ms.teams.bot.app.secret` | Microsoft App secret for the Teams bot |

### Logging (Graylog)

| Property | Description | Default |
|---|---|---|
| `graylog.host` | Graylog host | _(empty)_ |
| `graylog.port` | Graylog GELF UDP port | `12201` |
| `graylog.level` | Minimum log level forwarded to Graylog | `ERROR` |

Full environment variable reference is available in `docker/_.env` and `docker/_backend.env`.

---

## Running with Docker

A complete local stack (application + dependencies) is provided via Docker Compose.

```bash
cd docker

# Copy and fill in environment files
cp _.env .env
cp _backend.env backend.env
# Edit .env and backend.env with your settings

# Start all services
docker-compose up -d
```

The server will be available at `http://localhost:8080/maestro/api`.

### Available Compose files

| File | Purpose |
|---|---|
| `docker-compose.yml` | Core stack: server, RabbitMQ, Vault, MinIO, Redis |
| `docker-compose.admin.yml` | Admin UI additional stack |
| `docker-compose.edu.yml` | Educational/demo environment |
| `docker-compose.monitoring.yml` | Monitoring stack (Prometheus + Grafana) |

---

## Building from Source

```bash
# Full build including tests
mvn clean verify

# Skip tests for a faster build
mvn clean install -DskipTests

# Build a specific module
mvn clean install -pl application -am -DskipTests
```

---

## API

All endpoints are exposed under the base path `/maestro/api`. Key endpoint groups:

| Group | Path | Description |
|---|---|---|
| Authentication | `/auth/login` | Obtain a JWT token |
| Version | `/version` | Application version info |
| Mail Templates | `/mail-templates` | Manage user mail templates |
| Mail Resources | `/mail-resources` | Retrieve shared mail template resources |
| Mail Sending | `/mail/send` | Send emails using registered templates |
| _(extension endpoints)_ | Dynamically declared by extensions | Custom extension-defined routes |

> **Note:** Full API documentation is available via the OpenAPI/Swagger endpoint when the server is running.

---

## License

This project is licensed under the **Apache License 2.0**. See the [LICENSE](LICENSE) file for details.
