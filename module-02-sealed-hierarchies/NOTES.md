# Module 02 — Hiérarchies Scellées & Types Sommes `[Java 17+]`

## Le problème du code Legacy (Module 00)
* **États impossibles représentables** : Dans `MoyenPaiement`, rien n'empêche un développeur de créer un paiement de type `"CARTE"` en oubliant `tokenCarte` et en remplissant `iban`.
* **Statuts pauvres** : Une `String statut = "PAYEE"` ne transporte ni la date de paiement, ni les frais appliqués, ni le canal utilisé.

## Ce que change `sealed interface` + `record`
En combinant `sealed interface` et `record`, on modélise un **type somme** (*Algebraic Data Type*) : un concept métier qui peut prendre **un nombre fini et connu de formes**, chacune portant exactement ses propres données.

### Avant (Java 8)
```java
MoyenPaiement mp = new MoyenPaiement();
mp.setType("MOBILE_MONEY");
// iban et tokenCarte restent à null en mémoire !
```

### Après (Java 17+)
```java
// Impossible d'oublier un champ ou de mélanger les attributs de deux canaux
MoyenPaiement mp = new MoyenPaiement.MobileMoney(
    OperateurMobile.WAVE,
    new NumeroTelephone("+221770000000")
);
```

## Compatibilité Java 17 vs Java 21+
La déclaration des `sealed interface` et des `record` imbriqués est disponible dès **Java 17 LTS**.

