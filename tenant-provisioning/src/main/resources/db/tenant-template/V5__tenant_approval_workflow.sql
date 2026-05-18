CREATE TABLE IF NOT EXISTS approval_request (
    id            uuid         PRIMARY KEY,
    tenant_id     uuid         NOT NULL,
    action_type   varchar(60)  NOT NULL,
    resource_type varchar(80)  NOT NULL,
    resource_id   varchar(120) NOT NULL,
    payload_json  text,
    requested_by  uuid         NOT NULL,
    approver_id   uuid,
    status        varchar(40)  NOT NULL,
    requested_at  timestamptz  NOT NULL,
    decided_at    timestamptz,
    decision_note text,
    version       bigint       NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_approval_request_tenant_status ON approval_request(tenant_id, status);
