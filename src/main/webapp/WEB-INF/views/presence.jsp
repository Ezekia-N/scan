<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SKANEO - Présence des élèves</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/presence.css">
    <script src="<%= request.getContextPath() %>/assets/js/presence.js" defer></script>
</head>
<body>
    <header>
        <a class="logo" href="<%= request.getContextPath() %>/">SKANEO</a>
        <a class="lien-examqr" href="<%= request.getContextPath() %>/examqr/">ExamQR</a>
        <button id="theme-bouton" type="button" aria-label="Activer le mode nuit" title="Activer le mode nuit" aria-pressed="false">
            <svg class="icone-lune" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" focusable="false">
                <path d="M20.9 13.1A9 9 0 0 1 10.9 3.1a9 9 0 1 0 10 10Z" />
            </svg>
            <svg class="icone-soleil" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" aria-hidden="true" focusable="false">
                <circle cx="12" cy="12" r="4" />
                <path d="M12 2v2m0 16v2M2 12h2m16 0h2M4.9 4.9l1.4 1.4m11.4 11.4 1.4 1.4m0-14.2-1.4 1.4M6.3 17.7l-1.4 1.4" />
            </svg>
        </button>
    </header>

    <main>
        <h1>Scan des badges</h1>
        <p class="introduction">Accueil des élèves et suivi des présences à l’examen.</p>

        <div class="contenu">
            <section class="camera" aria-labelledby="camera-titre">
                <h2 id="camera-titre">Caméra</h2>
                <div class="apercu">
                    <video id="camera-video" autoplay muted playsinline aria-label="Aperçu de la caméra" hidden></video>
                    <p id="camera-attente">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" focusable="false">
                            <path d="m14.5 4 1.5 3h4a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V9a2 2 0 0 1 2-2h4l1.5-3Z" />
                            <circle cx="12" cy="13" r="4" />
                        </svg>
                        <span>Caméra désactivée</span>
                    </p>
                </div>
                <button id="camera-bouton" class="bouton-principal" type="button" aria-pressed="false">Activer la caméra</button>
                <p id="camera-message" class="message" role="status">Activez la caméra pour afficher l’aperçu.</p>
            </section>

            <section class="informations" aria-labelledby="presence-titre">
                <h2 id="presence-titre">Informations de présence</h2>
                <!-- Ces champs seront renseignés lors du branchement du scan des badges. -->
                <dl>
                    <div>
                        <dt>Nom</dt>
                        <dd id="eleve-nom">—</dd>
                    </div>
                    <div>
                        <dt>Prénom</dt>
                        <dd id="eleve-prenom">—</dd>
                    </div>
                    <div>
                        <dt>N° d’inscription</dt>
                        <dd id="eleve-numero">—</dd>
                    </div>
                    <div>
                        <dt>Niveau</dt>
                        <dd id="eleve-niveau">—</dd>
                    </div>
                    <div>
                        <dt>Présence</dt>
                        <dd id="presence-statut">En attente d’un badge</dd>
                    </div>
                </dl>
            </section>
        </div>
    </main>
</body>
</html>
