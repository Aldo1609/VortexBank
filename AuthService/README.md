
# AuthService

AuthService is a Spring Boot service responsible for user registration and authentication. It stores users in PostgreSQL, issues JWT tokens for stateless auth, and publishes UserCreated events to Kafka using a transactional outbox.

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

## Prerequisites

- JDK 17
- Maven 3.9+ or the Maven wrapper
- PostgreSQL
- Kafka running on `localhost:9092`

## Implemented patterns:

- JWT-based stateless authentication.
- Transactional outbox for reliable event publishing.
- Scheduled polling for pending outbox events.


## Current flow

### Sign up

`POST /authservice/api/v1/auth/signup`

Response:

```json
{
  "message": "User registered successfully",
  "userId": 1
}
```

### Login

`POST /authservice/api/v1/auth/login`

Response:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "expiresIn": 3600000
}
```
## API Documentation & Testing
Once the service is running, you can access the interactive API documentation to explore and test the endpoints:

`Swagger UI:` http://localhost:8080/swagger-ui/index.html

`OpenAPI Spec (JSON):` http://localhost:8080/v3/api-docs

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

