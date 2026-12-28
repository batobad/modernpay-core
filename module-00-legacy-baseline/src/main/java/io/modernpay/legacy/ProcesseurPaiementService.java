package io.modernpay.legacy;

import java.math.BigDecimal;

public class ProcesseurPaiementService {
    private final CalculateurFraisService calculateurFrais = new CalculateurFraisService();

    public String payerFacture(Facture facture, MoyenPaiement moyen, BigDecimal soldeDisponible) {
        if (!"EMISE".equals(facture.getStatut())) {
            throw new IllegalStateException("Seule une facture EMISE peut être payée");
        }

        BigDecimal frais = calculateurFrais.calculerFrais(facture.getMontant(), facture.getDevise(), moyen);
        BigDecimal total = facture.getMontant().add(frais);

        if (soldeDisponible.compareTo(total) < 0) {
            facture.setStatut("ECHOUEE");
            throw new IllegalStateException("Solde insuffisant pour couvrir " + total + " " + facture.getDevise());
        }

        facture.setStatut("PAYEE");

        return "{\n" +
                "  \"reference\": \"" + facture.getReference() + "\",\n" +
                "  \"montant\": " + facture.getMontant() + ",\n" +
                "  \"frais\": " + frais + ",\n" +
                "  \"total\": " + total + ",\n" +
                "  \"devise\": \"" + facture.getDevise() + "\",\n" +
                "  \"statut\": \"" + facture.getStatut() + "\"\n" +
                "}";
    }

}
