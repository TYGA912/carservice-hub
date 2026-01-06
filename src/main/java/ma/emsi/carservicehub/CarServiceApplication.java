package ma.emsi.carservicehub;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CarServiceApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                CarServiceApplication.class.getResource(
                        "/ma.emsi.carservicehub/voiture-view.fxml"
                )
        );

        Scene scene = new Scene(loader.load(), 600, 400);
        stage.setTitle("CarService Hub");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
