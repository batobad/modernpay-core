package io.modernpay.apis;

import io.modernpay.domain.EtatFacture;
import io.modernpay.domain.MoyenPaiement;
import io.modernpay.domain.OperateurMobile;
import io.modernpay.processor.TransactionValidee;
import io.modernpay.vo.Devise;
import io.modernpay.vo.Montant;
import io.modernpay.vo.NumeroTelephone;
import io.modernpay.vo.ReferenceFacture;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.*;


public class ModernJdkApisTest {

    @Test
    void doitGenererUnRecuJsonPropreViaTextBlock() {
        var ref = new ReferenceFacture("FAC-2026-500");
        var wave = new MoyenPaiement.MobileMoney(OperateurMobile.WAVE, new NumeroTelephone("+221770000000"));
        var etatPaye = new EtatFacture.Payee(Instant.parse("2026-12-30T10:00:00Z"), Montant.of("100", Devise.XOF), wave);
        var tx = new TransactionValidee(ref, Montant.of("10000", Devise.XOF), Montant.of("100", Devise.XOF), Montant.of("10100", Devise.XOF), etatPaye);

        String json = new GenerateurRecuJson().genererJson(tx);

        assertThat(json).contains(
                "\"reference\": \"FAC-2026-500\"",
                "\"canal\": \"WAVE (+221770000000)\"",
                "\"totalDebite\": 10100"
        );
    }

    @Test
    void doitNaviguerDansHistoriqueAvecSequencedCollections() {
        var ref = new ReferenceFacture("FAC-2026-501");
        var brouillon = new EtatFacture.Brouillon(Instant.now());
        var emise = new EtatFacture.Emise(Instant.now());

        var historique = new HistoriqueFacture(ref, brouillon);
        historique.enregistrerTransition(emise);

        assertThat(historique.etatInitial()).isEqualTo(brouillon);
        assertThat(historique.etatActuel()).isEqualTo(emise);
        assertThat(historique.chronologieInversee()).containsExactly(emise, brouillon);
    }

    @Test
    void doitRegrouperLesTransactionsEnLotsViaStreamGatherers() {
        var wave = new MoyenPaiement.MobileMoney(OperateurMobile.WAVE, new NumeroTelephone("+221770000000"));
        var etat = new EtatFacture.Payee(Instant.now(), Montant.zero(Devise.XOF), wave);

        var txs = List.of(
                new TransactionValidee(new ReferenceFacture("FAC-2026-001"), Montant.of("1000", Devise.XOF), Montant.zero(Devise.XOF), Montant.of("1000", Devise.XOF), etat),
                new TransactionValidee(new ReferenceFacture("FAC-2026-002"), Montant.of("2000", Devise.XOF), Montant.zero(Devise.XOF), Montant.of("2000", Devise.XOF), etat),
                new TransactionValidee(new ReferenceFacture("FAC-2026-003"), Montant.of("5000", Devise.XOF), Montant.zero(Devise.XOF), Montant.of("5000", Devise.XOF), etat)
        );

        var totaux = new ReconciliationBatchService().calculerTotauxParLot(txs, 2, Devise.XOF);

        assertThat(totaux).containsExactly(Montant.of("3000", Devise.XOF), Montant.of("5000", Devise.XOF));
    }

    @Test
    void doitInterrogerPlusieursPasserellesEnParalleleAvecVirtualThreads() {
        AgregateurPasserellesService.PasserellePaiement wave = new AgregateurPasserellesService.PasserellePaiement() {
            @Override public String nom() { return "WAVE_API"; }
            @Override public boolean verifierDisponibilite(ReferenceFacture r, Montant m) throws Exception {
                Thread.sleep(50);
                return true;
            }
        };
        AgregateurPasserellesService.PasserellePaiement omHorsService = new AgregateurPasserellesService.PasserellePaiement() {
            @Override public String nom() { return "OM_API"; }
            @Override public boolean verifierDisponibilite(ReferenceFacture r, Montant m) {
                return false;
            }
        };

        var disponibles = new AgregateurPasserellesService().trouverPasserellesDisponibles(
                List.of(wave, omHorsService),
                new ReferenceFacture("FAC-2026-502"),
                Montant.of("10000", Devise.XOF)
        );

        assertThat(disponibles).containsExactly("WAVE_API");
    }
}
