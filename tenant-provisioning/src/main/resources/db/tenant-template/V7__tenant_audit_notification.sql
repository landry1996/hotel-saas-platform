-- V7: Audit log + notification tables (tenant-scoped, no schema prefix — search_path is set to tenant schema)

-- Audit log
CREATE TABLE IF NOT EXISTS audit_log (
    id                      uuid         PRIMARY KEY,
    action_at               timestamptz  NOT NULL,
    actor_type              varchar(60)  NOT NULL,
    actor_identifier        varchar(180) NOT NULL,
    action                  varchar(120) NOT NULL,
    target_entity           varchar(120) NOT NULL,
    target_entity_identifier varchar(255) NOT NULL,
    before_value            text,
    after_value             text,
    tenant_code             varchar(50),
    request_id              varchar(120),
    ip_address              varchar(64),
    result                  varchar(40),
    created_at              timestamptz  NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_audit_log_action_at    ON audit_log(action_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_log_tenant_code  ON audit_log(tenant_code);
CREATE INDEX IF NOT EXISTS idx_audit_log_target       ON audit_log(target_entity, target_entity_identifier);

-- Notifications
CREATE TABLE IF NOT EXISTS notification (
    id                   uuid         PRIMARY KEY,
    type_notification    varchar(80)  NOT NULL,
    canal_notification   varchar(20)  NOT NULL,
    destinataire         varchar(255) NOT NULL,
    sujet                text,
    contenu              text         NOT NULL,
    statut_notification  varchar(40)  NOT NULL,
    reference_metier     varchar(255),
    created_at           timestamptz  NOT NULL DEFAULT now(),
    updated_at           timestamptz  NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_notification_status ON notification(statut_notification);

-- Notification outbox (for reliable async delivery via polling)
CREATE TABLE IF NOT EXISTS notification_outbox (
    id              uuid         PRIMARY KEY,
    notification_id uuid         NOT NULL,
    event_type      varchar(80)  NOT NULL,
    channel         varchar(20)  NOT NULL,
    recipient       varchar(255) NOT NULL,
    subject         text,
    content         varchar(4000) NOT NULL,
    tenant_code     varchar(50),
    attempt_count   integer      NOT NULL DEFAULT 0,
    next_attempt_at timestamptz,
    status          varchar(40)  NOT NULL DEFAULT 'PENDING',
    last_error      varchar(2000),
    created_at      timestamptz  NOT NULL DEFAULT now(),
    updated_at      timestamptz  NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_notification_outbox_status_next ON notification_outbox(status, next_attempt_at)
    WHERE status IN ('PENDING', 'RETRY');
