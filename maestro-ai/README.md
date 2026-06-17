# maestro-ai

## Purpose

AI-powered support bot module (Syndi) for MS Teams, integrating with Jira, Confluence, and LLM providers.

## Sub-modules

| Module | Description |
|--------|-------------|
| `core` | Bot logic, command processing, scheduling, LLM integration |
| `external-api` | External API contracts and DTOs |
| `teams-integration` | Microsoft Teams bot integration |
| `redis` | Redis-based vector store and caching |
| `atlassian-integration/jira` | Jira ticket management |
| `atlassian-integration/confluence` | Confluence knowledge base integration |
| `healthcheck` | Bot health monitoring |

## Responsibilities

- Processes user commands via MS Teams (private and group chat).
- Creates and manages support tickets in Jira.
- Provides AI-assisted responses using RAG (Retrieval-Augmented Generation).
- Manages support schedules, chat modes, and issue lifecycle.
- Handles inbound email-to-ticket bridging.

## Key Configuration

| Property | Description |
|----------|-------------|
| `SPRING_AI_OPENAI_API_KEY` | OpenAI / DIAL API key |
| `SPRING_AI_AZURE_OPENAI_*` | Azure OpenAI configuration |
| `JIRA_URL`, `JIRA_USER`, `JIRA_TOKEN` | Jira connection |
| `MS_TEAMS_BOT_*` | Teams bot credentials |

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for version history.

