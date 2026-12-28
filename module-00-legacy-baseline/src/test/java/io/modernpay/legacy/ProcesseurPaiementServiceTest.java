package io.modernpay.legacy;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.*;

public class ProcesseurPaiementServiceTest {
    private final ProcesseurPaiementService service = new ProcesseurPaiementService();

    @Test
    void doitPayerUneFactureAvecWaveEtAppliquerUnPourcentDeFrais() {
        Facture facture = new Facture("FAC-2026-001", new BigDecimal("10000"), "XOF");
        facture.setStatut("EMISE");

        MoyenPaiement wave = new MoyenPaiement();
        wave.setType("MOBILE_MONEY");
        wave.setOperateur("WAVE");
        wave.setNumeroTelephone("+221770000000");

        String recu = service.payerFacture(facture, wave, new BigDecimal("15000"));

        assertThat(facture.getStatut()).isEqualTo("PAYEE");
        assertThat(recu).contains("\"frais\": 100", "\"total\": 10100");
    }

    @Test
    void doitEchouerSiSoldeInsuffisant() {
        Facture facture = new Facture("FAC-2026-002", new BigDecimal("50000"), "XOF");
        facture.setStatut("EMISE");

        MoyenPaiement om = new MoyenPaiement();
        om.setType("MOBILE_MONEY");
        om.setOperateur("ORANGE_MONEY");
        om.setNumeroTelephone("+221780000000");

        assertThatThrownBy(() -> service.payerFacture(facture, om, new BigDecimal("50500")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Solde insuffisant");

        assertThat(facture.getStatut()).isEqualTo("ECHOUEE");
    }
}
