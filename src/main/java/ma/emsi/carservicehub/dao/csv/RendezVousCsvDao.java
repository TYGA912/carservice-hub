package ma.emsi.carservicehub.dao.csv;

import ma.emsi.carservicehub.dao.RendezVousDao;
import ma.emsi.carservicehub.dao.csv.VehiculeCsvDao;
import ma.emsi.carservicehub.dao.VehiculeDao;
import ma.emsi.carservicehub.models.RendezVous;
import ma.emsi.carservicehub.models.Vehicule;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DAO pour la gestion des rendez-vous avec fichier CSV.
 * Format CSV: id;dateTime;duration;status;description;vehiculeId
 */
public class RendezVousCsvDao implements RendezVousDao {

    private static final String CSV_FILENAME = "rendezvous.csv";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private Path fichier;
    
    private final VehiculeDao vehiculeDao = new VehiculeCsvDao();

    private Path getCsvFilePath() {
        if (fichier != null) {
            return fichier;
        }

        try {
            URL resource = getClass().getResource("/ma/emsi/carservicehub/" + CSV_FILENAME);
            if (resource != null && resource.getProtocol().equals("file")) {
                fichier = Paths.get(resource.toURI());
                return fichier;
            } else if (resource != null && resource.getProtocol().equals("jar")) {
                Path dataDir = Paths.get(System.getProperty("user.dir"), "data");
                Files.createDirectories(dataDir);
                fichier = dataDir.resolve(CSV_FILENAME);
                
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

        Path dataDir = Paths.get(System.getProperty("user.dir"), "data");
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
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

    public List<RendezVous> chargerRendezVous() {
        Path fichierPath = getCsvFilePath();
        List<Vehicule> vehicules = vehiculeDao.chargerVehicules();
        
        if (!Files.exists(fichierPath)) {
            try {
                URL resource = getClass().getResource("/ma/emsi/carservicehub/" + CSV_FILENAME);
                if (resource != null) {
                    try (InputStream is = resource.openStream()) {
                        Files.createDirectories(fichierPath.getParent());
                        Files.copy(is, fichierPath, StandardCopyOption.REPLACE_EXISTING);
                    }
                } else {
                    Files.createDirectories(fichierPath.getParent());
                    Files.createFile(fichierPath);
                    return new ArrayList<>();
                }
            } catch (IOException e) {
                try {
                    Files.createDirectories(fichierPath.getParent());
                    Files.createFile(fichierPath);
                    return new ArrayList<>();
                } catch (IOException ex) {
                    throw new RuntimeException("Impossible de créer le fichier rendezvous.csv", ex);
                }
            }
        }

        try (java.util.stream.Stream<String> lignes = Files.lines(fichierPath)) {
            return lignes
                    .filter(ligne -> !ligne.trim().isEmpty())
                    .map(ligne -> parseRendezVous(ligne, vehicules))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier CSV rendezvous", e);
        }
    }

    private RendezVous parseRendezVous(String ligne, List<Vehicule> vehicules) {
        String[] data = ligne.split(";");
        int id = Integer.parseInt(data[0]);
        LocalDateTime dateTime = LocalDateTime.parse(data[1], DATE_FORMATTER);
        int duration = Integer.parseInt(data[2]);
        String status = data[3];
        String description = data.length > 4 ? data[4] : "";
        int vehiculeId = data.length > 5 ? Integer.parseInt(data[5]) : 0;
        String createdBy = data.length > 6 ? data[6] : "";

        Vehicule vehicule = vehicules.stream()
                .filter(v -> v.getId() == vehiculeId)
                .findFirst()
                .orElse(null);

        return new RendezVous(id, dateTime, duration, status, description, vehicule, createdBy);
    }

    public void sauvegarderRendezVous(List<RendezVous> rendezVous) {
        Path fichierPath = getCsvFilePath();

        List<String> lignes = rendezVous.stream()
                .map(r -> r.getId() + ";" +
                        r.getDateTime().format(DATE_FORMATTER) + ";" +
                        r.getDuration() + ";" +
                        r.getStatus() + ";" +
                        r.getDescription() + ";" +
                        (r.getVehicule() != null ? r.getVehicule().getId() : "0") + ";" +
                        (r.getCreatedBy() != null ? r.getCreatedBy() : ""))
                .collect(Collectors.toList());

        try {
            Files.createDirectories(fichierPath.getParent());
            Files.write(fichierPath, lignes);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'écriture du fichier CSV rendezvous", e);
        }
    }
}
