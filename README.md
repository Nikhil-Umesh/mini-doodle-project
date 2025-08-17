# Mini Doodle – Spring Boot Backend (Java 17, Spring Boot 3)

A meeting scheduler with:

- Time slot management (create/modify/delete, FREE/BUSY)
- Meeting scheduling (convert FREE slot to BUSY meeting with title/description/participants)
- Free/Busy aggregation per calendar
- Persistence (H2 for dev, Postgres via Docker)
- OpenAPI docs and Actuator metrics
- Concurrency-safe booking (atomic state transition), optimistic locking on updates
- Sample test for booking race

## Architecture

- **Domain**: `User` (owns) → `Calendar` (owns) → `Slot` (FREE/BUSY). `Meeting` is a 1:1 overlay on a BUSY `Slot`. Participants recorded by email.
- **Time**: Stored as UTC `Instant`. API accepts ISO 8601 with offsets (e.g., `2025-08-18T10:00:00+02:00`), normalized server-side.
- **No overlap**: Slots within the same calendar cannot overlap. Both create/update enforce overlap checks.
- **Booking**: Atomic JPQL update `markBusyIfFree(slotId)` ensures only one booking wins (FREE→BUSY). See `MeetingService`.
- **Indexes**: On `(calendar_id, start_time, end_time)` for range queries.
- **Observability**: Actuator `/actuator/*`, Prometheus `/actuator/prometheus`. OpenAPI at `/swagger-ui.html`.

## Endpoints (high level)

- `POST /users` – create user (and calendar)
- `GET /users/{id}` – fetch user
- `POST /calendars/{calendarId}/slots` – create FREE slot
- `GET /calendars/{calendarId}/slots?from&to&status&page&size` – list slots in window
- `PATCH /slots/{slotId}` – modify slot times or status
- `DELETE /slots/{slotId}` – delete slot
- `POST /meetings` – create meeting on FREE slot `{slotId, title, description, participants[]}`
- `GET /calendars/{calendarId}/meetings?from&to&page&size` – list meetings
- `GET /calendars/{calendarId}/free-busy?from&to` – aggregated free/busy blocks

OpenAPI UI: `http://localhost:8080/swagger-ui.html`

## Run locally (H2)

1. **Prereqs**: JDK 17, Maven, IntelliJ (Windows OK).
2. `mvn spring-boot:run` (or run `DoodleApplication` from IDE).
3. H2 console: `http://localhost:8080/h2` (username: `sa`, empty password).

## Run with Docker Compose (Postgres)

```bash
docker compose up --build
```

- App: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`

## Sample curl

```bash
# 1) Create user (auto-creates calendar)
USER_JSON=$(curl -s -X POST http://localhost:8080/users -H 'Content-Type: application/json'   -d '{"name":"Alice","email":"alice@example.com"}')
CAL=$(echo "$USER_JSON" | sed -n 's/.*"calendarId":"\([^"]*\)".*/\1/p')

# 2) Create slot
curl -s -X POST http://localhost:8080/calendars/$CAL/slots -H 'Content-Type: application/json'   -d '{"start":"2025-08-18T10:00:00+02:00","end":"2025-08-18T11:00:00+02:00"}'

# 3) Book meeting (replace SLOT with actual id from previous response)
SLOT=REPLACE_WITH_SLOT_ID
curl -s -X POST http://localhost:8080/meetings -H 'Content-Type: application/json'   -d '{"slotId":"'"$SLOT"'","title":"Design Review","description":"v1","participants":["a@x.com","b@x.com"]}'

# 4) Free/busy
curl -s "http://localhost:8080/calendars/$CAL/free-busy?from=2025-08-18T00:00:00%2B02:00&to=2025-08-19T00:00:00%2B02:00"
```

## Swagger Testing (Interactive API Docs)

You can test everything visually via Swagger:

1. Run the app (`mvn spring-boot:run` or `docker compose up`).
2. Open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html).
3. Try out endpoints by clicking **“Try it out”** → **“Execute”**.

### Example Swagger requests

- **Create User**
```json
{
  "name": "Alice",
  "email": "alice@example.com"
}
```

- **Create Slot**
```json
{
  "start": "2025-08-18T10:00:00+02:00",
  "end": "2025-08-18T11:00:00+02:00"
}
```

- **Create Meeting**
```json
{
  "slotId": "PUT_SLOT_ID_HERE",
  "title": "Design Review",
  "description": "v1",
  "participants": ["a@x.com", "b@x.com"]
}
```

Swagger will show both **request** and **sample response** inline.

## Design choices for scale & correctness

- **Atomic state transition** prevents double-booking under concurrency spikes.
- **Optimistic locking** via `@Version` prevents lost updates on slot edits.
- **UTC everywhere** avoids DST bugs; clients supply offsets, server normalizes.
- **DTOs separate from entities** for evolvable APIs.
- **Indexes** on range queries; pagination on list endpoints.
- For even stronger guarantees, use **Postgres exclusion constraints** on `tsrange` with GiST indexes (left as optional extension).

## Build

```bash
mvn -DskipTests package
java -jar target/mini-doodle-0.0.1-SNAPSHOT.jar
```

## Monitoring (Prometheus + Grafana)

`docker-compose.yml` includes Prometheus and Grafana.

- Prometheus UI: http://localhost:9090 (scrapes `/actuator/prometheus` from the app)
- Grafana UI: http://localhost:3000 (admin / admin123)
  - Datasource auto-provisioned as **Prometheus**.
  - Create a dashboard and plot:
    - `rate(doodle_meetings_scheduled_total[1m])`
    - `rate(doodle_booking_conflicts_total[1m])`
    - `rate(doodle_slots_created_total[1m])`
    - `histogram_quantile(0.95, sum(rate(doodle_schedule_timer_seconds_bucket[5m])) by (le))`

### Run
```bash
docker compose up --build
# App: http://localhost:8080
# Swagger: http://localhost:8080/swagger-ui.html
# Prometheus: http://localhost:9090
# Grafana: http://localhost:3000
```

## Tests — Testcontainers (PostgreSQL)

`PostgresBookingIT` spins up a real Postgres 16 container and verifies the atomic
FREE→BUSY booking: exactly one concurrent scheduler wins.

Run tests:
```bash
mvn -U -Dtest=PostgresBookingIT test
# or all tests
mvn -U clean test
```