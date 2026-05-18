-- V9: Platform Admin Separation
-- Adds platform-scoped audit log, support-access workflow, and role hierarchy index.

-- ─────────────────────────────────────────────────
-- Platform audit log (platform schema, never tenant-scoped)
-- ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS platform.platform_audit_log (
    id               uuid         PRIMARY KEY,
    event_type       varchar(80)  NOT NULL,
    actor_user_id    uuid         NOT NULL REFERENCES platform.platform_user(id),
    actor_email      varchar(180) NOT NULL,
    target_tenant_id uuid         REFERENCES platform.tenant(id),
    target_user_id   uuid,
    details_json     text,
    ip_address       varchar(50),
    user_agent       varchar(500),
    occurred_at      timestamptz  NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_platform_audit_log_actor    ON platform.platform_audit_log(actor_user_id);
CREATE INDEX IF NOT EXISTS idx_platform_audit_log_tenant   ON platform.platform_audit_log(target_tenant_id);
CREATE INDEX IF NOT EXISTS idx_platform_audit_log_occurred ON platform.platform_audit_log(occurred_at DESC);
CREATE INDEX IF NOT EXISTS idx_platform_audit_log_type     ON platform.platform_audit_log(event_type);

-- ─────────────────────────────────────────────────
-- Support access request (platform schema)
-- ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS platform.support_access_request (
    id                  uuid         PRIMARY KEY,
    requester_user_id   uuid         NOT NULL REFERENCES platform.platform_user(id),
    tenant_id           uuid         NOT NULL REFERENCES platform.tenant(id),
    scope               varchar(60)  NOT NULL,
    justification       text         NOT NULL,
    status              varchar(30)  NOT NULL,
    is_read_only        boolean      NOT NULL DEFAULT true,
    sensitive_data_allowed boolean   NOT NULL DEFAULT false,
    approved_by_user_id uuid         REFERENCES platform.platform_user(id),
    rejected_by_user_id uuid         REFERENCES platform.platform_user(id),
    expires_at          timestamptz,
    revoked_at          timestamptz,
    revoked_by_user_id  uuid         REFERENCES platform.platform_user(id),
    reviewer_note       text,
    created_at          timestamptz  NOT NULL,
    updated_at          timestamptz  NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_support_access_req_requester ON platform.support_access_request(requester_user_id);
CREATE INDEX IF NOT EXISTS idx_support_access_req_tenant    ON platform.support_access_request(tenant_id);
CREATE INDEX IF NOT EXISTS idx_support_access_req_status    ON platform.support_access_request(status);

-- ─────────────────────────────────────────────────
-- Role lookup performance index
-- ─────────────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_tenant_membership_role ON platform.tenant_membership(role_code);

-- ─────────────────────────────────────────────────
-- Rename PLATFORM_ADMIN → PLATFORM_SUPER_ADMIN in seed data
-- (idempotent: only updates if old value exists)
-- ─────────────────────────────────────────────────
UPDATE platform.tenant_membership
SET role_code = 'PLATFORM_SUPER_ADMIN'
WHERE role_code = 'PLATFORM_ADMIN';
