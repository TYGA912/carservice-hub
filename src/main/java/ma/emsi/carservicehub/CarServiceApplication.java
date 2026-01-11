package ma.emsi.carservicehub;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ma.emsi.carservicehub.utils.SceneManager;

public class CarServiceApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Initialiser le SceneManager avec le stage principal
        SceneManager.getInstance().setPrimaryStage(stage);
        
        // Naviguer vers la page d'accueil
        SceneManager.getInstance().navigateTo("accueil");
        
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
