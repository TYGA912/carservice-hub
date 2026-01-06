package ma.emsi.carservicehub.models;

public class Piece {

    private int id;
    private String nom;
    private double prixUnitaire;
    private int quantiteStock;

    public Piece(int id, String nom, double prixUnitaire, int quantiteStock) {
        this.id = id;
        this.nom = nom;
        this.prixUnitaire = prixUnitaire;
        this.quantiteStock = quantiteStock;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public double getPrixUnitaire() {
        return prixUnitaire;
    }

    public int getQuantiteStock() {
        return quantiteStock;
    }
}
