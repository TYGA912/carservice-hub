package ma.emsi.carservicehub.services.impl;

import ma.emsi.carservicehub.models.Client;
import ma.emsi.carservicehub.exceptions.EntiteNonTrouveeException;
import ma.emsi.carservicehub.services.ClientService;

import java.util.ArrayList;
import java.util.List;

public class ClientServiceImpl implements ClientService {

    private List<Client> clients = new ArrayList<>();

    @Override
    public void ajouter(Client client) {
        clients.add(client);
    }

    @Override
    public void modifier(Client client) {
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).getId() == client.getId()) {
                clients.set(i, client);
                return;
            }
        }
        throw new EntiteNonTrouveeException(
                "Client avec id " + client.getId() + " introuvable"
        );
    }


    @Override
    public void supprimer(int id) {
        clients.removeIf(client -> client.getId() == id);
    }

    @Override
    public List<Client> lister() {
        return clients;
    }
}
