# Contributing to m3-syndicate-server

Thank you for your interest in contributing! This document provides guidelines for contributing to the project.

## Getting Started

1. Fork the repository on GitHub.
2. Clone your fork locally.
3. Create a feature branch from `main`.
4. Make your changes.
5. Submit a pull request.

## Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose

## Building the Project

```bash
mvn clean install
```

## Running Locally

```bash
cd docker
docker compose up
```

For debug mode (JDWP on port 4000):

```bash
cd docker
docker compose -f docker-compose.yml -f docker-compose.debug.yml up
```

## Development Guidelines

- Follow existing code style and conventions.
- Write unit tests for new non-trivial logic (JUnit 5).
- Keep commits focused — one logical change per commit.
- Write clear commit messages.
- Update documentation if your change affects public APIs or configuration.

## Pull Request Process

1. Ensure your branch is up to date with `main`.
2. Verify the build passes: `mvn clean verify`.
3. Provide a clear description of what the PR does and why.
4. Link related issues if applicable.
5. A maintainer will review your PR and may request changes.

## Reporting Bugs

Please open a GitHub Issue with:
- A clear title and description.
- Steps to reproduce.
- Expected vs. actual behavior.
- Environment details (OS, Java version, etc.).

## Suggesting Features

Open a GitHub Issue or start a GitHub Discussion describing:
- The problem you want to solve.
- Your proposed solution or approach.
- Any alternatives you considered.

## Code of Conduct

This project follows the [Contributor Covenant Code of Conduct](CODE_OF_CONDUCT.md). By participating, you are expected to uphold this code.

## Questions?

If you have questions, please open a GitHub Discussion on the repository. We do not have a dedicated mailing list at this time.

