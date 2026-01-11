package ma.emsi.carservicehub.utils;

import ma.emsi.carservicehub.dao.csv.ClientCsvDao;
import ma.emsi.carservicehub.models.Client;

import java.util.List;

public class TestClientCsvDao {

    public static void main(String[] args) {

        ClientCsvDao dao = new ClientCsvDao();

        // 1️⃣ Charger les clients depuis le CSV
        List<Client> clients = dao.chargerClients();

        System.out.println("Clients chargés depuis le CSV :");
        clients.forEach(c ->
                System.out.println(c.getId() + " - " + c.getNom())
        );

        // 2️⃣ Ajouter un nouveau client
        Client nouveauClient = new Client(
                3,
                "Bennani",
                "Amine",
                "0600000000",
                "amine.bennani@email.com"
        );

        clients.add(nouveauClient);

        // 3️⃣ Sauvegarder dans le CSV
        dao.sauvegarderClients(clients);

        System.out.println("Client ajouté et sauvegardé dans le CSV.");
    }
}
