-- Invoice header (must be created before invoice lines)
CREATE TABLE IF NOT EXISTS facture (
    id             uuid          PRIMARY KEY,
    sejour_id      uuid          REFERENCES sejour(id),
    numero_facture varchar(50)   NOT NULL UNIQUE,
    date_emission  timestamptz   NOT NULL,
    montant_ht     numeric(19,4) NOT NULL,
    montant_tva    numeric(19,4) NOT NULL,
    montant_ttc    numeric(19,4) NOT NULL,
    devise         varchar(3)    NOT NULL,
    statut         varchar(40)   NOT NULL,
    created_at     timestamptz   NOT NULL DEFAULT now(),
    updated_at     timestamptz   NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_facture_sejour ON facture(sejour_id);

-- Invoice lines
CREATE TABLE IF NOT EXISTS facture_ligne (
    id           uuid          PRIMARY KEY,
    facture_id   uuid          NOT NULL REFERENCES facture(id),
    code_ligne   varchar(80)   NOT NULL,
    libelle      varchar(255)  NOT NULL,
    quantity     numeric(19,4) NOT NULL,
    unit_price   numeric(19,4) NOT NULL,
    tax_rate     numeric(8,4)  NOT NULL,
    montant_ht   numeric(19,4) NOT NULL,
    montant_taxe numeric(19,4) NOT NULL,
    montant_ttc  numeric(19,4) NOT NULL,
    created_at   timestamptz   NOT NULL DEFAULT now(),
    updated_at   timestamptz   NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_facture_ligne_facture ON facture_ligne(facture_id);

-- Payments
CREATE TABLE IF NOT EXISTS paiement (
    id                 uuid          PRIMARY KEY,
    reservation_id     uuid          NOT NULL REFERENCES reservation(id),
    reference_paiement varchar(100)  NOT NULL UNIQUE,
    date_paiement      timestamptz   NOT NULL,
    montant            numeric(19,4) NOT NULL,
    devise             varchar(3)    NOT NULL,
    methode            varchar(40)   NOT NULL,
    statut             varchar(40)   NOT NULL,
    created_at         timestamptz   NOT NULL DEFAULT now(),
    updated_at         timestamptz   NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_paiement_reservation ON paiement(reservation_id);

-- Refunds
CREATE TABLE IF NOT EXISTS refund (
    id          uuid          PRIMARY KEY,
    payment_id  uuid          NOT NULL REFERENCES paiement(id),
    reference   varchar(120)  NOT NULL UNIQUE,
    amount      numeric(19,4) NOT NULL,
    currency    varchar(3)    NOT NULL,
    reason      text          NOT NULL,
    refunded_at timestamptz   NOT NULL,
    created_at  timestamptz   NOT NULL DEFAULT now(),
    updated_at  timestamptz   NOT NULL DEFAULT now()
);

-- Accounting journal entries
CREATE TABLE IF NOT EXISTS accounting_journal_entry (
    id              uuid          PRIMARY KEY,
    invoice_id      uuid          REFERENCES facture(id),
    payment_id      uuid          REFERENCES paiement(id),
    refund_id       uuid          REFERENCES refund(id),
    journal_code    varchar(50)   NOT NULL,
    reference_value varchar(120)  NOT NULL,
    description     text          NOT NULL,
    total_debit     numeric(19,4) NOT NULL,
    total_credit    numeric(19,4) NOT NULL,
    currency        varchar(3)    NOT NULL,
    posted_at       timestamptz   NOT NULL,
    created_at      timestamptz   NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS accounting_entry_line (
    id               uuid          PRIMARY KEY,
    journal_entry_id uuid          NOT NULL REFERENCES accounting_journal_entry(id),
    account_code     varchar(80)   NOT NULL,
    entry_type       varchar(20)   NOT NULL,
    amount           numeric(19,4) NOT NULL,
    description      text,
    created_at       timestamptz   NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_accounting_entry_line_journal ON accounting_entry_line(journal_entry_id);
