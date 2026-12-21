# Twin Rivers Member Service

A Java 21 / Spring Boot REST service implementing the core member-data ingestion and care-gap workflow for the Twin Rivers Care Plan assessment scenario.

The service accepts member records from tenant-scoped feeds, stores source records, resolves identities into golden records, merges updates using event timestamps, ingests claims, and exposes care-gap worklists and operational status APIs.

## Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Implemented capabilities](#implemented-capabilities)
- [Technology stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Configuration](#configuration)
- [Run locally](#run-locally)
- [API reference](#api-reference)
- [Example requests](#example-requests)
- [Design decisions and assumptions](#design-decisions-and-assumptions)
- [Known limitations and next steps](#known-limitations-and-next-steps)
- [Tests](#tests)

## Overview

The application is designed around the following workflow:

1. A source feed submits a page of member records.
2. The service checks for previously ingested source records and skips duplicates.
3. New source records are evaluated by the identity-resolution service.
4. Records that meet the automatic-match threshold are merged into a tenant-scoped golden record. Ambiguous matches are marked for manual review.
5. Golden records retain the latest non-null ordinary field values according to source event timestamps. Do-not-contact and deceased indicators are merged conservatively.
6. Claims are matched to source-member mappings and evaluated against configured qualification rules.
7. A qualifying claim closes the corresponding open care gap.
8. Ranked worklists, golden-record lookup, claim audit history, and feed checkpoint status are exposed through REST APIs.

## Architecture

```text
Source feeds
    |
    v
Spring Boot REST API
    |
    +--> Feed ingestion
    |       |
    |       +--> SourceRecord (replay / duplicate check)
    |       |
    |       +--> IdentityResolutionService
    |                 |
    |                 +--> AUTO_MATCH --> GoldenRecordMergeService
    |                 |
    |                 +--> MANUAL_REVIEW
    |                 |
    |                 +--> NEW_RECORD --> Golden record creation
    |
    +--> Claim ingestion
    |       |
    |       +--> Source-member to golden-record mapping
    |       +--> ClaimQualificationService
    |       +--> Care-gap closure
    |       +--> Claim audit record
    |
    +--> Care-gap APIs / ranked worklist
    +--> Golden-record lookup
    +--> Feed checkpoint status
    |
    v
PostgreSQL
```

**Processing model:** Member ingestion and merging are synchronous in this MVP. Kafka or another message broker is not currently part of the implementation. An asynchronous queue-based pipeline is a potential scale-out evolution, not a prerequisite for the current implementation.

## Implemented capabilities

### Member APIs

- Create, retrieve, update, and delete member records.
- Bulk member creation.
- Search, sorting, offset pagination, and cursor pagination.
- Request validation and centralized exception handling.
- Idempotency-key support for single and bulk member create requests.
- Optimistic locking using JPA `@Version`.

### Member feed ingestion

- Tenant- and feed-scoped source record storage.
- Page-based member ingestion endpoint.
- Duplicate detection using tenant, feed, and source record identifiers.
- Feed checkpoint persistence and status lookup.
- Source record linkage to resolved golden records.
- Manual-review status for ambiguous identity matches.

### Golden records and identity resolution

- DOB-based candidate blocking.
- Weighted comparison of available name, email, phone, and address attributes.
- Configurable automatic-match and manual-review thresholds.
- Event-time-based merge behavior for ordinary fields.
- Null incoming values do not overwrite existing non-null values.
- Do-not-contact is preserved conservatively when any merged source indicates it.
- Deceased date is retained when present.

### Care gaps and worklists

- Create or update a care gap for a golden record.
- Retrieve care gaps for a member.
- Retrieve open care gaps.
- Paginated ranked worklist ordered by priority and due date.
- Worklist query excludes records marked do-not-contact or deceased.

### Claims and audit

- Claim ingestion with duplicate claim detection.
- Resolve source member IDs to golden records.
- Manual-review outcome when a source member ID maps to multiple golden records.
- Qualification check against the configured MVP rules.
- Close a matching open care gap when a claim qualifies.
- Persist claim-processing audit entries and expose claim audit history.

## Technology stack

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven
- JUnit 5 and Mockito

## Prerequisites

- Java 21+
- PostgreSQL
- Maven, or use the included Maven wrapper

## Configuration

Configure the database connection through environment variables:

| Variable | Description | Example |
|---|---|---|
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/postgres` |
| `DB_USERNAME` | PostgreSQL username | `postgres` |
| `DB_PASSWORD` | PostgreSQL password | Set locally; do not commit |

Example for macOS / Linux:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/postgres"
export DB_USERNAME="your_username"
export DB_PASSWORD="your_password"
```

The application configuration should reference these variables, for example:

```properties
spring.application.name=member-service
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/postgres}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
```

Do not commit database credentials. Keep SQL logging disabled in environments that may handle member data.

## Run locally

Start PostgreSQL, create or select a database, and export the environment variables above.

Run the application:

```bash
./mvnw spring-boot:run
```

The service starts at:

```text
http://localhost:8080
```

On Windows, use:

```powershell
mvnw.cmd spring-boot:run
```

## API reference

All tenant-scoped endpoints below require the `X-Tenant-Id` header unless otherwise stated.

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/members` | Create a member |
| `POST` | `/api/v1/members/bulk` | Bulk create members |
| `GET` | `/api/v1/members/{id}` | Retrieve a member |
| `GET` | `/api/v1/members` | List members with pagination |
| `PUT` | `/api/v1/members/{id}` | Update a member |
| `DELETE` | `/api/v1/members/{id}` | Delete a member |
| `GET` | `/api/v1/members/sorted` | Retrieve sorted members |
| `GET` | `/api/v1/members/cursor` | Cursor-based member pagination |
| `POST` | `/api/v1/members/search` | Search members |
| `POST` | `/api/v1/ingestion/members/{feedId}/pages/{pageNumber}` | Ingest a page of member source records |
| `GET` | `/api/v1/ingestion/{feedId}/status` | Retrieve feed checkpoint status |
| `GET` | `/api/v1/golden-records/{goldenRecordId}` | Retrieve a tenant-scoped golden record |
| `POST` | `/api/v1/care-gaps/members/{goldenRecordId}` | Create or update a care gap |
| `GET` | `/api/v1/care-gaps/members/{goldenRecordId}` | Retrieve care gaps for a golden record |
| `GET` | `/api/v1/care-gaps/open` | Retrieve open care gaps |
| `GET` | `/api/v1/care-gaps/worklist?page=0&size=20` | Retrieve ranked, paginated worklist |
| `POST` | `/api/v1/claims` | Ingest and process a claim |
| `GET` | `/api/v1/claims/{claimId}/audit` | Retrieve claim audit history |

### Common headers

```http
Content-Type: application/json
X-Tenant-Id: twin-rivers
```

For member create and bulk-create requests, provide an `Idempotency-Key` header.

## Example requests

### 1. Ingest a member feed page

```http
POST /api/v1/ingestion/FEED-A/pages/1
X-Tenant-Id: twin-rivers
Content-Type: application/json
```

```json
[
  {
    "sourceRecordId": "A-101",
    "sourceMemberId": "MEM-100",
    "eventAt": "2026-12-20T10:00:00Z",
    "fullName": "Rahul Sharma",
    "dateOfBirth": "1995-04-10",
    "phone": "9876543210",
    "email": "rahul@example.com",
    "address": "New Delhi",
    "doNotContact": false,
    "deceasedDate": null
  }
]
```

A replay of the same source record identifier within the same tenant and feed is treated as a duplicate.

### 2. Retrieve a feed checkpoint

```http
GET /api/v1/ingestion/FEED-A/status
X-Tenant-Id: twin-rivers
```

### 3. Create or update a care gap

```http
POST /api/v1/care-gaps/members/1
X-Tenant-Id: twin-rivers
Content-Type: application/json
```

```json
{
  "gapCode": "DIABETES_SCREENING",
  "gapName": "Diabetes screening",
  "priority": "HIGH",
  "dueDate": "2027-01-31"
}
```

### 4. Ingest a claim

```http
POST /api/v1/claims
X-Tenant-Id: twin-rivers
Content-Type: application/json
```

```json
{
  "claimId": "CLAIM-1001",
  "sourceMemberId": "MEM-100",
  "procedureCode": "DIABETES-SCREEN",
  "serviceDate": "2026-12-21T10:00:00Z",
  "qualifyingGapCode": "DIABETES_SCREENING"
}
```

The claim response includes a processing status such as `PROCESSED`, `MEMBER_NOT_FOUND`, `MANUAL_REVIEW`, `NOT_QUALIFIED`, or `NO_MATCHING_OPEN_GAP`.

### 5. Retrieve the ranked worklist

```http
GET /api/v1/care-gaps/worklist?page=0&size=20
X-Tenant-Id: twin-rivers
```

### 6. Retrieve claim audit history

```http
GET /api/v1/claims/CLAIM-1001/audit
X-Tenant-Id: twin-rivers
```

## Design decisions and assumptions

- **Tenant isolation:** Tenant ID is supplied through `X-Tenant-Id` and used in tenant-scoped repository operations. This is application-level scoping; authentication and authorization are not implemented in this MVP.
- **Source identity:** Source record identity is scoped by tenant, feed, and source record ID. Source member IDs are used to resolve source records to golden records, not treated as globally unique person identifiers.
- **Event time:** Ordinary member attributes are updated based on source event timestamps rather than arrival order.
- **Null handling:** Missing/null incoming ordinary values do not erase existing values.
- **Safety fields:** Do-not-contact is merged conservatively, and a deceased date is retained once observed.
- **Identity thresholds:** The automatic-match and manual-review thresholds are configurable. They are MVP heuristics and require validation against representative data before production use.
- **Claim qualification:** The current procedure-code-to-care-gap mapping is illustrative configuration in code. It is not a clinical coding specification supplied by the assessment scenario and must be validated by the plan's domain experts.
- **Near-real-time processing:** The current implementation processes ingestion synchronously. A broker-backed asynchronous pipeline can decouple feed acceptance from record processing at higher scale.

## Known limitations and next steps

This repository is an assessment MVP, not a production-certified healthcare platform.

Potential production improvements include:

- Introduce Kafka or another durable queue for asynchronous ingestion and independently scalable consumers.
- Make page checkpoint advancement gap-aware so out-of-order pages cannot cause unprocessed pages to be skipped.
- Harden idempotency for concurrent duplicate requests and define retry behavior around database uniqueness conflicts.
- Add an operational manual identity-review queue with approve/reject decisions and audit history.
- Validate identity thresholds and matching rules using representative labeled data; add nickname and fuzzy matching where appropriate.
- Externalize and govern clinical claim qualification rules.
- Add authentication, authorization, and stronger tenant isolation controls.
- Add integration, concurrency, failure-recovery, and load tests.
- Benchmark golden-record lookup latency and worklist performance against the stated service-level targets.
- Add structured operational metrics, tracing, alerting, and retention policies.

## Tests

Run the automated test suite:

```bash
./mvnw test
```

Run the full Maven verification lifecycle:

```bash
./mvnw verify
```

The automated tests cover the member service/controller and identity-resolution areas. Additional integration and load testing is needed for the complete ingestion, claim, care-gap, and operational workflows.

## Assessment context

This project is an implementation of the Twin Rivers Care Plan scenario. It focuses on reliable member ingestion, golden-record resolution and merging, claim-driven care-gap closure, tenant-scoped APIs, and operational visibility. Technology and rule choices not explicitly specified by the scenario are documented as assumptions or future production enhancements.
