CREATE TABLE app_users (
 id BIGSERIAL PRIMARY KEY, full_name VARCHAR(120) NOT NULL, email VARCHAR(180) NOT NULL UNIQUE,
 password_hash VARCHAR(100) NOT NULL, role VARCHAR(20) NOT NULL DEFAULT 'USER', created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE events (
 id BIGSERIAL PRIMARY KEY, name VARCHAR(180) NOT NULL, capacity INTEGER NOT NULL CHECK (capacity > 0),
 remaining_seats INTEGER NOT NULL CHECK (remaining_seats >= 0 AND remaining_seats <= capacity),
 organiser_id BIGINT NOT NULL REFERENCES app_users(id), created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE seat_holds (
 id BIGSERIAL PRIMARY KEY, event_id BIGINT NOT NULL REFERENCES events(id), user_id BIGINT NOT NULL REFERENCES app_users(id),
 quantity INTEGER NOT NULL CHECK (quantity > 0), status VARCHAR(20) NOT NULL,
 expires_at TIMESTAMPTZ NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_holds_expiry ON seat_holds(event_id, status, expires_at);
CREATE INDEX idx_holds_user ON seat_holds(user_id, created_at DESC);
CREATE TABLE bookings (
 id BIGSERIAL PRIMARY KEY, hold_id BIGINT NOT NULL UNIQUE REFERENCES seat_holds(id), event_id BIGINT NOT NULL REFERENCES events(id),
 user_id BIGINT NOT NULL REFERENCES app_users(id), quantity INTEGER NOT NULL CHECK (quantity > 0),
 status VARCHAR(20) NOT NULL, idempotency_key VARCHAR(120) NOT NULL UNIQUE,
 created_at TIMESTAMPTZ NOT NULL DEFAULT now(), cancelled_at TIMESTAMPTZ
);
CREATE INDEX idx_bookings_user ON bookings(user_id, created_at DESC);
