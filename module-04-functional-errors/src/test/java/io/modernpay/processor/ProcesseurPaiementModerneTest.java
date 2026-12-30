package io.modernpay.processor;

import io.modernpay.domain.EtatFacture;
import io.modernpay.domain.MoyenPaiement;
import io.modernpay.domain.OperateurMobile;
import io.modernpay.processor.ErreurPaiement.CarteExpiree;
import io.modernpay.processor.ErreurPaiement.FactureNonPayable;
import io.modernpay.processor.ErreurPaiement.SoldeInsuffisant;
import io.modernpay.processor.Resultat.Echec;
import io.modernpay.processor.Resultat.Succes;
import io.modernpay.vo.Devise;
import io.modernpay.vo.Montant;
import io.modernpay.vo.NumeroTelephone;
import io.modernpay.vo.ReferenceFacture;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.*;

public class ProcesseurPaiementModerneTest {
    private final ProcesseurPaiementModerne processeur = new ProcesseurPaiementModerne();
    private final YearMonth moisCourant = YearMonth.of(2026, 12);

    @Test
    void doitRetournerSuccesAvecDetailCompletLorsqueToutEstValide() {
        var ref = new ReferenceFacture("FAC-2026-100");
        var montant = Montant.of("10000", Devise.XOF);
        var etat = new EtatFacture.Emise(Instant.now());
        var wave = new MoyenPaiement.MobileMoney(OperateurMobile.WAVE, new NumeroTelephone("+221770000000"));
        var solde = Montant.of("12000", Devise.XOF);

        var resultat = processeur.executerPaiement(ref, montant, etat, wave, solde, moisCourant);

        assertThat(resultat).isInstanceOf(Succes.class);
        if (resultat instanceof Succes(var tx)) {
            assertThat(tx.frais()).isEqualTo(Montant.of("100", Devise.XOF));
            assertThat(tx.totalDebite()).isEqualTo(Montant.of("10100", Devise.XOF));
        }
    }

    @Test
    void doitRetournerEchecTypéSoldeInsuffisantSansException() {
        var ref = new ReferenceFacture("FAC-2026-101");
        var montant = Montant.of("50000", Devise.XOF);
        var etat = new EtatFacture.Emise(Instant.now());
        var om = new MoyenPaiement.MobileMoney(OperateurMobile.ORANGE_MONEY, new NumeroTelephone("+221780000000"));
        var solde = Montant.of("50500", Devise.XOF); // Il faut 50750 avec 1.5% de frais

        var resultat = processeur.executerPaiement(ref, montant, etat, om, solde, moisCourant);

        assertThat(resultat).isEqualTo(
                Resultat.echec(new SoldeInsuffisant(Montant.of("50750", Devise.XOF), solde))
        );
    }

    @Test
    void doitRetournerEchecCarteExpireeEtFactureNonPayable() {
        var ref = new ReferenceFacture("FAC-2026-102");
        var montant = Montant.of("100", Devise.EUR);
        var carteExpiree = new MoyenPaiement.CarteBancaire("tok_old", YearMonth.of(2026, 6));
        var solde = Montant.of("500", Devise.EUR);

        var resCarte = processeur.executerPaiement(
                ref, montant, new EtatFacture.Emise(Instant.now()), carteExpiree, solde, moisCourant
        );
        assertThat(resCarte).isEqualTo(Resultat.echec(new CarteExpiree(YearMonth.of(2026, 6))));

        var resBrouillon = processeur.executerPaiement(
                ref, montant, new EtatFacture.Brouillon(Instant.now()), carteExpiree, solde, moisCourant
        );
        assertThat(resBrouillon).isEqualTo(Resultat.echec(new FactureNonPayable("Brouillon")));
    }
}
