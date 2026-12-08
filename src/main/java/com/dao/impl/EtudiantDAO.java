/* Ceci est le code d'implementation de l'interface IEtudiant.java (RATODISOA Jeremi Richan Tossy)*/

package com.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dao.IEtudiant;
import com.data.ConnexionDB;
import com.model.Etudiant;

public class EtudiantDAO implements IEtudiant
{
    private static final String SELECT =
        "SELECT num_inscription, nom, prenom, sexe, date_naissance FROM etudiants";

    @Override
    public void inserer(Etudiant e) throws SQLException
    {
        String sql = "INSERT INTO etudiants (num_inscription, nom, prenom, sexe, date_naissance) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection cx = ConnexionDB.getConnection(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, e.getNumInscription());
            ps.setString(2, e.getNom());
            ps.setString(3, e.getPrenom());
            ps.setString(4, e.getSexe());
            ps.setObject(5, e.getDateNaissance());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean modifier(Etudiant e) throws SQLException
    {
        String sql = "UPDATE etudiants SET nom = ?, prenom = ?, sexe = ?, date_naissance = ? "
                   + "WHERE num_inscription = ?";
        try (Connection cx = ConnexionDB.getConnection(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, e.getNom());
            ps.setString(2, e.getPrenom());
            ps.setString(3, e.getSexe());
            ps.setObject(4, e.getDateNaissance());
            ps.setString(5, e.getNumInscription());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean supprimer(String numInscription) throws SQLException
    {
        String sql = "DELETE FROM etudiants WHERE num_inscription = ?";
        try (Connection cx = ConnexionDB.getConnection(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            ps.setString(1, numInscription);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Etudiant> trouverParNumero(String numInscription) throws SQLException
    {
        List<Etudiant> liste = lister(SELECT + " WHERE num_inscription = ?", numInscription);
        return liste.isEmpty() ? Optional.empty() : Optional.of(liste.get(0));
    }

    @Override
    public List<Etudiant> trouverTous() throws SQLException
    {
        return lister(SELECT + " ORDER BY nom, prenom");
    }

    @Override
    public List<Etudiant> rechercher(String motCle) throws SQLException
    {
        String motif = "%" + motCle + "%";
        return lister(SELECT + " WHERE LOWER(nom) LIKE LOWER(?) OR LOWER(prenom) LIKE LOWER(?) "
                    + "OR LOWER(num_inscription) LIKE LOWER(?) "
                    + "ORDER BY nom, prenom", motif, motif, motif);
    }

    @Override
    public int compter() throws SQLException
    {
        try (Connection cx = ConnexionDB.getConnection();
             Statement st = cx.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM etudiants"))
        {
            rs.next();
            return rs.getInt(1);
        }
    }

    // ---- outils internes ----
    private List<Etudiant> lister(String sql, String... parametres) throws SQLException
    {
        List<Etudiant> resultat = new ArrayList<>();
        try (Connection cx = ConnexionDB.getConnection(); PreparedStatement ps = cx.prepareStatement(sql))
        {
            for (int i = 0; i < parametres.length; i++)
            {
                ps.setString(i + 1, parametres[i]);
            }
            try (ResultSet rs = ps.executeQuery())
            {
                while (rs.next())
                {
                    resultat.add(mapper(rs));
                }
            }
        }
        return resultat;
    }

    static Etudiant mapper(ResultSet rs) throws SQLException
    {
        Etudiant e = new Etudiant();
        e.setNumInscription(rs.getString("num_inscription"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        e.setSexe(rs.getString("sexe"));
        Date dateNaissance = rs.getDate("date_naissance");
        e.setDateNaissance(dateNaissance == null ? null : dateNaissance.toLocalDate());
        return e;
    }
}
