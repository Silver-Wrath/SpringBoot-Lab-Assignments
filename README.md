# Volunteer Shift Hub (Spring Boot / Lab 02)

A Spring Boot REST API for managing **OrganizerProfile** and **VolunteerShift** records using layered controllers, services, DTOs, and Spring Data JPA repositories backed by a relational database.

---

## 1. Setup & Database Instructions

### Prerequisites
- **Java 17+**
- **Maven 3.9+** (or IDE Maven wrapper)

### Relational Database Configuration
By default, `src/main/resources/application.properties` uses a **file-backed H2 relational database** (`./data/volunteershifthub.mv.db`) with `spring.jpa.hibernate.ddl-auto=update`. Records persist across application restarts with zero external setup.

To connect to PostgreSQL instead, update `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/volunteershifthub
spring.datasource.driverClassName=org.postgresql.Driver
spring.datasource.username=postgres
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

### Run & Test
```bash
# Run integration tests
mvn test

# Start the Spring Boot server on http://localhost:8080
mvn spring-boot:run
```

---

## 2. Architecture & Package Layout

- `edu.sst.volunteershifthub.VolunteerShiftHubApplication` — Spring Boot entry point
- `edu.sst.volunteershifthub.entity` — `OrganizerProfile`, `VolunteerShift` (`@ManyToOne` -> `OrganizerProfile`)
- `edu.sst.volunteershifthub.repository` — `OrganizerProfileRepository`, `VolunteerShiftRepository` with custom JPQL `findDistinctByTag` and derived `findByEmailIgnoreCase` / `findByOwner_Id`
- `edu.sst.volunteershifthub.dto` — Separate `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` DTOs for both modules
- `edu.sst.volunteershifthub.service` — `OrganizerProfileService`, `VolunteerShiftService`
- `edu.sst.volunteershifthub.controller` — `OrganizerProfileController` (`/api/profiles`), `VolunteerShiftController` (`/api/listings`)

---

## 3. DTO & Update Rules

### Separate DTOs per Operation
- `CreateRequest` & `ReplaceRequest`: All editable fields (`organizationName`, `email`, `mission`, `causes` / `title`, `description`, `causeTags`, `organizerId`) are required and validated with Jakarta Bean Validation (`@NotBlank`, `@Email`, `@NotEmpty`, `@NotNull`).
- `PatchRequest`: All fields are optional so clients can send only the fields to modify.
- `Response`: Exposes persisted `id` and clean scalar/collection fields without leaking JPA entities or lazy proxies.

### How `PUT` vs `PATCH` and Explicit `null` Are Handled
- **`PUT /api/profiles/{id}` & `PUT /api/listings/{id}`**: Supplies the full editable state. Every required field must be non-blank/non-empty; generated `id` is preserved.
- **`PATCH /api/profiles/{id}` & `PATCH /api/listings/{id}`**: Updates only supplied non-null fields and preserves all other existing fields.
- **Explicit `null` in `PATCH`**: Because all core domain attributes are required (`nullable = false`), omitted fields and explicit `null` values in a `PATCH` payload are treated as **unchanged** (existing database values are preserved). Supplying an empty/blank string (`""` or `"   "`), an invalid email, or an empty tag list returns **`400 Bad Request`**. To replace the full tag list or state, use `PUT`.

---

## 4. Endpoint Examples

### Profiles (`/api/profiles`)

- **POST `/api/profiles`** (`201 Created`)
```json
{
  "organizationName": "River Cleanup Collective",
  "email": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]
}
```
- **GET `/api/profiles`** (`200 OK`) — returns array of `OrganizerProfileResponse`
- **GET `/api/profiles/{id}`** (`200 OK` / `404 Not Found`)
- **PUT `/api/profiles/{id}`** (`200 OK` / `400` / `404` / `409`)
- **PATCH `/api/profiles/{id}`** (`200 OK` / `400` / `404` / `409`)
```json
{
  "mission": "Organizes weekly riverside cleanups"
}
```
- **GET `/api/profiles/search?tag=EnViRoNmEnT`** (`200 OK` / `400`) — case-insensitive exact tag match, distinct results

### Listings (`/api/listings`)

- **POST `/api/listings`** (`201 Created` / `400` / `404` if `organizerId` missing)
```json
{
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "causeTags": ["cleanup"],
  "organizerId": 1
}
```
- **GET `/api/listings`** (`200 OK`)
- **GET `/api/listings/{id}`** (`200 OK` / `404`)
- **PUT `/api/listings/{id}`** (`200 OK` / `400` / `404`)
- **PATCH `/api/listings/{id}`** (`200 OK` / `400` / `404`)
- **GET `/api/listings/search?tag=ClEaNuP`** (`200 OK` / `400`)
- **GET `/api/listings/by-owner/{ownerId}`** (`200 OK` / `404` if owner profile missing)

---

## 5. Verification Checklist

1. **Create & Persist**: `POST /api/profiles` and `POST /api/listings` return `201 Created` with DTO payloads; records survive server restart via file-backed H2.
2. **PUT vs PATCH**: `PUT` replaces full editable state; `PATCH` updates only supplied fields while preserving untouched fields and generated IDs.
3. **Case-Insensitive Distinct Tag Search**: `GET /api/profiles/search?tag=EnViRoNmEnT` and `GET /api/listings/search?tag=ClEaNuP` match exact tags case-insensitively and return `[]` when unmatched.
4. **Owner Lookup**: `GET /api/listings/by-owner/{ownerId}` verifies owner existence first (`404` for unknown owner, `[]` for valid owner with zero shifts).
5. **Error Statuses**: `400` for invalid input/blank tag, `404` for missing profile/listing/owner, `409` for duplicate contact email (case-insensitive).
6. **Postman Collection**: Import `postman_collection.json` from the repository root to execute every endpoint and verification check.
