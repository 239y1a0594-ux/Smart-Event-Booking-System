# SeatSure — Smart Event Booking System

A Java 17 / Spring Boot booking application backed by PostgreSQL. It demonstrates database-serialized inventory allocation, expiring holds, idempotent confirmation, server-side ownership checks, and inventory reconciliation.

## Requirements
- Java 17+
- Maven 3.9+ (or use the included Docker setup)
- Docker Desktop with Docker Compose

## Run locally (recommended)
1. Extract the ZIP and open a terminal in this folder.
2. Run `docker compose up --build`.
3. Wait until the app starts, then open http://localhost:8080.
4. Sign up, log in, create an event, and test holds/bookings.

PostgreSQL data is persisted in the `booking_data` Docker volume. Flyway creates the schema on startup. To stop: `docker compose down`. To remove the database volume too: `docker compose down -v` (this deletes local data).

## Run without Docker
Create a PostgreSQL database named `bookingdb`, user `booking`, password `booking123`, then run:

```bash
mvn spring-boot:run
```

Override settings with `DATABASE_URL`, `DB_USERNAME`, `DB_PASSWORD`, `PORT`, and `HOLD_MINUTES` environment variables.

## Main API
All endpoints except signup require HTTP Basic authentication. Sign up first, then use the same email/password as Basic credentials.

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/auth/signup` | Create account `{fullName,email,password}` |
| POST | `/api/events` | Create event `{name,capacity}` |
| GET | `/api/events` | List events and live available count |
| POST | `/api/events/{eventId}/holds` | Hold `{quantity}` seats (1–20) |
| POST | `/api/holds/{holdId}/confirm` | Confirm; requires `Idempotency-Key` header |
| DELETE | `/api/holds/{holdId}` | Cancel own active hold |
| DELETE | `/api/bookings/{bookingId}` | Cancel own confirmed booking |
| GET | `/api/me/bookings` | List own holds and bookings |

## Correctness design
- **G1 no oversell:** every inventory-changing operation first obtains a PostgreSQL row-level `PESSIMISTIC_WRITE` lock on the event row. Under that lock, the service expires overdue holds, checks `remaining_seats`, and decrements it in the same transaction. The lock serializes simultaneous claims on the same event. The database also checks `remaining_seats >= 0` and `remaining_seats <= capacity`.
- **G2 expiry:** a scheduled sweeper runs every 10 seconds. Event listing and new hold creation also lazily expire overdue holds under the event row lock. Expiration changes a hold from ACTIVE to EXPIRED and returns its quantity exactly once.
- **G3 idempotency:** `bookings.idempotency_key` is UNIQUE and `bookings.hold_id` is UNIQUE. Confirm retries look up the stored booking and return it. The same key cannot be reused for a different hold. The browser keeps a key per hold for retries in the current session.
- **G4 ownership:** confirm/cancel operations compare the authenticated user's database ID with the hold/booking owner on the server. UI hiding is not used as an access-control mechanism.
- **G5 reconciliation:** `events.remaining_seats` is the inventory counter. Active holds decrement it; hold expiry/cancellation and booking cancellation increment it; confirmation only changes the allocation from hold to booking and does not change inventory. Thus `available = remaining_seats = capacity - active holds - confirmed bookings`, assuming all writes go through this service.

Lock order is event row then hold/booking row for mutation paths. Keep this order if extending the service to reduce deadlock risk. Never add a read-then-write inventory check outside the transaction.

## Manual concurrency check
Create an event with capacity 1. Sign up two users in separate browsers. Send simultaneous `POST /api/events/1/holds` requests with quantity 1. Exactly one should return 200; the other should return 409. Refresh the event list and verify available is 0. Cancel/expire the winning hold and verify availability returns to 1.

## Deployment (Render example)
1. Push this repository to your own GitHub account (keep it private until the deadline if required).
2. In Render create a PostgreSQL database and a Web Service from the repository using the Dockerfile.
3. Set `DATABASE_URL` to Render's **internal** PostgreSQL connection URL, `DB_USERNAME` and `DB_PASSWORD` to the database credentials, and `HOLD_MINUTES=2`.
4. Deploy and open the generated HTTPS URL. Test signup, event creation, hold, confirm, cancel and expiry on the deployed service.
5. Do not submit a deployment URL until you have personally tested it.

## Important limitations / next hardening steps
This is a learning/hackathon starter, not a production ticketing platform. Add rate limiting, email verification, password reset, audit logging, observability, and a dedicated organiser role before production use. For multi-region deployments, keep all inventory writes on the same PostgreSQL primary. The demo frontend uses HTTP Basic credentials in session storage for simplicity; replace it with a secure server-side session or short-lived token flow before production.

### Run the included smoke test
After starting the app, execute `./scripts/concurrency-smoke-test.sh` (Git Bash/WSL/Linux/macOS). It creates two test accounts and races them for one seat. Use fresh email addresses each run, or change `EMAIL_A` and `EMAIL_B`. Expected result: one HTTP 200 and one HTTP 409.

For Render, make sure the `DATABASE_URL` is in JDBC form, for example `jdbc:postgresql://HOST:5432/DATABASE`, not the raw `postgresql://` URI. Copy the host, database, username and password from the Render database details.
