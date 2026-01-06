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

    // Méthode métier
    public void ajouterVehicule(Vehicule vehicule) {
        vehicules.add(vehicule);
    }
}
