package ma.emsi.carservicehub.dao.csv;

import ma.emsi.carservicehub.dao.OrdreReparationDao;
import ma.emsi.carservicehub.models.*;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DAO pour la gestion des ordres de réparation avec fichier CSV.
 * Format CSV: id;description;etat;clientId;vehiculeId;mecanicienId;heuresTravail;coutMainOeuvre;coutTotal;pieceIds
 * pieceIds est une liste d'IDs séparés par des virgules (ex: "1,2,3")
 */
public class OrdreReparationCsvDao implements OrdreReparationDao {

    private static final String CSV_FILENAME = "ordres.csv";
    private Path fichier;
    
    private final ClientCsvDao clientDao = new ClientCsvDao();
    private final VehiculeCsvDao vehiculeDao = new VehiculeCsvDao();
    private final PieceCsvDao pieceDao = new PieceCsvDao();
    private final MecanicienCsvDao mecanicienDao = new MecanicienCsvDao();

    /**
     * Obtient le chemin du fichier CSV.
     */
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

    /**
     * Charge tous les ordres depuis le fichier CSV
     */
    public List<OrdreReparation> chargerOrdres() {
        Path fichierPath = getCsvFilePath();
        
        // Charger les données de référence
        List<Client> clients = clientDao.chargerClients();
        List<Vehicule> vehicules = vehiculeDao.chargerVehicules();
        List<Piece> pieces = pieceDao.chargerPieces();
        List<Mecanicien> mecaniciens = mecanicienDao.chargerMecaniciens();
        
        // Si le fichier n'existe pas, essayer de copier depuis les ressources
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
                    throw new RuntimeException("Impossible de créer le fichier ordres.csv", ex);
                }
            }
        }

        try (java.util.stream.Stream<String> lignes = Files.lines(fichierPath)) {
            return lignes
                    .filter(ligne -> !ligne.trim().isEmpty())
                    .map(ligne -> parseOrdre(ligne, clients, vehicules, pieces, mecaniciens))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier CSV ordres", e);
        }
    }

    /**
     * Parse une ligne CSV en objet OrdreReparation
     */
    private OrdreReparation parseOrdre(String ligne, List<Client> clients, 
                                       List<Vehicule> vehicules, List<Piece> pieces, List<Mecanicien> mecaniciens) {
        String[] data = ligne.split(";");
        int id = Integer.parseInt(data[0]);
        String description = data[1];
        String etat = data[2];
        int clientId = Integer.parseInt(data[3]);
        int vehiculeId = Integer.parseInt(data[4]);
        int mecanicienId = Integer.parseInt(data[5]);
        double heuresTravail = Double.parseDouble(data[6]);
        double coutMainOeuvre = Double.parseDouble(data[7]);
        // coutTotal est recalculé automatiquement, pas besoin de le stocker
        String pieceIdsStr = data.length > 9 ? data[9] : "";

        // Trouver les objets associés
        Client client = clients.stream()
                .filter(c -> c.getId() == clientId)
                .findFirst()
                .orElse(null);
        
        Vehicule vehicule = vehicules.stream()
                .filter(v -> v.getId() == vehiculeId)
                .findFirst()
                .orElse(null);
        
        Mecanicien mecanicien = mecaniciens.stream()
                .filter(m -> m.getId() == mecanicienId)
                .findFirst()
                .orElse(null);

        // Créer l'ordre
        OrdreReparation ordre = new OrdreReparation(id, description, etat, client, vehicule, mecanicien);
        
        // Définir les heures de travail (cela calcule automatiquement coutMainOeuvre)
        if (mecanicien != null) {
            ordre.setHeuresTravail(heuresTravail);
        } else {
            ordre.setCoutMainOeuvre(coutMainOeuvre);
        }

        // Ajouter les pièces
        if (!pieceIdsStr.isEmpty()) {
            List<Integer> pieceIds = Arrays.stream(pieceIdsStr.split(","))
                    .map(String::trim)
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
            
            for (Integer pieceId : pieceIds) {
                Piece piece = pieces.stream()
                        .filter(p -> p.getId() == pieceId)
                        .findFirst()
                        .orElse(null);
                if (piece != null) {
                    ordre.ajouterPiece(piece);
                }
            }
        }

        return ordre;
    }

    /**
     * Sauvegarde la liste des ordres dans le fichier CSV
     */
    public void sauvegarderOrdres(List<OrdreReparation> ordres) {
        Path fichierPath = getCsvFilePath();

        List<String> lignes = ordres.stream()
                .map(o -> {
                    String pieceIds = o.getPieces().stream()
                            .map(p -> String.valueOf(p.getId()))
                            .collect(Collectors.joining(","));
                    
                    double heuresTravail = 0.0;
                    if (o.getMecanicien() != null && o.getMecanicien().getTarifHoraire() > 0) {
                        heuresTravail = o.getCoutMainOeuvre() / o.getMecanicien().getTarifHoraire();
                    }
                    
                    return o.getId() + ";" +
                            o.getDescription() + ";" +
                            o.getEtat() + ";" +
                            (o.getClient() != null ? o.getClient().getId() : "0") + ";" +
                            (o.getVehicule() != null ? o.getVehicule().getId() : "0") + ";" +
                            (o.getMecanicien() != null ? o.getMecanicien().getId() : "0") + ";" +
                            heuresTravail + ";" +
                            o.getCoutMainOeuvre() + ";" +
                            o.getCoutTotal() + ";" +
                            pieceIds;
                })
                .collect(Collectors.toList());

        try {
            Files.createDirectories(fichierPath.getParent());
            Files.write(fichierPath, lignes);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'écriture du fichier CSV ordres", e);
        }
    }
}
