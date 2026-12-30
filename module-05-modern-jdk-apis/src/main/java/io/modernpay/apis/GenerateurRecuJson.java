package io.modernpay.apis;


import io.modernpay.domain.MoyenPaiement;
import io.modernpay.processor.TransactionValidee;

import java.util.Objects;

public class GenerateurRecuJson {
    public String genererJson(TransactionValidee tx) {
        Objects.requireNonNull(tx, "La transaction est obligatoire");

        String canal = switch (tx.nouvelEtat().moyenUtilise()) {
            case MoyenPaiement.MobileMoney(var op, var num) -> op.name() + " (" + num.valeur() + ")";
            case MoyenPaiement.CarteBancaire(var token, _) -> "CARTE (" + token + ")";
            case MoyenPaiement.Virement(var iban, _) -> "VIREMENT (" + iban.valeur() + ")";
        };

        return """
                {
                  "reference": "%s",
                  "canal": "%s",
                  "montantInitial": %s,
                  "frais": %s,
                  "totalDebite": %s,
                  "devise": "%s",
                  "statut": "PAYEE",
                  "horodatage": "%s"
                }
                """.formatted(
                tx.reference().valeur(),
                canal,
                tx.montantInitial().valeur(),
                tx.frais().valeur(),
                tx.totalDebite().valeur(),
                tx.totalDebite().devise().name(),
                tx.nouvelEtat().payeeLe()
        );
    }
}
