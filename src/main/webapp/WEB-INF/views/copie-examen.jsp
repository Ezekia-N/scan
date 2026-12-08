<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Copie d’examen · ExamQR</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/presence.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/examqr.css">
    <c:if test="${not empty qrPng}">
        <script src="${pageContext.request.contextPath}/assets/js/examqr.js" defer></script>
    </c:if>
</head>
<body>
    <header>
        <a class="logo" href="${pageContext.request.contextPath}/">SKANEO</a>
        <a class="lien-examqr" href="${pageContext.request.contextPath}/examqr/">Retour à ExamQR</a>
    </header>
    <main>
        <h1 class="hors-impression">Copie d’examen</h1>
        <c:if test="${not empty erreur}">
            <p class="examqr-notification examqr-erreur hors-impression" role="alert"><c:out value="${erreur}" /></p>
        </c:if>
        <c:if test="${not empty message}">
            <p class="examqr-notification hors-impression" role="status"><c:out value="${message}" /></p>
        </c:if>
        <c:if test="${not empty copie}">
            <div class="examqr-grille">
                <section class="examqr-panneau hors-impression" aria-labelledby="infos-titre">
                    <h2 id="infos-titre">Informations de la copie</h2>
                    <dl class="examqr-infos">
                        <div><dt>Étudiant</dt><dd><c:out value="${copie.prenom()}" /> <c:out value="${copie.nom()}" /></dd></div>
                        <div><dt>N° d’inscription</dt><dd><c:out value="${copie.numInscription()}" /></dd></div>
                        <div><dt>Examen</dt><dd><c:out value="${copie.examen().matiere()}" /> · <c:out value="${copie.examen().date()}" /> · <c:out value="${copie.examen().session()}" /></dd></div>
                        <div><dt>Statut</dt><dd><c:out value="${copie.statut().libelle()}" /></dd></div>
                        <div><dt>Version du QR Code</dt><dd>${copie.versionQr()}</dd></div>
                    </dl>
                </section>
                <c:if test="${not empty qrPng}">
                    <section class="examqr-panneau examqr-feuille" aria-labelledby="feuille-titre">
                        <h2 id="feuille-titre"><c:out value="${copie.examen().matiere()}" /></h2>
                        <p><c:out value="${copie.examen().date()}" /> · <c:out value="${copie.examen().session()}" /></p>
                        <img src="${qrPng}" alt="QR Code de la copie" width="420" height="420">
                    </section>
                </c:if>
            </div>
            <c:if test="${not verification and copie.reimprimable()}">
                <section class="examqr-panneau hors-impression" aria-labelledby="impression-titre">
                    <h2 id="impression-titre">Impression</h2>
                    <c:if test="${copie.impressionEnAttente()}">
                        <form action="${pageContext.request.contextPath}/examqr/" method="post" autocomplete="off">
                            <input type="hidden" name="csrf" value="${csrf}">
                            <input type="hidden" name="copie" value="${copie.id()}">
                            <input type="hidden" name="version" value="${copie.versionQr()}">
                            <div class="examqr-actions">
                                <c:if test="${not empty qrPng}">
                                    <button class="examqr-principal" id="imprimer-feuille" type="button">Imprimer la feuille</button>
                                </c:if>
                                <button name="action" value="confirmer-impression">Confirmer l’impression</button>
                            </div>
                            <p class="examqr-aide">Confirmez après avoir récupéré la feuille imprimée pour cette version.</p>
                        </form>
                    </c:if>
                    <form class="examqr-reimpression" action="${pageContext.request.contextPath}/examqr/" method="post" autocomplete="off">
                        <input type="hidden" name="csrf" value="${csrf}">
                        <input type="hidden" name="copie" value="${copie.id()}">
                        <input type="hidden" name="version" value="${copie.versionQr()}">
                        <label class="examqr-confirmation">
                            <input type="checkbox" name="confirmation" value="oui" required>
                            Je confirme le remplacement du QR Code. L’ancien code deviendra invalide.
                        </label>
                        <button name="action" value="reimprimer">Générer un QR Code de remplacement</button>
                    </form>
                </section>
            </c:if>
        </c:if>
    </main>
</body>
</html>
