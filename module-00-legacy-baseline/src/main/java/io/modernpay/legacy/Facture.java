package io.modernpay.legacy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Facture {
    private String reference;
    private BigDecimal montant;
    private String devise;
    private String statut;
    private List<String> historique = new ArrayList<>();

    public Facture(String reference, BigDecimal montant, String devise) {
        this.reference = reference;
        this.montant = montant;
        this.devise = devise;
        this.statut = "BROUILLON";
        this.historique.add("CREATION:BROUILLON");
    }

    public String getReference() { return reference; }
    public BigDecimal getMontant() { return montant; }
    public String getDevise() { return devise; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) {
        this.statut = statut;
        this.historique.add("STATUT:" + statut);
    }
    public List<String> getHistorique() { return historique; }
}
