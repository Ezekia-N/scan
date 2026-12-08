-- Équivalent MySQL des tables universitaires. Le schéma PostgreSQL est à la racine.
CREATE DATABASE IF NOT EXISTS universitaire_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs;
USE universitaire_db;

CREATE TABLE IF NOT EXISTS etudiants (
    num_inscription VARCHAR(20) PRIMARY KEY,
    nom VARCHAR(50) NOT NULL,
    prenom VARCHAR(60) NOT NULL,
    sexe CHAR(1) NOT NULL,
    date_naissance DATE NOT NULL,
    CONSTRAINT ck_etudiants_sexe CHECK (sexe IN ('M', 'F'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS classifications (
    id_classification INT AUTO_INCREMENT PRIMARY KEY,
    num_inscription VARCHAR(20) NOT NULL,
    mention VARCHAR(100) NOT NULL,
    parcours VARCHAR(100) NOT NULL,
    niveau VARCHAR(10) NOT NULL,
    code_redoublement VARCHAR(20),
    annee_universitaire VARCHAR(9) NOT NULL,
    CONSTRAINT fk_classifications_etudiant FOREIGN KEY (num_inscription)
        REFERENCES etudiants (num_inscription) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT uq_classification_etudiant_annee UNIQUE (num_inscription, annee_universitaire)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS matieres (
    code_matiere VARCHAR(20) PRIMARY KEY,
    id_prof VARCHAR(20),
    nom_matiere VARCHAR(120) NOT NULL,
    coefficient DECIMAL(4,2) NOT NULL DEFAULT 1.00,
    type_matiere VARCHAR(50),
    niveau VARCHAR(10) NOT NULL,
    CONSTRAINT ck_matieres_coef CHECK (coefficient > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notes (
    id_note INT AUTO_INCREMENT PRIMARY KEY,
    num_inscription VARCHAR(20) NOT NULL,
    code_matiere VARCHAR(20) NOT NULL,
    valeur_note DECIMAL(4,2) NOT NULL,
    coefficient DECIMAL(4,2),
    session_ou_type VARCHAR(30),
    date_evaluation DATE NOT NULL DEFAULT (CURRENT_DATE),
    CONSTRAINT fk_notes_etudiant FOREIGN KEY (num_inscription)
        REFERENCES etudiants (num_inscription) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_notes_matiere FOREIGN KEY (code_matiere)
        REFERENCES matieres (code_matiere) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_notes_valeur CHECK (valeur_note BETWEEN 0 AND 20),
    CONSTRAINT ck_notes_coef CHECK (coefficient IS NULL OR coefficient > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS edt (
    horaire VARCHAR(20) PRIMARY KEY,
    code_matiere VARCHAR(20) NOT NULL,
    CONSTRAINT fk_edt_matiere FOREIGN KEY (code_matiere)
        REFERENCES matieres (code_matiere) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS presences (
    horaire VARCHAR(20) NOT NULL,
    num_inscription VARCHAR(20) NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'Present',
    PRIMARY KEY (horaire, num_inscription),
    CONSTRAINT fk_presences_edt FOREIGN KEY (horaire)
        REFERENCES edt (horaire) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_presences_etudiant FOREIGN KEY (num_inscription)
        REFERENCES etudiants (num_inscription) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_presences_status CHECK (status IN ('Present', 'Absent', 'Retard'))
) ENGINE=InnoDB;
