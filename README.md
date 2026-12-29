# Independent Makers Marketplace

Spring Boot REST API for managing seller profiles and their handmade product listings.

## Setup

Requires Java 17+ and PostgreSQL (default DB: `makers_marketplace`).

Set DB credentials via env vars if they differ from `src/main/resources/application.properties`:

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

- **Seller profiles (`/api/profiles`):** `POST`, `GET` (paged), `GET /{id}`, `PUT /{id}`, `PATCH /{id}`, `GET /search?tag=...` (paged)
- **Listings (`/api/listings`):** `POST`, `GET` (paged), `GET /{id}`, `PUT /{id}`, `PATCH /{id}`, `GET /search?tag=...` (paged), `GET /by-owner/{ownerId}` (paged)

All collection endpoints accept `page` (default `0`, min `0`) and `size` (default `10`, range `1–100`), sorted by `id` ascending, and return `{ content, page, size, totalElements, totalPages, first, last }`.

## Validation & Error Handling

- Shop/product names: required, `2–100` chars after trimming; descriptions: `5–1000` chars; email: valid, max `254` chars; tags/categories: `0–10` items (`1–40` chars each after trimming).
- `PATCH` rejects explicit `null` for required fields (`400`), allows `[]` to clear tags/categories, preserves omitted fields, and treats `{}` as a valid no-op.
- Errors use a consistent JSON format `{ status, message, path, errors }` via `GlobalExceptionHandler` (`400`, `404`, `409`, `405`, `415`, and safe `500` `"Internal server error"`).

## Verification

- Postman collections: `postman/independent-makers-marketplace-lab02.postman_collection.json` and `postman/independent-makers-marketplace-lab03.postman_collection.json`
- Run `.\mvnw.cmd test` for unit tests (`SellerProfileServiceTest`, `ProductServiceTest`) and MVC error/validation tests (`GlobalExceptionHandlerTest`).
