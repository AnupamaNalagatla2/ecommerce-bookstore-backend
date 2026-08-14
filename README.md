# eCommerce Bookstore Backend

A RESTful Spring Boot backend for an eCommerce bookstore application.

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Persistence | Spring Data JPA + H2 (in-memory) |
| Validation | Jakarta Bean Validation |
| Build | Maven |
| Testing | JUnit 5 + Mockito + AssertJ |

## Features

- **Book management** — CRUD, search by title/author, filter by category
- **Customer management** — CRUD, email uniqueness enforced
- **Shopping cart** — Add/update/remove items, auto-created on first access
- **Order management** — Place orders from cart, stock validation, price snapshots, status updates
- **Global exception handling** — Structured JSON error responses
- **Input validation** — Bean Validation on all request bodies

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+

### Run the application

```bash
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.  
H2 console: **http://localhost:8080/h2-console** (JDBC URL: `jdbc:h2:mem:bookstoredb`)

On startup, the database is seeded with 5 sample books and 2 customers.

### Run tests

```bash
mvn test                                           # all 25 tests
mvn test -Dtest=BookServiceTest                    # single class
mvn test -Dtest=BookServiceTest#findById_returnsBook_whenFound  # single method
```

### Build JAR

```bash
mvn package -DskipTests
java -jar target/ecommerce-bookstore-backend-0.0.1-SNAPSHOT.jar
```

## API Reference

### Books

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/books` | List all books |
| GET | `/api/books?search={query}` | Search by title or author |
| GET | `/api/books?category={name}` | Filter by category |
| GET | `/api/books/{id}` | Get book by ID |
| POST | `/api/books` | Create a book |
| PUT | `/api/books/{id}` | Update a book |
| DELETE | `/api/books/{id}` | Delete a book |

### Customers

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/customers` | List all customers |
| GET | `/api/customers/{id}` | Get customer by ID |
| POST | `/api/customers` | Create a customer |
| PUT | `/api/customers/{id}` | Update a customer |
| DELETE | `/api/customers/{id}` | Delete a customer |

### Cart

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/customers/{id}/cart` | Get cart (auto-created) |
| POST | `/api/customers/{id}/cart/items` | Add item to cart |
| PUT | `/api/customers/{id}/cart/items/{itemId}` | Update item quantity |
| DELETE | `/api/customers/{id}/cart/items/{itemId}` | Remove item |
| DELETE | `/api/customers/{id}/cart` | Clear entire cart |

### Orders

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/orders` | List all orders |
| GET | `/api/orders/{id}` | Get order by ID |
| GET | `/api/orders/customer/{customerId}` | Customer's orders |
| POST | `/api/orders` | Place order from cart |
| PATCH | `/api/orders/{id}/status?status=CONFIRMED` | Update order status |

**Order statuses:** `PENDING` → `CONFIRMED` → `SHIPPED` → `DELIVERED` / `CANCELLED`

## Example Requests

**Create a book:**
```json
POST /api/books
{
  "title": "Spring in Action",
  "author": "Craig Walls",
  "isbn": "978-1617294945",
  "price": 39.99,
  "stockQuantity": 50,
  "category": "Java / Spring",
  "description": "Covers Spring framework core and Spring Boot."
}
```

**Place an order:**
```json
POST /api/orders
{
  "customerId": 1,
  "shippingAddress": "123 Maple St, Springfield, IL 62701"
}
```

## Project Structure

```
src/
├── main/java/com/bookstore/
│   ├── model/          JPA entities
│   ├── repository/     Spring Data JPA repositories
│   ├── service/        Business logic
│   ├── controller/     REST controllers
│   ├── dto/            Request / Response DTOs
│   ├── exception/      Custom exceptions + global handler
│   └── config/         Data seeder
└── test/java/com/bookstore/service/
    └── *ServiceTest.java   Unit tests (25 tests, no Spring context)
```

## Security Notes

- No secrets are stored in source code or configuration files
- H2 is in-memory only — data does not persist across restarts
- Production deployments should replace H2 with a persistent database and supply credentials via environment variables
