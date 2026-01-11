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
        scenes.put("login", "/ma/emsi/carservicehub/views/login-view.fxml");
        scenes.put("accueil", "/ma/emsi/carservicehub/views/home-view.fxml");
        scenes.put("clients", "/ma/emsi/carservicehub/views/client-view.fxml");
        scenes.put("vehicules", "/ma/emsi/carservicehub/views/vehicule-view.fxml");
        scenes.put("ordres", "/ma/emsi/carservicehub/views/ordre-view.fxml");
        scenes.put("rendezvous", "/ma/emsi/carservicehub/views/rendezvous-view.fxml");
        scenes.put("factures", "/ma/emsi/carservicehub/views/facture-view.fxml");
        scenes.put("pieces", "/ma/emsi/carservicehub/views/piece-view.fxml");
        scenes.put("mecaniciens", "/ma/emsi/carservicehub/views/mecanicien-view.fxml");
        scenes.put("fournisseurs", "/ma/emsi/carservicehub/views/fournisseur-view.fxml");
        scenes.put("statistiques", "/ma/emsi/carservicehub/views/statistiques-view.fxml");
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
     * @param sceneName Le nom de la scène (login, accueil, clients, vehicules, ordres, etc.)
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
            
            // Ajuster la taille de la fenêtre selon la scène
            int width = sceneName.equals("login") ? 450 : 1200;
            int height = sceneName.equals("login") ? 650 : 800;
            
            Scene scene = new Scene(root, width, height);
            primaryStage.setScene(scene);
            primaryStage.setTitle("CarService Hub - " + capitalizeFirst(sceneName));
            primaryStage.setMinWidth(sceneName.equals("login") ? 450 : 1000);
            primaryStage.setMinHeight(sceneName.equals("login") ? 650 : 600);
            
            // Maintenir le mode maximisé sauf pour le login
            if (sceneName.equals("login")) {
                primaryStage.setMaximized(false);
                primaryStage.setWidth(550);
                primaryStage.setHeight(850);
            } else {
                primaryStage.setMaximized(true);
            }
            
            primaryStage.centerOnScreen();
            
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
            
            Scene scene = new Scene(root, 1200, 800);
            primaryStage.setScene(scene);
            primaryStage.setTitle("CarService Hub - " + capitalizeFirst(sceneName));
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(600);
            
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
