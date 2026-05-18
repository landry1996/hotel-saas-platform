-- Housekeeping & Maintenance: room operations lifecycle

CREATE TABLE housekeeping_task (
    id                  UUID        NOT NULL,
    room_id             UUID        NOT NULL,
    task_type           VARCHAR(20) NOT NULL,
    priority            VARCHAR(10) NOT NULL,
    status              VARCHAR(20) NOT NULL,
    assigned_staff_id   UUID,
    scheduled_at        TIMESTAMP,
    started_at          TIMESTAMPTZ,
    completed_at        TIMESTAMPTZ,
    notes               VARCHAR(1000),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT pk_housekeeping_task PRIMARY KEY (id)
);

CREATE INDEX idx_ht_room_status ON housekeeping_task (room_id, status);
CREATE INDEX idx_ht_staff       ON housekeeping_task (assigned_staff_id);

CREATE TABLE inspection_checklist (
    id              UUID        NOT NULL,
    task_id         UUID        NOT NULL,
    inspector_id    UUID        NOT NULL,
    status          VARCHAR(20) NOT NULL,
    completed_at    TIMESTAMPTZ,
    remarks         VARCHAR(1000),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT pk_inspection_checklist PRIMARY KEY (id)
);

CREATE INDEX idx_ic_task ON inspection_checklist (task_id);

CREATE TABLE inspection_checklist_item (
    checklist_id    UUID        NOT NULL,
    code            VARCHAR(50) NOT NULL,
    description     VARCHAR(200) NOT NULL,
    passed          BOOLEAN     NOT NULL DEFAULT FALSE,
    note            VARCHAR(500),
    CONSTRAINT fk_ici_checklist FOREIGN KEY (checklist_id) REFERENCES inspection_checklist(id)
);

CREATE INDEX idx_ici_checklist ON inspection_checklist_item (checklist_id);

CREATE TABLE maintenance_request (
    id                      UUID         NOT NULL,
    room_id                 UUID         NOT NULL,
    reported_by_staff_id    UUID         NOT NULL,
    maintenance_type        VARCHAR(20)  NOT NULL,
    priority                VARCHAR(10)  NOT NULL,
    status                  VARCHAR(20)  NOT NULL,
    description             VARCHAR(1000) NOT NULL,
    assigned_technician_id  UUID,
    scheduled_at            TIMESTAMP,
    resolved_at             TIMESTAMPTZ,
    resolution              VARCHAR(1000),
    iot_alert_ref           VARCHAR(200),
    created_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT pk_maintenance_request PRIMARY KEY (id)
);

CREATE INDEX idx_mr_room_status  ON maintenance_request (room_id, status);
CREATE INDEX idx_mr_technician   ON maintenance_request (assigned_technician_id);

CREATE TABLE room_readiness (
    room_id             UUID        NOT NULL,
    readiness_status    VARCHAR(20) NOT NULL,
    last_task_id        UUID,
    last_inspection_id  UUID,
    blocked_reason      VARCHAR(500),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT pk_room_readiness PRIMARY KEY (room_id)
);
