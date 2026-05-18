CREATE TABLE IF NOT EXISTS ${tenantSchema}.client (
    id uuid PRIMARY KEY,
    status varchar(40) NOT NULL DEFAULT 'ACTIVE',
    nom varchar(120),
    prenom varchar(120),
    email varchar(180),
    telephone varchar(40),
    nationalite varchar(80),
    piece_identite_type varchar(50),
    piece_identite_numero varchar(80),
    preference_langue varchar(10),
    notes_internes text,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS ${tenantSchema}.type_chambre (
    id uuid PRIMARY KEY,
    code_type varchar(50) NOT NULL UNIQUE,
    libelle_type varchar(120) NOT NULL,
    capacite_adultes integer NOT NULL,
    capacite_enfants integer NOT NULL DEFAULT 0,
    prix_base numeric(19,4) NOT NULL,
    devise_base varchar(3) NOT NULL,
    actif boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS ${tenantSchema}.chambre (
    id uuid PRIMARY KEY,
    type_chambre_id uuid NOT NULL REFERENCES ${tenantSchema}.type_chambre(id),
    numero_chambre varchar(20) NOT NULL UNIQUE,
    etage integer,
    aile varchar(50),
    statut varchar(40) NOT NULL DEFAULT 'AVAILABLE',
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);
