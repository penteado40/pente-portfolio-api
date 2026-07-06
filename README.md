# Pente Portfolio API

> Receives contact messages and testimonials submitted from the portfolio site (www.felipepenteado.com.br), built with Spring Boot.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.5-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-blue?logo=postgresql&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-informational)

---

## Table of Contents

- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Database Setup](#database-setup)
- [Configuration](#configuration)
- [Running the App](#running-the-app)
- [API Documentation](#api-documentation)
- [Authentication](#authentication)
- [API Reference](#api-reference)
  - [Auth](#auth)
  - [API Keys](#api-keys)
  - [Contacts](#contacts)
  - [Testimonials](#testimonials)
  - [Field Rules](#field-rules)
  - [Error Responses](#error-responses)
- [Running Tests](#running-tests)

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.4.5 |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL |
| Auth | Spring Security + JJWT (JWT) |
| Rate limiting | Bucket4j (in-memory, per-IP) |
| Docs | Springdoc OpenAPI (Swagger UI) |
| Testing | JUnit 5 + Mockito + AssertJ |
| Utilities | Lombok |

---

## Prerequisites

- Java 21+
- Maven 3.8+
- PostgreSQL running locally

---

## Database Setup

Run the following in your PostgreSQL client to create the database and user:

```sql
CREATE DATABASE penteportfolio_api_db;
CREATE USER penteportfolio_api_dev WITH PASSWORD 'change-me-locally';
GRANT ALL PRIVILEGES ON DATABASE penteportfolio_api_db TO penteportfolio_api_dev;
GRANT ALL ON SCHEMA public TO penteportfolio_api_dev;
```

Hibernate updates the schema automatically on startup (`ddl-auto: update`) — no manual migrations needed.

---

## Configuration

All secrets are supplied via environment variables (never committed). Set these before running the app:

| Variable | Description |
|---|---|
| `DB_USERNAME` | Postgres username (defaults to `penteportfolio_api_dev`) |
| `DB_PASSWORD` | Postgres password |
| `JWT_SECRET` | HMAC signing secret for admin JWTs (32+ bytes) |
| `ADMIN_USERNAME` | Admin login username |
| `ADMIN_PASSWORD_HASH` | BCrypt hash of the admin password |
| `FRONTEND_ORIGIN` | CORS-allowed origin (defaults to `https://www.felipepenteado.com.br`) |

API keys used by frontend clients are **not** set via config — they're created through the `/api-keys` admin endpoint and stored (hashed) in the database. See [API Keys](#api-keys).

Generate a BCrypt hash for the admin password with any BCrypt tool, e.g.:

```bash
htpasswd -nbB admin "your-password-here"
```

Take the hash portion after the `admin:` prefix and set it as `ADMIN_PASSWORD_HASH`.

---

## Running the App

```bash
export DB_PASSWORD=change-me-locally
export JWT_SECRET=local-dev-secret-key-that-is-at-least-32-bytes-long
export ADMIN_USERNAME=admin
export ADMIN_PASSWORD_HASH='$2y$05$...'

mvn spring-boot:run
```

The app starts on `http://localhost:8080`. On first run there are no API keys yet — log in as admin and create one (see [Bootstrapping an API key](#api-keys)) before wiring up the frontend.

---

## API Documentation

Interactive Swagger UI is available after starting the app:

```
http://localhost:8080/swagger-ui.html
```

Swagger UI itself is public, but invoking protected endpoints from it still requires a valid API key or JWT via the "Authorize" button.

---

## Authentication

There are two independent auth mechanisms:

- **API key** (`X-API-Key` header) — required on the public submission endpoints (`POST /contacts`, `POST /testimonials`). Proves the request came from a known frontend client; these endpoints are also rate-limited to 5 requests/minute per IP. Keys are created and revoked through the admin-only `/api-keys` endpoints — see below.
- **Admin JWT** (`Authorization: Bearer <token>`) — required on every other endpoint (listing, viewing, approving, deleting, managing API keys). Obtained via `POST /auth/login`, valid for 1 hour, no refresh tokens.

---

## API Reference

### Auth

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/auth/login` | Log in as admin, returns a JWT |

**Request body:**
```json
{ "username": "admin", "password": "your-password-here" }
```

**Response:**
```json
{ "token": "eyJhbGciOiJIUzI1NiJ9..." }
```

---

### API Keys

API keys are how frontend clients authenticate on the submission endpoints. Keys are stored hashed (SHA-256) — the plaintext value is only ever shown once, at creation time.

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `POST` | `/api-keys` | JWT | Create a new API key, returns the plaintext value once |
| `GET` | `/api-keys` | JWT | List all keys (label, revoked state, createdAt — never the value) |
| `DELETE` | `/api-keys/{id}` | JWT | Revoke a key |

**Request body** (create):
```json
{ "label": "portfolio-frontend-prod" }
```

**Response** (create only — the `value` is never retrievable again after this):
```json
{
  "id": 1,
  "label": "portfolio-frontend-prod",
  "value": "9f2c1a...64-hex-chars",
  "createdAt": "2026-07-06T10:00:00Z"
}
```

**Response shape** (list):
```json
{
  "id": 1,
  "label": "portfolio-frontend-prod",
  "revoked": false,
  "createdAt": "2026-07-06T10:00:00Z"
}
```

A duplicate `label` returns `409 Conflict`.

#### Bootstrapping an API key

There's no default/seed key — on a fresh database, log in as admin and create the first one:

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"your-password-here"}' | jq -r .token)

curl -X POST http://localhost:8080/api-keys \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"label":"portfolio-frontend-prod"}'
```

Copy the `value` from the response into the frontend's config as the `X-API-Key` header — it won't be shown again. If it's lost, revoke that key and create a new one.

---

### Contacts

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `POST` | `/contacts` | API key | Submit a contact message |
| `GET` | `/contacts` | JWT | List all contact messages, newest first |
| `GET` | `/contacts/{id}` | JWT | Get a contact message by ID |
| `DELETE` | `/contacts/{id}` | JWT | Delete a contact message |

**Request body** (submit):
```json
{
  "name": "Jane Doe",
  "email": "jane@example.com",
  "message": "Hi Felipe, I'd love to work with you!"
}
```

**Response shape:**
```json
{
  "id": 1,
  "name": "Jane Doe",
  "email": "jane@example.com",
  "message": "Hi Felipe, I'd love to work with you!",
  "createdAt": "2026-07-06T10:00:00Z",
  "updatedAt": null
}
```

---

### Testimonials

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| `POST` | `/testimonials` | API key | Submit a testimonial |
| `GET` | `/testimonials` | JWT | List all testimonials, newest first |
| `GET` | `/testimonials?approved={true\|false}` | JWT | Filter testimonials by approval state |
| `GET` | `/testimonials/{id}` | JWT | Get a testimonial by ID |
| `PATCH` | `/testimonials/{id}/approve` | JWT | Mark a testimonial as approved |
| `DELETE` | `/testimonials/{id}` | JWT | Delete a testimonial |

**Request body** (submit):
```json
{
  "author": "Jane Doe",
  "roleOrCompany": "CTO at Acme",
  "message": "Felipe is a fantastic engineer to work with."
}
```

**Response shape:**
```json
{
  "id": 1,
  "author": "Jane Doe",
  "roleOrCompany": "CTO at Acme",
  "message": "Felipe is a fantastic engineer to work with.",
  "approved": false,
  "createdAt": "2026-07-06T10:00:00Z",
  "updatedAt": null
}
```

> **Note:** `approved` defaults to `false` on submission. No public endpoint currently reads this flag — it's captured now to avoid a future migration if a public "approved testimonials" display endpoint is added later.

---

### Field Rules

| Field | Required | Constraints |
|-------|----------|-------------|
| `name` / `author` | ✅ | Non-blank, max 100 characters |
| `email` (contacts only) | ✅ | Non-blank, valid email format |
| `roleOrCompany` (testimonials only) | ✅ | Non-blank, max 100 characters |
| `message` | ✅ | Non-blank, max 2000 characters |

---

### Error Responses

All errors return a consistent JSON envelope:

```json
{
  "status": 404,
  "error": "Not found",
  "message": "No contact message with id 99"
}
```

| Status | Scenario |
|--------|----------|
| `400` | Validation failure, malformed JSON, missing/invalid field |
| `401` | Missing/invalid API key, missing/invalid/expired JWT, wrong login credentials |
| `403` | Authenticated but not authorized for the resource |
| `404` | Contact, testimonial, or API key not found |
| `409` | Duplicate API key label |
| `429` | Rate limit exceeded on a submission endpoint |
| `500` | Unexpected server error |

---

## Running Tests

```bash
mvn test
```

The test suite covers:

- **Unit tests** — `JwtService` (token generation/validation/expiry/tampering), `RateLimiterService` (per-IP bucket limits), `ApiKeyGenerator` (hashing/uniqueness), and `ApiKeyService` (creation, revocation, validation), isolated with no Spring context
- **Controller tests** — slice tests using `@WebMvcTest`, exercising the real security filter chain (API key, JWT, validation, error envelope)
- **Repository tests** — integration tests with H2 in-memory database

No running PostgreSQL instance is required to execute the tests.
