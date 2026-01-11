package ma.emsi.carservicehub.controllers;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import ma.emsi.carservicehub.dao.ClientCsvDao;
import ma.emsi.carservicehub.models.Client;
import ma.emsi.carservicehub.services.ClientService;
import ma.emsi.carservicehub.services.impl.ClientServiceImpl;
import ma.emsi.carservicehub.utils.SceneManager;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Contrôleur pour la gestion des clients.
 * Implémente les opérations CRUD avec TableView et formulaire.
 */
public class ClientController {

    // === Composants FXML ===
    @FXML private TableView<Client> tableClients;
    @FXML private TableColumn<Client, Integer> colId;
    @FXML private TableColumn<Client, String> colNom;
    @FXML private TableColumn<Client, String> colPrenom;
    @FXML private TableColumn<Client, String> colTelephone;
    @FXML private TableColumn<Client, String> colEmail;
    @FXML private TableColumn<Client, Void> colActions;

    @FXML private TextField searchField;
    @FXML private TextField fieldId;
    @FXML private TextField fieldNom;
    @FXML private TextField fieldPrenom;
    @FXML private TextField fieldTelephone;
    @FXML private TextField fieldEmail;

    @FXML private Label formTitle;
    @FXML private Label statusLabel;
    @FXML private Label labelPage;

    @FXML private Button btnSave;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;

    // === Services et données ===
    private final ClientCsvDao clientDao = new ClientCsvDao();
    private final ClientService clientService = new ClientServiceImpl();
    private ObservableList<Client> clientsList = FXCollections.observableArrayList();
    private Client clientSelectionne = null;

    // Pagination
    private int currentPage = 1;
    private final int pageSize = 10;

