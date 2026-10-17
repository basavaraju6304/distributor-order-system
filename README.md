# Distributor Order Management System

A full stack web application where a company **admin** manages products and distributors, and **distributors** place and track orders.
Built with **Spring Boot**, **React** and **PostgreSQL**, secured with **JWT**, and runnable with **one Docker command**.

## Features

**Admin**
- Login with JWT (role based access)
- Products: add, edit, delete (soft delete), search, pagination
- Distributors: add, edit, delete, with their own login
- Orders: view all orders, filter by status, view order details, change order status (invalid status moves are rejected)

**Distributor**
- Login with JWT
- View active products
- Place an order with multiple items (total amount is calculated on the server)
- View only **my own** orders

**Backend quality**
- Layered architecture: Controller, Service, Repository, DTO, Entity
- Bean validation and a global exception handler with clean error JSON
- Pagination and sorting with a maximum page size
- BCrypt password hashing and stateless JWT security
- Swagger / OpenAPI documentation with a Bearer token Authorize button
- Configuration with environment variables and Spring profiles (dev and prod)
- 28 unit tests with JUnit 5 and Mockito

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 4.1.1, Spring Security, Spring Data JPA (Hibernate), Maven, Lombok |
| Auth | JWT (JJWT), BCrypt |
| API docs | springdoc-openapi (Swagger UI) |
| Database | PostgreSQL 18 |
| Frontend | React (Vite), React Router, Axios |
| Testing | JUnit 5, Mockito |
| DevOps | Docker, Docker Compose, nginx, Git and GitHub |

## Architecture (Docker)

```
 Browser
    |                           |
    | http://localhost:3000     | http://localhost:8080/api
    v                           v
 +-----------+            +-------------+            +---------------+
 | frontend  |            | backend     |  JDBC      | db            |
 | nginx     |            | Spring Boot | ---------> | PostgreSQL 18 |
 | port 80   |            | port 8080   |  db:5432   | volume pgdata |
 +-----------+            +-------------+            +---------------+
```

## Run with Docker (recommended)

Requirements: Docker Desktop (or Docker Engine with the Compose plugin).

```bash
git clone https://github.com/basavaraju6304/distributor-order-system.git
cd distributor-order-system

# create your secrets file from the example, then edit the values
cp .env.example .env        # on Windows cmd: copy .env.example .env

docker compose up -d --build
```

Open:
- App: http://localhost:3000
- Swagger UI: http://localhost:8080/swagger-ui/index.html

Login as **admin** with the `ADMIN_PASSWORD` you put in `.env`. Then add products and distributors from the admin screens.

Useful commands:

```bash
docker compose ps                  # status of the 3 containers
docker compose logs -f backend     # follow backend logs
docker compose stop                # stop, keep data
docker compose down                # remove containers, keep data (volume)
docker compose down -v             # remove containers AND database data
```

## Run without Docker (development)

Requirements: Java 17, Maven (or the included `mvnw`), Node 20+, PostgreSQL.

1. Create a database named `order_db` in PostgreSQL.
2. Backend (port 8080):
```bash
   cd backend
   ./mvnw spring-boot:run      # on Windows: mvnw.cmd spring-boot:run
```
   The defaults in `application.properties` can be overridden with environment variables (table below).
3. Frontend (port 5173):
```bash
   cd frontend
   npm install
   npm run dev
```
   Open http://localhost:5173

## Configuration

| Variable | Purpose |
|---|---|
| `DB_URL` | JDBC URL of PostgreSQL |
| `DB_USERNAME` / `DB_PASSWORD` | Database login |
| `JWT_SECRET` | Secret used to sign JWT tokens (32 characters or more) |
| `JWT_EXPIRATION_MS` | Token lifetime in milliseconds |
| `ADMIN_PASSWORD` | Password of the admin user created on first start |
| `SPRING_PROFILES_ACTIVE` | `dev` (SQL logs, Swagger on) or `prod` (Swagger off, quiet logs) |
| `CORS_ALLOWED_ORIGINS` | Comma separated list of frontend origins allowed by CORS |

Each variable has a safe default for local development. In Docker, secrets come from the `.env` file, which is ignored by Git.

## API overview

| Area | Endpoints | Access |
|---|---|---|
| Auth | `POST /api/auth/login` | Public |
| Products | `GET /api/products`, `POST`, `PUT`, `DELETE /api/products/{id}` | Read: Admin and Distributor. Write: Admin |
| Distributors | `/api/distributors` | Admin |
| Orders | `POST /api/orders`, `GET /api/orders/my` | Distributor |
| Orders | `GET /api/orders`, `GET /api/orders/{id}`, `PUT /api/orders/{id}/status` | Admin |

Full details and a try-it-out screen are in Swagger UI.

## Tests

```bash
cd backend
./mvnw test                 # on Windows: mvnw.cmd test
```

Unit tests cover `JwtService`, `ProductService` and `OrderService` (total calculation, status transitions, ownership rules, pagination limits). One application context test needs a running PostgreSQL.

## Project structure

```
distributor-order-system/
|-- backend/
|   |-- Dockerfile
|   |-- pom.xml
|   `-- src/main/java/com/abc/order_management/
|       |-- controller/    REST controllers
|       |-- service/       business logic
|       |-- repository/    Spring Data JPA repositories
|       |-- entity/        JPA entities and enums
|       |-- dto/           request and response objects
|       |-- exception/     custom exceptions and global handler
|       `-- security/      JWT filter, JWT service, security and OpenAPI config
|-- frontend/
|   |-- Dockerfile
|   |-- nginx.conf
|   `-- src/
|       |-- api/           axios client with interceptors
|       |-- context/       AuthContext (login, logout)
|       |-- components/    Navbar, ProtectedRoute
|       `-- pages/         admin and distributor screens
|-- docker-compose.yml
|-- .env.example
`-- README.md
```

## Design decisions

- **DTOs everywhere**: entities are never exposed directly through the API.
- **Server side total**: the order total is calculated on the server from current product prices, never trusted from the client.
- **Ownership check**: a distributor can read only their own orders.
- **Soft delete** for products, so old orders keep their data.
- **Status rules** live in the `OrderStatus` enum, and invalid moves return a clear error.
- **Secrets are never in Git**: `.env` is ignored, and `.env.example` documents the variables.

## Author

BasavaRaju Kowdiki