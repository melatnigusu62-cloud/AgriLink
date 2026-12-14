# AgriLink — Agricultural Product Information and Ordering System

**Injibara University — Department of Software Engineering**  
Project 4: *Advanced Programming and Software Architecture and Design*

## Architecture Overview

```
React.js Frontend (Vite) → REST API (HTTP/JSON + JWT) → Spring Boot Backend → Spring Data JPA/Hibernate → PostgreSQL
```

### Repository Structure

- `agri-frontend/` — React.js (JavaScript) + Vite single-page application
- `agri-common/` — Shared DTOs, standardized `ApiError`, wire enums
- `agri-domain/` — Domain entities, `Order.Builder`, `OrderStateMachine`, `StockPolicy`, `PricingCalculator`, repository & storage ports
- `agri-persistence/` — Spring Data JPA / Hibernate adapters and `ProductFilterStrategy` implementations
- `agri-backend/` — Spring Boot REST controllers, application services, JWT + CORS security, `@Async` pool, `AFTER_COMMIT` `NotificationListener`, `LocalFileStorageAdapter`, Flyway migrations
- `demos-jdbc/` — Bounded direct JDBC CRUD & manual transaction rollback module
- `demos-socket/` — Bounded TCP socket server & client (`PRICE <id>`)
- `demos-rmi/` — Bounded Java RMI `PriceService` demonstration
- `demos-servlet/` — Bounded Jakarta `HttpServlet` lifecycle demonstration

## Prerequisites

- Java 21+ (tested on JDK 25 with `--release 21` bytecode target)
- Maven 3.9+
- Node.js 20+ & npm
- PostgreSQL 16/18 (or Docker)

## Configuration

Copy `.env.example` to `.env` (and `agri-frontend/.env.example` to `agri-frontend/.env`) and set local database credentials and `JWT_SECRET`. Never commit `.env` files.

## Running the Application

1. **Build & run all Java tests (unit, MockMvc integration, concurrency, JDBC, Socket, RMI, Servlet):**
   ```bash
   mvn clean test
   ```
2. **Start Spring Boot backend (dev profile seeds sample categories, seller, buyer, admin, and products):**
   ```bash
   mvn -pl agri-backend spring-boot:run -Dspring-boot.run.profiles=dev
   ```
3. **Install, test, and start React.js + Vite frontend:**
   ```bash
   cd agri-frontend
   npm install
   npm test
   npm run dev
   ```
4. **Run bounded Java demo modules independently:**
   - JDBC demo: `mvn -pl demos-jdbc exec:java`
   - Socket demo: run `SocketPriceServer`, then `SocketPriceClient`
   - RMI demo: run `RmiServerMain`, then `RmiClientMain`
   - Servlet demo: run `ServletDemoApplication` (port `8081`, endpoint `/servlet/products?id=11111111-1111-1111-1111-111111111111`)
