-- Guest Journey Management schema
-- Mobile check-in, check-out, in-room messaging, room service, proactive upsell

CREATE TABLE digital_check_in (
    id                      UUID        PRIMARY KEY,
    reservation_id          UUID        NOT NULL,
    guest_id                UUID        NOT NULL,
    status                  VARCHAR(20) NOT NULL,
    estimated_arrival_time  TIMESTAMPTZ,
    document_verified       BOOLEAN     NOT NULL DEFAULT FALSE,
    preference_notes        TEXT,
    submitted_at            TIMESTAMPTZ,
    confirmed_at            TIMESTAMPTZ,
    created_at              TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_dci_reservation ON digital_check_in(reservation_id);
CREATE INDEX idx_dci_guest       ON digital_check_in(guest_id);

CREATE TABLE digital_check_out (
    id                       UUID        PRIMARY KEY,
    reservation_id           UUID        NOT NULL,
    guest_id                 UUID        NOT NULL,
    status                   VARCHAR(20) NOT NULL,
    requested_checkout_time  TIMESTAMPTZ,
    feedback_note            TEXT,
    requested_at             TIMESTAMPTZ,
    confirmed_at             TIMESTAMPTZ,
    created_at               TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_dco_reservation ON digital_check_out(reservation_id);

CREATE TABLE guest_message (
    id                UUID        PRIMARY KEY,
    guest_id          UUID        NOT NULL,
    stay_id           UUID        NOT NULL,
    direction         VARCHAR(20) NOT NULL,
    content           TEXT        NOT NULL,
    status            VARCHAR(20) NOT NULL,
    parent_message_id UUID,
    sent_at           TIMESTAMPTZ,
    read_at           TIMESTAMPTZ,
    created_at        TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_gm_stay    ON guest_message(stay_id);
CREATE INDEX idx_gm_guest   ON guest_message(guest_id);

CREATE TABLE room_service_order (
    id              UUID        PRIMARY KEY,
    guest_id        UUID        NOT NULL,
    room_id         UUID        NOT NULL,
    reservation_id  UUID        NOT NULL,
    status          VARCHAR(30) NOT NULL,
    delivery_notes  TEXT,
    requested_at    TIMESTAMPTZ,
    confirmed_at    TIMESTAMPTZ,
    delivered_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_rso_reservation ON room_service_order(reservation_id);
CREATE INDEX idx_rso_guest       ON room_service_order(guest_id);

CREATE TABLE room_service_order_item (
    order_id    UUID        NOT NULL REFERENCES room_service_order(id) ON DELETE CASCADE,
    item_code   VARCHAR(50) NOT NULL,
    item_name   VARCHAR(100) NOT NULL,
    quantity    INT         NOT NULL CHECK (quantity > 0),
    notes       TEXT
);

CREATE INDEX idx_rsoi_order ON room_service_order_item(order_id);

CREATE TABLE upsell_suggestion (
    id              UUID           PRIMARY KEY,
    guest_id        UUID           NOT NULL,
    reservation_id  UUID           NOT NULL,
    type            VARCHAR(30)    NOT NULL,
    title           VARCHAR(150)   NOT NULL,
    description     TEXT,
    offer_price     NUMERIC(10, 2),
    currency        CHAR(3),
    status          VARCHAR(20)    NOT NULL,
    expires_at      TIMESTAMPTZ,
    responded_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ    NOT NULL
);

CREATE INDEX idx_us_guest       ON upsell_suggestion(guest_id);
CREATE INDEX idx_us_reservation ON upsell_suggestion(reservation_id);
CREATE INDEX idx_us_status      ON upsell_suggestion(status);
