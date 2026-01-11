package ma.emsi.carservicehub.controllers;

import javafx.fxml.FXML;
import ma.emsi.carservicehub.utils.SceneManager;

/**
 * Contrôleur pour la gestion des ordres de réparation.
 * À compléter dans une prochaine version.
 */
public class OrdreReparationController {

    @FXML
    public void initialize() {
        System.out.println("OrdreReparationController initialisé");
    }

    @FXML
    private void retourAccueil() {
        SceneManager.getInstance().navigateTo("accueil");
    }
}
