package ma.emsi.carservicehub.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ma.emsi.carservicehub.CarServiceApplication;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestionnaire centralisé pour la navigation entre les scènes.
 * Permet de changer facilement d'écran dans l'application JavaFX.
 */
public class SceneManager {

    private static SceneManager instance;
    private Stage primaryStage;
    private final Map<String, String> scenes = new HashMap<>();

    private SceneManager() {
        // Enregistrement des vues disponibles
        scenes.put("accueil", "/ma/emsi/carservicehub/views/home-view.fxml");
        scenes.put("clients", "/ma/emsi/carservicehub/views/client-view.fxml");
        scenes.put("vehicules", "/ma/emsi/carservicehub/views/vehicule-view.fxml");
        scenes.put("ordres", "/ma/emsi/carservicehub/views/ordre-view.fxml");
    }

    /**
     * Obtenir l'instance unique du SceneManager (Singleton)
     */
    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    /**
     * Définir le stage principal de l'application
     */
    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    /**
     * Obtenir le stage principal
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Naviguer vers une scène par son nom
     * @param sceneName Le nom de la scène (accueil, clients, vehicules, ordres)
     */
    public void navigateTo(String sceneName) {
        String fxmlPath = scenes.get(sceneName.toLowerCase());
        if (fxmlPath == null) {
            System.err.println("Scène inconnue : " + sceneName);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    CarServiceApplication.class.getResource(fxmlPath)
            );
            Parent root = loader.load();
            
            Scene scene = new Scene(root, 900, 600);
            primaryStage.setScene(scene);
            primaryStage.setTitle("CarService Hub - " + capitalizeFirst(sceneName));
            
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de la scène : " + sceneName);
            e.printStackTrace();
        }
    }

    /**
     * Naviguer vers une scène et retourner le contrôleur
     * @param sceneName Le nom de la scène
     * @return Le contrôleur associé à la vue
     */
    public <T> T navigateToAndGetController(String sceneName) {
        String fxmlPath = scenes.get(sceneName.toLowerCase());
        if (fxmlPath == null) {
            System.err.println("Scène inconnue : " + sceneName);
            return null;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    CarServiceApplication.class.getResource(fxmlPath)
            );
            Parent root = loader.load();
            
            Scene scene = new Scene(root, 900, 600);
            primaryStage.setScene(scene);
            primaryStage.setTitle("CarService Hub - " + capitalizeFirst(sceneName));
            
            return loader.getController();
            
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de la scène : " + sceneName);
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Ajouter une nouvelle scène au gestionnaire
     */
    public void registerScene(String name, String fxmlPath) {
        scenes.put(name.toLowerCase(), fxmlPath);
    }

    /**
     * Mettre la première lettre en majuscule
     */
    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }
}
