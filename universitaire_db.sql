DROP DATABASE IF EXISTS universitaire_db;

CREATE DATABASE universitaire_db ENCODING 'UTF8' TEMPLATE template0;

\connect universitaire_db
-- Ceci est le requette créé par RATODISOA Jeremi Richan Tossy

-- 1) Table etudiant

CREATE TABLE etudiants (
    num_inscription VARCHAR(20) NOT NULL,    -- ex: UA008021FS2026L1
    nom VARCHAR(50) NOT NULL,
    prenom VARCHAR(60) NOT NULL,
    sexe CHAR(1) NOT NULL,
    date_naissance DATE NOT NULL,
    CONSTRAINT pk_etudiants PRIMARY KEY (num_inscription),
    CONSTRAINT ck_etudiants_sexe CHECK (sexe IN ('M', 'F'))
);

-- Ceci est les requêtes faites par ANJAMAHENINA Ella Gracia

--2)Table classifications
DROP TABLE IF EXISTS classifications CASCADE;

CREATE TABLE classifications (
    id_classification SERIAL PRIMARY KEY,
    num_inscription VARCHAR(20) NOT NULL,
    mention VARCHAR(100) NOT NULL,
    parcours VARCHAR(100) NOT NULL,
    niveau VARCHAR(10) NOT NULL,          
    code_redoublement VARCHAR(20),        
    annee_universitaire VARCHAR(9) NOT NULL, 
    CONSTRAINT fk_classifications_etudiant
        FOREIGN KEY (num_inscription)
        REFERENCES etudiants (num_inscription)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT uq_classification_etudiant_annee
        UNIQUE (num_inscription, annee_universitaire)
);

-- 3) Table matières
DROP TABLE IF EXISTS matieres CASCADE;

CREATE TABLE matieres (
    code_matiere VARCHAR(20) NOT NULL,
    id_prof VARCHAR(20),
    nom_matiere VARCHAR(120) NOT NULL,
    coefficient NUMERIC(4,2) NOT NULL DEFAULT 1.00,
    type_matiere VARCHAR(50),            
    niveau VARCHAR(10) NOT NULL,          
    CONSTRAINT pk_matieres PRIMARY KEY (code_matiere),
    CONSTRAINT ck_matieres_coef CHECK (coefficient > 0)
);

--4) Table notes
DROP TABLE IF EXISTS notes CASCADE;

CREATE TABLE notes (
    id_note SERIAL PRIMARY KEY,
    num_inscription VARCHAR(20) NOT NULL,
    code_matiere VARCHAR(20) NOT NULL,
    valeur_note NUMERIC(4,2) NOT NULL,
    coefficient NUMERIC(4,2),
    session_ou_type VARCHAR(30),         
    date_evaluation DATE NOT NULL DEFAULT CURRENT_DATE,
    CONSTRAINT fk_notes_etudiant
        FOREIGN KEY (num_inscription)
        REFERENCES etudiants (num_inscription)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_notes_matiere
        FOREIGN KEY (code_matiere)
        REFERENCES matieres (code_matiere)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT ck_notes_valeur CHECK (valeur_note >= 0 AND valeur_note <= 20),
    CONSTRAINT ck_notes_coef CHECK (coefficient IS NULL OR coefficient > 0)
);

-- Ceci est la creation de tables fait par RATODISOA Jeremi Richan Tossy

-- 5) table EDT
DROP TABLE IF EXISTS edt CASCADE;

CREATE TABLE edt (
    horaire VARCHAR(20) NOT NULL,
    code_matiere VARCHAR(20) NOT NULL,

    CONSTRAINT pk_edt PRIMARY KEY (horaire),
    CONSTRAINT fk_edt_matiere
        FOREIGN KEY (code_matiere)
        REFERENCES matieres (code_matiere)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

-- Table presences
DROP TABLE IF EXISTS presences CASCADE;

CREATE TABLE presences (
    horaire VARCHAR(20) NOT NULL,
    num_inscription VARCHAR(20) NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'Present',
    CONSTRAINT pk_presences PRIMARY KEY (horaire, num_inscription),
    CONSTRAINT fk_presences_edt
        FOREIGN KEY (horaire)
        REFERENCES edt (horaire)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_presences_etudiant
        FOREIGN KEY (num_inscription)
        REFERENCES etudiants (num_inscription)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT ck_presences_status CHECK (status IN ('Present', 'Absent', 'Retard'))
);

-- Ceci est les requêtes faites par ANJAMAHENINA Ella Gracia

-- Créer le rôle avec droit de connexion (LOGIN) et mot de passe
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'gracia') THEN
        CREATE ROLE gracia WITH LOGIN PASSWORD '@12345678';
    END IF;
END
$$;

-- Autoriser la connexion à la base de données
GRANT CONNECT ON DATABASE universitaire_db TO gracia;

-- Donner les droits nécessaires sur le schéma public pour créer des tables et des séquences 
GRANT USAGE, CREATE ON SCHEMA public TO gracia;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO gracia;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO gracia;

-- Appliquer automatiquement ces droits aux futures tables et séquences créées dans public
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT ALL PRIVILEGES ON TABLES TO gracia;

ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT ALL PRIVILEGES ON SEQUENCES TO gracia;
