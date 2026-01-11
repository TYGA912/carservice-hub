package ma.emsi.carservicehub.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import ma.emsi.carservicehub.models.User;
import ma.emsi.carservicehub.services.AuthenticationService;
import ma.emsi.carservicehub.services.impl.AuthenticationServiceImpl;
import ma.emsi.carservicehub.utils.SceneManager;
import ma.emsi.carservicehub.utils.SessionManager;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private final AuthenticationService authService = new AuthenticationServiceImpl();

    @FXML
    public void initialize() {
        // Permettre la connexion avec la touche Entrée
        passwordField.setOnAction(e -> handleLogin());
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }

        // Authentification
        User user = authService.authenticate(username, password);
        if (user != null) {
            // Connexion réussie
            SessionManager.getInstance().setCurrentUser(user);
            SceneManager.getInstance().navigateTo("accueil");
        } else {
            // Échec de l'authentification
            showError("Nom d'utilisateur ou mot de passe incorrect");
            passwordField.clear();
        }
    }

    @FXML
    private void handleCancel() {
        System.exit(0);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
