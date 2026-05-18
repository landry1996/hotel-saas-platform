-- Revenue Intelligence: demand forecasts and price recommendations per room type

CREATE TABLE demand_forecast (
    id              UUID        NOT NULL,
    room_type_id    UUID        NOT NULL,
    forecast_date   DATE        NOT NULL,
    window_from     DATE        NOT NULL,
    window_to       DATE        NOT NULL,
    predicted_occupancy_rate DOUBLE PRECISION NOT NULL,
    demand_level    VARCHAR(10) NOT NULL,
    confirmed_bookings INT      NOT NULL DEFAULT 0,
    total_rooms     INT         NOT NULL,
    lead_time_factor DOUBLE PRECISION NOT NULL DEFAULT 1.0,
    generated_at    TIMESTAMPTZ NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL,
    CONSTRAINT pk_demand_forecast PRIMARY KEY (id)
);

CREATE INDEX idx_df_room_type_date ON demand_forecast (room_type_id, forecast_date);

CREATE TABLE revenue_recommendation (
    id                      UUID            NOT NULL,
    room_type_id            UUID            NOT NULL,
    target_date             DATE            NOT NULL,
    base_rate               NUMERIC(10, 2)  NOT NULL,
    recommended_rate        NUMERIC(10, 2)  NOT NULL,
    yield_multiplier        NUMERIC(8, 4)   NOT NULL,
    demand_level            VARCHAR(10)     NOT NULL,
    predicted_occupancy_rate DOUBLE PRECISION NOT NULL,
    rationale               VARCHAR(500),
    status                  VARCHAR(20)     NOT NULL,
    generated_at            TIMESTAMPTZ     NOT NULL,
    created_at              TIMESTAMPTZ     NOT NULL,
    CONSTRAINT pk_revenue_recommendation PRIMARY KEY (id)
);

CREATE INDEX idx_rr_room_type_date ON revenue_recommendation (room_type_id, target_date);
