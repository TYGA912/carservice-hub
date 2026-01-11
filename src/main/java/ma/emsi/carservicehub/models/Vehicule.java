package ma.emsi.carservicehub.models;

public abstract class Vehicule {

    protected int id;
    protected String immatriculation;
    protected String marque;
    protected String modele;
    protected int annee;
    protected int kilometrage;
    protected String etat;
    
    // Association : chaque véhicule appartient à un client
    protected Client client;

    public Vehicule(int id, String immatriculation, String marque, String modele,
                    int annee, int kilometrage, String etat) {
        this.id = id;
        this.immatriculation = immatriculation;
        this.marque = marque;
        this.modele = modele;
        this.annee = annee;
        this.kilometrage = kilometrage;
        this.etat = etat;
    }

    public Vehicule(int id, String immatriculation, String marque, String modele,
                    int annee, int kilometrage, String etat, Client client) {
        this.id = id;
        this.immatriculation = immatriculation;
        this.marque = marque;
        this.modele = modele;
        this.annee = annee;
        this.kilometrage = kilometrage;
        this.etat = etat;
        this.client = client;
    }

    public int getId() {
        return id;
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    public String getMarque() {
        return marque;
    }

    public String getModele() {
        return modele;
    }

    public int getAnnee() {
        return annee;
    }

    public int getKilometrage() {
        return kilometrage;
    }

    public String getEtat() {
        return etat;
    }

    // === SETTERS ===
    public void setId(int id) {
        this.id = id;
    }

    public void setImmatriculation(String immatriculation) {
        this.immatriculation = immatriculation;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public void setModele(String modele) {
        this.modele = modele;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    public void setKilometrage(int kilometrage) {
        this.kilometrage = kilometrage;
    }

    public void setEtat(String etat) {
        this.etat = etat;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    // Méthode abstraite obligatoire pour les sous-classes
    public abstract String getTypeVehicule();

    @Override
    public String toString() {
        return marque + " " + modele + " (" + immatriculation + ")";
    }
}
