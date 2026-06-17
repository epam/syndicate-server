# secret-management

## Purpose

Parent module for secret storage abstractions and implementations.

## Sub-modules

| Module | Description |
|--------|-------------|
| `secret-manager` | Secret management interfaces and contracts |
| `vault` | HashiCorp Vault implementation |

## Responsibilities

- Abstracts secret read/write operations behind a common interface.
- Provides a Vault-backed implementation for storing and retrieving application secrets.

