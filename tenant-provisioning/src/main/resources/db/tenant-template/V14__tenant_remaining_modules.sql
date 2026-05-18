-- Restaurant, Concierge, Service-Ops, Staff, Pricing, Loyalty, Events

CREATE TABLE ${tenantSchema}.dining_table (
    id           uuid         PRIMARY KEY,
    table_number varchar(20)  NOT NULL UNIQUE,
    capacity     integer      NOT NULL,
    status       varchar(40)  NOT NULL,
    location     varchar(120),
    created_at   timestamptz  NOT NULL DEFAULT now(),
    updated_at   timestamptz  NOT NULL DEFAULT now()
);

CREATE TABLE ${tenantSchema}.dining_reservation (
    id               uuid        PRIMARY KEY,
    table_id         uuid        NOT NULL REFERENCES ${tenantSchema}.dining_table(id),
    guest_id         uuid        NOT NULL REFERENCES ${tenantSchema}.client(id),
    party_size       integer     NOT NULL,
    status           varchar(40) NOT NULL,
    reserved_at      timestamptz NOT NULL,
    special_requests text,
    created_at       timestamptz NOT NULL DEFAULT now(),
    updated_at       timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE ${tenantSchema}.concierge_request (
    id                uuid         PRIMARY KEY,
    guest_id          uuid         NOT NULL REFERENCES ${tenantSchema}.client(id),
    type              varchar(60)  NOT NULL,
    status            varchar(40)  NOT NULL,
    details           varchar(1000) NOT NULL,
    assigned_staff_id uuid,
    resolution        text,
    requested_at      timestamptz  NOT NULL,
    completed_at      timestamptz,
    created_at        timestamptz  NOT NULL DEFAULT now(),
    updated_at        timestamptz  NOT NULL DEFAULT now()
);

CREATE TABLE ${tenantSchema}.service_request (
    id                uuid        PRIMARY KEY,
    guest_id          uuid        NOT NULL REFERENCES ${tenantSchema}.client(id),
    room_number       varchar(20) NOT NULL,
    type              varchar(60) NOT NULL,
    status            varchar(40) NOT NULL,
    notes             text,
    assigned_staff_id uuid,
    requested_at      timestamptz NOT NULL,
    resolved_at       timestamptz,
    created_at        timestamptz NOT NULL DEFAULT now(),
    updated_at        timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE ${tenantSchema}.staff_member (
    id         uuid        PRIMARY KEY,
    first_name varchar(80) NOT NULL,
    last_name  varchar(80) NOT NULL,
    email      varchar(180) NOT NULL UNIQUE,
    phone      varchar(40),
    role       varchar(60) NOT NULL,
    status     varchar(40) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE ${tenantSchema}.pricing_rule (
    id           uuid          PRIMARY KEY,
    room_type_id uuid          NOT NULL REFERENCES ${tenantSchema}.type_chambre(id),
    name         varchar(120)  NOT NULL,
    type         varchar(60)   NOT NULL,
    base_rate    numeric(19,4) NOT NULL,
    modifier     numeric(19,4),
    valid_from   date          NOT NULL,
    valid_to     date          NOT NULL,
    active       boolean       NOT NULL DEFAULT true,
    created_at   timestamptz   NOT NULL DEFAULT now(),
    updated_at   timestamptz   NOT NULL DEFAULT now()
);

CREATE TABLE ${tenantSchema}.loyalty_account (
    id             uuid        PRIMARY KEY,
    guest_id       uuid        NOT NULL UNIQUE REFERENCES ${tenantSchema}.client(id),
    member_number  varchar(50) NOT NULL UNIQUE,
    tier           varchar(40) NOT NULL,
    points_balance integer     NOT NULL DEFAULT 0,
    created_at     timestamptz NOT NULL DEFAULT now(),
    updated_at     timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE ${tenantSchema}.points_transaction (
    id           uuid        PRIMARY KEY,
    account_id   uuid        NOT NULL REFERENCES ${tenantSchema}.loyalty_account(id),
    type         varchar(40) NOT NULL,
    points       integer     NOT NULL,
    reference_id varchar(80),
    description  text,
    transacted_at timestamptz NOT NULL,
    created_at   timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE ${tenantSchema}.hotel_event (
    id               uuid           PRIMARY KEY,
    name             varchar(200)   NOT NULL,
    description      text,
    venue            varchar(200)   NOT NULL,
    max_capacity     integer        NOT NULL,
    price_per_person numeric(10,2)  NOT NULL,
    currency         varchar(3)     NOT NULL,
    status           varchar(40)    NOT NULL,
    start_at         timestamptz    NOT NULL,
    end_at           timestamptz    NOT NULL,
    created_at       timestamptz    NOT NULL DEFAULT now(),
    updated_at       timestamptz    NOT NULL DEFAULT now()
);

CREATE TABLE ${tenantSchema}.event_booking (
    id         uuid        PRIMARY KEY,
    event_id   uuid        NOT NULL REFERENCES ${tenantSchema}.hotel_event(id),
    guest_id   uuid        NOT NULL REFERENCES ${tenantSchema}.client(id),
    seats      integer     NOT NULL,
    status     varchar(40) NOT NULL,
    booked_at  timestamptz NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);
