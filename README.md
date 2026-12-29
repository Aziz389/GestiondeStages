# Gestion des stages et du suivi des étudiants

Mini-projet Spring Boot (IIT – Architectures logicielles évoluées, 2026/2027).
Équipe : Eya (SSR), Mariem (REST + CSR), Zayneb (modèle + persistance), Aziz (métier + intégration).

## Prérequis (mêmes versions pour tous)

- JDK 21
- Docker Desktop
- Git
- Pas besoin d'installer Maven ni MySQL : on utilise `mvnw` et le conteneur MySQL.

## Lancer en développement

```bash
docker compose up -d mysql      # MySQL 8.4 sur localhost:3307 (base gestion_stages, user stages / stages)
./mvnw spring-boot:run          # Windows : mvnw.cmd spring-boot:run  -> http://localhost:8080
```

Ou lancer `GestionStagesApplication` depuis l'IDE (profil `dev` par défaut).

## Lancer toute l'application dans Docker

```bash
git clone https://github.com/Aziz389/GestiondeStages.git
cd GestiondeStages
docker compose up --build       # premier lancement : quelques minutes de téléchargement
```

| Adresse | Contenu |
| --- | --- |
| http://localhost:8080 | Interface SSR (Thymeleaf) |
| http://localhost:8081 | Interface CSR (React), qui appelle l'API |
| http://localhost:8080/swagger-ui.html | Documentation de l'API REST |

- Arrêter : `docker compose down`. Repartir d'une base neuve avec les données de démonstration : `docker compose down -v` (**efface la base**).
- « port is already allocated » : un autre programme utilise 8080, 8081 ou 3307. L'arrêter, puis relancer.

## Comptes de démonstration

Créés au démarrage quand la base ne contient aucun utilisateur (`config/DataInitializer`). Données fictives.

| Rôle | Identifiant | Mot de passe |
| --- | --- | --- |
| Admin | `admin` | `admin` |
| Enseignant | `karim.ens`, `leila.ens`, `mehdi.ens` | `stages123` |
| Étudiant | `ali.etud`, `sami.etud`, `mona.etud`, `yasmine.etud`, `omar.etud`, `nour.etud` | `stages123` |

L'identifiant est la partie de l'email avant le `@`. Il marche pour tous les comptes, aussi ceux créés dans l'application, et l'email complet marche toujours. Si deux comptes ont le même identifiant (`sami@a.tn` et `sami@b.tn`), il faut l'email complet.

Ces comptes ne sont créés que dans une base vide. Pour passer des anciens comptes aux nouveaux : `docker compose down -v` (**efface la base**), puis `docker compose up -d --build`.

## Avant chaque Pull Request

```bash
./mvnw test                     # tests sur H2 en mémoire, sans Docker
docker compose up --build       # l'app complète doit démarrer dans Docker
cd frontend && npm test         # seulement si le front a changé
```

GitHub refait ces vérifications sur chaque Pull Request (`.github/workflows/ci.yml`). On ne fusionne que si « Tests », « Front » et « Docker » sont verts. En cas d'échec, l'onglet *Checks* de la PR montre l'erreur.

## Structure

| Paquetage | Responsable |
| --- | --- |
| `entity`, `repository` | Zayneb |
| `service`, `service.impl`, `exception`, `config` | Aziz |
| `dto`, `mapper`, `api`, `frontend/` | Mariem |
| `web`, `templates/`, `static/` | Eya |

Sens des dépendances : `web` / `api` → `service` → `repository` → `entity`.

## Branches

- `main` : version stable, mise à jour à la fin de chaque phase (PR `develop` → `main`).
- `develop` : intégration, branche par défaut.
- Une branche par personne : `eya`, `mariem`, `zayneb`, `aziz`. Chacun ne travaille que sur la sienne, et elle n'est jamais supprimée.

Jamais de push direct sur `main` ou `develop`. Pour chaque issue :

```bash
git switch <prénom>             # sa propre branche
git fetch
git merge origin/develop        # récupérer le travail déjà fusionné des autres
# ... coder, petits commits ...
git push
```

Puis une Pull Request `<prénom>` → `develop` **par issue**, avec `Closes #<numéro>` dans la description, relue par son binôme (Eya ↔ Mariem, Zayneb ↔ Aziz). Après la fusion, on continue sur la même branche en recommençant par `git fetch` + `git merge origin/develop`.
