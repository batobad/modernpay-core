package io.modernpay.legacy;

public class MoyenPaiement {
    private String type; // "MOBILE_MONEY", "CARTE", "VIREMENT"
    private String operateur;
    private String numeroTelephone;
    private String tokenCarte;
    private String dateExpiration; // Format "MM/yy"
    private String iban;

    public MoyenPaiement() {}

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getOperateur() { return operateur; }
    public void setOperateur(String operateur) { this.operateur = operateur; }

    public String getNumeroTelephone() { return numeroTelephone; }
    public void setNumeroTelephone(String numeroTelephone) { this.numeroTelephone = numeroTelephone; }

    public String getTokenCarte() { return tokenCarte; }
    public void setTokenCarte(String tokenCarte) { this.tokenCarte = tokenCarte; }

    public String getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(String dateExpiration) { this.dateExpiration = dateExpiration; }

    public String getIban() { return iban; }
    public void setIban(String iban) { this.iban = iban; }
}
