package io.modernpay.rules;

import io.modernpay.domain.EtatFacture;
import io.modernpay.domain.MoyenPaiement;

import java.util.Objects;

public class FormateurStatutFacture {
    public String decrireEtat(EtatFacture etat) {
        Objects.requireNonNull(etat, "L'état de la facture est obligatoire");

        // Record Patterns imbriqués : déconstruction à plusieurs niveaux en une seule expression
        return switch (etat) {
            case EtatFacture.Brouillon(var date) ->
                    "Facture en brouillon (créée le %s)".formatted(date);
            case EtatFacture.Emise(var date) ->
                    "Facture émise le %s, en attente de règlement".formatted(date);
            case EtatFacture.Payee(_, var frais, MoyenPaiement.MobileMoney(var operateur, var numero)) ->
                    "Payée via %s (%s) — frais : %s %s".formatted(
                            operateur, numero.valeur(), frais.valeur(), frais.devise());
            case EtatFacture.Payee(_, var frais, MoyenPaiement.CarteBancaire(var token, _)) ->
                    "Payée par carte [%s] — frais : %s %s".formatted(
                            token, frais.valeur(), frais.devise());
            case EtatFacture.Payee(_, _, MoyenPaiement.Virement(var iban, var motif)) ->
                    "Payée par virement (%s) — motif : %s".formatted(iban.valeur(), motif);
            case EtatFacture.Echouee(_, var raison) ->
                    "Paiement échoué : %s".formatted(raison);
        };
    }
}
