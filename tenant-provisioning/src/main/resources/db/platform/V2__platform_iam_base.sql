-- V2: Platform IAM base — indexes on auth-related columns
-- V3 (iam_enterprise) will add refresh_token and mfa_enrollment.

CREATE INDEX IF NOT EXISTS idx_platform_user_email    ON platform.platform_user(email);
CREATE INDEX IF NOT EXISTS idx_tenant_membership_user ON platform.tenant_membership(platform_user_id);
CREATE INDEX IF NOT EXISTS idx_tenant_domain_primary  ON platform.tenant_domain(tenant_id, is_primary);
