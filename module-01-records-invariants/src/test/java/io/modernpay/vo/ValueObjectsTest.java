package io.modernpay.vo;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.*;

class ValueObjectsTest {

    @Test
    void doitGarantirEgaliteParValeurEtNormalisationDeMontant() {
        Montant m1 = Montant.of("10000.4", Devise.XOF);
        Montant m2 = Montant.of("10000", Devise.XOF);

        assertThat(m1).isEqualTo(m2);
        assertThat(m1.valeur()).isEqualByComparingTo("10000");
    }

    @Test
    void doitInterdireUnMontantNegatifOuAdditionDeDevisesDifferentes() {
        assertThatThrownBy(() -> Montant.of("-500", Devise.XOF))
                .isInstanceOf(IllegalArgumentException.class);

        Montant xof = Montant.of("5000", Devise.XOF);
        Montant eur = Montant.of("10", Devise.EUR);

        assertThatThrownBy(() -> xof.ajouter(eur))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Incompatibilité de devises");
    }

    @Test
    void doitCalculerLesFraisSelonLaDevise() {
        Montant montant = Montant.of("10000", Devise.XOF);
        Montant frais = montant.appliquerTaux(new BigDecimal("0.015"));

        assertThat(frais).isEqualTo(Montant.of("150", Devise.XOF));
        assertThat(montant.ajouter(frais)).isEqualTo(Montant.of("10150", Devise.XOF));
    }

    @Test
    void doitValiderReferenceFactureEtNumeroTelephone() {
        ReferenceFacture ref = new ReferenceFacture(" fac-2026-001 ");
        assertThat(ref.valeur()).isEqualTo("FAC-2026-001");

        assertThatThrownBy(() -> new ReferenceFacture("INVALID-123"))
                .isInstanceOf(IllegalArgumentException.class);

        NumeroTelephone tel = new NumeroTelephone("+221 77 123 45 67");
        assertThat(tel.valeur()).isEqualTo("+221771234567");
    }
}

