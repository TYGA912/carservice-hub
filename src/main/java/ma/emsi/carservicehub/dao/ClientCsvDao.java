package ma.emsi.carservicehub.dao;

import ma.emsi.carservicehub.models.Client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ClientCsvDao {

    private final Path fichier = Paths.get("src/main/resources/ma/emsi/carservicehub/clients.csv");

    // LECTURE CSV
    public List<Client> chargerClients() {
        // Creer le fichier s'il n'existe pas
        if (!Files.exists(fichier)) {
            try {
                Files.createDirectories(fichier.getParent());
                Files.createFile(fichier);
                return new ArrayList<>();
            } catch (IOException e) {
                throw new RuntimeException("Impossible de creer le fichier clients.csv", e);
            }
        }

        try (java.util.stream.Stream<String> lignes = Files.lines(fichier)) {
            return lignes
                    .filter(ligne -> !ligne.trim().isEmpty())
                    .map(ligne -> ligne.split(";"))
                    .map(data -> new Client(
                            Integer.parseInt(data[0]),
                            data[1],
                            data[2],
                            data[3],
                            data[4]
                    ))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier CSV", e);
        }
    }

    // ECRITURE CSV
    public void sauvegarderClients(List<Client> clients) {

        List<String> lignes = clients.stream()
                .map(c -> c.getId() + ";" +
                        c.getNom() + ";" +
                        c.getPrenom() + ";" +
                        c.getTelephone() + ";" +
                        c.getEmail())
                .collect(Collectors.toList());

        try {
            Files.createDirectories(fichier.getParent());
            Files.write(fichier, lignes);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'ecriture du fichier CSV", e);
        }
    }
}
