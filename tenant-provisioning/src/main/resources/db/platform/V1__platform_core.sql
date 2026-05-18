-- V1: Platform schema + core tables
-- Creates the platform schema and all tables required by platform-scoped JPA entities.

CREATE SCHEMA IF NOT EXISTS platform;

-- ─────────────────────────────────────────────────
-- Tenant registry
-- ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS platform.tenant (
    id             uuid         PRIMARY KEY,
    code           varchar(50)  NOT NULL,
    schema_name    varchar(63)  NOT NULL,
    legal_name     varchar(180) NOT NULL,
    public_name    varchar(180) NOT NULL,
    status         varchar(20)  NOT NULL,
    timezone       varchar(80)  NOT NULL,
    locale         varchar(20)  NOT NULL,
    currency_code  varchar(3)   NOT NULL,
    created_at     timestamptz  NOT NULL,
    updated_at     timestamptz  NOT NULL,
    CONSTRAINT uk_platform_tenant_code        UNIQUE (code),
    CONSTRAINT uk_platform_tenant_schema_name UNIQUE (schema_name)
);

CREATE TABLE IF NOT EXISTS platform.tenant_domain (
    id                 uuid         PRIMARY KEY,
    tenant_id          uuid         NOT NULL REFERENCES platform.tenant(id),
    fqdn               varchar(255) NOT NULL,
    domain_type        varchar(20)  NOT NULL,
    is_primary         boolean      NOT NULL DEFAULT false,
    is_verified        boolean      NOT NULL DEFAULT false,
    ssl_status         varchar(20)  NOT NULL,
    verification_token varchar(120),
    created_at         timestamptz  NOT NULL,
    updated_at         timestamptz  NOT NULL,
    CONSTRAINT uk_platform_tenant_domain_fqdn UNIQUE (fqdn)
);

CREATE TABLE IF NOT EXISTS platform.tenant_branding (
    tenant_id               uuid PRIMARY KEY REFERENCES platform.tenant(id),
    logo_url                text,
    logo_mono_url           text,
    favicon_url             text,
    primary_color           varchar(20),
    secondary_color         varchar(20),
    accent_color            varchar(20),
    public_email_from_name  varchar(120),
    hero_image_url          text,
    login_background_url    text,
    created_at              timestamptz NOT NULL,
    updated_at              timestamptz NOT NULL
);

-- ─────────────────────────────────────────────────
-- Platform users
-- ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS platform.platform_user (
    id                       uuid         PRIMARY KEY,
    first_name               varchar(120) NOT NULL,
    last_name                varchar(120) NOT NULL,
    email                    varchar(180) NOT NULL,
    phone_number             varchar(40)  NOT NULL,
    password_hash            text         NOT NULL,
    identity_document_type   varchar(20)  NOT NULL,
    identity_document_number varchar(80)  NOT NULL,
    nationality_code         varchar(2)   NOT NULL,
    gender                   varchar(20),
    professional_activity    varchar(150) NOT NULL,
    email_verified_at        timestamptz,
    phone_verified_at        timestamptz,
    mfa_enabled              boolean      NOT NULL DEFAULT false,
    status                   varchar(20)  NOT NULL,
    last_login_at            timestamptz,
    created_at               timestamptz  NOT NULL,
    updated_at               timestamptz  NOT NULL,
    CONSTRAINT uk_platform_user_email    UNIQUE (email),
    CONSTRAINT uk_platform_user_identity UNIQUE (identity_document_type, identity_document_number, nationality_code)
);

CREATE TABLE IF NOT EXISTS platform.tenant_membership (
    id                uuid        PRIMARY KEY,
    tenant_id         uuid        NOT NULL REFERENCES platform.tenant(id),
    platform_user_id  uuid        NOT NULL REFERENCES platform.platform_user(id),
    role_code         varchar(50) NOT NULL,
    is_owner          boolean     NOT NULL DEFAULT false,
    is_default        boolean     NOT NULL DEFAULT false,
    status            varchar(20) NOT NULL,
    created_at        timestamptz NOT NULL,
    updated_at        timestamptz NOT NULL,
    CONSTRAINT uk_platform_tenant_membership UNIQUE (tenant_id, platform_user_id)
);

CREATE TABLE IF NOT EXISTS platform.provisioning_log (
    id              uuid        PRIMARY KEY,
    tenant_id       uuid        NOT NULL REFERENCES platform.tenant(id),
    operation_type  varchar(50) NOT NULL,
    status          varchar(40) NOT NULL,
    executed_at     timestamptz NOT NULL,
    details_json    text
);

CREATE INDEX IF NOT EXISTS idx_provisioning_log_tenant ON platform.provisioning_log(tenant_id);
