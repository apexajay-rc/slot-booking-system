CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE app_users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(190) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('USER', 'MANAGER')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE slots (
    id BIGSERIAL PRIMARY KEY,
    resource_name VARCHAR(120) NOT NULL,
    resource_key VARCHAR(120) NOT NULL,
    start_time TIMESTAMPTZ NOT NULL,
    end_time TIMESTAMPTZ NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('AVAILABLE', 'BLOCKED')),
    created_by BIGINT NOT NULL REFERENCES app_users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_slot_time CHECK (end_time > start_time),
    CONSTRAINT ex_slots_no_resource_overlap EXCLUDE USING gist
      (resource_key WITH =, tstzrange(start_time, end_time, '[)') WITH &&)
);
CREATE INDEX idx_slots_start_time ON slots(start_time);
CREATE INDEX idx_slots_resource_key ON slots(resource_key);

CREATE TABLE bookings (
    id BIGSERIAL PRIMARY KEY,
    slot_id BIGINT NOT NULL UNIQUE REFERENCES slots(id),
    user_id BIGINT NOT NULL REFERENCES app_users(id),
    status VARCHAR(20) NOT NULL CHECK (status IN ('CONFIRMED')),
    booked_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_bookings_user_id ON bookings(user_id);
