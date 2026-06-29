CREATE SEQUENCE IF NOT EXISTS catalog.categories_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS catalog.products_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS catalog.categories (
    id BIGINT PRIMARY KEY DEFAULT nextval('catalog.categories_seq'),
    name VARCHAR(120) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS catalog.products (
    id BIGINT PRIMARY KEY DEFAULT nextval('catalog.products_seq'),
    name VARCHAR(160) NOT NULL,
    description VARCHAR(512),
    price NUMERIC(12,2) NOT NULL,
    category_id BIGINT NOT NULL REFERENCES catalog.categories(id),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    deleted_at TIMESTAMPTZ NULL,
    version BIGINT NOT NULL DEFAULT 0
);
