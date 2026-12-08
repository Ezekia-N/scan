/* Ceci est le Interface qui se refere au table Etudiant (RATODISOA Jeremi Richan Tossy)*/

package com.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.model.Etudiant;

public interface IEtudiant
{
    void inserer(Etudiant etudiant) throws SQLException;

    boolean modifier(Etudiant etudiant) throws SQLException;

    boolean supprimer(String numInscription) throws SQLException;

    Optional<Etudiant> trouverParNumero(String numInscription) throws SQLException;

    List<Etudiant> trouverTous() throws SQLException;

    List<Etudiant> rechercher(String motCle) throws SQLException;

    int compter() throws SQLException;
}
