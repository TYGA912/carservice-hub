package ma.emsi.carservicehub.dao.csv;

import ma.emsi.carservicehub.dao.PieceDao;
import ma.emsi.carservicehub.models.Piece;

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
 * DAO pour la gestion des pièces avec fichier CSV.
 * Format CSV: id;nom;prixUnitaire;quantiteStock
 */
public class PieceCsvDao implements PieceDao {

    private static final String CSV_FILENAME = "pieces.csv";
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
     * Charge toutes les pièces depuis le fichier CSV
     */
    public List<Piece> chargerPieces() {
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
                    throw new RuntimeException("Impossible de créer le fichier pieces.csv", ex);
                }
            }
        }

        try (java.util.stream.Stream<String> lignes = Files.lines(fichierPath)) {
            return lignes
                    .filter(ligne -> !ligne.trim().isEmpty())
                    .map(ligne -> ligne.split(";"))
                    .map(data -> new Piece(
                            Integer.parseInt(data[0]),
                            data[1],
                            Double.parseDouble(data[2]),
                            Integer.parseInt(data[3])
                    ))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier CSV pieces", e);
        }
    }

    /**
     * Sauvegarde la liste des pièces dans le fichier CSV
     */
    public void sauvegarderPieces(List<Piece> pieces) {
        Path fichierPath = getCsvFilePath();

        List<String> lignes = pieces.stream()
                .map(p -> p.getId() + ";" +
                        p.getNom() + ";" +
                        p.getPrixUnitaire() + ";" +
                        p.getQuantiteStock())
                .collect(Collectors.toList());

        try {
            Files.createDirectories(fichierPath.getParent());
            Files.write(fichierPath, lignes);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'écriture du fichier CSV pieces", e);
        }
    }
}
