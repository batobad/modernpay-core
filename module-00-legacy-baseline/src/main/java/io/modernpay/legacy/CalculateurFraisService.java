package io.modernpay.legacy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class CalculateurFraisService {
    public BigDecimal calculerFrais(BigDecimal montant, String devise, MoyenPaiement moyen) {
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
        if (devise == null || (!devise.equals("XOF") && !devise.equals("EUR") && !devise.equals("USD"))) {
            throw new IllegalArgumentException("Devise non supportée");
        }
        if (moyen == null || moyen.getType() == null) {
            throw new IllegalArgumentException("Moyen de paiement invalide");
        }

        BigDecimal taux;
        if ("MOBILE_MONEY".equals(moyen.getType())) {
            if ("WAVE".equals(moyen.getOperateur())) {
                taux = new BigDecimal("0.01");
            } else {
                taux = new BigDecimal("0.015");
            }
        } else if ("CARTE".equals(moyen.getType())) {
            YearMonth exp = YearMonth.parse(moyen.getDateExpiration(), DateTimeFormatter.ofPattern("MM/yy"));
            if (exp.isBefore(YearMonth.now())) {
                throw new IllegalStateException("Carte expirée");
            }
            taux = new BigDecimal("0.025");
        } else if ("VIREMENT".equals(moyen.getType())) {
            taux = BigDecimal.ZERO;
        } else {
            throw new IllegalArgumentException("Type inconnu : " + moyen.getType());
        }

        int scale = "XOF".equals(devise) ? 0 : 2;
        return montant.multiply(taux).setScale(scale, RoundingMode.HALF_UP);
    }

}
