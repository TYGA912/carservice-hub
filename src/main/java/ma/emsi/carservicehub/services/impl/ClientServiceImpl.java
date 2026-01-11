package ma.emsi.carservicehub.services.impl;

import ma.emsi.carservicehub.dao.ClientDao;
import ma.emsi.carservicehub.dao.csv.ClientCsvDao;
import ma.emsi.carservicehub.models.Client;
import ma.emsi.carservicehub.exceptions.EntiteNonTrouveeException;
import ma.emsi.carservicehub.services.ClientService;

import java.util.ArrayList;
import java.util.List;

public class ClientServiceImpl implements ClientService {

    private final ClientDao clientDao = new ClientCsvDao();
    private List<Client> clients = new ArrayList<>();
    private boolean dataLoaded = false;

    /**
     * Charge les données depuis le DAO si pas déjà chargées
     */
    private void ensureDataLoaded() {
        if (!dataLoaded) {
            clients = new ArrayList<>(clientDao.chargerClients());
            dataLoaded = true;
        }
    }

    /**
     * Sauvegarde les données dans le DAO
     */
    private void saveData() {
        clientDao.sauvegarderClients(clients);
    }

    @Override
    public void ajouter(Client client) {
        ensureDataLoaded();
        clients.add(client);
        saveData();
    }

    @Override
    public void modifier(Client client) {
        ensureDataLoaded();
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).getId() == client.getId()) {
                clients.set(i, client);
                saveData();
                return;
            }
        }
        throw new EntiteNonTrouveeException(
                "Client avec id " + client.getId() + " introuvable"
        );
    }

    @Override
    public void supprimer(int id) {
        ensureDataLoaded();
        boolean removed = clients.removeIf(client -> client.getId() == id);
        if (removed) {
            saveData();
        } else {
            throw new EntiteNonTrouveeException("Client avec id " + id + " introuvable");
        }
    }

    @Override
    public List<Client> lister() {
        ensureDataLoaded();
        return new ArrayList<>(clients);
    }
}
