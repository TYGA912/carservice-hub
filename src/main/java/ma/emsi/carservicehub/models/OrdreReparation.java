package ma.emsi.carservicehub.models;

import java.util.ArrayList;
import java.util.List;

public class OrdreReparation {

    private int id;
    private String description;
    private String etat;

    private Client client;
    private Vehicule vehicule;
    private Mecanicien mecanicien;

    private List<Piece> pieces = new ArrayList<>();

    private double coutMainOeuvre;
    private double coutTotal;

    public OrdreReparation(int id, String description, String etat,
                           Client client, Vehicule vehicule, Mecanicien mecanicien) {
        this.id = id;
        this.description = description;
        this.etat = etat;
        this.client = client;
        this.vehicule = vehicule;
        this.mecanicien = mecanicien;
    }

    public int getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public String getEtat() {
        return etat;
    }

    public Client getClient() {
        return client;
    }

    public Vehicule getVehicule() {
        return vehicule;
    }

    public Mecanicien getMecanicien() {
        return mecanicien;
    }

    public List<Piece> getPieces() {
        return pieces;
    }

    public double getCoutMainOeuvre() {
        return coutMainOeuvre;
    }

    public double getCoutTotal() {
        return coutTotal;
    }

    // === MÉTHODES MÉTIER ===

    public void ajouterPiece(Piece piece) {
        pieces.add(piece);
        calculerCoutTotal();
    }

    public void definirCoutMainOeuvre(double heuresTravail) {
        this.coutMainOeuvre = heuresTravail * mecanicien.getTarifHoraire();
        calculerCoutTotal();
    }

    private void calculerCoutTotal() {
        double totalPieces = 0;
        for (Piece piece : pieces) {
            totalPieces += piece.getPrixUnitaire();
        }
        this.coutTotal = totalPieces + coutMainOeuvre;
    }
}
