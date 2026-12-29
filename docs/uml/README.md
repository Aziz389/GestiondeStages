# Diagrammes UML

Sources PlantUML (`.puml`). Pour les voir : plugin **PlantUML Integration** dans IntelliJ (aperçu à côté du fichier), ou l'extension PlantUML de VS Code. Les images exportées pour le rapport vont à côté, en `.png` du même nom.

## Conception (faits en Phase 0, à partir du contrat)

| Fichier | Diagramme | Commenté dans le rapport par |
| --- | --- | --- |
| `01-cas-utilisation.puml` | Cas d'utilisation : les 3 acteurs et leurs fonctionnalités | Eya et Mariem (chapitre 1) |
| `02-classes-domaine.puml` | Classes du domaine : les 11 entités, les enums et leurs relations | Zayneb |
| `03-paquetages.puml` | Paquetages : architecture en couches et sens des dépendances | Aziz (chapitre 2) |

Si le code change le modèle (une entité, une relation, un paquetage), celui qui le change met à jour le diagramme **dans la même PR**.

## Réalisation (à faire quand le code existe)

| Diagramme | Qui | Quand |
| --- | --- | --- |
| Classes des contrôleurs MVC | Eya | après #9–#11 |
| Séquence SSR (« l'admin affecte un encadrant ») | Eya | après #9 |
| Classes des contrôleurs REST et des DTO | Mariem | après #13 |
| Séquence CSR (« l'étudiant déclare un avancement ») | Mariem | après #13–#14 |
| Classes de la couche persistance : repositories et entités (`04-classes-persistance`) | Zayneb | fait |
| Classes des services et des exceptions (`05-classes-services`) | Aziz | fait |
| Déploiement (Docker) (`06-deploiement`) | Aziz | fait |
