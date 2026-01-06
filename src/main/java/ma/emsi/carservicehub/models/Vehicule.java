package ma.emsi.carservicehub.models;

public abstract class Vehicule {

    protected int id;
    protected String immatriculation;
    protected String marque;
    protected String modele;
    protected int annee;
    protected int kilometrage;
    protected String etat;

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

    // Méthode abstraite obligatoire pour les sous-classes
    public abstract String getTypeVehicule();
}
