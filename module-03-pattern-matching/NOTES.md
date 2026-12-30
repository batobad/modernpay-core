# Module 03 — Pattern Matching & Exhaustivité `[Java 17 → 21 → 25]`

## Le problème du code Legacy (Module 00)
* **Cascades de `if / else if` et casts manuels** : Le code est verbeux et fragile face aux fautes de frappe sur les chaînes (`"MOBILE_MONEY"`).
* **Silences dangereux lors des évolutions** : Si l'entreprise ajoute un moyen de paiement `CRYPTO` ou `CHEQUE`, le code existant continue de compiler sans prévenir le développeur qu'une règle de frais manque.

## Ce que change le Pattern Matching moderne

### Avant (Java 8)
```java
if ("MOBILE_MONEY".equals(moyen.getType())) {
    if ("WAVE".equals(moyen.getOperateur())) { ... }
}
```

### Après (Java 21 / Java 25)
```java
BigDecimal taux = switch (moyen) {
    case MobileMoney(var op, _) when op == OperateurMobile.WAVE -> new BigDecimal("0.01");
    case MobileMoney(_, _) -> new BigDecimal("0.015");
    case CarteBancaire(_, var exp) when exp.isBefore(dateReference) -> throw new IllegalStateException("Expirée");
    case CarteBancaire(_, _) -> new BigDecimal("0.025");
    case Virement(_, _) -> BigDecimal.ZERO;
};
```

## Détail des versions Java utilisées ici
* **`[Java 21]` Switch Expressions & Record Patterns** : déconstruction directe des champs d'un `record` dans le `case` sans aucun cast.
* **`[Java 21]` Clauses de garde `when`** : raffinement d'un motif par une condition booléenne.
* **`[Java 22 / 25]` Unnamed Patterns `_`** : indique explicitement au lecteur et au compilateur que la valeur d'un composant est volontairement ignorée.
* **Règle d'or** : **Ne jamais mettre de branche `default`** sur un `switch` portant sur un type `sealed`, afin de conserver la vérification d'exhaustivité par le compilateur.

