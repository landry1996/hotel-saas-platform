CREATE TABLE IF NOT EXISTS platform.refresh_token (
    id uuid PRIMARY KEY,
    user_id uuid NOT NULL,
    tenant_id uuid,
    token_hash varchar(128) NOT NULL UNIQUE,
    family_id varchar(120),
    parent_token_id varchar(120),
    status varchar(40) NOT NULL,
    issued_at timestamptz,
    expires_at timestamptz,
    revoked_at timestamptz,
    revoke_reason varchar(255)
);

CREATE TABLE IF NOT EXISTS platform.mfa_enrollment (
    id uuid PRIMARY KEY,
    user_id uuid NOT NULL,
    method varchar(40) NOT NULL,
    secret text NOT NULL,
    verified boolean NOT NULL DEFAULT false,
    enrolled_at timestamptz,
    verified_at timestamptz
);
