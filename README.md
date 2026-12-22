# Twin Rivers Member Service

A tenant-scoped Spring Boot REST API for ingesting member exports, storing claims history, searching members, and generating prioritized outreach lists for the Twin Rivers Care Plan assessment.

## Technology Stack

- Java 21
- Spring Boot 4.2.1
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven
- JUnit 5 and Mockito
- Docker
- Spring Boot Actuator

## Implemented Features

- Bulk ingestion of member export pages.
- Tenant-scoped member and claims persistence.
- Replay protection for repeated member snapshots and claims.
- Member lookup by member ID.
- Search by care manager.
- Ranked outreach lists.
- Consent and deceased-member exclusions.
- Claims history storage.
- Admin ingestion status and record counts.
- Health and readiness endpoints.
- Docker-based deployment.

## Run Locally

### Prerequisites

- Java 21+
- PostgreSQL
- Maven

### Environment Variables

```bash
export DB_URL=jdbc:postgresql://localhost:5432/postgres
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
```

### Start Application

```bash
./mvnw spring-boot:run
```

Application URL: `http://localhost:8080`

## Tenant Scope

All assessment APIs accept the `X-Tenant-Id` header.

Assessment tenant:

```text
X-Tenant-Id: twin-rivers
```

Member and claim queries are scoped by tenant.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/admin/ingest` | Import member export page |
| GET | `/api/v1/members/{memberId}` | Look up member |
| GET | `/api/v1/members?careManager={name}` | Search by care manager |
| GET | `/api/v1/outreach/{careManager}` | Get ranked outreach list |
| POST | `/api/v1/claims/ingest` | Import claims |
| GET | `/api/v1/claims/{memberId}` | Get member claims |
| GET | `/api/v1/admin/status` | Admin record counts and latest update |
| GET | `/actuator/health` | Health check |
| GET | `/actuator/health/readiness` | Readiness check |

## Ingestion and Idempotency

- Member identity is based on tenant ID and source member ID.
- Replaying the same or an older snapshot does not insert or update a member.
- Claims are deduplicated using a tenant-scoped composite key.
- Missing values do not overwrite existing valid values.
- DNC status is retained once observed.
- Deceased dates are retained once observed.
- Records with different source member IDs are not merged using phone number or name alone.

The supplied five member pages contain 115 unique members.

## Outreach Prioritization

Members are excluded from outreach if:

- They have opted out through `do_not_contact`.
- They have a recorded deceased date.
- They do not have a valid phone number and permitted contact channel.

Eligible members are ranked using a deterministic scoring assumption:

- Risk score: 70% weight.
- Number of open care gaps: secondary factor.
- Days since last contact: recency factor.
- Member ID: deterministic tie-breaker.

The numerical formula is an implementation assumption because the assessment did not specify exact weights.

## Claims and Care Gaps

Claims are stored as history and duplicate deliveries are ignored.

The supplied metadata does not define mappings between claim codes such as `A1C-LAB`, `FLU`, and `AWV` and care-gap codes. Therefore, claims do not automatically close care gaps.

## Data Limitations and Assumptions

- The provided source API uses a fictional `.example` base URL. The implementation accepts the supplied JSON exports through an ingestion endpoint instead of calling that unavailable API.
- Cross-source identity resolution is not attempted because the supplied dataset lacks sufficient reliable identity attributes.
- The implementation is scoped to the supplied assessment dataset.
- Production scale would require asynchronous ingestion, queue-based processing, backpressure, retry handling, and database partitioning.

## Tests

```bash
./mvnw test
```

Tests cover member insertion, snapshot replay, outreach exclusions, and ranking.

## Docker

Build:

```bash
docker build -t twin-rivers-member-service .
```

Run:

```bash
docker run -p 8080:8080 \
  -e DB_URL=your_database_url \
  -e DB_USERNAME=your_username \
  -e DB_PASSWORD=your_password \
  twin-rivers-member-service
```

## AI Usage

AI assistance was used for implementation planning, code review, and test design. The implementation and technical decisions were reviewed against the supplied assessment data. An automatic claim-code-to-care-gap mapping suggestion was rejected because the supplied metadata did not establish a valid clinical mapping.

## Changelog

### Stage 3 – Bulk SMS Export

**Added**
- Tenant-scoped CSV endpoint: `GET /api/v1/exports/sms`.
- Separate mail follow-up endpoint: `GET /api/v1/exports/sms/mail-follow-up`.
- Minimum vendor export fields: member reference and phone number.
- Separate exclusion reporting for wrong-number and invalid/missing phone records.

**Eligibility and Data Handling**
- SMS export requires SMS consent, a valid phone number, no do-not-contact restriction, and no deceased status.
- Members with `wrong_number` as their recorded `last_contact_outcome` are excluded from SMS delivery.
- Phone numbers are normalized to digits before validation.
- DNC and deceased members are excluded from both exports.

**Validation Results**
- SMS recipients: 26.
- Wrong-number follow-ups: 22.
- Invalid/missing phone follow-ups: 4.

**Limitations**
- Postal addresses were not available, so the follow-up export provides member references and exclusion reasons rather than a mailing-ready file.
- Vendor message composition and delivery remain the vendor's responsibility.

**Implementation**
- Added `SmsExportService` and `SmsExportController`.
- Reused existing member entities and repository.
- No database schema changes or new dependencies.
- Implemented in `feature/bulk-sms-export`; deployment status to be updated after validation.