package ma.emsi.carservicehub.models;

import java.time.LocalDate;

/**
 * Modèle représentant une facture.
 */
public class Facture {

    private int id;
    private LocalDate date;
    private double amount;
    private boolean paid;
    private String numeroFacture;
    
    // Association : une facture est générée à partir d'un ordre de réparation
    private OrdreReparation ordreReparation;

    public Facture(int id, LocalDate date, double amount, boolean paid, String numeroFacture, OrdreReparation ordreReparation) {
        this.id = id;
        this.date = date;
        this.amount = amount;
        this.paid = paid;
        this.numeroFacture = numeroFacture;
        this.ordreReparation = ordreReparation;
    }

    public int getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getAmount() {
        return amount;
    }

    public boolean isPaid() {
        return paid;
    }

    public String getNumeroFacture() {
        return numeroFacture;
    }

    public OrdreReparation getOrdreReparation() {
        return ordreReparation;
    }

    // === SETTERS ===

    public void setId(int id) {
        this.id = id;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public void setNumeroFacture(String numeroFacture) {
        this.numeroFacture = numeroFacture;
    }

    public void setOrdreReparation(OrdreReparation ordreReparation) {
        this.ordreReparation = ordreReparation;
    }

    /**
     * Génère un numéro de facture automatique
     */
    public static String genererNumeroFacture(int id) {
        String prefix = "FACT-";
        String year = String.valueOf(LocalDate.now().getYear());
        String idStr = String.format("%04d", id);
        return prefix + year + "-" + idStr;
    }

    @Override
    public String toString() {
        return numeroFacture + " - " + amount + " DH - " + (paid ? "Payée" : "Non payée");
    }
}
