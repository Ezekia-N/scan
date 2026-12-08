package com.test;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import javax.imageio.ImageIO;

import com.dao.impl.CopieExamenDAO;
import com.data.ConnexionDB;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import com.model.CopieExamen;
import com.model.CopieExamen.Statut;
import com.service.CopieExamenService;
import com.service.CopieExamenService.Generation;
import com.service.CopieExamenService.Motif;
import com.service.CopieExamenService.Refus;
import com.service.HashService;
import com.service.QRCodeService;
import com.service.TokenGenerator;

public class TestExamQR {
    public static void main(String[] args) throws Exception {
        testerTokenEtPng();
        if (Arrays.asList(args).contains("--mysql")) {
            testerMysql();
        }
    }

    private static void testerTokenEtPng() throws Exception {
        TokenGenerator generateur = new TokenGenerator();
        Set<String> tokens = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            String token = generateur.generer();
            verifier(token.matches("[A-Za-z0-9_-]{43}") && TokenGenerator.estValide(token), "Format du token");
            verifier(Base64.getUrlDecoder().decode(token).length == 32, "Taille de 256 bits");
            verifier(tokens.add(token), "Doublon parmi 1 000 tokens");
        }
        String token = generateur.generer();
        verifier(!TokenGenerator.estValide(token.substring(0, 42) + "_"), "Base64 non canonique");
        verifier(!TokenGenerator.estValide(token + "=") && !TokenGenerator.estValide(null), "Formats refusés");
        System.out.println("[OK] Format, taille, validation et unicité sur 1 000 tokens");

        String abc = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
        verifier(abc.equals(HexFormat.of().formatHex(HashService.sha256("abc"))), "Vecteur SHA-256");
        System.out.println("[OK] Empreinte SHA-256 de la chaîne abc");

