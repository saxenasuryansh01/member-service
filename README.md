# Twin Rivers Member Service

Backend service for ingesting member export pages, maintaining tenant-scoped
member records, storing claims history, and producing ranked outreach lists.

## Technology

- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Docker
- Spring Boot Actuator

## Run locally

Set the database environment variables:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/postgres
export DB_USERNAME=postgres
export DB_PASSWORD=your_password