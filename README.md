# Event Registration System

- **Student Name:** Abdullah Zia
- **Reg. Number:** 2023050
- **Section / Program:** F(SE)

Minimal multi-module Java 17 Maven project demonstrating concurrency, Producer-Consumer processing, TDD (Red-Green-Refactor), automated JUnit 5 testing, JaCoCo/SonarQube configuration, and GitHub Actions CI.

## Modules

| Module | Responsibility |
| --- | --- |
| `session-management` | `Session` and `SessionManager` — stores sessions and enforces capacity with a fair `Semaphore` |
| `registration-records` | `RegistrationRecord` and `RecordStore` — atomic duplicate detection and thread-safe record log |
| `participant-registration` | `RegistrationRequest`, `RegistrationService` (`BlockingQueue` + `ExecutorService` + `CompletableFuture`), and `Main` demo |

## Build & Test

```bash
mvn clean verify
```

Runs compilation, all JUnit 5 tests (13 tests total), JAR packaging, and JaCoCo coverage report generation (`target/site/jacoco/jacoco.xml` in each module, referenced by `sonar-project.properties`).

## Run Concurrent Demo

```bash
java -cp "participant-registration/target/classes;session-management/target/classes;registration-records/target/classes" edu.university.eventreg.registration.Main
```

*(On Linux/macOS replace `;` with `:`.)*

## TDD & Git Workflow

- `feature/session-management`: developed using `[TDD-RED]` -> `[TDD-GREEN]` -> `[TDD-REFACTOR]` commits and merged into `main`
- `feature/registration-records`: implemented and merged into `main`
- `feature/participant-registration`: implemented and merged into `main`
- `ci/github-actions`: added `.github/workflows/ci.yml` and `README.md`

## Code Quality (SonarQube)

`sonar-project.properties` is configured for all three modules with JaCoCo XML coverage paths. Run `sonar-scanner` after `mvn clean verify` against your SonarQube/SonarCloud server.
