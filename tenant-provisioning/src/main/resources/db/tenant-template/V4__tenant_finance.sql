-- Finance: general ledger accounts + accounting periods + close jobs
-- (V4__tenant_finance_closing.sql content merged here to eliminate the duplicate V4 version)

CREATE TABLE IF NOT EXISTS general_ledger_account (
    id           uuid         PRIMARY KEY,
    code         varchar(50)  NOT NULL UNIQUE,
    name         varchar(180) NOT NULL,
    type         varchar(30)  NOT NULL,
    reconcilable boolean      NOT NULL DEFAULT false,
    active       boolean      NOT NULL DEFAULT true,
    created_at   timestamptz  NOT NULL DEFAULT now(),
    updated_at   timestamptz  NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS accounting_period (
    id         uuid        PRIMARY KEY,
    code       varchar(50) NOT NULL UNIQUE,
    start_date date        NOT NULL,
    end_date   date        NOT NULL,
    status     varchar(30) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_accounting_period_status ON accounting_period(status);

-- Period close jobs (requires optimistic locking — version column for @Version)
CREATE TABLE IF NOT EXISTS accounting_period_close_job (
    id             uuid         PRIMARY KEY,
    period_id      uuid         NOT NULL REFERENCES accounting_period(id),
    status         varchar(40)  NOT NULL,
    started_at     timestamptz,
    completed_at   timestamptz,
    requested_by   varchar(180),
    failure_reason varchar(255),
    version        bigint       NOT NULL DEFAULT 0
);
