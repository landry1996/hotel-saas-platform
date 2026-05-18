-- V8: Distribution channel manager tables (tenant-scoped, no schema prefix)

CREATE TABLE IF NOT EXISTS distribution_channel (
    id           uuid         PRIMARY KEY,
    name         varchar(120) NOT NULL,
    type         varchar(30)  NOT NULL,
    external_code varchar(80),
    active       boolean      NOT NULL DEFAULT true,
    created_at   timestamptz  NOT NULL DEFAULT now(),
    updated_at   timestamptz  NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_dist_channel_type ON distribution_channel(type);
CREATE INDEX IF NOT EXISTS idx_dist_channel_active ON distribution_channel(active);

CREATE TABLE IF NOT EXISTS channel_rate_plan (
    id              uuid         PRIMARY KEY,
    channel_id      uuid         NOT NULL REFERENCES distribution_channel(id),
    name            varchar(120) NOT NULL,
    room_type_id    uuid         NOT NULL,
    rate            numeric(10,2) NOT NULL,
    currency        char(3)      NOT NULL,
    commission_rate numeric(5,4) NOT NULL DEFAULT 0,
    active          boolean      NOT NULL DEFAULT true,
    valid_from      timestamptz  NOT NULL,
    valid_to        timestamptz  NOT NULL,
    created_at      timestamptz  NOT NULL DEFAULT now(),
    updated_at      timestamptz  NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_rate_plan_channel ON channel_rate_plan(channel_id);
CREATE INDEX IF NOT EXISTS idx_rate_plan_room_type ON channel_rate_plan(room_type_id);

CREATE TABLE IF NOT EXISTS external_reservation (
    id               uuid         PRIMARY KEY,
    channel_id       uuid         NOT NULL REFERENCES distribution_channel(id),
    external_ref     varchar(120) NOT NULL,
    room_type_code   varchar(40),
    guest_first_name varchar(100),
    guest_last_name  varchar(100),
    guest_email      varchar(255),
    check_in         date,
    check_out        date,
    total_amount     numeric(12,2),
    currency         char(3),
    commission_amount numeric(12,2),
    status           varchar(20)  NOT NULL DEFAULT 'NEW',
    imported_at      timestamptz,
    created_at       timestamptz  NOT NULL DEFAULT now(),
    updated_at       timestamptz  NOT NULL DEFAULT now(),
    CONSTRAINT uk_ext_res_channel_ref UNIQUE (channel_id, external_ref)
);

CREATE INDEX IF NOT EXISTS idx_ext_res_channel ON external_reservation(channel_id);
CREATE INDEX IF NOT EXISTS idx_ext_res_status ON external_reservation(status);

CREATE TABLE IF NOT EXISTS commission_entry (
    id                uuid         PRIMARY KEY,
    channel_id        uuid         NOT NULL REFERENCES distribution_channel(id),
    external_ref      varchar(120) NOT NULL,
    base_amount       numeric(12,2) NOT NULL,
    commission_rate   numeric(5,4)  NOT NULL,
    commission_amount numeric(12,2) NOT NULL,
    currency          char(3)       NOT NULL,
    billing_period    char(7)       NOT NULL,
    status            varchar(20)   NOT NULL DEFAULT 'PENDING',
    created_at        timestamptz   NOT NULL DEFAULT now(),
    updated_at        timestamptz   NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_commission_channel ON commission_entry(channel_id);
CREATE INDEX IF NOT EXISTS idx_commission_period ON commission_entry(billing_period);

CREATE TABLE IF NOT EXISTS rate_parity_alert (
    id               uuid          PRIMARY KEY,
    channel_id       uuid          NOT NULL REFERENCES distribution_channel(id),
    room_type_id     uuid          NOT NULL,
    date             date          NOT NULL,
    channel_rate     numeric(10,2) NOT NULL,
    reference_rate   numeric(10,2) NOT NULL,
    currency         char(3)       NOT NULL,
    deviation_percent numeric(6,2) NOT NULL,
    alerted_at       timestamptz   NOT NULL,
    created_at       timestamptz   NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_parity_alert_channel ON rate_parity_alert(channel_id);
CREATE INDEX IF NOT EXISTS idx_parity_alert_date ON rate_parity_alert(date DESC);
