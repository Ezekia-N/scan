const themeBouton = document.getElementById("theme-bouton");
const cameraBouton = document.getElementById("camera-bouton");
const video = document.getElementById("camera-video");
const cameraAttente = document.getElementById("camera-attente");
const cameraMessage = document.getElementById("camera-message");
let fluxCamera = null;

themeBouton.addEventListener("click", function () {
    const modeNuit = document.body.classList.toggle("mode-nuit");
    const libelle = modeNuit ? "Activer le mode jour" : "Activer le mode nuit";
    themeBouton.setAttribute("aria-label", libelle);
    themeBouton.title = libelle;
    themeBouton.setAttribute("aria-pressed", String(modeNuit));
});

function arreterCamera() {
    if (fluxCamera) {
        fluxCamera.getTracks().forEach(function (piste) {
            piste.stop();
        });
        fluxCamera = null;
    }

    video.srcObject = null;
    video.hidden = true;
    cameraAttente.hidden = false;
    cameraBouton.textContent = "Activer la caméra";
    cameraBouton.setAttribute("aria-pressed", "false");
    cameraMessage.textContent = "Activez la caméra pour afficher l’aperçu.";
}

cameraBouton.addEventListener("click", async function () {
    if (fluxCamera) {
        arreterCamera();
        return;
    }

    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        cameraMessage.textContent = "La caméra nécessite un navigateur compatible et une adresse localhost ou HTTPS.";
        return;
    }

    cameraBouton.disabled = true;
    cameraMessage.textContent = "Autorisez l’accès à la caméra dans le navigateur.";

    try {
        fluxCamera = await navigator.mediaDevices.getUserMedia({
            video: { facingMode: "environment" },
            audio: false
        });
        video.srcObject = fluxCamera;
        video.hidden = false;
        cameraAttente.hidden = true;
        await video.play();
        cameraBouton.textContent = "Arrêter la caméra";
        cameraBouton.setAttribute("aria-pressed", "true");
        cameraMessage.textContent = "Caméra active. Placez le badge devant l’objectif.";
    } catch (erreur) {
        arreterCamera();

        if (erreur.name === "NotAllowedError") {
            cameraMessage.textContent = "Accès refusé. Autorisez la caméra dans les paramètres du navigateur.";
        } else if (erreur.name === "NotFoundError") {
            cameraMessage.textContent = "Aucune caméra détectée sur cet appareil.";
        } else {
            cameraMessage.textContent = "Impossible d’ouvrir la caméra. Vérifiez qu’elle est disponible.";
        }
    } finally {
        cameraBouton.disabled = false;
    }
});

window.addEventListener("pagehide", arreterCamera);
