CREATE TABLE IF NOT EXISTS ${tenantSchema}.reservation (
    id uuid PRIMARY KEY,
    client_id uuid NOT NULL REFERENCES ${tenantSchema}.client(id),
    chambre_id uuid NOT NULL REFERENCES ${tenantSchema}.chambre(id),
    code_reservation varchar(50) NOT NULL UNIQUE,
    date_reservation timestamptz NOT NULL DEFAULT now(),
    date_arrivee_prevue date NOT NULL,
    date_depart_prevue date NOT NULL,
    nombre_adultes integer NOT NULL,
    nombre_enfants integer NOT NULL DEFAULT 0,
    statut varchar(40) NOT NULL,
    montant_total numeric(19,4) NOT NULL DEFAULT 0,
    devise varchar(3) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CHECK (date_arrivee_prevue < date_depart_prevue)
);
CREATE INDEX IF NOT EXISTS idx_reservation_chambre_dates ON ${tenantSchema}.reservation(chambre_id, date_arrivee_prevue, date_depart_prevue);

CREATE TABLE IF NOT EXISTS ${tenantSchema}.sejour (
    id uuid PRIMARY KEY,
    reservation_id uuid NOT NULL UNIQUE REFERENCES ${tenantSchema}.reservation(id),
    date_check_in_reelle timestamptz,
    date_check_out_reelle timestamptz,
    statut varchar(40) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);
