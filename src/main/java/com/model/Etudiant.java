/*Ceci est la classe entité de la table Etudiant (RATODISOA Jeremi Richan Tossy)*/

package com.model;

import java.time.LocalDate;

/** Table etudiants. */
public class Etudiant
{
    private String numInscription;
    private String nom;
    private String prenom;
    private String sexe;              // "M" ou "F"
    private LocalDate dateNaissance;

    public Etudiant() {}

    public Etudiant(String numInscription, String nom, String prenom, String sexe, LocalDate dateNaissance)
    {
        this.numInscription = numInscription;
        this.nom = nom;
        this.prenom = prenom;
        this.sexe = sexe;
        this.dateNaissance = dateNaissance;
    }

    public String getNumInscription() { 
        return numInscription; 
    }
    
    public void setNumInscription(String numInscription) {
        this.numInscription = numInscription; 
    }
    
    public String getNom() {
        return nom; 
    }
    
    public void setNom(String nom) {
        this.nom = nom; 
    }
    
    public String getPrenom() {
        return prenom; 
    }
    
    public void setPrenom(String prenom) {
        this.prenom = prenom; 
    }
    
    public String getSexe() {
        return sexe; 
    }
    
    public void setSexe(String sexe) {
        this.sexe = sexe; 
    }
    
    public LocalDate getDateNaissance() {
        return dateNaissance; 
    }
    
    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance; 
    }

    @Override
    public String toString()
    {
        return numInscription + " | " + nom + " " + prenom + " | " + sexe + " | " + dateNaissance;
    }
}
