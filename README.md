# Film Festival Submission Portal

Base Spring Boot Maven project for **Lab 02 — Film Festival Submission Portal**.

## Tech Stack

- **Java**: 17
- **Build Tool**: Maven
- **Framework**: Spring Boot (`4.1.2`)
- **Dependencies**:
  - Spring Web (`spring-boot-starter-webmvc`)
  - Spring Data JPA (`spring-boot-starter-data-jpa`)
  - Validation (`spring-boot-starter-validation`)
  - PostgreSQL Driver (`org.postgresql:postgresql`)

## Current Status

**Project Initialization Only (Lab 02 Base Structure)**

- Base package `edu.sst.filmfestivalsubmissionportal` and `FilmFestivalSubmissionPortalApplication` entry point created.
- Placeholder packages (`entity`, `controller`, `service`, `repository`, `dto`) and empty class/interface skeletons created.
- `application.properties` configured with the application name and environment-variable-backed PostgreSQL placeholders (no hardcoded credentials).
- Business logic, REST endpoints, JPA entity mappings/relationships, repository methods, DTO fields, and validations are intentionally not implemented yet.

## Running the Project

```bash
mvn clean compile
mvn spring-boot:run
```

Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables before connecting to a live PostgreSQL instance.
