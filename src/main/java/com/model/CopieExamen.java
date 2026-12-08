package com.model;

import java.time.LocalDateTime;

public record CopieExamen(long id, String numInscription, String nom, String prenom, Examen examen,
        Statut statut, int versionQr, LocalDateTime dateCreation, LocalDateTime dateImpression) {

    public enum Statut {
        EN_ATTENTE_IMPRESSION("En attente d’impression"),
        IMPRIMEE("Imprimée"),
        RENDUE("Rendue"),
        CORRIGEE("Corrigée");

        private final String libelle;

        Statut(String libelle) {
            this.libelle = libelle;
        }

        public String libelle() {
            return libelle;
        }
    }

    public boolean impressionEnAttente() {
        return statut == Statut.EN_ATTENTE_IMPRESSION;
    }

    public boolean reimprimable() {
        return impressionEnAttente() || statut == Statut.IMPRIMEE;
    }
}
