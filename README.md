# ModernPay Core — Maîtriser Java Moderne (17 → 21 → 25)
[![ModernPay Core CI](https://github.com/batobad/modernpay-core/actions/workflows/ci.yml/badge.svg)](https://github.com/batobad/modernpay-core/actions/workflows/ci.yml)
Formation pratique open-source en **Java pur (zéro framework)** conçue pour accompagner les développeurs professionnels et les étudiants avancés dans la modernisation de leur code Java.

---

## Pourquoi ce projet ?

Beaucoup de développeurs utilisent des fonctionnalités comme `record` uniquement comme de simples DTOs dans Spring Boot, sans exploiter le changement de paradigme introduit depuis **Java 17 jusqu'à Java 25** : le **Data-Oriented Programming (DOP)**.

Ce monorepo isole volontairement le **cœur métier d'un moteur de paiement et de facturation multi-canaux** sans aucun framework (ni Spring, ni Lombok, ni Jackson) afin de démontrer comment le langage Java lui-même permet de :
* **Verrouiller les invariants métier** dès l'instanciation.
* **Rendre les états invalides impossibles** à représenter dans le code.
* **Remplacer les cascades de `if/else` et casts** par du *Pattern Matching* vérifié à la compilation.
* **Éliminer les exceptions de contrôle de flux** au profit de types algébriques explicites.
* **Simplifier la concurrence et les traitements de flux** avec les API natives du JDK.

---

## Cartographie des Modules & Versions Java

| Module | Problématique du code « Legacy » | Concepts Java Moderne abordés | Versions LTS |
| :--- | :--- | :--- | :--- |
| **`module-00-legacy-baseline`** | *Primitive Obsession*, classes mutables avec champs `null`, `if/else` imbriqués, exceptions métier. | Diagnostic des *Code Smells* et suite de tests de référence. | Java 8+ |
| **`module-01-records-invariants`** | Inversion de paramètres (`String`, `BigDecimal`), montants négatifs, validations dupliquées. | `record`, **constructeur compact**, méthodes métier dans les records. | **Java 17+** |
| **`module-02-sealed-hierarchies`** | Classe fourre-tout `MoyenPaiement` avec champs `null` ; statuts en `String`. | `sealed interface`, `permits`, types sommes (`sealed` + `record`). | **Java 17+** |
| **`module-03-pattern-matching`** | Cascades de `instanceof` + casts ; risque d'oubli lors de l'ajout d'un cas. | **`switch` exhaustif**, **Record Patterns**, clauses `when`, variables muettes `_`. | **Java 17 → 25** |
| **`module-04-functional-errors`** | Flux métier piloté par des `try/catch` coûteux (`SoldeInsuffisantException`). | Type somme générique `Resultat<S, E>`, déconstruction imbriquée. | **Java 17 → 25** |
| **`module-05-modern-jdk-apis`** | Concaténation `+` illisible ; historique fragile ; pools de threads complexes. | **Text Blocks** (`"""`), `SequencedCollection`, **Stream Gatherers**, **Virtual Threads**. | **Java 17 → 25** |

---

## Prérequis et Démarrage Rapide

* **JDK 25 LTS** (les modules 01 et 02 compilent également sur **JDK 17** et **JDK 21**).
* **Maven 3.9+** ou **IntelliJ IDEA**.

```bash
# Cloner le dépôt
git clone https://github.com<votre-compte>/modernpay-core.git
cd modernpay-core

# Compiler et exécuter la suite complète de tests (6 modules)
mvn clean test
```

*(Pour tester la compatibilité des premiers modules sur un JDK plus ancien : `mvn test -pl module-01-records-invariants,module-02-sealed-hierarchies -Dmaven.compiler.release=17`).*

---

## Comment utiliser ce dépôt pour apprendre ?

1. **Lisez le `NOTES.md`** à l'intérieur de chaque module pour comprendre *pourquoi* le code Java 8 posait problème en production.
2. **Comparez `module-00-legacy-baseline`** avec l'implémentation moderne des modules 01 à 05.
3. **Exercez-vous** : créez une branche personnelle, supprimez le contenu d'une classe métier dans un module (en gardant sa signature publique et ses tests) et réécrivez-la jusqu'à ce que les tests repassent au vert.


