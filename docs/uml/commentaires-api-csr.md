# Commentaires des diagrammes API REST et CSR (Mariem)

Textes de départ pour le rapport.

## Séquence CSR : l'étudiant déclare un avancement

![Séquence CSR](sequence-csr-avancement.png)

**Ce qu'il représente.** Le trajet d'une déclaration d'avancement, du clic de l'étudiant jusqu'à la base de données, puis le retour à l'écran. Il montre trois issues : données invalides (400), règle métier non respectée (409) et succès (201).

**Pourquoi cette conception.**

- Le front n'échange que du JSON avec l'API. Après la réponse, React met à jour la barre et l'historique sans recharger la page : c'est la différence avec le SSR, où le serveur renvoie une page HTML complète.
- Il y a deux niveaux de contrôle. Bean Validation vérifie la forme des données (champ rempli, pourcentage entre 0 et 100) avant d'appeler le service. Le service vérifie la règle qui dépend de la base : le pourcentage ne doit pas baisser.
- Le contrôleur ne contient aucune règle métier et n'accède jamais au repository.
- Toutes les erreurs passent par `GestionErreursApi` et ont le même format, `ErreurDTO`. Le front les traite donc d'une seule façon.

**État.** Le front, le contrôleur, le mapper et la gestion des erreurs sont codés, et testés avec un service simulé. La partie entre le service et la base suit le contrat : à vérifier avec l'implémentation des services (#5). Avant le login (#6), l'identifiant de l'étudiant est envoyé dans l'adresse (`?etudiantId=`) ; ensuite, il viendra de la session.

## Classes des contrôleurs REST

![Classes des contrôleurs REST](classes-controleurs-rest.png)

**Ce qu'il représente.** Les 10 contrôleurs de l'API, la route de chaque méthode et les services appelés. Les mappers utilisés sont écrits dans chaque classe ; leur détail est dans le diagramme suivant.

**Pourquoi cette conception.**

- Un contrôleur par ressource (étudiants, stages, réunions…) : chaque classe reste courte et une route se retrouve vite.
- Deux contrôleurs suivent un acteur plutôt qu'une ressource : `EspaceEtudiantRestController` et `EspaceEnseignantRestController`. Ils répondent à « mon stage » et « mes étudiants », et réunissent plusieurs services.
- Les contrôleurs dépendent des interfaces de service, jamais de leurs implémentations ni des repositories. On a donc pu les écrire et les tester avant que les services soient codés.
- La méthode HTTP dit l'intention : `GET` lit, `POST` crée (201), `PUT` remplace, `PATCH` change une partie, `DELETE` supprime (204).

**État.** `/api/auth/login` et `/api/auth/me` seront ajoutées avec le login (#6).

## Classes des DTO et des mappers

![Classes des DTO et des mappers](classes-dto-mappers.png)

**Ce qu'il représente.** Les objets échangés par l'API et les classes qui les convertissent : les requêtes envoyées par le front, les mappers et les réponses. Pour rester lisible, il ne montre pas les entités (voir le diagramme du domaine) ni les requêtes sans mapper : `LoginRequest`, `StatutStageRequest`, `DecisionEtapeRequest` et `CompteRenduRequest`.

**Pourquoi cette conception.**

- Les entités ne sortent jamais de l'API. Le mot de passe haché n'est donc pas exposé, et les boucles entre un stage et ses étapes sont évitées dans le JSON.
- Les requêtes et les réponses sont séparées, car leurs champs diffèrent : une requête peut contenir un mot de passe, une réponse contient un `id` et des noms prêts à afficher.
- Les DTO sont des `record` : ils transportent des données et ne sont pas modifiables.
- `StageDTO` sert aux listes et `StageDetailDTO` ajoute les étapes : une liste ne transporte pas de données inutiles.
- Les mappers sont écrits à la main : aucune dépendance en plus, et chaque conversion se lit et se teste facilement.
- `GestionErreursApi` donne à chaque exception métier son statut HTTP : 404 si l'objet n'existe pas, 409 si une règle est violée ou en cas de doublon, 403 si l'accès est refusé.

**État.** `UtilisateurMapper` et `UtilisateurDTO` serviront aux routes de connexion (#6).