    /**
     * Initialisation du contrôleur
     */
    @FXML
    public void initialize() {
        System.out.println("ClientController initialisé");
        
        // Configuration des colonnes du tableau
        configurerColonnes();
        
        // Charger les données depuis le CSV
        chargerDonnees();
        
        // Ajouter un listener pour la sélection dans le tableau
        tableClients.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        afficherClient(newSelection);
                    }
                }
        );
    }

    /**
     * Configure les colonnes du TableView
     */
    private void configurerColonnes() {
        colId.setCellValueFactory(cellData -> 
                new SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        
        colNom.setCellValueFactory(cellData -> 
                new SimpleStringProperty(cellData.getValue().getNom()));
        
        colPrenom.setCellValueFactory(cellData -> 
                new SimpleStringProperty(cellData.getValue().getPrenom()));
        
        colTelephone.setCellValueFactory(cellData -> 
                new SimpleStringProperty(cellData.getValue().getTelephone()));
        
        colEmail.setCellValueFactory(cellData -> 
                new SimpleStringProperty(cellData.getValue().getEmail()));

        // Colonne d'actions avec boutons
        colActions.setCellFactory(param -> new TableCell<>() {
            private final Button btnVoir = new Button("👁️");
            private final Button btnEdit = new Button("✏️");
            private final Button btnSuppr = new Button("🗑️");
            private final HBox buttons = new HBox(5, btnVoir, btnEdit, btnSuppr);

            {
                btnVoir.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 2 8; -fx-cursor: hand;");
                btnEdit.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 2 8; -fx-cursor: hand;");
                btnSuppr.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 2 8; -fx-cursor: hand;");

                btnVoir.setOnAction(event -> {
                    Client client = getTableView().getItems().get(getIndex());
                    afficherClient(client);
                });

                btnEdit.setOnAction(event -> {
                    Client client = getTableView().getItems().get(getIndex());
                    preparerModification(client);
                });

                btnSuppr.setOnAction(event -> {
                    Client client = getTableView().getItems().get(getIndex());
                    confirmerSuppression(client);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });
    }

    /**
     * Charge les données depuis le DAO CSV
     */
    private void chargerDonnees() {
        try {
            List<Client> clients = clientDao.chargerClients();
            clientsList.clear();
            clientsList.addAll(clients);
            
            // Charger aussi dans le service
            clients.forEach(clientService::ajouter);
            
            tableClients.setItems(clientsList);
            afficherStatus("✅ " + clients.size() + " client(s) chargé(s)", false);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors du chargement: " + e.getMessage(), true);
        }
    }

    /**
     * Affiche les détails d'un client dans le formulaire
     */
    private void afficherClient(Client client) {
        clientSelectionne = client;
        fieldId.setText(String.valueOf(client.getId()));
        fieldNom.setText(client.getNom());
        fieldPrenom.setText(client.getPrenom());
        fieldTelephone.setText(client.getTelephone());
        fieldEmail.setText(client.getEmail());
        
        formTitle.setText("Détails du Client");
        btnSave.setVisible(false);
        btnUpdate.setVisible(true);
        btnDelete.setVisible(true);
    }

    /**
     * Prépare le formulaire pour modification
     */
    private void preparerModification(Client client) {
        afficherClient(client);
        formTitle.setText("Modifier le Client");
    }

    /**
     * Confirme et effectue la suppression
     */
    private void confirmerSuppression(Client client) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le client");
        alert.setContentText("Voulez-vous vraiment supprimer " + client.getNom() + " " + client.getPrenom() + " ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                clientsList.remove(client);
                sauvegarderDonnees();
                annulerFormulaire();
                afficherStatus("✅ Client supprimé avec succès", false);
            }
        });
    }

    // === Actions FXML ===

    @FXML
    private void retourAccueil() {
        SceneManager.getInstance().navigateTo("accueil");
    }

    @FXML
    private void rechercherClient() {
        String recherche = searchField.getText().toLowerCase().trim();
        
        if (recherche.isEmpty()) {
            tableClients.setItems(clientsList);
            return;
        }

        List<Client> resultats = clientsList.stream()
                .filter(c -> c.getNom().toLowerCase().contains(recherche) ||
                            c.getPrenom().toLowerCase().contains(recherche) ||
                            c.getTelephone().contains(recherche) ||
                            c.getEmail().toLowerCase().contains(recherche))
                .collect(Collectors.toList());

        tableClients.setItems(FXCollections.observableArrayList(resultats));
        afficherStatus("🔍 " + resultats.size() + " résultat(s) trouvé(s)", false);
    }

    @FXML
    private void nouveauClient() {
        annulerFormulaire();
        formTitle.setText("Nouveau Client");
        
        // Générer un nouvel ID
        int nouvelId = clientsList.stream()
                .mapToInt(Client::getId)
                .max()
                .orElse(0) + 1;
        fieldId.setText(String.valueOf(nouvelId));
        
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
    }

    @FXML
    private void enregistrerClient() {
        if (!validerFormulaire()) {
            return;
        }

        Client nouveauClient = new Client(
                Integer.parseInt(fieldId.getText()),
                fieldNom.getText().trim(),
                fieldPrenom.getText().trim(),
                fieldTelephone.getText().trim(),
                fieldEmail.getText().trim()
        );

        clientsList.add(nouveauClient);
        sauvegarderDonnees();
        annulerFormulaire();
        afficherStatus("✅ Client ajouté avec succès", false);
    }

    @FXML
    private void modifierClient() {
        if (!validerFormulaire() || clientSelectionne == null) {
            return;
        }

        clientSelectionne.setNom(fieldNom.getText().trim());
        clientSelectionne.setPrenom(fieldPrenom.getText().trim());
        clientSelectionne.setTelephone(fieldTelephone.getText().trim());
        clientSelectionne.setEmail(fieldEmail.getText().trim());

        tableClients.refresh();
        sauvegarderDonnees();
        afficherStatus("✅ Client modifié avec succès", false);
    }

    @FXML
    private void supprimerClient() {
        if (clientSelectionne != null) {
            confirmerSuppression(clientSelectionne);
        }
    }

    @FXML
    private void annulerFormulaire() {
        clientSelectionne = null;
        fieldId.clear();
        fieldNom.clear();
        fieldPrenom.clear();
        fieldTelephone.clear();
        fieldEmail.clear();
        
        formTitle.setText("Détails du Client");
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
        
        tableClients.getSelectionModel().clearSelection();
    }

    @FXML
    private void pagePrecedente() {
        if (currentPage > 1) {
            currentPage--;
            labelPage.setText("Page " + currentPage);
        }
    }

    @FXML
    private void pageSuivante() {
        int maxPages = (int) Math.ceil((double) clientsList.size() / pageSize);
        if (currentPage < maxPages) {
            currentPage++;
            labelPage.setText("Page " + currentPage);
        }
    }

    // === Méthodes utilitaires ===

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();

        if (fieldNom.getText().trim().isEmpty()) {
            erreurs.append("- Le nom est obligatoire\n");
        }
        if (fieldPrenom.getText().trim().isEmpty()) {
            erreurs.append("- Le prénom est obligatoire\n");
        }
        if (fieldTelephone.getText().trim().isEmpty()) {
            erreurs.append("- Le téléphone est obligatoire\n");
        }

        if (erreurs.length() > 0) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validation");
            alert.setHeaderText("Veuillez corriger les erreurs suivantes:");
            alert.setContentText(erreurs.toString());
            alert.showAndWait();
            return false;
        }

        return true;
    }

    private void sauvegarderDonnees() {
        try {
            clientDao.sauvegarderClients(clientsList);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de la sauvegarde: " + e.getMessage(), true);
        }
    }

    private void afficherStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #27ae60;");
    }
}
