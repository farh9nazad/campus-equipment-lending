# Campus Equipment Lending (Lab 02)

Spring Boot REST API foundation for the Campus Equipment Lending project. This lab implements two persisted modules:

- `LendingDeskProfile` — a lending desk with contact email, equipment summary, and supported categories.
- `EquipmentItem` — one physical equipment unit, owned by a lending desk.

Loan requests, availability by date, staff decisions, pickups/returns, authentication, pagination, and a global error handler are intentionally outside this submission.

## Local setup

Requirements:

- JDK 21+
- Maven wrapper included (`mvnw` / `mvnw.cmd`) or Maven 3.10+

Run the application:

```powershell
.\mvnw.cmd spring-boot:run
```

Run the tests:

```powershell
.\mvnw.cmd test
```

The default database is a file-based H2 database at `./data/campusdb`, so records survive application restarts. The schema is managed by `spring.jpa.hibernate.ddl-auto=update`.

Tests use an in-memory H2 database via the `test` profile (`application-test.properties`).

## Base package

`edu.sst.campusequipmentlending`

Entry point: `edu.sst.campusequipmentlending.CampusEquipmentLendingApplication`

## Endpoints

### Lending desk profiles — `/api/profiles`

| Method | Path | Description |
|---|---|---|
| POST | `/api/profiles` | Create a profile. Returns `201`. |
| GET | `/api/profiles` | List all profiles. |
| GET | `/api/profiles/{id}` | Get one profile by ID. |
| PUT | `/api/profiles/{id}` | Replace all editable profile fields. |
| PATCH | `/api/profiles/{id}` | Update only supplied profile fields. |
| GET | `/api/profiles/search?tag={tag}` | Find profiles whose supported categories contain the complete tag, case-insensitively. |

Profile fields: `deskName`, `contactEmail`, `equipmentSummary`, `supportedCategories` (array of strings).

### Equipment listings — `/api/listings`

| Method | Path | Description |
|---|---|---|
| POST | `/api/listings` | Create a listing. Returns `201`. |
| GET | `/api/listings` | List all listings. |
| GET | `/api/listings/{id}` | Get one listing by ID. |
| PUT | `/api/listings/{id}` | Replace all editable listing fields. |
| PATCH | `/api/listings/{id}` | Update only supplied listing fields. |
| GET | `/api/listings/search?tag={tag}` | Find listings whose equipment categories contain the complete tag, case-insensitively. |
| GET | `/api/listings/by-owner/{ownerId}` | Find listings owned by a profile. Returns `404` if the owner does not exist. |

Listing fields: `assetName`, `description`, `equipmentCategories` (array of strings), `ownerId`.

## Status codes

- `201` — successful create
- `200` — successful read/update
- `400` — invalid input (blank required text, invalid email, empty category array, null field in PATCH, missing `tag` query parameter)
- `404` — missing profile, missing listing, or unknown owner
- `409` — duplicate contact email (case-insensitive)

Empty list/search results return `[]`.

## PATCH null handling

PATCH changes only fields present in the JSON body. Omitted fields keep their current values. An explicit JSON `null` for a patchable field is rejected with `400` because these fields are required and are not clearable in this lab.

Example — changing only the description preserves asset name, categories, and owner:

```http
PATCH /api/listings/1
Content-Type: application/json

{ "description": "Updated description" }
```

## Sample flow

Create a desk profile:

```bash
curl -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{"deskName":"Media Lab Lending Desk","contactEmail":"media-desk@example.test","equipmentSummary":"Camera and audio equipment","supportedCategories":["media"]}'
```

Create a listing owned by that profile (use the returned profile `id` as `ownerId`):

```bash
curl -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{"assetName":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","equipmentCategories":["camera"],"ownerId":1}'
```

Find each record by tag, then retrieve listings through the owner:

```bash
curl "http://localhost:8080/api/profiles/search?tag=MEDIA"
curl "http://localhost:8080/api/listings/search?tag=camera"
curl http://localhost:8080/api/listings/by-owner/1
```

## Project structure

```
src/main/java/edu/sst/campusequipmentlending/
  CampusEquipmentLendingApplication.java
  controller/
  dto/
  entity/
  repository/
  service/
src/main/resources/application.properties
src/test/java/edu/sst/campusequipmentlending/CampusEquipmentLendingApplicationTests.java
```
