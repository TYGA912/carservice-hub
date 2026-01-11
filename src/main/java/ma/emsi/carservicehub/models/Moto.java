package ma.emsi.carservicehub.models;

public class Moto extends Vehicule {

    public Moto(int id, String immatriculation, String marque, String modele,
                int annee, int kilometrage, String etat) {
        super(id, immatriculation, marque, modele, annee, kilometrage, etat);
    }

    public Moto(int id, String immatriculation, String marque, String modele,
                int annee, int kilometrage, String etat, Client client) {
        super(id, immatriculation, marque, modele, annee, kilometrage, etat, client);
    }

    @Override
    public String getTypeVehicule() {
        return "Moto";
    }
}
