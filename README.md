# Film Festival Submission Portal

RESTful Spring Boot backend for managing filmmaker profiles and film entry submissions for a film festival (Lab 02).

## Project Overview

The **Film Festival Submission Portal** enables filmmakers to register profiles with genre tags and submit film entries linked to their profile. It provides complete CRUD operations, full replacement (`PUT`), partial updates (`PATCH`), case-insensitive exact tag searches, owner-based listing lookups, input validation, and PostgreSQL persistence.

## Technologies Used

- **Java**: 17
- **Framework**: Spring Boot `4.1.2`
- **Build Tool**: Maven
- **Web**: Spring Web (`spring-boot-starter-webmvc`)
- **Persistence**: Spring Data JPA (`spring-boot-starter-data-jpa`) + Hibernate ORM
- **Database**: PostgreSQL (`org.postgresql:postgresql`)
- **Validation**: Jakarta Bean Validation (`spring-boot-starter-validation`)
- **Testing**: JUnit 5, Spring Boot Test, MockMvc (`spring-boot-starter-webmvc-test`)

## Project Architecture

The application follows a clean layered architecture under `edu.sst.filmfestivalsubmissionportal`:

- **`controller`**: HTTP request/response handling, validation triggers (`@Valid`), and status codes (`FilmmakerProfileController`, `FilmEntryController`). Controllers delegate all business logic to services and never expose JPA entities directly.
- **`service`**: Business rules, duplicate email checks, owner reference validation, tag normalization, transaction boundaries, and entity-to-DTO mapping (`FilmmakerProfileService`, `FilmEntryService`, `TagNormalizer`).
- **`repository`**: Spring Data JPA repositories with JPQL bound-parameter queries for complete, case-insensitive, distinct tag searches and owner lookups (`FilmmakerProfileRepository`, `FilmEntryRepository`).
- **`entity`**: JPA-managed domain models (`FilmmakerProfile`, `FilmEntry`) with identity-generated primary keys, a unique email constraint, `@ElementCollection` tag tables, and a unidirectional `@ManyToOne` owner relationship from `FilmEntry` to `FilmmakerProfile`.
- **`dto`**: Operation-specific request and response DTOs (`*CreateRequest`, `*ReplaceRequest`, `*PatchRequest`, `*Response`).

## Prerequisites

- **Java 17** (`temurin-17` or equivalent JDK 17)
- **Apache Maven 3.9+**
- **PostgreSQL 17** (or compatible PostgreSQL instance)

## Database Setup

1. Ensure PostgreSQL is running locally (default port `5432`).
2. Create the target database (and optional test database):

```sql
CREATE DATABASE film_festival_portal;
CREATE DATABASE film_festival_portal_test;
```

Tables (`filmmaker_profiles`, `filmmaker_profile_tags`, `film_entries`, `film_entry_tags`) and constraints (unique `email`, foreign key `owner_id`) are managed automatically via `spring.jpa.hibernate.ddl-auto=update`.

## Application Configuration

`src/main/resources/application.properties` uses environment variables so credentials are never hardcoded:

| Variable | Purpose | Default Fallback |
| --- | --- | --- |
| `DB_URL` | PostgreSQL JDBC connection URL | `jdbc:postgresql://localhost:5432/film_festival_portal` |
| `DB_USERNAME` | PostgreSQL username | _(empty — must be supplied if required by DB)_ |
| `DB_PASSWORD` | PostgreSQL password | _(empty — must be supplied if required by DB)_ |

For automated integration tests (`src/test/resources/application-test.properties`), `TEST_DB_URL` (default `jdbc:postgresql://localhost:5432/film_festival_portal_test`), `TEST_DB_USERNAME`, and `TEST_DB_PASSWORD` are used with `ddl-auto=create-drop`.

## How to Run the Project

```bash
export DB_URL=jdbc:postgresql://localhost:5432/film_festival_portal
export DB_USERNAME=your_pg_user
export DB_PASSWORD=your_pg_password

mvn clean compile
mvn spring-boot:run
```

To run the automated integration test suite:

```bash
export TEST_DB_USERNAME=your_pg_user
export TEST_DB_PASSWORD=your_pg_password
mvn test
```

## API Endpoints

### Filmmaker Profiles (`/api/profiles`)

| Method | Endpoint | Controller Method | Description |
| --- | --- | --- | --- |
| `POST` | `/api/profiles` | `create` | Create a new filmmaker profile (`201 Created`) |
| `GET` | `/api/profiles` | `findAll` | Retrieve all filmmaker profiles (`200 OK`) |
| `GET` | `/api/profiles/{id}` | `findById` | Retrieve a filmmaker profile by ID (`200 OK`) |
| `PUT` | `/api/profiles/{id}` | `replace` | Fully replace editable fields of a profile (`200 OK`) |
| `PATCH` | `/api/profiles/{id}` | `patch` | Partially update supplied fields of a profile (`200 OK`) |
| `GET` | `/api/profiles/search?tag=...` | `searchByTag` | Case-insensitive complete-tag search (`200 OK`) |

### Film Entries (`/api/listings`)

