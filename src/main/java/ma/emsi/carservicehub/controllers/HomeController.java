package ma.emsi.carservicehub.controllers;

import javafx.fxml.FXML;
import ma.emsi.carservicehub.utils.SceneManager;

/**
 * Contrôleur de la page d'accueil.
 * Gère la navigation vers les différentes sections de l'application.
 */
public class HomeController {

    @FXML
    public void initialize() {
        System.out.println("Page d'accueil chargée");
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
        // TODO: Implémenter la navigation vers la gestion des pièces
        System.out.println("Navigation vers Pièces - À implémenter");
    }

    @FXML
    private void ouvrirMecaniciens() {
        // TODO: Implémenter la navigation vers la gestion des mécaniciens
        System.out.println("Navigation vers Mécaniciens - À implémenter");
    }

    @FXML
    private void ouvrirFournisseurs() {
        // TODO: Implémenter la navigation vers la gestion des fournisseurs
        System.out.println("Navigation vers Fournisseurs - À implémenter");
    }
}
