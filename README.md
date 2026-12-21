# BookMyDOC Backend

REST API for managing doctors, patients and appointments, with protection against double booking.

## Tech stack
- Java 21 (Eclipse Temurin)
- Spring Boot 3.5.16 (Maven), Spring Web, Spring Data JPA, Bean Validation
- PostgreSQL 17, Flyway migrations
- JUnit 5 and Mockito for tests

## Prerequisites
- JDK 17 or later (developed with 21)
- Maven 3.9+ (or run from IntelliJ IDEA)
- Docker (for the PostgreSQL container) **or** a local PostgreSQL 17

## How to run

### 1. Configure environment variables
Copy `.env.example` to `.env` and set your own password (`.env` is git-ignored):
```
cp .env.example .env
```
Windows PowerShell: `copy .env.example .env`

### 2. Start PostgreSQL
Option A, Docker (one command):
```
docker compose up -d
```
This starts PostgreSQL 17 on host port **5433** using the values in `.env`.

Option B, local PostgreSQL: create a database named `bookmydoc_db` and set `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` to match it.

### 3. Run the application
The app reads `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and `SERVER_PORT` from environment variables.

Linux/macOS:
```
export DB_URL=jdbc:postgresql://localhost:5433/bookmydoc_db
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
mvn spring-boot:run
```
Windows PowerShell:
```
$env:DB_URL="jdbc:postgresql://localhost:5433/bookmydoc_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_password"
mvn spring-boot:run
```
Flyway creates the tables and inserts seed data (5 doctors, 3 patients) on first start.
The API runs at **http://localhost:8081** (change with `SERVER_PORT`).

### 4. Run the tests
```
mvn test
```

## Database schema
- **doctors**: id, name, specialty, consultation_fee, experience_years
- **patients**: id, name, phone, email (unique)
- **appointments**: id, doctor_id (FK), patient_id (FK), appointment_time, status (`BOOKED` or `CANCELLED`), created_at

Constraints: primary keys, foreign keys, NOT NULL, CHECK constraints on fees, experience and status, and an index on `appointments.patient_id`.
Migrations are in `src/main/resources/db/migration`.

## How double booking is prevented
1. **Database constraint (the real guarantee).** A partial unique index:
   ```sql
   CREATE UNIQUE INDEX uk_doctor_booked_slot
       ON appointments (doctor_id, appointment_time)
       WHERE status = 'BOOKED';
   ```
   PostgreSQL allows only one `BOOKED` row per doctor and time, even if two requests arrive at the same moment. The losing request gets a unique-violation error, which the service converts to **409 Conflict**.
2. **Early check in the service.** The service first checks whether the slot is already booked, to return a clear 409 quickly in the normal case.
3. **Cancelling frees the slot.** Cancelled rows are excluded by the index (`WHERE status = 'BOOKED'`), so the slot can be booked again.
4. Booking runs in a transaction and uses `saveAndFlush`, so a constraint violation is raised inside the service method and handled there.

## API and example requests
Base URL: `http://localhost:8081`

| Method | Endpoint | Success | Errors |
|---|---|---|---|
| GET | `/doctors?specialty=` | 200 | |
| GET | `/doctors/{id}` | 200 | 404 |
| POST | `/appointments` | 201 | 400, 404, 409 |
| GET | `/appointments?patientId=` | 200 | 400, 404 |
| DELETE | `/appointments/{id}` | 200 | 404 |

```
# List doctors, optionally filtered by specialty
curl http://localhost:8081/doctors
curl "http://localhost:8081/doctors?specialty=Cardiology"

# Get one doctor (404 if not found)
curl http://localhost:8081/doctors/1

# Book an appointment (201; sending it again gives 409)
curl -X POST http://localhost:8081/appointments \
  -H "Content-Type: application/json" \
  -d '{"doctorId":1,"patientId":2,"appointmentTime":"2027-01-05T10:30:00"}'

# List a patient's appointments
curl "http://localhost:8081/appointments?patientId=2"

# Cancel an appointment (marks it CANCELLED)
curl -X DELETE http://localhost:8081/appointments/1
```
Windows PowerShell users: use `curl.exe` and write the JSON as `'{\"doctorId\":1,\"patientId\":2,\"appointmentTime\":\"2027-01-05T10:30:00\"}'`.

Error format (all errors):
```json
{
  "timestamp": "2027-01-05T09:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "Doctor already has an appointment at this time"
}
```

## Project structure
`controller` (HTTP), `service` (business rules), `repository` (database), `dto` (request/response objects), `entity` (JPA), `exception` (global `@RestControllerAdvice` handler).

## Assumptions
- A time slot is the exact `appointmentTime` value; there is no fixed slot length.
- Times are local date-times without a time zone.
- Cancelling is a soft delete (status becomes `CANCELLED`); cancelling twice is allowed and returns 200.
- Patient email must be unique. There is no authentication.

## Not finished / next steps
- Dockerfile for the app and adding it to `docker-compose.yml`.
- Pagination and sorting on `GET /doctors`, an availability endpoint, an appointments-per-doctor report.
- Swagger/OpenAPI documentation and a Testcontainers integration test.
- Slot-length validation (for example 30-minute slots).
- Dependency scanning shows warnings for some library versions. Spring Boot 3.5 open-source support has ended, so I would upgrade to a supported Spring Boot version.
- The Docker Compose file was not run on my machine (Docker was not installed there).