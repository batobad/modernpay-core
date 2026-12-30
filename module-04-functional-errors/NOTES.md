# Module 04 — Gestion Typée des Erreurs Métier `[Java 17 → 21 → 25]`

## Le problème du code Legacy (Module 00)
* **Exceptions utilisées comme `goto`** : Un solde insuffisant ou une carte expirée sont des événements métier normaux et fréquents, pas des pannes système.
* **Signatures trompeuses** : `String payerFacture(...)` ne dit pas à l'appelant quels échecs métier peuvent survenir.

## Ce que change `Resultat<S, E>`
En modélisant le résultat d'une opération via une interface scellée `Resultat<S, E>` (`Succes` ou `Echec`) associée à une hiérarchie `ErreurPaiement`, **le compilateur force l'appelant à traiter tous les cas d'échec métier**.

### Avant (Java 8)
```java
try {
    String recu = service.payerFacture(facture, moyen, solde);
} catch (IllegalStateException e) {
    // Impossible de distinguer proprement solde insuffisant vs carte expirée sans parser le message
}
```

### Après (Java 21 / 25)
```java
switch (processeur.executerPaiement(...)) {
    case Succes(var tx) -> System.out.println("Paiement validé : " + tx.totalDebite());
    case Echec(SoldeInsuffisant(var requis, var dispo)) -> System.out.println("Manque : " + requis);
    case Echec(CarteExpiree(var exp)) -> System.out.println("Carte expirée : " + exp);
    case Echec(FactureNonPayable(var statut)) -> System.out.println("Statut invalide : " + statut);
    case Echec(DeviseIncompatible(var att, var recu)) -> System.out.println("Devise invalide");
}
```

