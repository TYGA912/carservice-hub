package ma.emsi.carservicehub.controllers;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import ma.emsi.carservicehub.models.*;
import ma.emsi.carservicehub.services.VehiculeService;
import ma.emsi.carservicehub.services.impl.VehiculeServiceImpl;
import ma.emsi.carservicehub.utils.SceneManager;
import ma.emsi.carservicehub.utils.ExportHelper;

import java.util.List;
import java.util.stream.Collectors;
import javafx.stage.Stage;

/**
 * Contrôleur pour la gestion des véhicules.
 * Implémente les opérations CRUD avec TableView et formulaire.
 */
public class VehiculeController {

    // === Composants FXML ===
    @FXML private TableView<Vehicule> tableVehicules;
    @FXML private TableColumn<Vehicule, Integer> colId;
    @FXML private TableColumn<Vehicule, String> colType;
    @FXML private TableColumn<Vehicule, String> colImmatriculation;
    @FXML private TableColumn<Vehicule, String> colMarque;
    @FXML private TableColumn<Vehicule, String> colModele;
    @FXML private TableColumn<Vehicule, Integer> colAnnee;
    @FXML private TableColumn<Vehicule, Integer> colKilometrage;
    @FXML private TableColumn<Vehicule, String> colEtat;
    @FXML private TableColumn<Vehicule, Void> colActions;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> comboTypeFiltre;
    @FXML private TextField fieldId;
    @FXML private ComboBox<String> comboType;
    @FXML private TextField fieldImmatriculation;
    @FXML private TextField fieldMarque;
    @FXML private TextField fieldModele;
    @FXML private TextField fieldAnnee;
    @FXML private TextField fieldKilometrage;
    @FXML private ComboBox<String> comboEtat;

    @FXML private Label formTitle;
    @FXML private Label statusLabel;
    @FXML private Label labelPage;

    @FXML private Button btnSave;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;

    // === Services et données ===
    private final VehiculeService vehiculeService = new VehiculeServiceImpl();
    private ObservableList<Vehicule> vehiculesList = FXCollections.observableArrayList();
    private Vehicule vehiculeSelectionne = null;

    // Pagination
    private int currentPage = 1;
    private final int pageSize = 10;

