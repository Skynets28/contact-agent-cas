# Repository Guidelines

## Project Structure & Module Organization

This repository contains the CAS Infraestructura contact agent backend and its planning documents. Root-level files `01-agent-vision.md` through `09-codex-instructions.md` describe product scope, conversation flow, data model, architecture, API contracts, and backlog; read them before changing behavior. Application code lives under `src/main/java/com/cas/contact_agent_cas`, with `ContactAgentCasApplication` as the Spring Boot entry point. Runtime configuration is in `src/main/resources/application.yaml`. Tests mirror the main package under `src/test/java/com/cas/contact_agent_cas`.

## Build, Test, and Development Commands

Use the Maven wrapper so contributors run the same Maven version:

- `./mvnw spring-boot:run` starts the local Spring Boot service.
- `./mvnw test` runs the JUnit/Spring Boot test suite.
- `./mvnw clean package` compiles, tests, and builds the application artifact under `target/`.

The project targets Java 21 and Spring Boot 3.5.x. Install a Java 21 JDK before running Maven commands.

## Coding Style & Naming Conventions

Follow standard Java and Spring conventions. Use 4-space indentation, descriptive class names, and package names under `com.cas.contact_agent_cas`. Name Spring components by role, for example `LeadController`, `LeadService`, `LeadRepository`, and `LeadEntity`. Keep configuration in YAML and use kebab-case for application property keys. Prefer constructor injection for dependencies and validation annotations for request DTOs.

## Testing Guidelines

Tests use `spring-boot-starter-test`, including JUnit Jupiter and Spring Boot test utilities. Place tests in the matching package under `src/test/java`. Name test classes after the unit or slice under test, such as `LeadServiceTests` or `LeadControllerTests`. Use `@SpringBootTest` only for full context checks; prefer focused unit or MVC tests for business logic and API behavior. Run `./mvnw test` before opening a pull request.

## Commit & Pull Request Guidelines

Git history is not available in this sandbox, so no repository-specific commit convention can be confirmed. Use concise, imperative commit subjects such as `Add lead intake endpoint` or `Document agent prompt rules`. Pull requests should include a short summary, linked issue or backlog item when applicable, test evidence (`./mvnw test` output), and notes for configuration, database, or API contract changes.

## Security & Configuration Tips

Do not commit secrets, API tokens, SMTP credentials, or database passwords. Keep environment-specific values outside `application.yaml` or inject them through environment variables and deployment configuration. Document required new properties in the PR description and update relevant architecture or API docs when behavior changes.
