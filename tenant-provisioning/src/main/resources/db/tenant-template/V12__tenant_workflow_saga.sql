-- Saga orchestration tables
-- Stores durable saga state enabling recovery, retry, and audit of long-running workflows

CREATE TABLE saga_instance (
    id                  UUID        PRIMARY KEY,
    correlation_id      UUID        NOT NULL,
    type                VARCHAR(40) NOT NULL,
    state               VARCHAR(20) NOT NULL,
    current_step_index  INT         NOT NULL DEFAULT 0,
    context_json        TEXT,
    created_at          TIMESTAMPTZ NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_saga_correlation ON saga_instance(correlation_id);
CREATE INDEX idx_saga_type        ON saga_instance(type);
CREATE INDEX idx_saga_state       ON saga_instance(state);
CREATE INDEX idx_saga_type_state  ON saga_instance(type, state);

CREATE TABLE saga_step_log (
    saga_instance_id  UUID        NOT NULL REFERENCES saga_instance(id) ON DELETE CASCADE,
    step_index        INT         NOT NULL,
    step_name         VARCHAR(80) NOT NULL,
    status            VARCHAR(30) NOT NULL,
    executed_at       TIMESTAMPTZ,
    error_message     TEXT,
    PRIMARY KEY (saga_instance_id, step_index)
);

CREATE INDEX idx_ssl_saga ON saga_step_log(saga_instance_id);
