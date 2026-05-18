CREATE TABLE IF NOT EXISTS accounting_period_close_approval_bridge (
    id                  uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    close_job_id        uuid        NOT NULL UNIQUE,
    approval_request_id uuid        NOT NULL UNIQUE,
    created_at          timestamptz NOT NULL DEFAULT now(),
    version             bigint      NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_close_approval_bridge_job ON accounting_period_close_approval_bridge(close_job_id);
