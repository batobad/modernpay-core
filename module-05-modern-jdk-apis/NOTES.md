# Module 05 — API Modernes du JDK & Concurrence `[Java 17 → 21 → 25]`

Ce module illustre comment remplacer du code verbeux et des dépendances tierces par des fonctionnalités natives du JDK :

## 1. Text Blocks (`"""`) `[Java 17+]`
* **Avant** : Concaténation de chaînes avec `\n` et `\"`, source d'erreurs de syntaxe JSON/SQL.
* **Après** : Chaînes multi-lignes lisibles avec gestion automatique de l'indentation et `.formatted(...)`.

## 2. Sequenced Collections `[Java 21+]`
* **Avant** : `transitions.get(transitions.size() - 1)` pour récupérer le dernier élément d'une liste.
* **Après** : `transitions.getFirst()`, `transitions.getLast()` et `transitions.reversed()` directement sur `List` et `SequencedCollection`.

## 3. Stream Gatherers `[Java 24 / 25]`
* **Avant** : Boucles `for` avec index et sous-listes (`subList`) pour découper un flux en lots de taille fixe (*batching*).
* **Après** : `.gather(Gatherers.windowFixed(tailleLot))` intégré directement dans le pipeline `Stream`.

## 4. Virtual Threads `[Java 21+]`
* **Avant** : Pools de threads fixes (`Executors.newFixedThreadPool`) coûteux en mémoire lors d'appels réseau bloquants vers plusieurs passerelles de paiement, ou complexité de la programmation réactive.
* **Après** : `Executors.newVirtualThreadPerTaskExecutor()` permet d'écrire du code impératif simple et synchrone tout en exécutant des milliers d'appels I/O concurrents sur quelques threads système.

