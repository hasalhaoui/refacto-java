# Refactoring Merjane

## Objectif

Cette refactorisation vise a separer clairement les responsabilites entre la couche HTTP, la logique applicative, les regles metier produit et la persistence, tout en conservant le comportement existant du traitement des commandes.

Les contraintes principales prises en compte sont :

- eviter les regressions fonctionnelles ;
- ameliorer la lisibilite du code ;
- isoler les regles metier par type de produit ;
- renforcer la couverture de tests sur les cas metier ;
- ne pas modifier les classes marquees `// WARN: Should not be changed during the exercise`.

## Principales modifications

Le controleur `MyController` ne contient plus de logique metier. Il delegue maintenant le traitement d'une commande a `OrderProcessingService`, puis retourne simplement la reponse HTTP attendue.

La logique de traitement des produits a ete extraite dans des strategies dediees :

- `NormalProductProcessingStrategy` pour les produits `NORMAL` ;
- `SeasonalProductProcessingStrategy` pour les produits `SEASONAL` ;
- `ExpirableProductProcessingStrategy` pour les produits `EXPIRABLE`.

La classe `ProductInventory` centralise les operations communes :

- decrementer le stock ;
- sauvegarder un produit ;
- notifier un delai de reapprovisionnement ;
- notifier une indisponibilite ;
- notifier une expiration.

Le type produit est represente par l'enum `ProductType`, ce qui evite de disperser les comparaisons de chaines de caracteres dans le code metier.

Une configuration `TimeConfiguration` fournit un `Clock` injectable. Cela permet d'avoir des tests deterministes pour les regles basees sur la date, notamment les saisons et les expirations.

## Architecture obtenue

La separation des couches est maintenant la suivante :

- Controleur : reception de la requete HTTP et construction de la reponse.
- Service applicatif : orchestration du traitement d'une commande.
- Service produit : selection de la strategie de traitement selon le type du produit.
- Strategies metier : application des regles propres a chaque type de produit.
- Infrastructure metier : persistence et notifications via `ProductInventory`.

Cette organisation permet d'ajouter un nouveau type de produit en ajoutant une nouvelle strategie, sans modifier le controleur.

## Cas metier couverts par les tests

Des tests unitaires ont ete ajoutes pour couvrir les comportements suivants :

- produit `NORMAL` disponible : decrement du stock ;
- produit `NORMAL` en rupture avec `leadTime` positif : notification de delai ;
- produit `NORMAL` en rupture sans delai : aucun changement ;
- produit `SEASONAL` disponible pendant la saison : decrement du stock ;
- produit `SEASONAL` en rupture avec reapprovisionnement avant fin de saison : notification de delai ;
- produit `SEASONAL` en rupture avec reapprovisionnement apres fin de saison : notification d'indisponibilite ;
- produit `SEASONAL` avant debut de saison : notification d'indisponibilite sans decrement ;
- produit `EXPIRABLE` disponible et non expire : decrement du stock ;
- produit `EXPIRABLE` expire : notification d'expiration et stock remis a zero ;
- type de produit inconnu : ignore sans effet de bord ;
- traitement d'une commande : chaque produit de la commande est traite.

## Ajustements techniques

Le build Maven a ete ajuste pour fonctionner proprement avec un JDK recent tout en ciblant Java 17 :

- utilisation de `release` au lieu de `source`/`target` ;
- mise a jour de Lombok ;
- mise a jour de JaCoCo pour eviter les erreurs d'instrumentation avec les versions recentes du JDK ;
- repository generics alignes avec les identifiants `Long` des entites.

## Validation

La commande suivante a ete executee avec succes depuis le dossier `api` :

```bash
./mvnw verify
```

Resultat :

- 14 tests executes ;
- 0 failure ;
- 0 error ;
- couverture ligne JaCoCo superieure au seuil de 80%.

