-- À exécuter dans la base MySQL qui contient etudiants et matieres (InnoDB).
CREATE TABLE IF NOT EXISTS examens (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code_matiere VARCHAR(20) NOT NULL,
    date_examen DATE NOT NULL,
    session_examen VARCHAR(40) NOT NULL,
    CONSTRAINT fk_examens_matiere FOREIGN KEY (code_matiere)
        REFERENCES matieres (code_matiere) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS inscriptions_examens (
    examen_id INT NOT NULL,
    num_inscription VARCHAR(20) NOT NULL,
    PRIMARY KEY (examen_id, num_inscription),
    CONSTRAINT fk_inscriptions_examens_examen FOREIGN KEY (examen_id)
        REFERENCES examens (id) ON DELETE RESTRICT,
    CONSTRAINT fk_inscriptions_examens_etudiant FOREIGN KEY (num_inscription)
        REFERENCES etudiants (num_inscription) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS copie_examen (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    examen_id INT NOT NULL,
    num_inscription VARCHAR(20) NOT NULL,
    token_hash BINARY(32) NOT NULL,
    statut ENUM('EN_ATTENTE_IMPRESSION', 'IMPRIMEE', 'RENDUE', 'CORRIGEE')
        NOT NULL DEFAULT 'EN_ATTENTE_IMPRESSION',
    version_qr INT NOT NULL DEFAULT 1,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_impression TIMESTAMP NULL DEFAULT NULL,
    CONSTRAINT uq_copie_examen_inscription UNIQUE (examen_id, num_inscription),
    CONSTRAINT uq_copie_examen_token UNIQUE (token_hash),
    CONSTRAINT ck_copie_examen_version CHECK (version_qr > 0),
    CONSTRAINT fk_copie_examen_inscription FOREIGN KEY (examen_id, num_inscription)
        REFERENCES inscriptions_examens (examen_id, num_inscription)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;
