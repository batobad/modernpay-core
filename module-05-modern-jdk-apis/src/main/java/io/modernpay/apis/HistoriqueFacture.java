package io.modernpay.apis;

import io.modernpay.domain.EtatFacture;
import io.modernpay.vo.ReferenceFacture;

import java.util.*;

public class HistoriqueFacture {
    private final ReferenceFacture reference;
    private final List<EtatFacture> transitions = new ArrayList<>();

    public HistoriqueFacture(ReferenceFacture reference, EtatFacture.Brouillon etatInitial) {
        this.reference = Objects.requireNonNull(reference);
        this.transitions.add(Objects.requireNonNull(etatInitial));
    }

    public void enregistrerTransition(EtatFacture nouvelEtat) {
        transitions.add(Objects.requireNonNull(nouvelEtat));
    }

    // API SequencedCollection (Java 21+) : accès direct et lisible aux extrémités
    public EtatFacture etatInitial() {
        return transitions.getFirst();
    }

    public EtatFacture etatActuel() {
        return transitions.getLast();
    }

    public SequencedCollection<EtatFacture> chronologieInversee() {
        return Collections.unmodifiableSequencedCollection(transitions.reversed());
    }

    public ReferenceFacture reference() {
        return reference;
    }
}
