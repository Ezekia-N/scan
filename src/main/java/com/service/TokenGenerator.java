package com.service;

import java.security.SecureRandom;
import java.util.Base64;

public class TokenGenerator {
    private static final int TAILLE_OCTETS = 32;
    private static final int TAILLE_ENCODEE = 43;
    private static final Base64.Encoder ENCODEUR = Base64.getUrlEncoder().withoutPadding();

    private final SecureRandom hasard = new SecureRandom();

    public String generer() {
        byte[] octets = new byte[TAILLE_OCTETS];
        hasard.nextBytes(octets);
        return ENCODEUR.encodeToString(octets);
    }

    public static boolean estValide(String token) {
        if (token == null || token.length() != TAILLE_ENCODEE) {
            return false;
        }
        try {
            byte[] octets = Base64.getUrlDecoder().decode(token);
            return octets.length == TAILLE_OCTETS && ENCODEUR.encodeToString(octets).equals(token);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
