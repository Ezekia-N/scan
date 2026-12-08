package com.test;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.data.ConnexionDB;

public class TestConnexionDB {
    public static void main(String[] args) throws Exception {
        try (Connection connexion = ConnexionDB.getConnection()) {
            DatabaseMetaData metaData = connexion.getMetaData();
            System.out.println("[OK] Connexion à " + connexion.getCatalog() + " sur "
                    + metaData.getDatabaseProductName() + " " + metaData.getDatabaseProductVersion());
            System.out.println("Utilisateur : " + metaData.getUserName());

            String[] tables = { "etudiants", "classifications", "matieres", "notes" };
            for (String table : tables) {
                try (ResultSet lignes = metaData.getTables(connexion.getCatalog(), connexion.getSchema(),
                        table, new String[] { "TABLE" })) {
                    System.out.println((lignes.next() ? "[OK] " : "[ABSENTE] ") + table);
                }
            }
            try (PreparedStatement lecture = connexion.prepareStatement("SELECT COUNT(*) FROM etudiants");
                    ResultSet lignes = lecture.executeQuery()) {
                if (lignes.next()) {
                    System.out.println("Nombre d’étudiants : " + lignes.getInt(1));
                }
            }
        }
    }
}
