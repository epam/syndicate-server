# Architecture Overview

## System Context

M3 Syndicate Server is a multi-module Java platform that provides:

- **Cloud resource management** — orchestrating instances, agents, volumes, credentials, and Terraform/OpenTofu via the M3 SDK.
- **AI-powered support bot (Syndi)** — Microsoft Teams integration for issue tracking, support scheduling, and LLM-assisted responses.
- **Reporting and email processing** — inbound/outbound email handling, template rendering, and queue-based async processing.

## Technology Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 3.5 |
| Database | MongoDB |
| Secret Store | HashiCorp Vault |
| Object Storage | S3 (MinIO / AWS S3) |
| Message Broker | RabbitMQ, AWS SQS |
| Cache / Vector Store | Redis Stack |
| AI | Spring AI, Azure OpenAI, OpenAI |
| Bot Framework | Microsoft Bot Framework |
| Issue Tracker | Jira (REST API) |
| Knowledge Base | Confluence (REST API) |
| IaC | OpenTofu / Terraform |
| Build | Maven |
| Containerization | Docker Compose |

## Module Dependency Diagram

```
                          ┌─────────────────┐
                          │   application   │  (Spring Boot main)
                          └────────┬────────┘
               ┌───────────┬──────┼──────┬───────────┬──────────┐
               ▼           ▼      ▼      ▼           ▼          ▼
        ┌─────────┐  ┌─────────┐  │  ┌────────┐  ┌──────┐  ┌──────┐
        │  chef   │  │reporting│  │  │maestro-│  │ vault│  │repo- │
        └─────────┘  └────┬────┘  │  │  ai    │  └──┬───┘  │mongo │
                          │       │  └───┬────┘     │      └──┬───┘
                          │       │      │          │         │
                          ▼       ▼      ▼          ▼         ▼
                    ┌───────────────────────────────────────────────┐
                    │              integration                       │
                    └──────────────────┬────────────────────────────┘
                                      │
                    ┌─────────────┬────┴─────┬──────────────┐
                    ▼             ▼          ▼              ▼
             ┌───────────┐ ┌──────────┐ ┌────────┐ ┌────────────┐
             │management │ │  entity  │ │  utils │ │file-manager│
             └─────┬─────┘ └──────────┘ └────────┘ └────────────┘
                   │
                   ▼
            ┌────────────┐
            │ repository │  (DAO interfaces)
            └────────────┘
```

## Module Responsibilities

### Core Platform

| Module | Responsibility |
|--------|---------------|
| **application** | Spring Boot entry point; assembles all modules into a deployable JAR |
| **integration** | REST API controllers, request routing, security, service orchestration |
| **management** | Cloud resource lifecycle: instances, agents, credentials, Terraform, scheduling, rate limiting |
| **entity** | Domain model (MongoDB documents): agents, instances, users, schedules, security, terraform |
| **utils** | Shared utilities |

### Data & Storage

| Module | Responsibility |
|--------|---------------|
| **dao/repository** | Persistence interfaces (DAOs) for all domain entities |
| **dao/repository-mongodb** | MongoDB implementations of the DAO interfaces |
| **secret-management/secret-manager** | Secret storage abstraction |
| **secret-management/vault** | HashiCorp Vault implementation |
| **file-management/file-manager** | File storage abstraction |
| **file-management/s3** | S3-compatible (MinIO/AWS) implementation |

### AI & Bot

| Module | Responsibility |
|--------|---------------|
| **maestro-ai/core** | Bot command processing, LLM integration, scheduling, vector search |
| **maestro-ai/teams-integration** | MS Teams bot connector |
| **maestro-ai/external-api** | External API contracts and DTOs |
| **maestro-ai/redis** | Redis vector store for RAG |
| **maestro-ai/atlassian-integration/jira** | Jira ticket CRUD |
| **maestro-ai/atlassian-integration/confluence** | Confluence knowledge base |

### Operational

| Module | Responsibility |
|--------|---------------|
| **reporting** | Email handling (inbound/outbound), templates, queue listeners |
| **chef** | Chef-based infrastructure provisioning |

## Data Flow

### API Request Flow

```
Client → REST API (integration) → Request Processor → Management Service → DAO → MongoDB
                                                    → Vault (secrets)
                                                    → S3 (files)
                                                    → RabbitMQ (async agents)
```

### AI Bot Flow

```
MS Teams → Teams Integration → Bot Command Processor (core)
                                    │
                                    ├──→ LLM (Azure OpenAI / OpenAI)
                                    ├──→ Redis (vector search / RAG)
                                    ├──→ Jira (ticket management)
                                    └──→ Confluence (knowledge base)
```

### Email Flow

```
SQS Queue → Reporting Listener → MIME Parser → Issue Creation (Jira)
                                             → Template Rendering → Email Send
```

## Infrastructure (Docker Compose)

The `docker/` directory provides a local development environment:

| Service | Purpose |
|---------|---------|
| `syndicate-opensource` | Application server (Spring Boot JAR) |
| `rabbitmq` | Message broker for async agent communication |
| `vault` | Secret storage (local mode, file backend) |
| `minio` | S3-compatible object storage |
| `redis` | Cache + vector store (Redis Stack) |

Debug mode is available via `docker-compose.debug.yml` overlay (JDWP on port 4000).

## Key Design Decisions

1. **Multi-module Maven structure** — clear separation of concerns; modules can evolve independently.
2. **Repository pattern** — DAO interfaces in `repository`, implementations in `repository-mongodb`; allows swapping persistence backends.
3. **Abstract secret/file managers** — `secret-manager` and `file-manager` define interfaces; `vault` and `s3` are implementations.
4. **Spring AI integration** — uses Spring AI abstraction for LLM providers (OpenAI, Azure OpenAI), enabling model swaps via configuration.
5. **Java Module System** — `module-info.java` files enforce encapsulation boundaries between AI sub-modules.

## Configuration

Application configuration is driven by environment variables (see `docker/_backend.env`). Key groups:

- **Database**: `SPRING_DATA_MONGODB_*`
- **Vault**: `VAULT_URI`, `VAULT_TOKEN`
- **AI**: `SPRING_AI_OPENAI_*`, `SPRING_AI_AZURE_OPENAI_*`
- **Messaging**: `RABBITMQ_*`, `AWS_SQS_*`
- **Bot**: `MS_TEAMS_BOT_*`
- **Storage**: `AWS_ACCESSKEY`, `AWS_SECRETKEY`, `AWS_URL`
- **Jira**: `JIRA_URL`, `JIRA_USER`, `JIRA_TOKEN`

