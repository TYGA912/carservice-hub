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

    // === SETTERS ===

    public void setId(int id) {
        this.id = id;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setEtat(String etat) {
        this.etat = etat;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public void setVehicule(Vehicule vehicule) {
        this.vehicule = vehicule;
    }

    public void setMecanicien(Mecanicien mecanicien) {
        this.mecanicien = mecanicien;
    }

    public void setCoutMainOeuvre(double coutMainOeuvre) {
        this.coutMainOeuvre = coutMainOeuvre;
        calculerCoutTotal();
    }

    public void setHeuresTravail(double heuresTravail) {
        if (mecanicien != null) {
            this.coutMainOeuvre = heuresTravail * mecanicien.getTarifHoraire();
            calculerCoutTotal();
        }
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

    public void calculerCoutTotal() {
        double totalPieces = 0;
        for (Piece piece : pieces) {
            totalPieces += piece.getPrixUnitaire();
        }
        this.coutTotal = totalPieces + coutMainOeuvre;
    }

    /**
     * Vérifie si l'ordre est assigné à un utilisateur donné (par nom/prénom du mécanicien)
     */
    public boolean isAssignedTo(ma.emsi.carservicehub.models.User user) {
        if (user == null || mecanicien == null) {
            return false;
        }
        String mecanicienNom = mecanicien.getNom() + " " + mecanicien.getPrenom();
        String userNom = user.getNom() + " " + user.getPrenom();
        return mecanicienNom.equalsIgnoreCase(userNom);
    }
}
