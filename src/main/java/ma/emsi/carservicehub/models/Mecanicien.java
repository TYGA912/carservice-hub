package ma.emsi.carservicehub.models;

public class Mecanicien {

    private int id;
    private String nom;
    private String prenom;
    private String specialite;
    private double tarifHoraire;

    public Mecanicien(int id, String nom, String prenom,
                      String specialite, double tarifHoraire) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.specialite = specialite;
        this.tarifHoraire = tarifHoraire;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getSpecialite() {
        return specialite;
    }

    public double getTarifHoraire() {
        return tarifHoraire;
    }

    // === SETTERS ===
    public void setId(int id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public void setTarifHoraire(double tarifHoraire) {
        this.tarifHoraire = tarifHoraire;
    }

    @Override
    public String toString() {
        return nom + " " + prenom + " - " + specialite;
    }
}
