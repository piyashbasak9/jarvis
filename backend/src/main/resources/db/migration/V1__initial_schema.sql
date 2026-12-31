CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE users (
    id UUID PRIMARY KEY,
    google_sub VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(320) NOT NULL,
    name VARCHAR(200) NOT NULL,
    avatar_url TEXT,
    base_currency CHAR(3) NOT NULL DEFAULT 'BDT',
    timezone VARCHAR(80) NOT NULL DEFAULT 'Asia/Dhaka',
    week_start_day SMALLINT NOT NULL DEFAULT 6,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    last_login_at TIMESTAMPTZ
);

CREATE INDEX idx_users_email ON users (email);
