-- SaaS Plans: subscription, feature flags, usage metering

CREATE TABLE platform.tenant_subscription (
    id                   UUID         NOT NULL PRIMARY KEY,
    tenant_id            UUID         NOT NULL UNIQUE REFERENCES platform.tenant(id) ON DELETE CASCADE,
    plan_code            VARCHAR(30)  NOT NULL,
    status               VARCHAR(20)  NOT NULL,
    trial_ends_at        TIMESTAMPTZ,
    current_period_start TIMESTAMPTZ  NOT NULL,
    current_period_end   TIMESTAMPTZ  NOT NULL,
    created_at           TIMESTAMPTZ  NOT NULL,
    updated_at           TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_tenant_subscription_tenant_id ON platform.tenant_subscription(tenant_id);
CREATE INDEX idx_tenant_subscription_status    ON platform.tenant_subscription(status);

-- Per-tenant feature flag overrides (above or below what the plan grants)
CREATE TABLE platform.tenant_feature_flag (
    id              UUID         NOT NULL PRIMARY KEY,
    tenant_id       UUID         NOT NULL REFERENCES platform.tenant(id) ON DELETE CASCADE,
    feature_key     VARCHAR(80)  NOT NULL,
    enabled         BOOLEAN      NOT NULL,
    override_reason VARCHAR(255),
    created_at      TIMESTAMPTZ  NOT NULL,
    updated_at      TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_tenant_feature_flag UNIQUE (tenant_id, feature_key)
);

CREATE INDEX idx_tenant_feature_flag_tenant ON platform.tenant_feature_flag(tenant_id);

-- Usage metering: one row per tenant / meter / billing period
CREATE TABLE platform.usage_meter (
    id           UUID        NOT NULL PRIMARY KEY,
    tenant_id    UUID        NOT NULL REFERENCES platform.tenant(id) ON DELETE CASCADE,
    meter_key    VARCHAR(80) NOT NULL,
    period_start TIMESTAMPTZ NOT NULL,
    period_end   TIMESTAMPTZ NOT NULL,
    quantity     BIGINT      NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ NOT NULL,
    updated_at   TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_usage_meter_period UNIQUE (tenant_id, meter_key, period_start)
);

CREATE INDEX idx_usage_meter_tenant_key ON platform.usage_meter(tenant_id, meter_key);
