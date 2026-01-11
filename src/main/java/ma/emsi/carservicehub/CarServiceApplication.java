package ma.emsi.carservicehub;

import javafx.application.Application;
import javafx.stage.Stage;
import ma.emsi.carservicehub.utils.SceneManager;

public class CarServiceApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Initialiser le SceneManager avec le stage principal
        SceneManager.getInstance().setPrimaryStage(stage);
        
        // Configuration de la fenêtre principale
        stage.setResizable(true);
        // Note: Le mode maximisé sera géré dans SceneManager selon la scène
        
        // Naviguer vers la page de connexion
        SceneManager.getInstance().navigateTo("login");
        
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
