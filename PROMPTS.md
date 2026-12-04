# AI assistance log — SeatSure

Keep this file updated while developing. The entries below describe the actual design discussions used to prepare this starter. After you make each corresponding Git commit in **your own repository**, replace the commit note with that real GitHub commit URL. Do not invent or backdate commit links.

## 2026-12-04 — Project structure and API flow
- **Asked:** Help scaffold a Java Spring Boot booking backend with signup, events, holds, confirm, cancellation and a small browser UI.
- **AI output:** Spring Boot REST API, PostgreSQL schema, basic-auth login and static HTML/CSS/JS interface.
- **What needed checking:** Generated code is not automatically a verified deployment; I must run it locally, inspect the API responses and fix any compile/runtime issues before claiming it works.
- **What I did:** Kept the implementation in a normal Maven project with Flyway migrations and documented local Docker startup.
- **Commit:** Add the real GitHub commit URL after committing this project structure.

## 2026-12-04 — Concurrency / no-oversell guarantee (G1)
- **Asked:** Prevent two simultaneous users from claiming the final seat.
- **AI output:** Use a pessimistic write lock on the event inventory row and decrement inventory in the same database transaction.
- **What could have been wrong:** A plain Java `if (available >= quantity)` followed by a save is unsafe because two requests can read the same available count before either writes.
- **What I did:** The service locks the event row with `PESSIMISTIC_WRITE`, expires old holds, checks remaining inventory and decrements it inside one transaction. PostgreSQL CHECK constraints also reject negative or over-capacity inventory. I included a manual two-user concurrency test procedure; run it before submission.
- **Commit:** Add the real GitHub commit URL after committing and testing the inventory-lock change.

## 2026-12-04 — Expiry and inventory reconciliation (G2/G5)
- **Asked:** Make abandoned holds release seats and ensure seats are not returned twice.
- **AI output:** Combine a scheduled expiry sweeper with lazy expiry when listing events or creating a hold.
- **What needed care:** Expiry must be a one-way state transition from ACTIVE to EXPIRED, under the same event lock; otherwise the sweeper and a user request could both increment inventory.
- **What I did:** Expiry selects only ACTIVE holds whose expiry time has passed, marks them EXPIRED and increments inventory within the event transaction. Cancellation only increments inventory when the hold is still ACTIVE.
- **Commit:** Add the real GitHub commit URL after committing and testing expiry/cancellation races.

## 2026-12-04 — Idempotent confirmation (G3)
- **Asked:** Make confirmation safe when a client retries after a timeout.
- **AI output:** Store the idempotency key with the booking and add a database uniqueness constraint.
- **What needed care:** A lookup alone is not enough under concurrent retries. The database UNIQUE constraint is the final duplicate guard; the same event lock and a second lookup after acquiring it make same-event retries return the stored booking.
- **What I did:** Added UNIQUE constraints for both idempotency_key and hold_id, validates key ownership/reuse, and keeps the browser key per hold in session storage. Test duplicate requests using the same key.
- **Commit:** Add the real GitHub commit URL after committing and testing duplicate and concurrent confirmation requests.

## 2026-12-04 — Server-side authorisation (G4)
- **Asked:** Stop a user from confirming or cancelling another user's hold/booking by guessing an ID.
- **AI output:** Compare the authenticated user's database ID to the owner ID in each mutation service method.
- **What needed care:** Hiding buttons in the frontend is not security. Every endpoint must enforce ownership independently.
- **What I did:** Added owner checks in confirm, hold cancellation and booking cancellation. Test by signing in as user B and sending user A's IDs directly through the API; expect HTTP 403.
- **Commit:** Add the real GitHub commit URL after committing and testing cross-user access denial.

## Before submission — evidence to add
- Record Java/Maven versions and actual local test output.
- Add a real concurrency test result (requests sent, status codes, final availability).
- Add a real deployed URL only after testing the public deployment.
- Replace every commit note above with a real commit URL from your repository.
