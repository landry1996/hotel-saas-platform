-- V7: Multi-Property / Hotel Group
-- Adds hotel group hierarchy, property registry, outlets,
-- cross-property loyalty policies and inventory shares.
-- All tables live in the platform schema and are backward-compatible:
-- the group_id column added to tenant is nullable.

-- ─────────────────────────────────────────────────
-- Hotel Group
-- ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS platform.hotel_group (
    id              UUID         NOT NULL PRIMARY KEY,
    code            VARCHAR(60)  NOT NULL,
    name            VARCHAR(200) NOT NULL,
    hq_country_code VARCHAR(2)   NOT NULL,
    status          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ  NOT NULL,
    updated_at      TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_hotel_group_code UNIQUE (code)
);

-- ─────────────────────────────────────────────────
-- Property  (one per tenant — nullable group for standalone hotels)
-- ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS platform.property (
    id            UUID         NOT NULL PRIMARY KEY,
    group_id      UUID         REFERENCES platform.hotel_group(id) ON DELETE SET NULL,
    tenant_id     UUID         NOT NULL UNIQUE REFERENCES platform.tenant(id) ON DELETE CASCADE,
    property_code VARCHAR(60)  NOT NULL,
    name          VARCHAR(200) NOT NULL,
    country_code  VARCHAR(2)   NOT NULL,
    city          VARCHAR(100) NOT NULL,
    star_rating   SMALLINT     NOT NULL DEFAULT 0,
    timezone      VARCHAR(80)  NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMPTZ  NOT NULL,
    updated_at    TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_property_code        UNIQUE (property_code),
    CONSTRAINT chk_property_star_rating CHECK (star_rating BETWEEN 0 AND 5)
);

CREATE INDEX IF NOT EXISTS idx_property_group_id  ON platform.property(group_id);
CREATE INDEX IF NOT EXISTS idx_property_tenant_id ON platform.property(tenant_id);

-- ─────────────────────────────────────────────────
-- Outlet  (restaurant, spa, bar, etc.)
-- ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS platform.outlet (
    id          UUID         NOT NULL PRIMARY KEY,
    property_id UUID         NOT NULL REFERENCES platform.property(id) ON DELETE CASCADE,
    name        VARCHAR(200) NOT NULL,
    outlet_type VARCHAR(30)  NOT NULL,
    capacity    INT,
    status      VARCHAR(20)  NOT NULL DEFAULT 'OPEN',
    created_at  TIMESTAMPTZ  NOT NULL,
    updated_at  TIMESTAMPTZ  NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_outlet_property_id ON platform.outlet(property_id);

-- ─────────────────────────────────────────────────
-- Cross-property loyalty policy
-- ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS platform.property_loyalty_policy (
    id                UUID         NOT NULL PRIMARY KEY,
    group_id          UUID         NOT NULL REFERENCES platform.hotel_group(id) ON DELETE CASCADE,
    policy_type       VARCHAR(40)  NOT NULL,
    earn_multiplier   NUMERIC(6,4) NOT NULL DEFAULT 1.0000,
    redeem_multiplier NUMERIC(6,4) NOT NULL DEFAULT 1.0000,
    effective_from    TIMESTAMPTZ  NOT NULL,
    effective_to      TIMESTAMPTZ,
    created_at        TIMESTAMPTZ  NOT NULL,
    updated_at        TIMESTAMPTZ  NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_plp_group_id ON platform.property_loyalty_policy(group_id);

-- ─────────────────────────────────────────────────
-- Cross-property inventory sharing (bilateral)
-- ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS platform.property_inventory_share (
    id                 UUID        NOT NULL PRIMARY KEY,
    source_property_id UUID        NOT NULL REFERENCES platform.property(id) ON DELETE CASCADE,
    target_property_id UUID        NOT NULL REFERENCES platform.property(id) ON DELETE CASCADE,
    room_type_code     VARCHAR(60) NOT NULL,
    allotment          INT         NOT NULL DEFAULT 0,
    share_type         VARCHAR(30) NOT NULL,
    effective_from     DATE        NOT NULL,
    effective_to       DATE,
    created_at         TIMESTAMPTZ NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_pis_distinct_properties CHECK (source_property_id <> target_property_id)
);

CREATE INDEX IF NOT EXISTS idx_pis_source ON platform.property_inventory_share(source_property_id);
CREATE INDEX IF NOT EXISTS idx_pis_target ON platform.property_inventory_share(target_property_id);

-- ─────────────────────────────────────────────────
-- Backward-compatible extension of tenant
-- ─────────────────────────────────────────────────
ALTER TABLE platform.tenant
    ADD COLUMN IF NOT EXISTS group_id UUID
        REFERENCES platform.hotel_group(id) ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_tenant_group_id ON platform.tenant(group_id);
