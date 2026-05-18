-- Guest Intelligence & Segmentation tables
-- Applied to each htl_<tenant_code> schema

CREATE TABLE guest_segment (
    id              UUID PRIMARY KEY,
    guest_id        UUID NOT NULL,
    segment         VARCHAR(50)  NOT NULL,
    rfm_score       SMALLINT     NOT NULL DEFAULT 0,
    recency_score   SMALLINT     NOT NULL DEFAULT 0,
    frequency_score SMALLINT     NOT NULL DEFAULT 0,
    monetary_score  SMALLINT     NOT NULL DEFAULT 0,
    computed_at     TIMESTAMPTZ  NOT NULL,
    valid_until     TIMESTAMPTZ,
    tenant_code     VARCHAR(50),
    CONSTRAINT uq_guest_segment_guest_id UNIQUE (guest_id)
);

CREATE TABLE guest_recommendation (
    id                  UUID PRIMARY KEY,
    guest_id            UUID         NOT NULL,
    recommendation_type VARCHAR(80)  NOT NULL,
    title               VARCHAR(200) NOT NULL,
    body                TEXT,
    priority            SMALLINT     NOT NULL DEFAULT 0,
    status              VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    created_at          TIMESTAMPTZ  NOT NULL,
    expires_at          TIMESTAMPTZ
);

CREATE INDEX idx_guest_segment_guest_id  ON guest_segment(guest_id);
CREATE INDEX idx_guest_segment_segment   ON guest_segment(segment);
CREATE INDEX idx_guest_rec_guest_id      ON guest_recommendation(guest_id);
CREATE INDEX idx_guest_rec_status        ON guest_recommendation(status);
CREATE INDEX idx_guest_rec_guest_status  ON guest_recommendation(guest_id, status);
