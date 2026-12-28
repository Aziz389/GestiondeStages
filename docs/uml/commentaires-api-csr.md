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

**État.** Le front utilise encore des données fictives. Le contrôleur, le service, le repository et l'erreur 409 suivent le contrat de l'équipe : à vérifier quand les issues #2, #3, #5 et #13 seront terminées.

## Classes des DTO et des mappers

![Classes des DTO et des mappers](classes-dto-mappers.png)

**Ce qu'il représente.** Les objets échangés par l'API et les classes qui les convertissent : les requêtes envoyées par le front, les mappers et les réponses. Pour rester lisible, il ne montre pas les entités (voir le diagramme du domaine) ni les requêtes sans mapper : `LoginRequest`, `StatutStageRequest`, `DecisionEtapeRequest` et `CompteRenduRequest`.

**Pourquoi cette conception.**

- Les entités ne sortent jamais de l'API. Le mot de passe haché n'est donc pas exposé, et les boucles entre un stage et ses étapes sont évitées dans le JSON.
- Les requêtes et les réponses sont séparées, car leurs champs diffèrent : une requête peut contenir un mot de passe, une réponse contient un `id` et des noms prêts à afficher.
- Les DTO sont des `record` : ils transportent des données et ne sont pas modifiables.
- `StageDTO` sert aux listes et `StageDetailDTO` ajoute les étapes : une liste ne transporte pas de données inutiles.
- Les mappers sont écrits à la main : aucune dépendance en plus, et chaque conversion se lit et se teste facilement.

**État.** Les contrôleurs REST et `StatistiquesDTO` seront ajoutés avec l'issue #13.
