CREATE SEQUENCE IF NOT EXISTS orders.orders_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS orders.order_items_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS orders.orders (
    id BIGINT PRIMARY KEY DEFAULT nextval('orders.orders_seq'),
    customer_id VARCHAR(255) NOT NULL,
    status VARCHAR(16) NOT NULL,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS orders.order_items (
    id BIGINT PRIMARY KEY DEFAULT nextval('orders.order_items_seq'),
    order_id BIGINT NOT NULL REFERENCES orders.orders(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price NUMERIC(12,2) NOT NULL
);
