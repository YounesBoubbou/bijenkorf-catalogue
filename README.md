# bijenkorf-catalogue

A small product catalogue REST API written in Spring Boot 3. Built as a portfolio piece to demonstrate the layered patterns I'd reach for on a real backend team: clear separation of controller / service / repository, validated DTOs as records, a global exception handler, and an in-memory H2 store seeded on startup so the project is runnable in one command.

## Stack

- Java 21 (records, text blocks)
- Spring Boot 3.3 — Web, Data JPA, Validation
- H2 in-memory database (auto-schema on startup, no external dependencies)
- Kotlin 2.0 — one source file (`Seeds.kt`) demonstrating JVM interop
- Maven, JUnit 5, Mockito, AssertJ
- Multi-stage Dockerfile + docker-compose

## Run

### With docker-compose (no local toolchain required)

```bash
docker-compose up --build
```

The API will be available on `http://localhost:8080`, with a minimal product-grid frontend served at the same root.

### Locally with Maven

```bash
./mvnw spring-boot:run   # or: mvn spring-boot:run
```

### Run the tests

```bash
mvn test
```

## Endpoints

| Method | Path                                       | Description                                                                |
|--------|--------------------------------------------|----------------------------------------------------------------------------|
| GET    | `/api/products`                            | List all products; optional `?category=` and `?maxPrice=` query parameters |
| GET    | `/api/products/{id}`                       | Fetch a single product; 404 with error body if missing                     |
| POST   | `/api/products`                            | Create a product; 201 with `Location` header; 400 on validation failure    |
| PUT    | `/api/products/{id}`                       | Full update; same validation rules as POST                                 |
| GET    | `/api/products/search?q=...`               | Case-insensitive substring search over name and description                |

`category` is one of `CLOTHING`, `BEAUTY`, `HOMEWARE`, `FOOD`, `ACCESSORIES`.

## Example requests

```bash
# List the seed catalogue
curl http://localhost:8080/api/products

# Filter
curl "http://localhost:8080/api/products?category=CLOTHING&maxPrice=200"

# Get one (try id=1)
curl http://localhost:8080/api/products/1

# Create
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Wool Beanie",
    "description": "Merino wool, ribbed knit",
    "price": 39.95,
    "category": "ACCESSORIES",
    "stockQuantity": 50
  }'

# Validation failure (price <= 0)
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name": "Bad", "price": -1, "category": "FOOD", "stockQuantity": 0}'

# Search
curl "http://localhost:8080/api/products/search?q=leather"
```

## Project layout

```
src/main/java/com/bijenkorf/catalogue/
├── CatalogueApplication.java
├── config/
│   └── DataLoader.java          ← seeds the H2 store on startup
├── controller/
│   └── ProductController.java   ← HTTP layer, no business logic
├── service/
│   └── ProductService.java      ← business logic, transaction boundaries
├── repository/
│   └── ProductRepository.java   ← Spring Data JPA
├── domain/
│   ├── Product.java             ← JPA entity + small fluent builder
│   └── Category.java
├── dto/
│   ├── ProductRequest.java      ← validated input record
│   ├── ProductResponse.java     ← API response record
│   └── ErrorResponse.java
└── exception/
    ├── ProductNotFoundException.java
    └── GlobalExceptionHandler.java  ← maps exceptions → uniform error body

src/main/kotlin/com/bijenkorf/catalogue/kotlin/
└── Seeds.kt                     ← Kotlin seed catalogue, called from DataLoader
```

## Design notes

- **Layered architecture.** Controllers translate HTTP, services own business rules and transaction boundaries, repositories own persistence. The controller has zero `if` statements over domain state.
- **Records as DTOs.** `ProductRequest`, `ProductResponse`, and `ErrorResponse` are records — immutable, no boilerplate. Validation lives on the request record via `jakarta.validation` annotations.
- **Uniform error body.** `GlobalExceptionHandler` maps `ProductNotFoundException` to 404, `MethodArgumentNotValidException` / `ConstraintViolationException` / `HttpMessageNotReadableException` / `MethodArgumentTypeMismatchException` to 400, all with the shape `{status, message, timestamp}`.
- **H2 in-memory + `ddl-auto: create-drop`** keeps the project zero-config. A real deployment would swap this for Postgres + Flyway; the JPA layer would not change.
- **Seed data in Kotlin.** `Seeds.kt` exposes `Seeds.defaults(now)` as a `@JvmStatic` function that `DataLoader` calls. Kotlin is fluent for list-of-data declarations, and this proves the build wires both languages together cleanly.
- **`open-in-view: false`.** Disabled to avoid the lazy-loading footgun that Spring Boot enables by default.
- **DataLoader gated by `@Profile("!test")`** so tests don't get polluted with seed rows.

## What I'd add next (out of scope here)

- Pagination on list/search (Spring Data's `Pageable`)
- Optimistic locking (`@Version`) on the entity
- Flyway migrations and a Postgres profile
- Springdoc OpenAPI for an auto-generated spec
- A small controller-level integration test using `@SpringBootTest` + `MockMvc`
