package io.modernpay.apis;

import io.modernpay.vo.Montant;
import io.modernpay.vo.ReferenceFacture;

import java.util.concurrent.TimeUnit;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class AgregateurPasserellesService {

    @FunctionalInterface
    public interface PasserellePaiement {
        String nom();
        default boolean verifierDisponibilite(ReferenceFacture ref, Montant montant) throws Exception {
            return true;
        }
    }

    // Interroge toutes les passerelles en parallèle grâce aux Virtual Threads
    public List<String> trouverPasserellesDisponibles(
            List<PasserellePaiement> passerelles,
            ReferenceFacture ref,
            Montant montant
    ) {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Callable<String>> taches = passerelles.stream()
                    .<Callable<String>>map(p -> () -> {
                        boolean ok = p.verifierDisponibilite(ref, montant);
                        return ok ? p.nom() : null;
                    })
                    .toList();

            List<Future<String>> resultats = executor.invokeAll(taches, 2, TimeUnit.SECONDS);

            return resultats.stream()
                    .map(f -> {
                        try {
                            return f.isDone() && !f.isCancelled() ? f.get() : null;
                        } catch (Exception e) {
                            return null;
                        }
                    })
                    .filter(java.util.Objects::nonNull)
                    .toList();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrogation interrompue", e);
        }
    }
}
