# AGENTS.md

This file provides guidance to agents when working with code in this repository.

## Stack
- Java 17 (runtime is Java 17 LTS — do NOT bump `<java.version>` past 17 without confirming the installed JDK)
- Spring Boot 3.2.5, Maven, H2 in-memory DB
- Jakarta Validation (not `javax`)

## Commands

```bash
mvn test                                             # run all tests
mvn test -Dtest=BookServiceTest                      # run a single test class
mvn test -Dtest=BookServiceTest#findAll_returnsAllBooks  # run a single test method
mvn spring-boot:run                                  # start the server (port 8080)
mvn package -DskipTests                              # build JAR
```

H2 console: http://localhost:8080/h2-console  
JDBC URL: `jdbc:h2:mem:bookstoredb`

## Project Layout

```
src/main/java/com/bookstore/
├── model/         ← JPA entities (Book, Customer, Cart, CartItem, Order, OrderItem)
├── repository/    ← Spring Data JPA interfaces
├── service/       ← Business logic; package-private *OrThrow helpers used across services
├── controller/    ← REST controllers
├── dto/           ← Request (validated) / Response (static factory `from()`) objects
├── exception/     ← Custom exceptions + GlobalExceptionHandler
└── config/        ← DataInitializer seeds 5 books + 2 customers on startup
```

## Non-Obvious Conventions

- **DTOs use static factory `from(entity)`** for mapping — no external mapper library.
- **`OrderItem.unitPrice`** is a price snapshot (copied at order time from `Book.price`). Do not link it back to the live book price.
- **Cart is lazy-created** on first `GET /api/customers/{id}/cart` — no explicit cart-creation endpoint.
- **`placeOrder`** in `OrderService` atomically: validates stock → decrements `Book.stockQuantity` → snapshots price → clears cart.  All inside a single `@Transactional` method.
- **`*OrThrow` helpers** (`getBookOrThrow`, `getCustomerOrThrow`) are package-private and intentionally shared across services via direct injection, not through the public service API.
- **`GlobalExceptionHandler`** uses Java 17 `record` types (`ErrorResponse`, `ValidationErrorResponse`) as inner types — do not convert to classes.
- **Order status** is validated by `Order.Status.valueOf()` in `OrderService.updateStatus()` — pass uppercase strings to `PATCH /api/orders/{id}/status?status=CONFIRMED`.

## API Surface

| Resource | Base Path |
|---|---|
| Books | `GET/POST /api/books` · `GET/PUT/DELETE /api/books/{id}` · `GET /api/books?search=` · `GET /api/books?category=` |
| Customers | `GET/POST /api/customers` · `GET/PUT/DELETE /api/customers/{id}` |
| Cart | `GET/DELETE /api/customers/{id}/cart` · `POST /api/customers/{id}/cart/items` · `PUT/DELETE /api/customers/{id}/cart/items/{itemId}` |
| Orders | `GET/POST /api/orders` · `GET /api/orders/{id}` · `GET /api/orders/customer/{customerId}` · `PATCH /api/orders/{id}/status?status=` |

## Testing Rules

- All tests are pure unit tests (`@ExtendWith(MockitoExtension.class)`) with no Spring context — keeps them fast.
- Test classes live in `src/test/java/com/bookstore/service/`.
- `src/test/resources/application.properties` overrides the main datasource for tests (separate `testdb`).
- Use AssertJ (`assertThat`) not JUnit `assertEquals` — consistent with existing tests.