        byte[] png = new QRCodeService().genererPng(token);
        verifier(token.equals(decoderPng(png)), "Le QR Code doit restituer exactement le token");
        System.out.println("[OK] PNG 420 × 420 et décodage exact par ZXing");
    }

    private static void testerMysql() throws Exception {
        CopieExamenService service = service(new TokenGenerator(), new QRCodeService());
        String token = new TokenGenerator().generer();
        CopieExamenService serviceTokenFixe = service(new TokenGenerator() {
            @Override
            public String generer() {
                return token;
            }
        }, new QRCodeService());

        try (Donnees donnees = Donnees.creer()) {
            int examen = donnees.examen();
            String etudiant = donnees.etudiant(1);
            verifier(service.listerExamens().stream().anyMatch(e -> e.id() == examen), "Examen dans le catalogue");
            Generation generation = serviceTokenFixe.generer(examen, etudiant);
            CopieExamen copie = generation.copie();
            verifier(copie.versionQr() == 1 && copie.impressionEnAttente(), "Statut initial et version");
            verifier(copie.dateCreation() != null && copie.dateImpression() == null, "Dates à la création");
            verifier(copie.equals(service.rechercher(examen, etudiant)), "Recherche par examen et étudiant");
            String scanne = decoderPng(generation.png());
            verifier(token.equals(scanne) && copie.equals(service.verifier(scanne)), "Recherche par token scanné");
            verifierHash(copie.id(), token);
            System.out.println("[OK] Insertion MySQL, stockage de l’empreinte et recherches");

            refuser(Motif.TOKEN_INVALIDE, () -> service.verifier("incorrect"));
            refuser(Motif.NON_INSCRIT, () -> service.generer(examen, donnees.etudiant(5)));
            refuser(Motif.COPIE_EXISTANTE, () -> service.generer(examen, etudiant));
            refuser(Motif.CONFLIT_TOKEN, () -> serviceTokenFixe.generer(examen, donnees.etudiant(2)));
            refuser(Motif.COPIE_ABSENTE, () -> service.rechercher(examen, donnees.etudiant(2)));
            System.out.println("[OK] Étudiant non inscrit, doublon de copie et collision d’empreinte refusés");

            testerEchecs(donnees, service, copie, token);
            testerReimpression(service, serviceTokenFixe, copie, token);

            String etudiantConcurrent = donnees.etudiant(4);
            testerConcurrence(Motif.COPIE_EXISTANTE, () -> service.generer(examen, etudiantConcurrent));
            CopieExamen concurrente = service.rechercher(examen, etudiantConcurrent);
            testerConcurrence(Motif.VERSION_MODIFIEE, () -> service.reimprimer(concurrente.id(), 1));
            verifier(service.rechercher(examen, etudiantConcurrent).versionQr() == 2, "Une seule réimpression");
            System.out.println("[OK] Créations et réimpressions concurrentes");
        }
    }

    private static void testerEchecs(Donnees donnees, CopieExamenService service, CopieExamen copie, String token)
            throws Exception {
        CopieExamenService serviceSansPng = service(new TokenGenerator(), new QRCodeService() {
            @Override
            public byte[] genererPng(String contenu) throws IOException {
                throw new IOException("Panne PNG simulée");
            }
        });
        String etudiant = donnees.etudiant(3);
        try {
            serviceSansPng.generer(donnees.examen(), etudiant);
            throw new AssertionError("La panne PNG doit interrompre la création");
        } catch (IOException attendu) {
            refuser(Motif.COPIE_ABSENTE, () -> service.rechercher(donnees.examen(), etudiant));
        }
        try {
            serviceSansPng.reimprimer(copie.id(), copie.versionQr());
            throw new AssertionError("La panne PNG doit interrompre la réimpression");
        } catch (IOException attendu) {
            verifier(copie.equals(service.verifier(token)), "Après une panne, l’ancien code doit fonctionner");
        }

        CopieExamenDAO daoEnPanne = new CopieExamenDAO() {
            @Override
            public void inserer(Connection connexion, int examenId, String numero, byte[] hash) throws SQLException {
                super.inserer(connexion, examenId, numero, hash);
                throw new SQLException("Panne SQL simulée après INSERT");
            }
        };
        CopieExamenService serviceSansCommit = new CopieExamenService(daoEnPanne, new TokenGenerator(), new QRCodeService());
        try {
            serviceSansCommit.generer(donnees.examen(), etudiant);
            throw new AssertionError("La panne SQL doit annuler l’insertion");
        } catch (SQLException attendu) {
            refuser(Motif.COPIE_ABSENTE, () -> service.rechercher(donnees.examen(), etudiant));
        }
        System.out.println("[OK] Pannes PNG et SQL sans modification persistée");
    }

    private static void testerReimpression(CopieExamenService service, CopieExamenService serviceTokenFixe,
            CopieExamen copie, String ancienToken) throws Exception {
        long id = copie.id();
        CopieExamen imprimee = service.confirmerImpression(id, 1);
        verifier(imprimee.statut() == Statut.IMPRIMEE && imprimee.dateImpression() != null, "Impression confirmée");
        verifier(imprimee.equals(service.confirmerImpression(id, 1)), "Confirmation répétée sans nouvel horodatage");
        refuser(Motif.CONFLIT_TOKEN, () -> serviceTokenFixe.reimprimer(id, 1));
        Generation resultat = service.reimprimer(id, 1);
        CopieExamen reimprimee = resultat.copie();
        verifier(id == reimprimee.id() && reimprimee.versionQr() == 2, "Même copie, nouvelle version");
        verifier(reimprimee.impressionEnAttente() && reimprimee.dateImpression() == null, "Impression à confirmer");
        refuser(Motif.TOKEN_INCONNU, () -> service.verifier(ancienToken));
        String nouveauToken = decoderPng(resultat.png());
        verifier(!ancienToken.equals(nouveauToken) && reimprimee.equals(service.verifier(nouveauToken)),
                "Seul le nouveau code retrouve la copie");
        refuser(Motif.VERSION_MODIFIEE, () -> service.reimprimer(id, 1));
        refuser(Motif.VERSION_MODIFIEE, () -> service.confirmerImpression(id, 1));

        try (Connection connexion = ConnexionDB.getConnection()) {
            for (Statut statut : new Statut[] { Statut.RENDUE, Statut.CORRIGEE }) {
                executer(connexion, "UPDATE copie_examen SET statut = ? WHERE id = ?", statut.name(), id);
                refuser(Motif.REIMPRESSION_INTERDITE, () -> service.reimprimer(id, 2));
                refuser(Motif.IMPRESSION_INTERDITE, () -> service.confirmerImpression(id, 2));
            }
        }
        System.out.println("[OK] Confirmation, réimpression, révocation et refus selon la version ou le statut");
    }

    private static void testerConcurrence(Motif motif, Operation action) throws Exception {
        ExecutorService threads = Executors.newFixedThreadPool(2);
        CountDownLatch depart = new CountDownLatch(1);
        try {
            Future<Motif> premier = threads.submit(() -> tenter(depart, action));
            Future<Motif> second = threads.submit(() -> tenter(depart, action));
            depart.countDown();
            Motif a = premier.get(15, TimeUnit.SECONDS);
            Motif b = second.get(15, TimeUnit.SECONDS);
            verifier((a == null && b == motif) || (a == motif && b == null), "Un seul traitement concurrent");
        } finally {
            threads.shutdownNow();
        }
    }

    private static Motif tenter(CountDownLatch depart, Operation action) throws Exception {
        depart.await();
        try {
            action.executer();
            return null;
        } catch (Refus e) {
            return e.motif();
        }
    }

    private static void verifierHash(long copie, String token) throws SQLException {
        String sql = "SELECT token_hash FROM copie_examen WHERE id = ?";
        try (Connection connexion = ConnexionDB.getConnection(); PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setLong(1, copie);
            try (ResultSet lignes = requete.executeQuery()) {
                verifier(lignes.next() && Arrays.equals(HashService.sha256(token), lignes.getBytes(1)),
                        "La base doit contenir exactement les 32 octets du hash");
            }
        }
    }

    private static String decoderPng(byte[] png) throws Exception {
        byte[] signature = HexFormat.of().parseHex("89504e470d0a1a0a");
        verifier(Arrays.equals(signature, Arrays.copyOf(png, 8)), "Signature PNG");
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
        verifier(image != null && image.getWidth() == 420 && image.getHeight() == 420, "Dimensions du PNG");
        var source = new BufferedImageLuminanceSource(image);
        return new QRCodeReader().decode(new BinaryBitmap(new HybridBinarizer(source))).getText();
    }

    private static CopieExamenService service(TokenGenerator tokens, QRCodeService qrs) {
        return new CopieExamenService(new CopieExamenDAO(), tokens, qrs);
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void refuser(Motif motif, Operation action) throws Exception {
        try {
            action.executer();
            throw new AssertionError("Refus attendu : " + motif);
        } catch (Refus e) {
            verifier(e.motif() == motif, "Motif attendu : " + motif + ", reçu : " + e.motif());
        }
    }

    private static int executer(Connection connexion, String sql, Object... parametres) throws SQLException {
        try (PreparedStatement requete = connexion.prepareStatement(sql)) {
            for (int i = 0; i < parametres.length; i++) {
                requete.setObject(i + 1, parametres[i]);
            }
            return requete.executeUpdate();
        }
    }

    @FunctionalInterface
    private interface Operation {
        void executer() throws Exception;
    }

    private record Donnees(String prefixe, int examen) implements AutoCloseable {
        static Donnees creer() throws SQLException {
            String prefixe = "QR" + UUID.randomUUID().toString().substring(0, 13);
            try (Connection connexion = ConnexionDB.getConnection()) {
                connexion.setAutoCommit(false);
                try {
                    executer(connexion, "INSERT INTO matieres (code_matiere, nom_matiere, niveau) VALUES (?, ?, ?)",
                            prefixe, "Algorithmique", "L2");
                    int examen = creerExamen(connexion, prefixe);
                    Donnees donnees = new Donnees(prefixe, examen);
                    for (int i = 1; i <= 5; i++) {
                        String numero = donnees.etudiant(i);
                        executer(connexion, """
                                INSERT INTO etudiants (num_inscription, nom, prenom, sexe, date_naissance)
                                VALUES (?, ?, ?, ?, ?)
                                """, numero, "Test", "Étudiant", "M", LocalDate.of(2005, 1, 1));
                        if (i < 5) {
                            executer(connexion, "INSERT INTO inscriptions_examens (examen_id, num_inscription) VALUES (?, ?)",
                                    examen, numero);
                        }
                    }
                    connexion.commit();
                    return donnees;
                } catch (SQLException e) {
                    connexion.rollback();
                    throw e;
                }
            }
        }

        private static int creerExamen(Connection connexion, String matiere) throws SQLException {
            String sql = "INSERT INTO examens (code_matiere, date_examen, session_examen) VALUES (?, ?, ?)";
            try (PreparedStatement requete = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                requete.setString(1, matiere);
                requete.setObject(2, LocalDate.of(2026, 12, 8));
                requete.setString(3, "Session de test");
                requete.executeUpdate();
                try (ResultSet cles = requete.getGeneratedKeys()) {
                    if (!cles.next()) {
                        throw new SQLException("Identifiant d’examen absent");
                    }
                    return cles.getInt(1);
                }
            }
        }

        String etudiant(int numero) {
            return prefixe + "-" + numero;
        }

        @Override
        public void close() throws SQLException {
            try (Connection connexion = ConnexionDB.getConnection()) {
                executer(connexion, "DELETE FROM copie_examen WHERE examen_id = ?", examen);
                executer(connexion, "DELETE FROM inscriptions_examens WHERE examen_id = ?", examen);
                executer(connexion, "DELETE FROM examens WHERE id = ?", examen);
                executer(connexion, "DELETE FROM matieres WHERE code_matiere = ?", prefixe);
                for (int i = 1; i <= 5; i++) {
                    executer(connexion, "DELETE FROM etudiants WHERE num_inscription = ?", etudiant(i));
                }
            }
        }
    }
}