| Method | Endpoint | Controller Method | Description |
| --- | --- | --- | --- |
| `POST` | `/api/listings` | `create` | Create a new film entry (`201 Created`) |
| `GET` | `/api/listings` | `findAll` | Retrieve all film entries (`200 OK`) |
| `GET` | `/api/listings/{id}` | `findById` | Retrieve a film entry by ID (`200 OK`) |
| `PUT` | `/api/listings/{id}` | `replace` | Fully replace editable fields of a listing (`200 OK`) |
| `PATCH` | `/api/listings/{id}` | `patch` | Partially update supplied fields of a listing (`200 OK`) |
| `GET` | `/api/listings/search?tag=...` | `searchByTag` | Case-insensitive complete-tag search (`200 OK`) |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | Retrieve all listings belonging to an existing filmmaker (`200 OK`) |

## Sample Request and Response JSON

### Create Filmmaker Profile (`POST /api/profiles`)

Request:

```json
{
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```

Response (`201 Created`):

```json
{
  "id": 1,
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "tags": ["documentary"]
}
```

### Patch Filmmaker Profile (`PATCH /api/profiles/1`)

Request:

```json
{
  "bio": "Independent documentary and essay filmmaker"
}
```

Response (`200 OK`):

```json
{
  "id": 1,
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary and essay filmmaker",
  "tags": ["documentary"]
}
```

### Create Film Entry (`POST /api/listings`)

Request:

```json
{
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market.",
  "tags": ["short-film"],
  "ownerId": 1
}
```

Response (`201 Created`):

```json
{
  "id": 1,
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market.",
  "tags": ["short-film"],
  "ownerId": 1
}
```

## DTO Design Decisions

- **Separation of API contracts and persistence models**: Controllers accept `*CreateRequest`, `*ReplaceRequest`, and `*PatchRequest` DTOs and return `*Response` DTOs; JPA entities are never exposed directly.
- **Explicit owner reference**: `FilmEntryCreateRequest`, `FilmEntryReplaceRequest`, `FilmEntryPatchRequest`, and `FilmEntryResponse` carry `ownerId` rather than nested entity graphs, keeping payloads flat and avoiding lazy-serialization issues.
- **Validation boundaries**: Creation and replacement DTOs enforce `@NotBlank` / `@NotNull` / `@Email` on required fields (`name`, `email` for profiles; `title`, `ownerId` for film entries), while patch DTOs allow `null` (omitted) fields and reject blank strings or invalid formats when a value is supplied.

## PUT and PATCH Behaviour

- **`PUT` (Replace)**: Replaces the complete editable state of the resource. All mandatory fields (`name`, `email` on profiles; `title`, `ownerId` on listings) are required. Optional fields omitted or passed as `null` (`bio`, `synopsis`, `tags`) reset to `null` / empty `[]`. The generated `id` is preserved, email uniqueness is checked against other profiles, and `ownerId` is validated against existing filmmaker profiles.
- **`PATCH` (Partial Update) & Null-Handling Policy**:
  - `null` fields in `FilmmakerProfilePatchRequest` and `FilmEntryPatchRequest` are treated as **not supplied** and preserve the existing stored values without overwriting them with Java defaults.
  - Supplying an empty or whitespace-only string for required fields (`name`, `email`, `title`) or an invalid email is rejected with `400 Bad Request`.
  - Supplying an empty list `[]` for `tags` explicitly clears existing tags; omitting `tags` (`null`) preserves them.

## HTTP Status Codes

| Status Code | Meaning |
| --- | --- |
| `201 Created` | Resource created (`POST /api/profiles`, `POST /api/listings`) |
| `200 OK` | Successful reads, searches (including empty `[]` results), `PUT`, and `PATCH` |
| `400 Bad Request` | Validation failures (missing/blank required fields, invalid email, blank tags, negative IDs) |
| `404 Not Found` | Missing filmmaker profile, film entry, or owner ID |
| `409 Conflict` | Duplicate filmmaker contact email (case-insensitive) |

## Verification and Testing Results

- **Postman / API Collection**: See [postman_collection.json](postman_collection.json) for an importable Postman v2.1 collection covering all profile, listing, search, owner-lookup, and error/validation requests.
- **Automated Integration Tests (`mvn test`)**: `FilmFestivalPortalIntegrationTest` runs `3` comprehensive end-to-end integration test suites (`Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`) against PostgreSQL (`film_festival_portal_test`) covering profile CRUD, listing CRUD, owner association, case-insensitive complete tag matching, partial-substring non-matching, validation (`400`), missing resources (`404`), and duplicate emails (`409`).
- **Live HTTP & Restart Persistence Verification**: Verified against a live `spring-boot:run` instance backed by PostgreSQL (`film_festival_portal_test`) via HTTP requests:
  - Profile lifecycle (`Mira Sen`), listing lifecycle (`Night Market`), `PUT` vs single-field `PATCH` preservation, case-insensitive exact tag searches (`documentary` / `DOCUMENTARY`, `short-film` / `SHORT-FILM`), empty results for partial substrings (`doc`, `short`) and nonexistent tags (`200 OK []`), duplicate email (`409`), unknown profile/listing/owner lookups (`404`), and validation failures (`400`).
  - Stopped and restarted the Spring Boot application against the same database and confirmed `GET /api/profiles/1` and `GET /api/listings/1` returned the persisted records (`200 OK`).
