CREATE TABLE IF NOT EXISTS platform.resource_permission_grant (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id uuid NOT NULL,
    user_id uuid NOT NULL,
    module varchar(60) NOT NULL,
    action varchar(60) NOT NULL,
    resource_type varchar(120) NOT NULL,
    resource_id varchar(255) NOT NULL,
    active boolean NOT NULL DEFAULT true,
    granted_at timestamptz NOT NULL DEFAULT now(),
    granted_by uuid NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_resource_permission_grant_tenant_user_active
    ON platform.resource_permission_grant(tenant_id, user_id, active);
