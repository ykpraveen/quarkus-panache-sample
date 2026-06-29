CREATE SEQUENCE IF NOT EXISTS identity.users_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS identity.users (
    id BIGINT PRIMARY KEY DEFAULT nextval('identity.users_seq'),
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(16) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);
