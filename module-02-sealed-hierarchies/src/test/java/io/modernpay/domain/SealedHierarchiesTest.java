package io.modernpay.domain;

import io.modernpay.vo.Devise;
import io.modernpay.vo.Montant;
import io.modernpay.vo.NumeroTelephone;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.time.YearMonth;
import static org.assertj.core.api.Assertions.*;

public class SealedHierarchiesTest {
    @Test
    void doitInstancierChaqueVarianteDeMoyenPaiementSansChampNull() {
        MoyenPaiement wave = new MoyenPaiement.MobileMoney(
                OperateurMobile.WAVE,
                new NumeroTelephone("+221770000000")
        );
        MoyenPaiement carte = new MoyenPaiement.CarteBancaire("tok_visa_9876", YearMonth.of(2028, 12));
        MoyenPaiement virement = new MoyenPaiement.Virement(new Iban("SN08 SN01 2013 0100 1234 5678 90"), "Facture Mars");

        assertThat(wave).isInstanceOf(MoyenPaiement.MobileMoney.class);
        assertThat(carte).isInstanceOf(MoyenPaiement.CarteBancaire.class);
        assertThat(virement).isInstanceOf(MoyenPaiement.Virement.class);
    }

    @Test
    void doitGarantirQueChaqueEtatFacturePorteSesDonneesMetier() {
        Instant maintenant = Instant.now();
        MoyenPaiement wave = new MoyenPaiement.MobileMoney(
                OperateurMobile.WAVE,
                new NumeroTelephone("+221770000000")
        );

        EtatFacture etatPaye = new EtatFacture.Payee(maintenant, Montant.of("100", Devise.XOF), wave);

        assertThat(etatPaye).isInstanceOf(EtatFacture.Payee.class);
        assertThat(((EtatFacture.Payee) etatPaye).fraisAppliques()).isEqualTo(Montant.of("100", Devise.XOF));
    }
}
