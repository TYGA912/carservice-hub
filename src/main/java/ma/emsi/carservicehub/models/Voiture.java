package ma.emsi.carservicehub.models;

public class Voiture extends Vehicule {

    public Voiture(int id, String immatriculation, String marque, String modele,
                   int annee, int kilometrage, String etat) {
        super(id, immatriculation, marque, modele, annee, kilometrage, etat);
    }

    public Voiture(int id, String immatriculation, String marque, String modele,
                   int annee, int kilometrage, String etat, Client client) {
        super(id, immatriculation, marque, modele, annee, kilometrage, etat, client);
    }

    @Override
    public String getTypeVehicule() {
        return "Voiture";
    }
}
