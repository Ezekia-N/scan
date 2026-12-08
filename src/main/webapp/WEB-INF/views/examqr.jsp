<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ExamQR · SKANEO</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/presence.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/examqr.css">
</head>
<body>
    <header>
        <a class="logo" href="${pageContext.request.contextPath}/">SKANEO</a>
        <a class="lien-examqr" href="${pageContext.request.contextPath}/">Scan des badges</a>
    </header>
    <main>
        <h1>Copies d’examen</h1>
        <div class="examqr-grille">
            <section class="examqr-panneau" aria-labelledby="gestion-titre">
                <h2 id="gestion-titre">Générer ou retrouver une copie</h2>
                <c:choose>
                    <c:when test="${empty examens}">
                        <p>Aucun examen n’est disponible. Ajoutez un examen et ses inscriptions dans MySQL.</p>
                    </c:when>
                    <c:otherwise>
                        <form action="${pageContext.request.contextPath}/examqr/" method="post" autocomplete="off">
                            <input type="hidden" name="csrf" value="${csrf}">
                            <label for="examen">Examen</label>
                            <select id="examen" name="examen" required>
                                <option value="">Sélectionner un examen</option>
                                <c:forEach var="examen" items="${examens}">
                                    <option value="${examen.id()}"><c:out value="${examen.matiere()}" /> · <c:out value="${examen.date()}" /> · <c:out value="${examen.session()}" /> (n° ${examen.id()})</option>
                                </c:forEach>
                            </select>
                            <label for="matricule">N° d’inscription de l’étudiant</label>
                            <input id="matricule" name="matricule" type="text" required maxlength="20" spellcheck="false">
                            <div class="examqr-actions">
                                <button class="examqr-principal" name="action" value="generer">Générer le QR Code</button>
                                <button name="action" value="rechercher">Retrouver la copie</button>
                            </div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </section>
            <section class="examqr-panneau" aria-labelledby="verification-titre">
                <h2 id="verification-titre">Vérifier un QR Code</h2>
                <form action="${pageContext.request.contextPath}/examqr/" method="post" autocomplete="off">
                    <input type="hidden" name="csrf" value="${csrf}">
                    <label for="token">Résultat du scan</label>
                    <p id="aide-token" class="examqr-aide">Utilisez un lecteur QR en mode clavier ou collez les 43 caractères lus.</p>
                    <input id="token" name="token" type="password" minlength="43" maxlength="43" required
                           aria-describedby="aide-token" spellcheck="false" autocapitalize="off">
                    <div class="examqr-actions">
                        <button name="action" value="verifier">Vérifier le QR Code</button>
                    </div>
                </form>
            </section>
        </div>
    </main>
</body>
</html>
