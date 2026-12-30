package io.modernpay.apis;

import io.modernpay.processor.TransactionValidee;
import io.modernpay.vo.Devise;
import io.modernpay.vo.Montant;

import java.util.List;
import java.util.Objects;
import java.util.stream.Gatherers;

public class ReconciliationBatchService {
    // Découpe un flux de transactions en lots de taille fixe et calcule le total de chaque lot
    public List<Montant> calculerTotauxParLot(List<TransactionValidee> transactions, int tailleLot, Devise devise) {
        Objects.requireNonNull(transactions);
        Objects.requireNonNull(devise);
        if (tailleLot <= 0) {
            throw new IllegalArgumentException("La taille du lot doit être positive");
        }

        return transactions.stream()
                .gather(Gatherers.windowFixed(tailleLot))
                .map(lot -> lot.stream()
                        .map(TransactionValidee::totalDebite)
                        .reduce(Montant.zero(devise), Montant::ajouter))
                .toList();
    }
}
