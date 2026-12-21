# Twin Rivers Member Service

A Spring Boot REST API for ingesting, managing, searching, and retrieving member records for the Twin Rivers Care Plan scenario.

## Tech Stack

- Java 21
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven
- JUnit 5 and Mockito

## Features

- Create, retrieve, update, and delete member records.
- Bulk member ingestion.
- Request validation and centralized exception handling.
- Offset-based and cursor-based pagination.
- Member search and sorting.
- Idempotency support for single and bulk ingestion using `Idempotency-Key`.
- Optimistic locking using JPA `@Version`.
- Service and controller tests.

## Prerequisites

- Java 21+
- Maven
- PostgreSQL

## Configuration

Set the following environment variables before running the application:

| Variable | Description |
|---|---|
| `DB_URL` | PostgreSQL JDBC URL |
| `DB_USERNAME` | PostgreSQL username |
| `DB_PASSWORD` | PostgreSQL password |

Example:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/postgres
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
```

## Run the Application

```bash
./mvnw spring-boot:run
```

The application runs on `http://localhost:8080`.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/members` | Create a member |
| POST | `/api/v1/members/bulk` | Bulk create members |
| GET | `/api/v1/members/{id}` | Get member by ID |
| GET | `/api/v1/members` | Get paginated members |
| PUT | `/api/v1/members/{id}` | Update a member |
| DELETE | `/api/v1/members/{id}` | Delete a member |
| GET | `/api/v1/members/sorted` | Get sorted members |
| GET | `/api/v1/members/cursor` | Get members using cursor pagination |
| POST | `/api/v1/members/search` | Search members |

For create and bulk ingestion, provide an `Idempotency-Key` request header.

## Concurrency and Idempotency

- Optimistic locking uses a version field to detect stale updates.
- Repeated requests with the same idempotency key and payload return the stored response.
- Reusing an idempotency key with a different payload returns a conflict response.

## Run Tests

```bash
./mvnw test
```

## Notes

This project was developed as an implementation of the Twin Rivers Care Plan assessment scenario. The implementation focuses on reliable ingestion, data consistency, and API usability.