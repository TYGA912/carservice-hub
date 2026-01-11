package ma.emsi.carservicehub.dao.csv;

import ma.emsi.carservicehub.dao.FactureDao;
import ma.emsi.carservicehub.dao.OrdreReparationDao;
import ma.emsi.carservicehub.models.Facture;
import ma.emsi.carservicehub.models.OrdreReparation;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DAO pour la gestion des factures avec fichier CSV.
 * Format CSV: id;date;amount;paid;numeroFacture;ordreReparationId
 */
public class FactureCsvDao implements FactureDao {

    private static final String CSV_FILENAME = "factures.csv";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private Path fichier;
    
    private final OrdreReparationDao ordreDao = new OrdreReparationCsvDao();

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
            // Ignorer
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

    public List<Facture> chargerFactures() {
        Path fichierPath = getCsvFilePath();
        List<OrdreReparation> ordres = ordreDao.chargerOrdres();
        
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
                    throw new RuntimeException("Impossible de créer le fichier factures.csv", ex);
                }
            }
        }

        try (java.util.stream.Stream<String> lignes = Files.lines(fichierPath)) {
            return lignes
                    .filter(ligne -> !ligne.trim().isEmpty())
                    .map(ligne -> parseFacture(ligne, ordres))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier CSV factures", e);
        }
    }

    private Facture parseFacture(String ligne, List<OrdreReparation> ordres) {
        String[] data = ligne.split(";");
        int id = Integer.parseInt(data[0]);
        LocalDate date = LocalDate.parse(data[1], DATE_FORMATTER);
        double amount = Double.parseDouble(data[2]);
        boolean paid = Boolean.parseBoolean(data[3]);
        String numeroFacture = data[4];
        int ordreId = data.length > 5 ? Integer.parseInt(data[5]) : 0;

        OrdreReparation ordre = ordres.stream()
                .filter(o -> o.getId() == ordreId)
                .findFirst()
                .orElse(null);

        return new Facture(id, date, amount, paid, numeroFacture, ordre);
    }

    public void sauvegarderFactures(List<Facture> factures) {
        Path fichierPath = getCsvFilePath();

        List<String> lignes = factures.stream()
                .map(f -> f.getId() + ";" +
                        f.getDate().format(DATE_FORMATTER) + ";" +
                        f.getAmount() + ";" +
                        f.isPaid() + ";" +
                        f.getNumeroFacture() + ";" +
                        (f.getOrdreReparation() != null ? f.getOrdreReparation().getId() : "0"))
                .collect(Collectors.toList());

        try {
            Files.createDirectories(fichierPath.getParent());
            Files.write(fichierPath, lignes);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'écriture du fichier CSV factures", e);
        }
    }
}
