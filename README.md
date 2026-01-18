# URL Shortener Service

A clean, production-style URL Shortener implemented as a RESTful microservice using **Spring Boot**, **Java 17**, and **JPA**.  
The service converts long URLs into short codes, persists them, resolves redirects, and exposes operational metrics.

---

## 🎯 Project Goal

Build a small but robust backend service that demonstrates:

- REST API design
- Persistence with JPA
- Validation & error handling
- Observability with Actuator & Micrometer
- Rate limiting
- Testability (unit + web layer)
- Clean architecture and trade-offs

---

## 🛠 Tech Stack

- **Java**: 17
- **Spring Boot**: 3.2.x
- **Spring Web / Validation / Actuator**
- **Spring Data JPA (Hibernate)**
- **Database**: H2 (in-memory) / PostgreSQL (optional)
- **Metrics**: Micrometer + Actuator
- **Rate Limiting**: Bucket4j (in-memory)
- **Tests**: JUnit 5, Mockito, MockMvc
- **OpenAPI**: springdoc-openapi

---

## 📦 Build & Run

### Prerequisites
- Java 17+
- Maven 3.9+

### Run locally
```bash
./mvnw spring-boot:run
```

---
***Application starts at:***

http://localhost:8080

## 🧪 Run Tests
```bash
./mvnw test
```

All tests must pass green.

## 📡 API Endpoints
- Create short URL 

**POST /api/urls**


Request
```json

{
"longUrl": "https://example.com"
}
```

**Response (201 Created)**

```json
{
"code": "abc123",
"shortUrl": "http://localhost:8080/r/abc123"
}
```

**Validation:**

* Must be a valid URL

* Max length: 2048 characters

* Idempotent: same long URL returns existing code

**Redirect**

- GET /r/{code}


302 Found → redirects to long URL

404 Not Found → unknown or expired code

- URL Metadata
GET /api/urls/{code}


Response
```json
{
"createdAt": "2025-01-10T12:00:00Z",
"hitCount": 5
}
```

## 🗄 Data Model
```scss
UrlMapping
├─ id (Long)
├─ code (String, unique, indexed)
├─ longUrl (String)
├─ createdAt (Instant)
├─ expiresAt (Instant, nullable)
└─ hitCount (long)
```
## 🔐 Rate Limiting

Applied to: POST /api/urls

### Strategy: 

* Per-IP token bucket

* Default: 10 requests / minute

### Implementation: 
* Bucket4j + OncePerRequestFilter
* Configuration via application.yml

```bash
rate-limit:
enabled: true
post-urls:
capacity: 10
refill: 10
window: 1m
```
## 📊 Observability
### Actuator

***Available endpoints:***

```bash
/actuator/health
/actuator/metrics
/actuator/prometheus
```

Custom Metric
shortener_redirect_total


Counts total redirect operations

Implemented using Micrometer Counter

Incremented on each successful redirect

Example:

GET /actuator/metrics/shortener_redirect_total

## 📘 OpenAPI / Swagger

Swagger UI:

http://localhost:8080/swagger-ui.html


OpenAPI JSON:

/v3/api-docs

## 🧪 Testing Strategy
## Unit Tests

* Code generation

* Service logic

* Validation rules

* Hit count increment

* Collision handling

* Web Layer Tests

* Controller behavior

* HTTP status codes

* JSON responses

Redirects (302 / 404)


## 📁 Project Structure
```scss
src/
├─ main/
│   ├─ java/com/mailroso
│   │   ├─ controller
│   │   ├─ service
│   │   ├─ repository
│   │   ├─ model
│   │   ├─ util
│   │   ├─ dtos
│   │   └─ config
│   └─ resources
│       └─ application.yml
└─ test/
└─ java/com/mailroso
```

## 👤 Author
### Adams Bolaji
***Java Backend Engineer***