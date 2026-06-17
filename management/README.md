# management

## Purpose

Core business logic module for cloud resource and infrastructure management.

## Responsibilities

- Agent, instance, volume, and shape management.
- Terraform/OpenTofu orchestration.
- Credential and SSH key management.
- Scheduling and multithreading support.
- Audit logging and reporting processors.
- PaaS and extension management.
- Rate limiting (e.g., `SlidingWindowRateLimiter`).

## Package Structure

| Package | Description |
|---------|-------------|
| `agent` | Agent lifecycle management |
| `api` | Internal API contracts |
| `application` | Application-level services |
| `config` | Module configuration |
| `credential` | Credential storage and retrieval |
| `instance` | VM/instance operations |
| `terraform` | OpenTofu/Terraform integration |
| `schedule` | Task scheduling |
| `service` | Core business services |
| `multithreading` | Async and parallel processing utilities |

