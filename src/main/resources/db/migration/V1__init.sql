CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('USER', 'ADMIN')),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE component_category (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE components (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT NOT NULL REFERENCES component_category(id),
    vendor VARCHAR(80) NOT NULL,
    model VARCHAR(120) NOT NULL,
    price NUMERIC(12,2) NOT NULL CHECK (price >= 0),
    image_url VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE component_specs (
    id BIGSERIAL PRIMARY KEY,
    component_id BIGINT NOT NULL REFERENCES components(id) ON DELETE CASCADE,
    spec_key VARCHAR(100) NOT NULL,
    spec_value VARCHAR(200) NOT NULL
);

CREATE TABLE builds (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    name VARCHAR(120) NOT NULL,
    description VARCHAR(1500),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE build_items (
    id BIGSERIAL PRIMARY KEY,
    build_id BIGINT NOT NULL REFERENCES builds(id) ON DELETE CASCADE,
    category_id BIGINT NOT NULL REFERENCES component_category(id),
    component_id BIGINT NOT NULL REFERENCES components(id),
    qty INTEGER NOT NULL CHECK (qty >= 1)
);

CREATE TABLE compatibility_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_type VARCHAR(80) NOT NULL,
    left_key VARCHAR(100) NOT NULL,
    left_value VARCHAR(200) NOT NULL,
    right_key VARCHAR(100) NOT NULL,
    right_value VARCHAR(200) NOT NULL,
    message VARCHAR(800) NOT NULL,
    severity VARCHAR(20) NOT NULL CHECK (severity IN ('ERROR', 'WARNING'))
);

CREATE TABLE build_metrics (
    id BIGSERIAL PRIMARY KEY,
    build_id BIGINT NOT NULL UNIQUE REFERENCES builds(id) ON DELETE CASCADE,
    total_price NUMERIC(12,2) NOT NULL,
    total_power INTEGER NOT NULL,
    performance_score INTEGER NOT NULL,
    perf_per_price NUMERIC(12,3) NOT NULL
);

CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id BIGINT,
    details VARCHAR(1500),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE price_history (
    id BIGSERIAL PRIMARY KEY,
    component_id BIGINT NOT NULL REFERENCES components(id) ON DELETE CASCADE,
    price NUMERIC(12,2) NOT NULL CHECK (price >= 0),
    captured_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_components_category_active ON components(category_id, is_active);
CREATE INDEX idx_component_specs_component ON component_specs(component_id);
CREATE INDEX idx_builds_user ON builds(user_id);
CREATE INDEX idx_build_items_build ON build_items(build_id);
CREATE INDEX idx_build_items_component ON build_items(component_id);
CREATE INDEX idx_build_metrics_build ON build_metrics(build_id);
CREATE INDEX idx_audit_log_user_created ON audit_log(user_id, created_at DESC);
CREATE INDEX idx_price_history_component_captured ON price_history(component_id, captured_at DESC);
