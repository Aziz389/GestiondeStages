# Interface SSR de gestion des stages

## Démarrage et accès

Avec Java 21 et Docker Desktop, lancer `docker compose up -d mysql`, puis `./mvnw spring-boot:run` ou `.\mvnw.cmd spring-boot:run` sous Windows. Ouvrir [la connexion](http://localhost:8080/login). Le profil dev utilise MySQL sur le port 3307. Sur une base neuve, prévoir un compte administrateur actif avec un mot de passe haché par le PasswordEncoder du projet. Aucun compte partagé n’est créé par les vues.

Le formulaire de connexion envoie `username` (adresse électronique, ou identifiant : la partie avant le `@`) et `password` à Spring Security. Le rôle détermine la redirection. La déconnexion utilise POST /logout. Les formulaires POST incluent le jeton CSRF. L’identité provient de UtilisateurCourantService. Les paramètres de compte ne permettent pas de changer d’utilisateur.

## Routes principales

| Espace | Routes | Actions |
| --- | --- | --- |
| Administration | `/admin` | Statistiques et filtres par entreprise, statut et encadrement |
| Fiches | `/admin/etudiants`, `/admin/enseignants`, `/admin/entreprises` | Liste, recherche, création avec /new, modification avec /{id}/edit et suppression avec /{id}/delete |
| Affectation | `/admin/etudiants/{id}/affecter` | Choisir ou remplacer l’encadrant |
| Stages | `/admin/stages`, `/admin/stages/new`, `/admin/stages/{id}` | Liste, création et détail |
| Actions du stage | `/admin/stages/{id}` suivi de /edit, /demarrer, /statut ou /delete | Modifier, démarrer, annuler, valider ou supprimer avec confirmation |
| Étudiant | `/etudiant`, `/etudiant/observations` | Stage personnel, progression, réunions et messages |
| Travaux | `/etudiant/avancements/new`, `/etudiant/livrables/new`, `/etudiant/etapes/{ordre}/soumettre` | Déclarer un avancement, déposer un lien HTTP(S) ou soumettre une étape numérotée à partir de 1 |
| Enseignant | `/enseignant`, `/enseignant/stages/{id}` | Agenda, étudiants encadrés et dossier |
| Suivi | `/enseignant/stages/{id}` suivi de /etapes/{index}, /observations/new ou /reunions/new | Décider sur une étape indexée à partir de 0, ajouter un message ou planifier une réunion |
| Réunions | `/enseignant/stages/{id}/reunions/{rid}` suivi de /edit, /annuler ou /compte-rendu | Reporter, annuler ou clôturer |

## Règles et vérification

- Les nouveaux comptes étudiants et enseignants sont actifs. Le mot de passe initial comporte au moins huit caractères et au maximum 72 octets UTF-8. Modifier la fiche préserve le mot de passe.
- Le propriétaire d’un stage reste fixe. Le démarrage nécessite un encadrant. Un stage en attente ou en cours peut être annulé. Après les quatre étapes validées, le stage est terminé et l’administration peut le valider.
- La suppression confirmée efface le suivi du stage. Utiliser uniquement des dossiers fictifs pour les essais.
- Exécuter `./mvnw test` sur H2. Les tests de connexion et de parcours SSR se trouvent dans le paquet web des tests.

## Intégration des services métier

ServicesSsr regroupe les neuf services métier obligatoires. Annuaire prépare les données pour les vues et ActionsSuivi transmet les opérations aux services. Les pages ne consultent aucun repository. Les services assurent la persistance, les contrôles métier et le hachage des mots de passe.

Les liens et redirections des espaces personnels utilisent la session, sans identifiant de profil dans l’URL. AccesMvc vérifie le rôle et refuse un identifiant contradictoire fourni manuellement. Le formulaire d’affectation de l’administration conserve le choix de l’encadrant.

TestServicesSsr vérifie les appels avec Mockito. TestParcoursMvc exerce les services réels sur H2. Lancer la suite avec .\mvnw.cmd test sous Windows.
