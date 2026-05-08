INSERT INTO users (email, passwd_hash, role, legacy_customer_code) VALUES
('admin@example.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ADMIN', 'LEG-001'),
('ops@example.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'OPS', NULL),
('buyer@example.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'BUYER', 'LEG-XYZ');

-- password for all seeded users: "password" (Spring Security sample bcrypt)

INSERT INTO inventory_items (sku, quantity, reserved_qty, version) VALUES
('SKU-DEMO-1', 1000, 0, 0),
('SKU-OOS', 0, 0, 0),
('SKU-EXPENSIVE', 50, 5, 0);

INSERT INTO orders (user_id, status, total_cents) VALUES
(3, 'SHIPPED', 19999);

INSERT INTO order_lines (order_id, sku, qty, unit_price_cents) VALUES
(1, 'SKU-DEMO-1', 2, 9999);

INSERT INTO order_read_summary (order_id, user_email, status, line_count) VALUES
(1, 'buyer@example.com', 'SHIPPED', 1);

-- Dirty legacy: payment marked COMPLETED but order still SHIPPED (should be PAID) — training scenario
INSERT INTO payments (order_id, status, provider_ref) VALUES
(1, 'COMPLETED', 'legacy-migration-orphan');
