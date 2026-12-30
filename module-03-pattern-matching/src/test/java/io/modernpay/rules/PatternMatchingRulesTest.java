package io.modernpay.rules;


import io.modernpay.domain.EtatFacture;
import io.modernpay.domain.Iban;
import io.modernpay.domain.MoyenPaiement;
import io.modernpay.domain.OperateurMobile;
import io.modernpay.vo.Devise;
import io.modernpay.vo.Montant;
import io.modernpay.vo.NumeroTelephone;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.*;

public class PatternMatchingRulesTest {
    private final CalculateurFraisModerne calculateur = new CalculateurFraisModerne();
    private final FormateurStatutFacture formateur = new FormateurStatutFacture();

    @Test
    void doitCalculerLesFraisViaRecordPatternsEtClausesWhen() {
        Montant montant = Montant.of("10000", Devise.XOF);
        YearMonth ref = YearMonth.of(2026, 12);

        var wave = new MoyenPaiement.MobileMoney(OperateurMobile.WAVE, new NumeroTelephone("+221770000000"));
        var om = new MoyenPaiement.MobileMoney(OperateurMobile.ORANGE_MONEY, new NumeroTelephone("+221780000000"));
        var carte = new MoyenPaiement.CarteBancaire("tok_123", YearMonth.of(2028, 6));
        var virement = new MoyenPaiement.Virement(new Iban("SN08SN01201301001234567890"), "Loyer");

        assertThat(calculateur.calculerFrais(montant, wave, ref)).isEqualTo(Montant.of("100", Devise.XOF));
        assertThat(calculateur.calculerFrais(montant, om, ref)).isEqualTo(Montant.of("150", Devise.XOF));
        assertThat(calculateur.calculerFrais(montant, carte, ref)).isEqualTo(Montant.of("250", Devise.XOF));
        assertThat(calculateur.calculerFrais(montant, virement, ref)).isEqualTo(Montant.zero(Devise.XOF));
    }

    @Test
    void doitRejeterUneCarteExpiree() {
        Montant montant = Montant.of("100", Devise.EUR);
        var carteExpiree = new MoyenPaiement.CarteBancaire("tok_old", YearMonth.of(2025, 1));

        assertThatThrownBy(() -> calculateur.calculerFrais(montant, carteExpiree, YearMonth.of(2026, 12)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Carte bancaire expirée");
    }

    @Test
    void doitDeconstruireLesEtatsImbriquesPourFormaterLaDescription() {
        var wave = new MoyenPaiement.MobileMoney(OperateurMobile.WAVE, new NumeroTelephone("+221771112233"));
        EtatFacture etat = new EtatFacture.Payee(Instant.now(), Montant.of("100", Devise.XOF), wave);

        String description = formateur.decrireEtat(etat);

        assertThat(description).isEqualTo("Payée via WAVE (+221771112233) — frais : 100 XOF");
    }
}
