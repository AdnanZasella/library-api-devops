# Library API — REST API Optimization & Security

A Spring Boot REST API for managing books and loans in a library system. Built as part of a DevOps/backend course lab focusing on security, performance optimization, and secrets management.

---

## What This Project Does

The API lets you list books, look up a specific book, and register a loan. Simple on the surface, but the interesting parts are under the hood — Redis caching, rate limiting, security, and a Vault integration for secrets management.

### Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/v1/books` | List all books (paginated) |
| GET | `/api/v1/books/{id}` | Get a book by ID (Redis cached) |
| GET | `/api/v1/books/{id}/nocache` | Get a book by ID (always hits DB — used for benchmarking) |
| POST | `/api/v1/loans` | Borrow a book |

All endpoints require HTTP Basic authentication.

---

## Tech Stack

- **Java 25 / Spring Boot 4.0.6**
- **H2** — in-memory database (data resets on restart)
- **Redis** — caching layer via Docker
- **Vault** — secrets management via Docker (see notes below)
- **Spring Security** — HTTP Basic auth with BCrypt
- **Bucket4j** — rate limiting (10 requests/min per IP)
- **Docker** — runs Redis and Vault locally

---

## How to Start the Application

### Prerequisites
- Docker installed and running
- Java 21+ installed
- IntelliJ IDEA (or any IDE)

### Step 1 — Start Redis and Vault with Docker

```bash
docker-compose up -d
```

This starts:
- **Redis** on port 6379 (used for caching)
- **Vault** on port 8200 (secrets management — see note below)

### Step 2 — Load secrets into Vault

```powershell
.\setup-vault.ps1
```

This stores the database credentials (`spring.datasource.username` and `spring.datasource.password`) inside Vault. In a real production setup, this is where you would store sensitive config that you never want hardcoded or committed to git.

### Step 3 — Start the application

Run `LibraryAppApplication.java` from IntelliJ, or:

```bash
.\mvnw spring-boot:run
```

The app starts on **http://localhost:8081**

### Login credentials

```
Username: librarian
Password: password123
```

---

## Project Features Explained

### Security

Spring Security is configured to require authentication on all endpoints. CORS is restricted to `localhost:8081` only. Passwords are hashed with BCrypt. Input validation is done with `@NotNull`, `@NotBlank` annotations on the request DTOs so invalid requests are rejected before they reach the business logic.

### Rate Limiting

Bucket4j limits each IP address to 10 requests per minute. If you exceed that, the API returns a `429 Too Many Requests` response with a message. The bucket is stored in memory per IP using a `ConcurrentHashMap`.

### Redis Caching

The `GET /api/v1/books/{id}` endpoint is annotated with `@Cacheable`. The first time you request a book, it hits the database and stores the result in Redis. Every request after that returns the cached value directly from Redis — no database involved.

The `/nocache` variant of the same endpoint always goes to the database. This was added specifically to be able to demonstrate and measure the performance difference.

### Pagination

The `GET /api/v1/books` endpoint uses Spring Data's `Pageable` to return books in pages of 10 by default. This prevents the API from dumping the entire database table in a single response, which would be a problem at scale.

### Vault (Secrets Management)

The idea behind Vault is to keep sensitive configuration — database passwords, API keys, etc. — out of `application.properties` and out of git. Instead of hardcoding credentials, the app fetches them from Vault at startup using `spring.config.import=vault://secret/library-app`.

**Important note:** Spring Cloud Vault 4.3.0 is not yet compatible with Spring Boot 4.0.6. When we tried to run them together, the app crashed at startup due to a missing method in the Spring Boot 4.x API that Spring Cloud Vault still expected from 3.x. The fix was to remove the Spring Cloud Vault dependency and comment out the vault import in `application.properties`.

The Vault container still runs, the secrets are still loaded via `setup-vault.ps1`, and the configuration is there in `application.properties` (commented out). Once Spring Cloud releases a version compatible with Spring Boot 4.x, uncommenting those lines is all it takes to re-enable it. This is a known upstream compatibility issue, not a design flaw.

---

## Performance Measurement (JMeter)

To demonstrate the impact of Redis caching we ran a load test using Apache JMeter with the following configuration:

- **Threads:** 50 users
- **Ramp-up:** 1 second
- **Loops:** 10
- **Total requests per endpoint:** 1500

### Results

| Endpoint | Avg Response | Max Response |
|----------|-------------|-------------|
| `/nocache` (no cache, hits DB) | 2 ms | 104 ms |
| `/books/{id}` (Redis cache) | 1 ms | 31 ms |

**Average response time improved by ~50%. Worst-case (max) response time improved by ~70%** — dropping from 104ms to 31ms.

The average numbers look small because H2 is itself an in-memory database and already fast. The real story is in the max column — Redis eliminates the slow outlier requests that happen when the database is under load. In a production setup with a real database (PostgreSQL, MySQL, etc.), the average difference would be much more dramatic.

---

## Problems We Hit Along the Way

### Spring Cloud Vault incompatibility
**Problem:** Added `spring-cloud-starter-vault-config` to `pom.xml` and the app crashed immediately on startup with a `NoSuchMethodError`. Spring Cloud Vault 4.3.0 calls a method on `ConfigDataLocationResolverContext` that no longer exists in Spring Boot 4.0.6.

**Fix:** Removed the Spring Cloud Vault dependency and commented out the vault import in `application.properties`. The Vault infrastructure (Docker, secrets script) is still in place for when compatibility is resolved.

### CacheManager not auto-configured
**Problem:** After removing Spring Cloud, the app crashed again with `No qualifying bean of type CacheManager`. Spring Boot 4.x stopped auto-configuring the Redis CacheManager in some cases even with `spring.cache.type=redis` set.

**Fix:** Created an explicit `CacheConfig.java` class that manually defines the `RedisCacheManager` bean with a 10-minute TTL.

### IntelliJ using stale classpath
**Problem:** After updating `pom.xml` to remove the Spring Cloud dependency, IntelliJ kept launching the app with the old classpath — the Spring Cloud jars were still there.

**Fix:** Right-clicked `pom.xml` → Maven → Reload Project. IntelliJ then picked up the new dependencies and the stale jars were gone from the classpath.

---

## How the Performance Test Was Done

1. Make sure the app is running and Docker containers are up
2. Open Apache JMeter (`C:\apache-jmeter-5.6.3\bin\jmeter.bat`)
3. Add a Thread Group: 50 threads, ramp-up 1s, 10 loops
4. Add an HTTP Header Manager with `Authorization: Basic bGlicmFyaWFuOnBhc3N3b3JkMTIz`
5. Add two HTTP Request samplers:
   - `GET localhost:8081/api/v1/books/1/nocache` (before)
   - `GET localhost:8081/api/v1/books/1` (after)
6. Add a Summary Report listener
7. Run and compare the average and max response times

---

## Project Structure

```
src/main/java/com/example/library_app/
├── LibraryAppApplication.java    # Entry point, seeds test data
├── CacheConfig.java              # Explicit Redis CacheManager config
├── SecurityConfig.java           # Spring Security + CORS
├── RateLimitInterceptor.java     # Bucket4j rate limiting
├── WebConfig.java                # Registers the rate limit interceptor
├── Book.java / Author.java       # JPA entities
├── Loan.java / LoanRequest.java  # Loan entity + request DTO
├── BookController.java           # Book endpoints
├── LoanController.java           # Loan endpoints
├── repository/                   # Spring Data JPA repositories
└── service/                      # Business logic + @Cacheable
```
