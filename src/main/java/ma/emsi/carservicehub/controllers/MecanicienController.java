package ma.emsi.carservicehub.controllers;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import ma.emsi.carservicehub.models.Mecanicien;
import ma.emsi.carservicehub.services.MecanicienService;
import ma.emsi.carservicehub.services.impl.MecanicienServiceImpl;
import ma.emsi.carservicehub.utils.SceneManager;

import java.util.List;
import java.util.stream.Collectors;

public class MecanicienController {

    @FXML private TableView<Mecanicien> tableMecaniciens;
    @FXML private TableColumn<Mecanicien, Integer> colId;
    @FXML private TableColumn<Mecanicien, String> colNom;
    @FXML private TableColumn<Mecanicien, String> colPrenom;
    @FXML private TableColumn<Mecanicien, String> colSpecialite;
    @FXML private TableColumn<Mecanicien, Double> colTarif;
    @FXML private TableColumn<Mecanicien, Void> colActions;

    @FXML private TextField searchField;
    @FXML private TextField fieldId;
    @FXML private TextField fieldNom;
    @FXML private TextField fieldPrenom;
    @FXML private TextField fieldSpecialite;
    @FXML private TextField fieldTarif;

    @FXML private Label formTitle;
    @FXML private Label statusLabel;

    @FXML private Button btnSave;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;

    private final MecanicienService mecanicienService = new MecanicienServiceImpl();
    private ObservableList<Mecanicien> mecaniciensList = FXCollections.observableArrayList();
    private Mecanicien mecanicienSelectionne = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        chargerDonnees();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        colId.setSortable(true);
        
