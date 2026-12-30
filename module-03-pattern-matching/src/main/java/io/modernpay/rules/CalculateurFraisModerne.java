package io.modernpay.rules;

import io.modernpay.domain.MoyenPaiement;
import io.modernpay.domain.OperateurMobile;
import io.modernpay.vo.Montant;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Objects;

public class CalculateurFraisModerne {
    public Montant calculerFrais(Montant montant, MoyenPaiement moyen, YearMonth dateReference) {
        Objects.requireNonNull(montant, "Le montant est obligatoire");
        Objects.requireNonNull(moyen, "Le moyen de paiement est obligatoire");
        Objects.requireNonNull(dateReference, "La date de référence est obligatoire");

        // Switch exhaustif : pas de 'default', le compilateur vérifie tous les cas de MoyenPaiement
        BigDecimal taux = switch (moyen) {
            case MoyenPaiement.MobileMoney(var op, _) when op == OperateurMobile.WAVE -> new BigDecimal("0.01");
            case MoyenPaiement.MobileMoney(_, _) -> new BigDecimal("0.015");
            case MoyenPaiement.CarteBancaire(_, var expiration) when expiration.isBefore(dateReference) ->
                    throw new IllegalStateException("Carte bancaire expirée depuis : " + expiration);
            case MoyenPaiement.CarteBancaire(_, _) -> new BigDecimal("0.025");
            case MoyenPaiement.Virement(_, _) -> BigDecimal.ZERO;
        };

        return montant.appliquerTaux(taux);
    }
}
