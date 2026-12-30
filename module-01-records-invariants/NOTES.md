# Module 01 — Records & Protection des Invariants `[Java 17+]`

## Le problème du code Legacy (Module 00)
* **Primitive Obsession** : Un montant est un `BigDecimal`, une devise est une `String`. Rien n'empêche d'additionner des `XOF` et des `EUR` ou de passer un montant négatif.
* **Validation dispersée** : Chaque service doit revérifier `if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0)`.

## Ce que change le `record`
Un `record` n'est pas qu'un simple conteneur avec moins de code : c'est un **Value Object immuable** dont l'identité repose sur ses valeurs et qui protège ses propres **invariants** dès l'instanciation grâce au **constructeur compact**.

### Avant (Java 8)
```java
// Risque d'état incohérent : montant négatif ou mauvaise échelle décimale
BigDecimal montant = new BigDecimal("-500.456");
String devise = "FCFA"; // Incohérent avec "XOF" attendu ailleurs
```

### Après (Java 17+)
```java
// Si l'instance existe en mémoire, ses invariants sont garantis à 100 %
Montant m1 = Montant.of("10000.4", Devise.XOF); // Normalisé automatiquement à 10000 XOF
Montant m2 = Montant.of("10000", Devise.XOF);
assert m1.equals(m2); // Égalité par valeur native
```

## À retenir
* Utilisez le **constructeur compact** (`public Montant { ... }`) pour valider et normaliser les données en entrée.
* Placez les **règles métier intrinsèques** (addition de deux montants, calcul de taux) directement dans le `record`.