        colNom.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getNom()));
        colNom.setSortable(true);
        
        colPrenom.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getPrenom()));
        colPrenom.setSortable(true);
        
        colSpecialite.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getSpecialite()));
        colSpecialite.setSortable(true);
        
        colTarif.setCellValueFactory(cellData ->
                new SimpleDoubleProperty(cellData.getValue().getTarifHoraire()).asObject());
        colTarif.setSortable(true);
        // Formater le tarif avec "DH/h"
        colTarif.setCellFactory(column -> new TableCell<Mecanicien, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f DH/h", item));
                }
            }
        });

        colActions.setCellFactory(param -> new TableCell<>() {
            private final Button btnEdit = new Button("✏️");
            private final Button btnSuppr = new Button("🗑️");
            private final HBox buttons = new HBox(5, btnEdit, btnSuppr);

            {
                btnEdit.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 2 8;");
                btnSuppr.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 2 8;");
                btnEdit.setOnAction(e -> preparerModification(getTableView().getItems().get(getIndex())));
                btnSuppr.setOnAction(e -> confirmerSuppression(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });
    }

    private void chargerDonnees() {
        try {
            List<Mecanicien> mecaniciens = mecanicienService.lister();
            mecaniciensList.clear();
            mecaniciensList.addAll(mecaniciens);
            tableMecaniciens.setItems(mecaniciensList);
            afficherStatus("✅ " + mecaniciens.size() + " mécanicien(s) chargé(s)", false);
        } catch (Exception e) {
            afficherStatus("❌ Erreur: " + e.getMessage(), true);
        }
    }

    @FXML
    private void retourAccueil() {
        SceneManager.getInstance().navigateTo("accueil");
    }

    @FXML
    private void nouveauMecanicien() {
        annulerFormulaire();
        formTitle.setText("Nouveau Mécanicien");
        int nouvelId = mecaniciensList.stream().mapToInt(Mecanicien::getId).max().orElse(0) + 1;
        fieldId.setText(String.valueOf(nouvelId));
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
    }

    @FXML
    private void enregistrerMecanicien() {
        if (!validerFormulaire()) return;
        try {
            Mecanicien nouveau = creerMecanicien();
            if (nouveau != null) {
                mecanicienService.ajouter(nouveau);
                chargerDonnees();
                annulerFormulaire();
                afficherStatus("✅ Mécanicien ajouté", false);
            }
        } catch (NumberFormatException e) {
            afficherStatus("❌ Erreur de format numérique", true);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de l'ajout: " + e.getMessage(), true);
            System.err.println("Erreur lors de l'ajout du mécanicien: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void modifierMecanicien() {
        if (!validerFormulaire() || mecanicienSelectionne == null) return;
        try {
            mecanicienSelectionne.setNom(fieldNom.getText().trim());
            mecanicienSelectionne.setPrenom(fieldPrenom.getText().trim());
            mecanicienSelectionne.setSpecialite(fieldSpecialite.getText().trim());
            mecanicienSelectionne.setTarifHoraire(Double.parseDouble(fieldTarif.getText()));
            mecanicienService.modifier(mecanicienSelectionne);
            chargerDonnees();
            afficherStatus("✅ Mécanicien modifié", false);
        } catch (NumberFormatException e) {
            afficherStatus("❌ Erreur de format numérique", true);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de la modification: " + e.getMessage(), true);
            System.err.println("Erreur lors de la modification du mécanicien: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void supprimerMecanicien() {
        if (mecanicienSelectionne != null) {
            confirmerSuppression(mecanicienSelectionne);
        }
    }

    @FXML
    private void annulerFormulaire() {
        mecanicienSelectionne = null;
        fieldId.clear();
        fieldNom.clear();
        fieldPrenom.clear();
        fieldSpecialite.clear();
        fieldTarif.clear();
        formTitle.setText("Détails du Mécanicien");
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
        tableMecaniciens.getSelectionModel().clearSelection();
    }

    @FXML
    private void rechercherMecanicien() {
        String recherche = searchField.getText().toLowerCase().trim();
        List<Mecanicien> resultats = mecaniciensList.stream()
                .filter(m -> m.getNom().toLowerCase().contains(recherche) ||
                        m.getPrenom().toLowerCase().contains(recherche) ||
                        m.getSpecialite().toLowerCase().contains(recherche))
                .collect(Collectors.toList());
        tableMecaniciens.setItems(FXCollections.observableArrayList(resultats));
        afficherStatus("🔍 " + resultats.size() + " résultat(s) trouvé(s)", false);
    }

    @FXML
    private void effacerFiltre() {
        searchField.clear();
        tableMecaniciens.setItems(mecaniciensList);
        afficherStatus("✅ Filtre effacé", false);
    }

    private void preparerModification(Mecanicien mecanicien) {
        mecanicienSelectionne = mecanicien;
        fieldId.setText(String.valueOf(mecanicien.getId()));
        fieldNom.setText(mecanicien.getNom());
        fieldPrenom.setText(mecanicien.getPrenom());
        fieldSpecialite.setText(mecanicien.getSpecialite());
        fieldTarif.setText(String.valueOf(mecanicien.getTarifHoraire()));
        formTitle.setText("Modifier le Mécanicien");
        btnSave.setVisible(false);
        btnUpdate.setVisible(true);
        btnDelete.setVisible(true);
    }

    private void confirmerSuppression(Mecanicien mecanicien) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le mécanicien");
        alert.setContentText("Voulez-vous vraiment supprimer " + mecanicien.getNom() + " " + mecanicien.getPrenom() + " ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    mecanicienService.supprimer(mecanicien.getId());
                    chargerDonnees();
                    annulerFormulaire();
                    afficherStatus("✅ Mécanicien supprimé", false);
                } catch (Exception e) {
                    afficherStatus("❌ Erreur: " + e.getMessage(), true);
                }
            }
        });
    }

    private Mecanicien creerMecanicien() {
        int id = Integer.parseInt(fieldId.getText());
        String nom = fieldNom.getText().trim();
        String prenom = fieldPrenom.getText().trim();
        String specialite = fieldSpecialite.getText().trim();
        double tarif = Double.parseDouble(fieldTarif.getText());
        return new Mecanicien(id, nom, prenom, specialite, tarif);
    }

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();
        
        if (fieldNom.getText().trim().isEmpty()) {
            erreurs.append("- Le nom est obligatoire\n");
        }
        if (fieldPrenom.getText().trim().isEmpty()) {
            erreurs.append("- Le prénom est obligatoire\n");
        }
        if (fieldSpecialite.getText().trim().isEmpty()) {
            erreurs.append("- La spécialité est obligatoire\n");
        }
        if (fieldTarif.getText().trim().isEmpty()) {
            erreurs.append("- Le tarif est obligatoire\n");
        } else {
            try {
                double tarif = Double.parseDouble(fieldTarif.getText());
                if (tarif < 0) {
                    erreurs.append("- Le tarif doit être positif\n");
                }
            } catch (NumberFormatException e) {
                erreurs.append("- Le tarif doit être un nombre valide\n");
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

    private void afficherStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setStyle(isError ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #27ae60;");
    }
}
