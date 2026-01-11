package ma.emsi.carservicehub.utils;

import ma.emsi.carservicehub.models.User;

/**
 * Gestionnaire de session pour suivre l'utilisateur actuellement connecté.
 * Utilise le pattern Singleton.
 */
public class SessionManager {

    private static SessionManager instance;
    private User currentUser;

    private SessionManager() {
        // Constructeur privé pour le pattern Singleton
    }

    /**
     * Obtenir l'instance unique du SessionManager (Singleton)
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    /**
     * Définir l'utilisateur actuellement connecté
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    /**
     * Obtenir l'utilisateur actuellement connecté
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Vérifier si l'utilisateur actuel est un administrateur
     */
    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    /**
     * Vérifier si l'utilisateur actuel est un employé
     */
    public boolean isEmployee() {
        return currentUser != null && currentUser.isEmployee();
    }

    /**
     * Vérifier si l'utilisateur a une permission spécifique
     */
    public boolean hasPermission(String action, String resource) {
        if (currentUser == null) {
            return false;
        }
        if (isAdmin()) {
            return true; // Admin a tous les droits
        }
        // Pour les employés, la logique de permission sera gérée dans AuthorizationHelper
        return false;
    }

    /**
     * Effacer la session (déconnexion)
     */
    public void clearSession() {
        this.currentUser = null;
    }

    /**
     * Vérifier si un utilisateur est actuellement connecté
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
