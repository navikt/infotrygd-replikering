# AGENTS.md for infotrygd-replikering

`infotrygd-replikering` overvåker replikering av Infotrygd-tabeller og eksponerer forsinkelse som Prometheus-metrikker.

## Teknologistakk

Prosjektet bruker Kotlin, Java, Spring Boot og Maven. Se [pom.xml](pom.xml) for versjoner og avhengigheter.

- Oracle med OJDBC, HikariCP og JPA/Hibernate
- `token-validation-spring` for validering av tokener fra Azure AD
- Micrometer for Prometheus-metrikker
- Springdoc/OpenAPI for Swagger

## Bygg og test

```bash
mvn test        # Kjør tester
mvn verify      # Bygg og kjør alle byggsjekker, inkludert tester
mvn package     # Bygg pakken, med tester
```

## Project Structure

```text
mock-oidc/          # Lokal mock-OIDC-server for utvikling uten Azure AD
nais/               # Nais-manifest (app, dev, prod, alerts)
src/
  main/kotlin/no/nav/historisk/innsyn/
    config/         # DatasourceConfig, SecurityConfiguration
    exception/      # Feilkoder og exception-typer
    model/          # Domenemodeller og value objects (TabellRef, Ready, osv.)
    repository/     # ReplikeringsstatusRepository (JDBC)
    rest/           # controller/ (inkl. ExceptionHandler), SwaggerInfo
    service/        # ReplikeringsstatusService, TilgangskontrollService
    utils/          # Hjelpefunksjoner
    Application.kt  # Spring Boot entry point
    Profiles.kt     # Spring-profiler (noauth, osv.)
    SwaggerConfig.kt
  test/             # Integrasjons- og enhetstester
```

## Environment Variables

| Variabel | Beskrivelse |
|----------|-------------|
| `APP_DATASOURCE_URL` | Oracle JDBC URL (valgfri, overstyrer Vault-fil `jdbc_url`) |
| `APP_DATASOURCE_USERNAME` | DB-bruker (valgfri, overstyrer Vault-fil `username`) |
| `APP_DATASOURCE_PASSWORD` | DB-passord (valgfri, overstyrer Vault-fil `password`) |
| `APP_DEFAULT_SCHEMA` | Standardschema for HikariCP og Hibernate |
| `APP_GRUPPE_ADMIN` | Azure AD-gruppe for admin-tilgang |
| `APP_AUDIT_HOST` | Syslog-host for audit |
| `APP_AUDIT_PORT` | Syslog-port for audit |
| `APP_DDL_AUTO` | Hibernate DDL-strategi (default: `validate`) |
| `NAIS_APP_NAME` | Applikasjonsnavn (default: `infotrygd-replikering`) |

## Lokal utvikling

Start mock-OIDC i én terminal. Profilen `dev` bruker mock-OIDC på port 8102 til tokenvalidering:

```bash
docker compose up mock-oidc
```

Kjør demokommandoen fra reporoten i en annen terminal. Den starter `DevMain.kt` med profilene `dev`, `demoData` og `debug-sql`, og Oracle i Testcontainers:

```bash
APP_DEFAULT_SCHEMA=test make backend-demo
```

## Git Workflow

Create a short-lived branch for each change from `master`.
Keep the branch focused on a single task and update it with the latest `master` before merging.
Merge changes through a pull request after tests pass and required review is complete.

## Boundaries

### ✅ Always

- Follow existing code patterns in the project
- Validate all external input

### ⚠️ Ask First

- Changing authentication mechanisms
- Adding new dependencies
- Modifying database schema

### 🚫 Never

- Commit secrets or credentials
- Skip input validation on external boundaries
