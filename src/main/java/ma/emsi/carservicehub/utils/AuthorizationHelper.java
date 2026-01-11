package ma.emsi.carservicehub.utils;

import ma.emsi.carservicehub.models.OrdreReparation;
import ma.emsi.carservicehub.models.RendezVous;
import ma.emsi.carservicehub.models.User;

/**
 * Classe utilitaire pour vérifier les autorisations des utilisateurs.
 */
public class AuthorizationHelper {

    private static SessionManager sessionManager = SessionManager.getInstance();

    /**
     * Vérifie si l'utilisateur actuel peut créer une ressource.
     */
    public static boolean canCreate(String resource) {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser == null) {
            return false;
        }
        if (currentUser.isAdmin()) {
            return true; // Admin peut tout créer
        }
        // Employés peuvent créer des ordres et rendez-vous
        return "ordre".equalsIgnoreCase(resource) || "rendezvous".equalsIgnoreCase(resource);
    }

    /**
     * Vérifie si l'utilisateur actuel peut mettre à jour une ressource.
     */
    public static boolean canUpdate(String resource, Object entity) {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser == null) {
            return false;
        }
        if (currentUser.isAdmin()) {
            return true; // Admin peut tout modifier
        }
        // Employés peuvent modifier uniquement les ordres et rendez-vous qui leur sont assignés
        if ("ordre".equalsIgnoreCase(resource) && entity instanceof OrdreReparation) {
            return isAssignedToCurrentUser((OrdreReparation) entity);
        }
        if ("rendezvous".equalsIgnoreCase(resource) && entity instanceof RendezVous) {
            return isCreatedByCurrentUser((RendezVous) entity);
        }
        return false;
    }

    /**
     * Vérifie si l'utilisateur actuel peut supprimer une ressource.
     */
    public static boolean canDelete(String resource) {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser == null) {
            return false;
        }
        // Seuls les admins peuvent supprimer
        return currentUser.isAdmin();
    }

    /**
     * Vérifie si l'utilisateur actuel peut voir une ressource.
     */
    public static boolean canView(String resource) {
        User currentUser = sessionManager.getCurrentUser();
        // Tous les utilisateurs connectés peuvent voir toutes les ressources
        return currentUser != null;
    }

    /**
     * Vérifie si un ordre de réparation est assigné à l'utilisateur actuel.
     */
    private static boolean isAssignedToCurrentUser(OrdreReparation ordre) {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser == null || ordre.getMecanicien() == null) {
            return false;
        }
        // Utiliser la méthode du modèle
        return ordre.isAssignedTo(currentUser);
    }

    /**
     * Vérifie si un rendez-vous a été créé par l'utilisateur actuel.
     */
    private static boolean isCreatedByCurrentUser(RendezVous rendezVous) {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser == null || rendezVous.getCreatedBy() == null) {
            return false;
        }
        return rendezVous.getCreatedBy().equalsIgnoreCase(currentUser.getUsername());
    }
}
