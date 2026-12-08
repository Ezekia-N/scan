# SKANEO

Interface JSP de scan des badges et de suivi des présences, sans framework.

## Lancer dans Eclipse

Le projet est configuré comme **Dynamic Web Project**, avec **Java 17** et
**Tomcat 10.1**. Le dossier web est `src/main/webapp` et l’adresse de l’application
est `http://localhost:8081/SKANEO/` sur le serveur Eclipse local.

1. Dans Eclipse IDE for Enterprise Java and Web Developers, importer le dossier
   du dépôt avec **File > Import > General > Existing Projects into Workspace**.
   Laisser **Copy projects into workspace** décoché pour travailler dans ce dépôt.
   Si le projet est déjà ouvert, faire **Refresh (F5)**, puis le fermer et le rouvrir
   avec **Close Project / Open Project** pour recharger sa configuration.
2. Dans **Properties > Targeted Runtimes**, sélectionner **Apache Tomcat v10.1**.
   Ce runtime existe déjà dans le workspace local. Sur un autre poste, le créer
   dans **Window > Preferences > Server > Runtime Environments > Add** en indiquant
   le dossier d’installation de Tomcat 10.1 et un JDK 17.
3. Dans la vue **Servers**, double-cliquer sur **Tomcat v10.1 Server at localhost**.
   Dans **Ports**, utiliser **8081** pour **HTTP/1.1** et **8006** pour
   **Tomcat admin port**, puis enregistrer. Le port 8080 est déjà utilisé sur ce
   poste par un autre serveur ; ce serveur ne contient pas SKANEO et renvoie 404.
4. Faire **Project > Clean**, puis clic droit sur le projet **SKANEO > Run As >
   Run on Server** et sélectionner **Tomcat v10.1 Server at localhost**.
5. Ouvrir `http://localhost:8081/SKANEO/` dans un navigateur pour utiliser la caméra.
   La page à lancer est `index.jsp` ; la vue dans `WEB-INF` s’ouvre par cette page.

L’interface fonctionne sans connexion à une base de données. Les informations
de présence seront reliées au traitement des badges dans une prochaine étape.

Si Tomcat échoue avec une erreur qui mentionne une autre application, vérifier
la liste des modules dans la vue **Servers > Tomcat > Add and Remove**. Le serveur
local ne déploie plus `e-resaka` : cette application empêchait le démarrage avec
`ClassNotFoundException: com.google.gson.Gson`. Son projet reste conservé.

Les sources de l’application sont dans `src/main/java` et Eclipse les compile
dans `bin`. Les classes de test sont dans `src/test/java` et compilent dans
`bin-test` pour les exécutions locales. Tomcat publie les classes de l’application
et le contenu de `src/main/webapp`.

## Lancer ExamQR

1. Sur MySQL 8.4, initialiser les tables universitaires si nécessaire, puis ajouter
   les tables d’ExamQR. Sur une base existante, les colonnes référencées
   `etudiants.num_inscription` et `matieres.code_matiere` doivent avoir le même
   type et la même collation que leurs clés étrangères. Le schéma PostgreSQL
   d’origine est toujours à la racine.

   ```sh
   mysql -u administrateur -p < sql/mysql/universitaire_db.sql
   mysql -u administrateur -p universitaire_db < sql/mysql/examqr.sql
   ```

2. Avec un compte d’administration MySQL, créer un examen dans `examens` pour
   une matière existante, puis inscrire les étudiants dans `inscriptions_examens`.
   Le PDF contient un exemple complet. Le compte JDBC d’ExamQR a besoin de
   `SELECT` sur `etudiants`, `matieres`, `examens`, `inscriptions_examens`
   et `copie_examen`, ainsi que d’`INSERT` et `UPDATE` sur `copie_examen`.
3. Créer un fichier local `database.xml` hors de `src/main/webapp`.

   ```xml
   <database>
       <driver>com.mysql.cj.jdbc.Driver</driver>
       <url>jdbc:mysql://127.0.0.1:3306/universitaire_db?sslMode=REQUIRED</url>
       <username>examqr_app</username>
       <password>REMPLACER_PAR_LE_MOT_DE_PASSE</password>
   </database>
   ```

   Dans la configuration de lancement de Tomcat, ajouter dans
   **Arguments > VM arguments** l’option
   `-Dskaneo.database.config=/chemin/absolu/database.xml`. Dans Eclipse, cette
   configuration est accessible depuis la fiche du serveur avec **Open launch
   configuration**.
4. Ajouter un rôle et un compte opérateur dans le fichier `tomcat-users.xml`
   du serveur, à l’intérieur de `<tomcat-users>`. Avec le serveur Eclipse,
   éditer la copie dans le projet **Servers**. Pour une installation Tomcat
   autonome, le fichier est dans `$CATALINA_BASE/conf`.

   ```xml
   <role rolename="examqr" />
   <user username="operateur" password="REMPLACER_PAR_UN_MOT_DE_PASSE" roles="examqr" />
   ```

5. Vérifier sous **Java Build Path > Libraries** que les cinq JAR déclarés dans
   `.classpath` et fournis dans `src/main/webapp/WEB-INF/lib` sont visibles. Ils comprennent
   ZXing Core et JavaSE 3.5.4, MySQL Connector/J 9.7.0 et JSTL Jakarta
   (API 3.0.2, implémentation GlassFish 3.0.1). L’API Servlet de Jakarta
   EE 10 est fournie par le runtime Tomcat 10.1.
6. Publier et redémarrer Tomcat, puis ouvrir
   [ExamQR sur le serveur Eclipse local](http://localhost:8081/SKANEO/examqr/).
   Utiliser le compte opérateur. Pour un accès réseau, utiliser HTTPS.

L’écran permet de générer une copie à partir du numéro d’inscription, de
l’imprimer puis de confirmer l’impression. Pour réimprimer, retrouver la
copie et confirmer le remplacement du QR Code. Le QR Code précédent devient
invalide. Le formulaire **Vérifier un QR Code** accepte le résultat d’un
lecteur QR en mode clavier ou d’un copier-coller.

### Exécuter les tests

Dans Eclipse, lancer `com.test.TestExamQR` avec **Run As > Java Application**
pour vérifier le format, le hash et le PNG. Dans **Run Configurations >
Arguments**, ajouter `--mysql` aux **Program arguments** et
`-Dskaneo.database.config=/chemin/absolu/database-test.xml` aux **VM arguments**
pour tester les transactions sur une base MySQL de test préparée avec les
mêmes scripts. Utiliser un compte de test autorisé à insérer et à supprimer
les données de test.

[Documentation du module ExamQR en PDF](Documentation_Module_Generation_QR_ExamQR.pdf)
