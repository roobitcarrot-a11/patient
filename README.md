# Patient Framework

Application de gestion des patients construite avec le framework Autumn (`lib/autumn.jar`), JSP et JDBC/MySQL.

## Fonctionnalités

- Connexion par e-mail et mot de passe stockés en base.
- Rôles `ADMIN` et `PATIENT`, chargés depuis la base après authentification.
- L'administrateur peut créer, consulter la liste, modifier et supprimer les comptes.
- Un patient connecté peut consulter son propre profil, sans accéder à la liste.
- Les mots de passe sont hachés avec PBKDF2-HMAC-SHA256 et un sel aléatoire.
- `PatientQrGenerator` range un PNG par patient sous `/usr/apache/cdn/patients/<id>/qr-code.png`.

## Installation de la base

1. Exécuter `database/schema.sql` avec MySQL.
2. Ajouter un pilote MySQL Connector/J compatible avec votre version de Java dans `lib/` (le dépôt ne contient pas de pilote JDBC). `deploy.sh` le copiera dans `WEB-INF/lib`.
3. Ajouter ZXing Core 3.5.4 (`zxing-core-3.5.4.jar`) dans `lib/`. Il est utilisé par le générateur de QR et le script de déploiement l'ajoute au classpath.
4. Renseigner `db.url`, `db.user` et `db.password` dans `src/main/webapp/WEB-INF/classes/application.properties`.
5. Générer le hash d'un mot de passe administrateur (8 caractères minimum) :

   ```sh
   mkdir -p /tmp/patient-hash
   javac -d /tmp/patient-hash src/main/java/test/controller/PasswordUtil.java src/main/java/test/controller/PasswordHashTool.java
   java -cp /tmp/patient-hash test.controller.PasswordHashTool 'VotreMotDePasse'
   ```

6. Créer le premier administrateur dans MySQL en remplaçant le hash par la sortie précédente :

   ```sql
   USE patient;
   INSERT INTO patient (nom, prenom, email, mot_de_passe, date_naissance, role)
   VALUES ('Admin', 'Principal', 'admin@example.com', 'pbkdf2$…', '1990-01-01', 'ADMIN');
   ```

7. Déployer avec `./deploy.sh`, puis ouvrir `/auth/login` dans l'application.

## Générer les QR des patients

Après le déploiement/la compilation, depuis la racine du projet :

```sh
java -cp "build/WEB-INF/classes:lib/mysql-connector-j-26.10.0.jar:lib/zxing-core-3.5.4.jar" \
  test.controller.PatientQrGenerator
```

Le programme lit les patients en base et crée `/usr/apache/cdn/patients/<id>/qr-code.png`. Il faut le lancer une fois pour les patients déjà présents. Ensuite, la création et la modification d'un patient régénèrent automatiquement son QR ; la suppression du patient retire aussi son fichier QR. Le QR contient l'ID, le nom, le prénom, l'e-mail et la date de naissance en JSON ; il n'inclut jamais le mot de passe. Toute personne qui scanne le code peut lire ces champs.

La fiche admin `/patients/detail?id=<id>` affiche les champs du patient et l'image QR depuis le dossier de stockage.
Le compte système qui exécute Tomcat doit pouvoir écrire dans ce dossier. Si Tomcat tourne sous l'utilisateur `lavi`, créer le dossier avec `sudo install -d -o lavi -g lavi /usr/apache/cdn/patients`.

## Routes principales

| Méthode HTTP | URL | Accès |
|---|---|---|
| GET / POST | `/auth/login` | Public |
| GET | `/auth/logout` | Session connectée |
| GET | `/patients` | ADMIN |
| GET | `/patients/new` | ADMIN |
| POST | `/patients/create` | ADMIN |
| GET | `/patients/edit?id=…` | ADMIN |
| POST | `/patients/update` | ADMIN |
| POST | `/patients/delete` | ADMIN |
| GET | `/patients/me` | PATIENT |

## Méthodes Autumn utilisées

- `@Controller(path = "/patients")` déclare le contrôleur et son préfixe d'URL.
- `@UrlMapping(value = "…", method = "GET" ou "POST")` associe chaque méthode Java à une route HTTP. Autumn lie les champs du formulaire aux paramètres Java portant le même nom.
- `@Auth("ADMIN")` ou `@Auth("PATIENT")` demande au contrôleur frontal Autumn de vérifier la session et le rôle avant d'appeler la méthode. Pour un visiteur non connecté, il renvoie vers `/auth/login` ; un rôle insuffisant reçoit une réponse 403.
- `MapSession.login(email, role)` ouvre la session après vérification des identifiants en base ; `MapSession.logout()` invalide cette session.
- `ModelAndView` sélectionne une JSP et lui transmet les données (liste, patient, message).
- `@WebApiRest` n'est pas utilisé : ce CRUD rend des pages JSP, pas une API JSON.

Les accès SQL sont regroupés dans `PatientRepository`, avec des requêtes préparées. La couche d'authentification utilise `PasswordUtil` pour hacher et vérifier les mots de passe.
