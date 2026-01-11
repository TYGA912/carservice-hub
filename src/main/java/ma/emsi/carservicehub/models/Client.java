package ma.emsi.carservicehub.models;

import java.util.ArrayList;
import java.util.List;

public class Client {

    private int id;
    private String nom;
    private String prenom;
    private String telephone;
    private String email;

    // Association : un client possède plusieurs véhicules
    private List<Vehicule> vehicules = new ArrayList<>();

    public Client(int id, String nom, String prenom, String telephone, String email) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.email = email;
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

    public String getTelephone() {
        return telephone;
    }

    public String getEmail() {
        return email;
    }

    public List<Vehicule> getVehicules() {
        return vehicules;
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

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Méthode métier
    public void ajouterVehicule(Vehicule vehicule) {
        vehicules.add(vehicule);
    }

    @Override
    public String toString() {
        return nom + " " + prenom;
    }
}
