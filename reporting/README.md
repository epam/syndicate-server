# reporting

## Purpose

Email processing and reporting module.

## Responsibilities

- Inbound email reception and MIME parsing.
- Email rendering and template management.
- Report generation and sending.
- Attachment handling and storage integration.
- SQS/queue-based message listening for async email processing.

## Package Structure

| Package | Description |
|---------|-------------|
| `client` | External service clients |
| `config` | Module configuration |
| `handler` | Email and event handlers |
| `listener` | Message queue listeners |
| `model` | Reporting domain models |
| `processor` | Report processors |
| `rendering` | Email/template rendering |
| `sender` | Email sending services |
| `service` | Core reporting services |
| `storage` | Attachment storage |

