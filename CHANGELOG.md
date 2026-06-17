# Changelog
All notable changes to this project will be documented in this file.

## [1.11.0] - 2026-06-12
### Added
- **Chef Integration** — new `chef` module with full autoconfiguration support: REST endpoints for certificate bundle 
delivery and state reporting, MongoDB-backed DAOs, S3-backed file service, Vault-backed secret management, 
and adapters to internal region/tenant services.
- **RabbitMQ Dynamic Integration** — support for registering additional RabbitMQ connections and listeners at 
runtime from database-stored configuration, with per-integration thread pool sizing and Vault-resolved credentials.
- **Vault Secret Managers** — added `IChefSecretManager` and `IRabbitMqSecretManager` with Vault-backed implementations 
for Chef and RabbitMQ credentials.
- **Platform Service Entry Variables API** — new `DESCRIBE_PLATFORM_SERVICE_ENTRY_SECRETS` action to retrieve Terraform 
stack variables for a platform service entry, with owner validation and Vault resolution for sensitive values.
- **Volume Describe API** — implemented `describeVolumes` in `IVolumeManagementService`; `DescribeVolumeProcessor` now 
returns real data instead of `null`.
- **`Instance` entity** — added `instanceName`, `privateIp`, `publicIp`, `privateDnsName`, and `publicDnsName` fields.

### Changed
- **CADF Instance Processing** — instance create/update now persists network fields and instance name from CADF events; 
VMware instances trigger tag sync and Chef databag updates on CADF update events; Chef node cleanup is triggered on instance delete.
- **Instance Run** — Chef init script is generated and a server-side UUID is assigned per run when Chef is enabled; 
autoconfiguration post-processing is invoked after the agent call; VMware tag updates are deferred to CADF audit processing.
- **Security** — `/v3/**` and `/chef/**` are now public endpoints; only extension endpoints require authentication.
- **Authentication** — added structured `[AUTH]` warn/debug logging across `AccessSecretKeyAuthService`, `SdkCredentialsProvider`, 
and `JwtTokenFilter` for improved observability.

## [1.10.0] - 2026-05-13
### Added
- Added `CODE_OF_CONDUCT.md` (Contributor Covenant v3.0).
- Added `CONTRIBUTING.md` with build/run instructions and contribution guidelines.
- Added `SECURITY.md` with vulnerability reporting policy.
- Added `NOTICE` file with copyright information.
- Added `docs/architecture.md` with system overview, module diagram, and data flows.
- Added module-level `README.md` files for all major modules.
- Added `docker/docker-compose.debug.yml` for optional remote debugging.

### Changed
- Removed JDWP debug agent and port 4000 from the default `docker-compose.yml`.
- Fixed grammar in user-facing messages and changelog entries.
- Fixed typos in environment configuration (`M3_RESOURCE_PREFIX`, `SPRING_AI_OPENAI_API_KEY`, `Mongo Atlas`).
- Removed duplicate `SPRING_CLOUD_AWS_SQS_ENABLED` declaration in `_backend.env`.

## [1.9.0] - 2026-04-22
### Changed
- Fixed bugs and vulnerabilities from SonarQube analysis.
- Added LICENSE file to the project root with Apache License 2.0 text.
- Updated copyright header in all source files to reflect the new license and current year.

## [1.8.0] - 2026-04-17
### Added
- Support new application type for Azure credentials.

## [1.7.0] - 2026-03-18
### Added
- Added support for extension-owned system Terraform templates.

### Changed
- Upgraded dependency versions:
    - *m3-terraform-engine* to version *0.1.24*.

## [1.6.0] - 2026-02-13
### Added
- Added support for storing Terraform CLI error messages in template and stack database documents.

### Changed
- Removed custom version properties for Jackson, JUnit, and Mockito dependencies to use versions managed by Spring Boot BOM.
- Upgraded dependency versions:
  - *m3-cadf* to version *4.160.00*.
  - *m3-sdk* to version *4.160.00*.
  - *m3-job-engine* to version *0.2.0*.
  - *m3-schedule-engine* to version *0.2.0*.
  - *m3-terraform-engine* to version *0.1.23*.
  - *spring-boot-dependencies* BOM to version *3.5.9*.
  - *spring-vault-core* to version *3.2.0*.
  - *software.amazon.awssdk* BOM to version *2.41.5*.

## [1.5.0] - 2025-11-04
### Added
- Upgraded the *m3-terraform-engine* library to version *0.1.20*.
- Introduced a mechanism for extensions to declare their own endpoints.
- Added dynamic endpoint handling for extensions in server API to support flexible routing of extension-defined endpoints.

### Changed
- Updated extension info DB synchronization to use hash comparison instead of separate fields.

## [1.4.1] - 2025-10-07
### Added
- Upgraded the *m3-terraform-engine* library to version *0.1.19*.

## [1.4.0] - 2025-07-24
### Added
- Added support for handling email receiving operations.
- Added rate limiting to prevent mail sender throttling.
- Upgraded the *m3-terraform-engine* library to version *0.1.17*.
- Added support for specifying a template description in the CADF data payload when creating a Terraform template.

## [1.3.0] - 2025-06-11
### Added
- **Reporting Module**:
    - Added support for handling email sending operations.
    - Integrated FreeMarker Template Library (FTL) rendering capability with a custom template loader to fetch templates stored in Amazon S3.
- **API Configuration**:
    - Implemented global exception handling across API endpoints.
- **Authentication**:
    - Added support for JWT-based authentication flow with a `/auth/login` endpoint to obtain temporary JWTs.
- **User Mail Template Management**:
    - Added API endpoint for managing user-specific mail templates.
- **Shared Resources**:
    - Added API endpoint for retrieving shared mail template system resources.
- **Mail Sending API**:
    - Added API endpoint to send emails using registered user mail templates.