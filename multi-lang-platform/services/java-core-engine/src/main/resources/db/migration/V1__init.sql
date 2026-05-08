CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    passwd_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    legacy_customer_code VARCHAR(64),
    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE TABLE inventory_items (
    id BIGSERIAL PRIMARY KEY,
    sku VARCHAR(64) NOT NULL,
    quantity INT NOT NULL,
    reserved_qty INT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_inventory_sku UNIQUE (sku)
);

CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users (id),
    status VARCHAR(32) NOT NULL,
    total_cents BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE order_lines (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders (id),
    sku VARCHAR(64) NOT NULL,
    qty INT NOT NULL,
    unit_price_cents BIGINT NOT NULL
);

CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders (id),
    status VARCHAR(32) NOT NULL,
    provider_ref VARCHAR(128),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_payments_order UNIQUE (order_id)
);

-- Partial CQRS read model (sometimes out of sync — see OrderProjectionService)
CREATE TABLE order_read_summary (
    order_id BIGINT PRIMARY KEY REFERENCES orders (id),
    user_email VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL,
    line_count INT NOT NULL DEFAULT 0,
    last_synced_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Index only on status; TODO: missing composite index (slow queries in prod)
CREATE INDEX idx_orders_status ON orders (status);
