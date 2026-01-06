package ma.emsi.carservicehub.dao;

import ma.emsi.carservicehub.models.Client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

public class ClientCsvDao {

    private final Path fichier = Paths.get("src/main/resources/clients.csv");

    // 🔹 LECTURE CSV
    public List<Client> chargerClients() {
        try (java.util.stream.Stream<String> lignes = Files.lines(fichier)) {
            return lignes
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

    // 🔹 ÉCRITURE CSV (MÉTHODE MANQUANTE)
    public void sauvegarderClients(List<Client> clients) {

        List<String> lignes = clients.stream()
                .map(c -> c.getId() + ";" +
                        c.getNom() + ";" +
                        c.getPrenom() + ";" +
                        c.getTelephone() + ";" +
                        c.getEmail())
                .collect(Collectors.toList()); // ⬅ OBLIGATOIRE

        try {
            Files.write(fichier, lignes); // ⬅ Files.write veut une List<String>
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l’écriture du fichier CSV", e);
        }
    }
}