    /**
     * Initialisation du contrôleur
     */
    @FXML
    public void initialize() {
        System.out.println("VehiculeController initialisé");

        // Initialiser les ComboBox de filtre
        comboTypeFiltre.setItems(FXCollections.observableArrayList("Tous", "Voiture", "Moto", "Camion"));
        comboTypeFiltre.setValue("Tous");
        
        // Initialiser les ComboBox du formulaire
        comboType.setItems(FXCollections.observableArrayList("Voiture", "Moto", "Camion"));
        comboEtat.setItems(FXCollections.observableArrayList("Neuf", "Bon état", "Usé", "En réparation"));

        // Configuration des colonnes du tableau
        configurerColonnes();

        // Charger les données depuis le CSV
        chargerDonnees();

        // Initialiser la pagination
        labelPage.setText("Page " + currentPage);

        // Listener pour la sélection
        tableVehicules.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        afficherVehicule(newSelection);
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
        colId.setSortable(true);

        colType.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTypeVehicule()));
        colType.setSortable(true);

        colImmatriculation.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getImmatriculation()));
        colImmatriculation.setSortable(true);

        colMarque.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getMarque()));
        colMarque.setSortable(true);

        colModele.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getModele()));
        colModele.setSortable(true);

        colAnnee.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getAnnee()).asObject());
        colAnnee.setSortable(true);

        colKilometrage.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getKilometrage()).asObject());
        colKilometrage.setSortable(true);

        colEtat.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEtat()));
        colEtat.setSortable(true);

        // Colonne d'actions avec boutons
        colActions.setCellFactory(param -> new TableCell<>() {
            private final Button btnEdit = new Button("✏️");
            private final Button btnSuppr = new Button("🗑️");
            private final HBox buttons = new HBox(5, btnEdit, btnSuppr);

            {
                btnEdit.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 2 8; -fx-cursor: hand;");
                btnSuppr.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 2 8; -fx-cursor: hand;");

                btnEdit.setOnAction(event -> {
                    Vehicule vehicule = getTableView().getItems().get(getIndex());
                    preparerModification(vehicule);
                });

                btnSuppr.setOnAction(event -> {
                    Vehicule vehicule = getTableView().getItems().get(getIndex());
                    confirmerSuppression(vehicule);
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
     * Charge les données depuis le Service
     */
    private void chargerDonnees() {
        try {
            List<Vehicule> vehicules = vehiculeService.lister();
            vehiculesList.clear();
            vehiculesList.addAll(vehicules);
            tableVehicules.setItems(vehiculesList);
            afficherStatus("✅ " + vehicules.size() + " véhicule(s) chargé(s)", false);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors du chargement: " + e.getMessage(), true);
        }
    }

    /**
     * Affiche les détails d'un véhicule dans le formulaire
     */
    private void afficherVehicule(Vehicule vehicule) {
        vehiculeSelectionne = vehicule;
        fieldId.setText(String.valueOf(vehicule.getId()));
        comboType.setValue(vehicule.getTypeVehicule());
        fieldImmatriculation.setText(vehicule.getImmatriculation());
        fieldMarque.setText(vehicule.getMarque());
        fieldModele.setText(vehicule.getModele());
        fieldAnnee.setText(String.valueOf(vehicule.getAnnee()));
        fieldKilometrage.setText(String.valueOf(vehicule.getKilometrage()));
        comboEtat.setValue(vehicule.getEtat());

        formTitle.setText("Détails du Véhicule");
        btnSave.setVisible(false);
        btnUpdate.setVisible(true);
        btnDelete.setVisible(true);
    }

    /**
     * Prépare le formulaire pour modification
     */
    private void preparerModification(Vehicule vehicule) {
        afficherVehicule(vehicule);
        formTitle.setText("Modifier le Véhicule");
    }

    /**
     * Confirme et effectue la suppression
     */
    private void confirmerSuppression(Vehicule vehicule) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le véhicule");
        alert.setContentText("Voulez-vous vraiment supprimer " + vehicule.getMarque() + " " + vehicule.getModele() + " ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    vehiculeService.supprimer(vehicule.getId());
                    chargerDonnees(); // Recharger depuis le service
                    annulerFormulaire();
                    afficherStatus("✅ Véhicule supprimé avec succès", false);
                } catch (Exception e) {
                    afficherStatus("❌ Erreur lors de la suppression: " + e.getMessage(), true);
                }
            }
        });
    }

    // === Actions FXML ===

    @FXML
    private void retourAccueil() {
        SceneManager.getInstance().navigateTo("accueil");
    }

    @FXML
    private void rechercherVehicule() {
        String recherche = searchField.getText().toLowerCase().trim();
        String typeFiltre = comboTypeFiltre.getValue();

        List<Vehicule> resultats = vehiculesList.stream()
                .filter(v -> {
                    boolean matchType = typeFiltre == null || typeFiltre.equals("Tous") || v.getTypeVehicule().equals(typeFiltre);
                    boolean matchRecherche = recherche.isEmpty() ||
                            v.getMarque().toLowerCase().contains(recherche) ||
                            v.getModele().toLowerCase().contains(recherche) ||
                            v.getImmatriculation().toLowerCase().contains(recherche);
                    return matchType && matchRecherche;
                })
                .collect(Collectors.toList());

        tableVehicules.setItems(FXCollections.observableArrayList(resultats));
        afficherStatus("🔍 " + resultats.size() + " résultat(s) trouvé(s)", false);
    }

    @FXML
    private void effacerFiltre() {
        searchField.clear();
        comboTypeFiltre.setValue("Tous");
        tableVehicules.setItems(vehiculesList);
        afficherStatus("✅ Filtre effacé", false);
    }

    @FXML
    private void exporterCSV() {
        Stage stage = (Stage) tableVehicules.getScene().getWindow();
        String[] headers = {"ID", "Type", "Immatriculation", "Marque", "Modèle", "Année", "Kilométrage", "État"};
        boolean success = ExportHelper.exportToCSV(stage, tableVehicules,
                ExportHelper.generateFilename("vehicules"), headers,
                vehicule -> new String[]{
                        String.valueOf(vehicule.getId()),
                        vehicule.getTypeVehicule(),
                        vehicule.getImmatriculation(),
                        vehicule.getMarque(),
                        vehicule.getModele(),
                        String.valueOf(vehicule.getAnnee()),
                        String.valueOf(vehicule.getKilometrage()),
                        vehicule.getEtat()
                });
        if (success) {
            afficherStatus("✅ Données exportées avec succès", false);
        }
    }

    @FXML
    private void nouveauVehicule() {
        annulerFormulaire();
        formTitle.setText("Nouveau Véhicule");

        // Générer un nouvel ID
        int nouvelId = vehiculesList.stream()
                .mapToInt(Vehicule::getId)
                .max()
                .orElse(0) + 1;
        fieldId.setText(String.valueOf(nouvelId));

        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
    }

    @FXML
    private void enregistrerVehicule() {
        if (!validerFormulaire()) {
            return;
        }

        try {
            Vehicule nouveauVehicule = creerVehicule();
            if (nouveauVehicule != null) {
                vehiculeService.ajouter(nouveauVehicule);
                chargerDonnees(); // Recharger depuis le service
                annulerFormulaire();
                afficherStatus("✅ Véhicule ajouté avec succès", false);
            } else {
                afficherStatus("❌ Type de véhicule invalide", true);
            }
        } catch (NumberFormatException e) {
            afficherStatus("❌ Erreur de format numérique", true);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de l'ajout: " + e.getMessage(), true);
            System.err.println("Erreur lors de l'ajout du véhicule: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void modifierVehicule() {
        if (!validerFormulaire() || vehiculeSelectionne == null) {
            return;
        }

        try {
            vehiculeSelectionne.setImmatriculation(fieldImmatriculation.getText().trim());
            vehiculeSelectionne.setMarque(fieldMarque.getText().trim());
            vehiculeSelectionne.setModele(fieldModele.getText().trim());
            vehiculeSelectionne.setAnnee(Integer.parseInt(fieldAnnee.getText().trim()));
            vehiculeSelectionne.setKilometrage(Integer.parseInt(fieldKilometrage.getText().trim()));
            vehiculeSelectionne.setEtat(comboEtat.getValue());

            vehiculeService.modifier(vehiculeSelectionne);
            chargerDonnees(); // Recharger depuis le service
            afficherStatus("✅ Véhicule modifié avec succès", false);
        } catch (NumberFormatException e) {
            afficherStatus("❌ Erreur de format numérique (année ou kilométrage)", true);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de la modification: " + e.getMessage(), true);
            System.err.println("Erreur lors de la modification du véhicule: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void supprimerVehicule() {
        if (vehiculeSelectionne != null) {
            confirmerSuppression(vehiculeSelectionne);
        }
    }

    @FXML
    private void annulerFormulaire() {
        vehiculeSelectionne = null;
        fieldId.clear();
        comboType.setValue(null);
        fieldImmatriculation.clear();
        fieldMarque.clear();
        fieldModele.clear();
        fieldAnnee.clear();
        fieldKilometrage.clear();
        comboEtat.setValue(null);

        formTitle.setText("Détails du Véhicule");
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);

        tableVehicules.getSelectionModel().clearSelection();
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
        int maxPages = (int) Math.ceil((double) vehiculesList.size() / pageSize);
        if (currentPage < maxPages) {
            currentPage++;
            labelPage.setText("Page " + currentPage);
        }
    }

    // === Méthodes utilitaires ===

    private Vehicule creerVehicule() {
        int id = Integer.parseInt(fieldId.getText());
        String type = comboType.getValue();
        String immatriculation = fieldImmatriculation.getText().trim();
        String marque = fieldMarque.getText().trim();
        String modele = fieldModele.getText().trim();
        int annee = Integer.parseInt(fieldAnnee.getText().trim());
        int kilometrage = fieldKilometrage.getText().isEmpty() ? 0 : Integer.parseInt(fieldKilometrage.getText().trim());
        String etat = comboEtat.getValue() != null ? comboEtat.getValue() : "Bon état";

        return switch (type) {
            case "Voiture" -> new Voiture(id, immatriculation, marque, modele, annee, kilometrage, etat);
            case "Moto" -> new Moto(id, immatriculation, marque, modele, annee, kilometrage, etat);
            case "Camion" -> new Camion(id, immatriculation, marque, modele, annee, kilometrage, etat);
            default -> null;
        };
    }

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();

        if (comboType.getValue() == null) {
            erreurs.append("- Le type de véhicule est obligatoire\n");
        }
        if (fieldImmatriculation.getText().trim().isEmpty()) {
            erreurs.append("- L'immatriculation est obligatoire\n");
        }
        if (fieldMarque.getText().trim().isEmpty()) {
            erreurs.append("- La marque est obligatoire\n");
        }
        if (fieldModele.getText().trim().isEmpty()) {
            erreurs.append("- Le modèle est obligatoire\n");
        }
        if (fieldAnnee.getText().trim().isEmpty()) {
            erreurs.append("- L'année est obligatoire\n");
        } else {
            try {
                int annee = Integer.parseInt(fieldAnnee.getText().trim());
                int currentYear = java.time.Year.now().getValue();
                if (annee < 1900 || annee > currentYear + 1) {
                    erreurs.append("- L'année doit être entre 1900 et " + (currentYear + 1) + "\n");
                }
            } catch (NumberFormatException e) {
                erreurs.append("- L'année doit être un nombre valide\n");
            }
        }
        if (!fieldKilometrage.getText().trim().isEmpty()) {
            try {
                int kilometrage = Integer.parseInt(fieldKilometrage.getText().trim());
                if (kilometrage < 0) {
                    erreurs.append("- Le kilométrage doit être positif\n");
                }
            } catch (NumberFormatException e) {
                erreurs.append("- Le kilométrage doit être un nombre valide\n");
            }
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

    // La sauvegarde est gérée automatiquement par le service lors des opérations CRUD

    private void afficherStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #27ae60;");
    }
}
