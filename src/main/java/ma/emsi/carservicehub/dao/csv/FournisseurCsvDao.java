package ma.emsi.carservicehub.dao.csv;

import ma.emsi.carservicehub.dao.FournisseurDao;
import ma.emsi.carservicehub.models.Fournisseur;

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
 * DAO pour la gestion des fournisseurs avec fichier CSV.
 * Format CSV: id;nom;telephone;reference
 */
public class FournisseurCsvDao implements FournisseurDao {

    private static final String CSV_FILENAME = "fournisseurs.csv";
    private Path fichier;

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

    public List<Fournisseur> chargerFournisseurs() {
        Path fichierPath = getCsvFilePath();
        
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
                    throw new RuntimeException("Impossible de créer le fichier fournisseurs.csv", ex);
                }
            }
        }

        try (java.util.stream.Stream<String> lignes = Files.lines(fichierPath)) {
            return lignes
                    .filter(ligne -> !ligne.trim().isEmpty())
                    .map(ligne -> ligne.split(";"))
                    .map(data -> new Fournisseur(
                            Integer.parseInt(data[0]),
                            data[1],
                            data[2],
                            data[3]
                    ))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier CSV fournisseurs", e);
        }
    }

    public void sauvegarderFournisseurs(List<Fournisseur> fournisseurs) {
        Path fichierPath = getCsvFilePath();

        List<String> lignes = fournisseurs.stream()
                .map(f -> f.getId() + ";" +
                        f.getNom() + ";" +
                        f.getTelephone() + ";" +
                        f.getReference())
                .collect(Collectors.toList());

        try {
            Files.createDirectories(fichierPath.getParent());
            Files.write(fichierPath, lignes);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'écriture du fichier CSV fournisseurs", e);
        }
    }
}
