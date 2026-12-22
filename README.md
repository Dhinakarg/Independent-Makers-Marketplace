# Independent Makers Marketplace

Spring Boot REST API for managing seller profiles and their handmade product listings.

## Setup

Requires Java 17+ and PostgreSQL (default DB name: `makers_marketplace`).

Set your DB credentials as env vars if they differ from the defaults in `src/main/resources/application.properties`:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/makers_marketplace"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your-password"
```

Run the app or tests:

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd test
```

## Endpoints

- **Seller profiles (`/api/profiles`):** `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `PATCH /{id}`, `GET /search?tag=...`
- **Listings (`/api/listings`):** `POST`, `GET`, `GET /{id}`, `PUT /{id}`, `PATCH /{id}`, `GET /search?tag=...`, `GET /by-owner/{ownerId}`

Returns `201` on create, `200` on read/update (`[]` when empty), `400` on invalid input, `404` on missing record/owner, and `409` on duplicate email.

Example flow:

```json
POST /api/profiles
{ "shopName": "Clay Studio", "email": "clay@example.test", "description": "Makes ceramic kitchenware", "categories": ["ceramics"] }

POST /api/listings
{ "name": "Glazed tea mug", "description": "Handmade blue stoneware mug", "tags": ["drinkware"], "ownerId": 1 }
```

## DTO & Update Notes

- Controllers use separate `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` DTOs; entities stay in the service/repository layers.
- `PUT` replaces all editable fields while keeping the generated ID.
- `PATCH` updates only non-null fields. Explicit `null` leaves the existing value as-is; blank non-null strings or empty tag/category lists return `400`.
- Emails are checked case-insensitively (`409` on conflict, allowed if unchanged for the same record).

## Verification

- Postman collection: `postman/independent-makers-marketplace-lab02.postman_collection.json`
- Unit tests (`.\mvnw.cmd test`): 11/11 passed.
- Verified live against PostgreSQL 19: CRUD, mixed-case exact tag search, empty results (`[]`), `400`/`404`/`409` errors, `PUT`, `PATCH` with explicit `null`, owner lookups, and persistence across app restart.
