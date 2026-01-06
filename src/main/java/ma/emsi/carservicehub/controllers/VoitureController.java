package ma.emsi.carservicehub.controllers;

import javafx.fxml.FXML;

public class VoitureController {

    @FXML
    public void initialize() {
        // Appelé automatiquement au chargement de la vue
        System.out.println("Vue Voiture chargée");
    }

    @FXML
    private void actionVoiture() {
        System.out.println("Action Voiture déclenchée");
    }
}
