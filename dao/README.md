# dao

## Purpose

Data Access Object layer — parent module for persistence abstractions and implementations.

## Sub-modules

| Module | Description |
|--------|-------------|
| `repository` | Repository interfaces and abstractions |
| `repository-mongodb` | MongoDB-based repository implementations |

## Responsibilities

- Defines persistence interfaces decoupled from specific database technology.
- Provides MongoDB implementations via Spring Data.

