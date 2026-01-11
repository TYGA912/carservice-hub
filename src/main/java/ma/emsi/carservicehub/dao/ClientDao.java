package ma.emsi.carservicehub.dao;

import ma.emsi.carservicehub.models.Client;

import java.util.List;

/**
 * Interface DAO pour la gestion des clients.
 */
public interface ClientDao {
    /**
     * Charge tous les clients depuis le stockage.
     * @return Liste des clients
     */
    List<Client> chargerClients();

    /**
     * Sauvegarde la liste des clients dans le stockage.
     * @param clients Liste des clients à sauvegarder
     */
    void sauvegarderClients(List<Client> clients);
}
