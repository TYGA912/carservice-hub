package ma.emsi.carservicehub.dao;

import ma.emsi.carservicehub.models.User;

import java.util.List;

/**
 * Interface DAO pour la gestion des utilisateurs.
 */
public interface UserDao {
    /**
     * Charge tous les utilisateurs depuis le stockage.
     * @return Liste des utilisateurs
     */
    List<User> chargerUsers();

    /**
     * Sauvegarde la liste des utilisateurs dans le stockage.
     * @param users Liste des utilisateurs à sauvegarder
     */
    void sauvegarderUsers(List<User> users);
}
