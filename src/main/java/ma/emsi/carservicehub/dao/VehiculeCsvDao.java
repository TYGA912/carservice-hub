package ma.emsi.carservicehub.dao;

import ma.emsi.carservicehub.models.Camion;
import ma.emsi.carservicehub.models.Moto;
import ma.emsi.carservicehub.models.Vehicule;
import ma.emsi.carservicehub.models.Voiture;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DAO pour la gestion des véhicules avec fichier CSV.
 * Format CSV: id;type;immatriculation;marque;modele;annee;kilometrage;etat
 */
public class VehiculeCsvDao {

    private final Path fichier = Paths.get("src/main/resources/ma/emsi/carservicehub/vehicules.csv");

    /**
     * Charge tous les véhicules depuis le fichier CSV
     */
    public List<Vehicule> chargerVehicules() {
        // Créer le fichier s'il n'existe pas
        if (!Files.exists(fichier)) {
            try {
                Files.createDirectories(fichier.getParent());
                Files.createFile(fichier);
                return new ArrayList<>();
            } catch (IOException e) {
                throw new RuntimeException("Impossible de créer le fichier vehicules.csv", e);
            }
        }

        try (java.util.stream.Stream<String> lignes = Files.lines(fichier)) {
            return lignes
                    .filter(ligne -> !ligne.trim().isEmpty())
                    .map(this::parseVehicule)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier CSV véhicules", e);
        }
    }

    /**
     * Parse une ligne CSV en objet Vehicule
     */
    private Vehicule parseVehicule(String ligne) {
        String[] data = ligne.split(";");
        int id = Integer.parseInt(data[0]);
        String type = data[1];
        String immatriculation = data[2];
        String marque = data[3];
        String modele = data[4];
        int annee = Integer.parseInt(data[5]);
        int kilometrage = Integer.parseInt(data[6]);
        String etat = data[7];

        return switch (type.toLowerCase()) {
            case "voiture" -> new Voiture(id, immatriculation, marque, modele, annee, kilometrage, etat);
            case "moto" -> new Moto(id, immatriculation, marque, modele, annee, kilometrage, etat);
            case "camion" -> new Camion(id, immatriculation, marque, modele, annee, kilometrage, etat);
            default -> throw new IllegalArgumentException("Type de véhicule inconnu: " + type);
        };
    }

    /**
     * Sauvegarde la liste des véhicules dans le fichier CSV
     */
    public void sauvegarderVehicules(List<Vehicule> vehicules) {
        List<String> lignes = vehicules.stream()
                .map(v -> v.getId() + ";" +
                        v.getTypeVehicule() + ";" +
                        v.getImmatriculation() + ";" +
                        v.getMarque() + ";" +
                        v.getModele() + ";" +
                        v.getAnnee() + ";" +
                        v.getKilometrage() + ";" +
                        v.getEtat())
                .collect(Collectors.toList());

        try {
            Files.createDirectories(fichier.getParent());
            Files.write(fichier, lignes);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'écriture du fichier CSV véhicules", e);
        }
    }

    /**
     * Ajoute un véhicule au fichier CSV
     */
    public void ajouterVehicule(Vehicule vehicule) {
        List<Vehicule> vehicules = chargerVehicules();
        vehicules.add(vehicule);
        sauvegarderVehicules(vehicules);
    }

    /**
     * Supprime un véhicule par son ID
     */
    public void supprimerVehicule(int id) {
        List<Vehicule> vehicules = chargerVehicules();
        vehicules.removeIf(v -> v.getId() == id);
        sauvegarderVehicules(vehicules);
    }
}
