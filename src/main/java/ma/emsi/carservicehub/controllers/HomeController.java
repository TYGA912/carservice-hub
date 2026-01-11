package ma.emsi.carservicehub.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import ma.emsi.carservicehub.models.User;
import ma.emsi.carservicehub.utils.SceneManager;
import ma.emsi.carservicehub.utils.SessionManager;
import ma.emsi.carservicehub.services.AuthenticationService;
import ma.emsi.carservicehub.services.impl.AuthenticationServiceImpl;

/**
 * Contrôleur de la page d'accueil.
 * Gère la navigation vers les différentes sections de l'application.
 */
public class HomeController {

    @FXML
    private Label userInfoLabel;

    @FXML
    private Label userRoleLabel;

    private final AuthenticationService authService = new AuthenticationServiceImpl();

    @FXML
    public void initialize() {
        // Afficher les informations de l'utilisateur connecté
        User currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser != null) {
            userInfoLabel.setText(currentUser.getNom() + " " + currentUser.getPrenom());
            userRoleLabel.setText(currentUser.isAdmin() ? "Administrateur" : "Employé");
        }
    }

    @FXML
    private void ouvrirClients() {
        SceneManager.getInstance().navigateTo("clients");
    }

    @FXML
    private void ouvrirVehicules() {
        SceneManager.getInstance().navigateTo("vehicules");
    }

    @FXML
    private void ouvrirOrdres() {
        SceneManager.getInstance().navigateTo("ordres");
    }

    @FXML
    private void ouvrirPieces() {
        SceneManager.getInstance().navigateTo("pieces");
    }

    @FXML
    private void ouvrirMecaniciens() {
        SceneManager.getInstance().navigateTo("mecaniciens");
    }

    @FXML
    private void ouvrirFournisseurs() {
        SceneManager.getInstance().navigateTo("fournisseurs");
    }

    @FXML
    private void ouvrirRendezVous() {
        SceneManager.getInstance().navigateTo("rendezvous");
    }

    @FXML
    private void ouvrirFactures() {
        SceneManager.getInstance().navigateTo("factures");
    }

    @FXML
    private void ouvrirStatistiques() {
        SceneManager.getInstance().navigateTo("statistiques");
    }

    @FXML
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Déconnexion");
        alert.setHeaderText("Confirmer la déconnexion");
        alert.setContentText("Voulez-vous vraiment vous déconnecter ?");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                authService.logout();
                SceneManager.getInstance().navigateTo("login");
            }
        });
    }
}
