package com.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.model.CopieExamen;
import com.model.Examen;

public class CopieExamenDAO {
    private static final String SELECT_COPIE = """
            SELECT c.id, c.num_inscription, c.statut, c.version_qr, c.date_creation, c.date_impression,
                   et.nom, et.prenom, e.id AS examen_id, e.date_examen, e.session_examen, m.nom_matiere
            FROM copie_examen c
            JOIN etudiants et ON et.num_inscription = c.num_inscription
            JOIN examens e ON e.id = c.examen_id
            JOIN matieres m ON m.code_matiere = e.code_matiere
            """;

    public List<Examen> listerExamens(Connection connexion) throws SQLException {
        String sql = """
                SELECT e.id AS examen_id, e.date_examen, e.session_examen, m.nom_matiere
                FROM examens e JOIN matieres m ON m.code_matiere = e.code_matiere
                ORDER BY e.date_examen DESC, m.nom_matiere, e.id DESC
                """;
        List<Examen> examens = new ArrayList<>();
        try (PreparedStatement requete = connexion.prepareStatement(sql);
                ResultSet lignes = requete.executeQuery()) {
            while (lignes.next()) {
                examens.add(lireExamen(lignes));
            }
        }
        return examens;
    }

    public boolean verrouillerInscription(Connection connexion, int examenId, String numInscription)
            throws SQLException {
        String sql = """
                SELECT 1 FROM inscriptions_examens WHERE examen_id = ? AND num_inscription = ? FOR SHARE
                """;
        try (PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setInt(1, examenId);
            requete.setString(2, numInscription);
            try (ResultSet lignes = requete.executeQuery()) {
                return lignes.next();
            }
        }
    }

    public Optional<CopieExamen> trouverParInscription(Connection connexion, int examenId, String numInscription)
            throws SQLException {
        String sql = SELECT_COPIE + "WHERE c.examen_id = ? AND c.num_inscription = ?";
        try (PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setInt(1, examenId);
            requete.setString(2, numInscription);
            return lireCopie(requete);
        }
    }

    public Optional<CopieExamen> trouverParHash(Connection connexion, byte[] hash) throws SQLException {
        try (PreparedStatement requete = connexion.prepareStatement(SELECT_COPIE + "WHERE c.token_hash = ?")) {
            requete.setBytes(1, hash);
            return lireCopie(requete);
        }
    }

    public Optional<CopieExamen> verrouillerCopie(Connection connexion, long id) throws SQLException {
        String sql = SELECT_COPIE + "WHERE c.id = ? FOR UPDATE OF c";
        try (PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setLong(1, id);
            return lireCopie(requete);
        }
    }

    public void inserer(Connection connexion, int examenId, String numInscription, byte[] hash) throws SQLException {
        String sql = "INSERT INTO copie_examen (examen_id, num_inscription, token_hash) VALUES (?, ?, ?)";
        try (PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setInt(1, examenId);
            requete.setString(2, numInscription);
            requete.setBytes(3, hash);
            requete.executeUpdate();
        }
    }

    public boolean remplacerHash(Connection connexion, long id, byte[] hash) throws SQLException {
        String sql = """
                UPDATE copie_examen
                SET token_hash = ?, version_qr = version_qr + 1,
                    statut = 'EN_ATTENTE_IMPRESSION', date_impression = NULL
                WHERE id = ? AND token_hash <> ?
                """;
        try (PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setBytes(1, hash);
            requete.setLong(2, id);
            requete.setBytes(3, hash);
            return requete.executeUpdate() == 1;
        }
    }

    public void marquerImprimee(Connection connexion, long id) throws SQLException {
        String sql = "UPDATE copie_examen SET statut = 'IMPRIMEE', date_impression = CURRENT_TIMESTAMP WHERE id = ?";
        try (PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setLong(1, id);
            requete.executeUpdate();
        }
    }

    private Optional<CopieExamen> lireCopie(PreparedStatement requete) throws SQLException {
        try (ResultSet ligne = requete.executeQuery()) {
            if (!ligne.next()) {
                return Optional.empty();
            }
            return Optional.of(new CopieExamen(ligne.getLong("id"), ligne.getString("num_inscription"),
                    ligne.getString("nom"), ligne.getString("prenom"), lireExamen(ligne),
                    CopieExamen.Statut.valueOf(ligne.getString("statut")), ligne.getInt("version_qr"),
                    ligne.getObject("date_creation", LocalDateTime.class),
                    ligne.getObject("date_impression", LocalDateTime.class)));
        }
    }

    private Examen lireExamen(ResultSet ligne) throws SQLException {
        return new Examen(ligne.getInt("examen_id"), ligne.getString("nom_matiere"),
                ligne.getObject("date_examen", LocalDate.class), ligne.getString("session_examen"));
    }
}
