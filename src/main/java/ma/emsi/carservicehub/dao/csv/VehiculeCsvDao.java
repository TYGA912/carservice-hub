package ma.emsi.carservicehub.dao.csv;

import ma.emsi.carservicehub.dao.VehiculeDao;
import ma.emsi.carservicehub.models.Camion;
import ma.emsi.carservicehub.models.Moto;
import ma.emsi.carservicehub.models.Vehicule;
import ma.emsi.carservicehub.models.Voiture;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DAO pour la gestion des véhicules avec fichier CSV.
 * Format CSV: id;type;immatriculation;marque;modele;annee;kilometrage;etat
 */
public class VehiculeCsvDao implements VehiculeDao {

    private static final String CSV_FILENAME = "vehicules.csv";
    private Path fichier;

    /**
     * Obtient le chemin du fichier CSV.
     * Essaie d'abord de lire depuis les ressources, puis utilise un répertoire de données.
     */
    private Path getCsvFilePath() {
        if (fichier != null) {
            return fichier;
        }

        try {
            // Essayer de lire depuis les ressources (pour les données initiales)
            URL resource = getClass().getResource("/ma/emsi/carservicehub/" + CSV_FILENAME);
            if (resource != null && resource.getProtocol().equals("file")) {
                // En développement: utiliser le fichier dans resources
                fichier = Paths.get(resource.toURI());
                return fichier;
            } else if (resource != null && resource.getProtocol().equals("jar")) {
                // En JAR: copier vers un répertoire de données
                Path dataDir = Paths.get(System.getProperty("user.dir"), "data");
                Files.createDirectories(dataDir);
                fichier = dataDir.resolve(CSV_FILENAME);
                
                // Copier depuis le JAR si le fichier n'existe pas
                if (!Files.exists(fichier)) {
                    try (InputStream is = resource.openStream()) {
                        Files.copy(is, fichier, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
                return fichier;
            }
        } catch (Exception e) {
            // Ignorer et utiliser le fallback
        }

        // Fallback: créer dans un répertoire "data" à la racine du projet
        Path dataDir = Paths.get(System.getProperty("user.dir"), "data");
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            // Si échec, utiliser le répertoire temporaire
            dataDir = Paths.get(System.getProperty("java.io.tmpdir"), "carservicehub");
            try {
                Files.createDirectories(dataDir);
            } catch (IOException ex) {
                throw new RuntimeException("Impossible de créer le répertoire de données", ex);
            }
        }
        
        fichier = dataDir.resolve(CSV_FILENAME);
        return fichier;
    }

    /**
     * Charge tous les véhicules depuis le fichier CSV
     */
    public List<Vehicule> chargerVehicules() {
        Path fichierPath = getCsvFilePath();
        
        // Si le fichier n'existe pas, essayer de copier depuis les ressources
        if (!Files.exists(fichierPath)) {
            try {
                // Essayer de charger depuis les ressources
                URL resource = getClass().getResource("/ma/emsi/carservicehub/" + CSV_FILENAME);
                if (resource != null) {
                    try (InputStream is = resource.openStream()) {
                        Files.createDirectories(fichierPath.getParent());
                        Files.copy(is, fichierPath, StandardCopyOption.REPLACE_EXISTING);
                    }
                } else {
                    // Créer un fichier vide
                    Files.createDirectories(fichierPath.getParent());
                    Files.createFile(fichierPath);
                    return new ArrayList<>();
                }
            } catch (IOException e) {
                // Si échec, créer un fichier vide
                try {
                    Files.createDirectories(fichierPath.getParent());
                    Files.createFile(fichierPath);
                    return new ArrayList<>();
                } catch (IOException ex) {
                    throw new RuntimeException("Impossible de créer le fichier vehicules.csv", ex);
                }
            }
        }

        try (java.util.stream.Stream<String> lignes = Files.lines(fichierPath)) {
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
        Path fichierPath = getCsvFilePath();
        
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
            Files.createDirectories(fichierPath.getParent());
            Files.write(fichierPath, lignes);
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
