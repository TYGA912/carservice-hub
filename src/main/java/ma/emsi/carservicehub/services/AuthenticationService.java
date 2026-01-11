package ma.emsi.carservicehub.services;

import ma.emsi.carservicehub.models.User;

/**
 * Interface pour le service d'authentification.
 */
public interface AuthenticationService {
    /**
     * Authentifie un utilisateur avec un nom d'utilisateur et un mot de passe.
     * @param username Nom d'utilisateur
     * @param password Mot de passe
     * @return User si authentification réussie, null sinon
     */
    User authenticate(String username, String password);

    /**
     * Déconnecte l'utilisateur actuel.
     */
    void logout();

    /**
     * Retourne l'utilisateur actuellement connecté.
     * @return User actuel ou null si aucun utilisateur connecté
     */
    User getCurrentUser();
}
