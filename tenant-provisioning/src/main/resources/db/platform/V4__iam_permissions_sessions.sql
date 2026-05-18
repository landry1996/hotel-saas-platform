CREATE TABLE IF NOT EXISTS platform.permission_grant (
    id uuid PRIMARY KEY,
    tenant_id uuid NOT NULL,
    user_id uuid NOT NULL,
    module varchar(50) NOT NULL,
    action varchar(50) NOT NULL,
    scope varchar(120),
    granted_at timestamptz NOT NULL,
    granted_by varchar(120),
    enabled boolean NOT NULL DEFAULT true
);
CREATE INDEX IF NOT EXISTS idx_permission_grant_tenant_user ON platform.permission_grant(tenant_id, user_id);

CREATE TABLE IF NOT EXISTS platform.user_session (
    id uuid PRIMARY KEY,
    user_id uuid NOT NULL,
    tenant_id uuid,
    refresh_token_family_id varchar(120),
    ip_address varchar(64),
    user_agent text,
    device_name varchar(120),
    created_at timestamptz NOT NULL,
    last_seen_at timestamptz,
    expires_at timestamptz,
    revoked boolean NOT NULL DEFAULT false,
    revoked_at timestamptz,
    revoke_reason varchar(255)
);
CREATE INDEX IF NOT EXISTS idx_user_session_tenant_user ON platform.user_session(tenant_id, user_id);
