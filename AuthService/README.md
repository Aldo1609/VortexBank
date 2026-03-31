# AuthService

`AuthService` is a Spring Boot service responsible for user registration and authentication. It stores users in PostgreSQL, issues JWT tokens for stateless auth, and publishes `UserCreated` events to Kafka using a transactional outbox.

## Tech stack

- Java 17
- Spring Boot 4
- Spring Web MVC
- Spring Security
- Spring Data JPA
- PostgreSQL
- Apache Kafka
- JJWT
- Maven
- Lombok

## Project structure

```text
src/main/java/com/aldob/authservice
├── configs
├── controllers
├── dtos
├── entities
├── exceptions
├── mappers
├── repositories
└── services
```

## Architecture

The codebase follows a simple layered structure:

- `controllers`: HTTP endpoints.
- `services`: business logic, authentication, JWT handling, and outbox publishing.
- `repositories`: Spring Data JPA repositories.
- `entities`: persistent domain models.
- `dtos`: request, response, and event payload objects.
- `configs`: Spring Security and application beans.
- `exceptions`: centralized exception handling.

Implemented patterns:

- JWT-based stateless authentication.
- Transactional outbox for reliable event publishing.
- Scheduled polling for pending outbox events.

## Current flow

### Sign up

`POST /authservice/api/v1/auth/signup`

What happens:

1. Request payload is validated.
2. Email uniqueness is checked.
3. Password is hashed with BCrypt.
4. User is persisted in PostgreSQL.
5. A `UserCreated` event is stored in `outbox_events` with status `PENDING`.

Response:

```json
{
  "message": "User registered successfully",
  "userId": 1
}
```

### Login

`POST /authservice/api/v1/auth/login`

What happens:

1. Credentials are authenticated through Spring Security.
2. A JWT token is generated.
3. The token and expiration time are returned.

Response:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "expiresIn": 3600000
}
```

### Outbox publisher

The publisher runs on a schedule and sends pending events to the Kafka topic:

```text
user-created
```

Current behavior:

- polls every 5 seconds;
- fetches up to 10 pending events at a time;
- retries stuck `PROCESSING` rows older than 1 minute;
- marks successfully published events as `SENT`;
- deletes old `SENT` events every 10 minutes.

## Security

Security is configured as stateless.

- `/auth/**` is public.
- Any other route requires authentication.
- JWTs are read from the `Authorization` header using the `Bearer <token>` format.
- Passwords are hashed with `BCryptPasswordEncoder`.
- Errors are returned through `ProblemDetail`.

## Configuration

Base configuration lives in `src/main/resources/application.yaml`.

Current values:

```yaml
server:
  servlet:
    context-path: /authservice/api/v1
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/develop?useUnicode=true&characterEncoding=UTF-8
    username: aldo
    password: admin
  kafka:
    bootstrap-servers: localhost:9092

security:
  jwt:
    secret-key: 1f3b42753123d825e63217d816c6232d22e9c7004ddf7674b72f70398079f5e5
    expiration-time: 3600000
```

Recommended before using this outside local development:

- move DB credentials out of source control;
- move the JWT secret out of source control;
- add environment-specific profiles;
- add schema migrations with Flyway or Liquibase.

## Prerequisites

- JDK 17
- Maven 3.9+ or the Maven wrapper
- PostgreSQL
- Kafka running on `localhost:9092`

## Running locally

### 1. Clone the repository

```bash
git clone <repository-url>
cd AuthService
```

### 2. Create the database

The app expects a PostgreSQL database named `develop`.

```sql
CREATE DATABASE develop;
```

### 3. Create the required tables

This project does not currently include migrations or `ddl-auto`, so the schema must already exist.

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE outbox_events (
    id UUID PRIMARY KEY,
    event_type VARCHAR(255),
    payload TEXT,
    status VARCHAR(50),
    created_at TIMESTAMP,
    processed_at TIMESTAMP
);
```

### 4. Start PostgreSQL and Kafka

Make sure:

- PostgreSQL is reachable with the credentials from `application.yaml`;
- Kafka is available on `localhost:9092`;
- the `user-created` topic exists, or broker auto-creation is enabled.

### 5. Run the service

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Unix-like:

```bash
./mvnw spring-boot:run
```

Build the jar:

```bash
./mvnw clean package
```

Run the jar:

```bash
java -jar target/AuthService-0.0.1-SNAPSHOT.jar
```

## API examples

### Sign up

```bash
curl -X POST http://localhost:8080/authservice/api/v1/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john.doe@vortexbank.com",
    "password": "StrongPassword123",
    "fullName": "John Doe"
  }'
```

### Login

```bash
curl -X POST http://localhost:8080/authservice/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john.doe@vortexbank.com",
    "password": "StrongPassword123"
  }'
```

## Error handling

The global exception handler currently returns:

- `400 Bad Request` for validation errors;
- `401 Unauthorized` for bad credentials;
- `403 Forbidden` for access denied, invalid JWT signature, or expired JWT;
- `409 Conflict` for duplicate emails;
- `500 Internal Server Error` for uncaught exceptions.

## Notes

- CORS currently allows only `http://localhost:8005`.
- The app has only a minimal test suite at the moment.
- Hibernate warns that `PostgreSQLDialect` does not need to be set explicitly.
- `spring.jpa.open-in-view` is currently left enabled by default.

## Improvements worth adding

- refresh tokens;
- role/authority support;
- OpenAPI/Swagger docs;
- Docker Compose for local infrastructure;
- schema migrations;
- more unit and integration tests;
- stronger Kafka retry and DLQ handling.
