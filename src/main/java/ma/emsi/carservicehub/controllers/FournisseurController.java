package ma.emsi.carservicehub.controllers;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import ma.emsi.carservicehub.models.Fournisseur;
import ma.emsi.carservicehub.services.FournisseurService;
import ma.emsi.carservicehub.services.impl.FournisseurServiceImpl;
import ma.emsi.carservicehub.utils.SceneManager;

import java.util.List;
import java.util.stream.Collectors;

public class FournisseurController {

    @FXML private TableView<Fournisseur> tableFournisseurs;
    @FXML private TableColumn<Fournisseur, Integer> colId;
    @FXML private TableColumn<Fournisseur, String> colNom;
    @FXML private TableColumn<Fournisseur, String> colTelephone;
    @FXML private TableColumn<Fournisseur, String> colReference;
    @FXML private TableColumn<Fournisseur, Void> colActions;

    @FXML private TextField searchField;
    @FXML private TextField fieldId;
    @FXML private TextField fieldNom;
    @FXML private TextField fieldTelephone;
    @FXML private TextField fieldReference;

    @FXML private Label formTitle;
    @FXML private Label statusLabel;

    @FXML private Button btnSave;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;

    private final FournisseurService fournisseurService = new FournisseurServiceImpl();
    private ObservableList<Fournisseur> fournisseursList = FXCollections.observableArrayList();
    private Fournisseur fournisseurSelectionne = null;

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
        
        colTelephone.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTelephone()));
        colTelephone.setSortable(true);
        
        colReference.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getReference()));
        colReference.setSortable(true);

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
            List<Fournisseur> fournisseurs = fournisseurService.lister();
            fournisseursList.clear();
            fournisseursList.addAll(fournisseurs);
            tableFournisseurs.setItems(fournisseursList);
            afficherStatus("✅ " + fournisseurs.size() + " fournisseur(s) chargé(s)", false);
        } catch (Exception e) {
            afficherStatus("❌ Erreur: " + e.getMessage(), true);
        }
    }

    @FXML
    private void retourAccueil() {
        SceneManager.getInstance().navigateTo("accueil");
    }

    @FXML
    private void nouveauFournisseur() {
        annulerFormulaire();
        formTitle.setText("Nouveau Fournisseur");
        int nouvelId = fournisseursList.stream().mapToInt(Fournisseur::getId).max().orElse(0) + 1;
        fieldId.setText(String.valueOf(nouvelId));
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
    }

    @FXML
    private void enregistrerFournisseur() {
        if (!validerFormulaire()) return;
        try {
            Fournisseur nouveau = creerFournisseur();
            if (nouveau != null) {
                fournisseurService.ajouter(nouveau);
                chargerDonnees();
                annulerFormulaire();
                afficherStatus("✅ Fournisseur ajouté", false);
            }
        } catch (NumberFormatException e) {
            afficherStatus("❌ Erreur de format numérique", true);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de l'ajout: " + e.getMessage(), true);
            System.err.println("Erreur lors de l'ajout du fournisseur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void modifierFournisseur() {
        if (!validerFormulaire() || fournisseurSelectionne == null) return;
        try {
            fournisseurSelectionne.setNom(fieldNom.getText().trim());
            fournisseurSelectionne.setTelephone(fieldTelephone.getText().trim());
            fournisseurSelectionne.setReference(fieldReference.getText().trim());
            fournisseurService.modifier(fournisseurSelectionne);
            chargerDonnees();
            afficherStatus("✅ Fournisseur modifié", false);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de la modification: " + e.getMessage(), true);
            System.err.println("Erreur lors de la modification du fournisseur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void supprimerFournisseur() {
        if (fournisseurSelectionne != null) {
            confirmerSuppression(fournisseurSelectionne);
        }
    }

    @FXML
    private void annulerFormulaire() {
        fournisseurSelectionne = null;
        fieldId.clear();
        fieldNom.clear();
        fieldTelephone.clear();
        fieldReference.clear();
        formTitle.setText("Détails du Fournisseur");
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
        tableFournisseurs.getSelectionModel().clearSelection();
    }

    @FXML
    private void rechercherFournisseur() {
        String recherche = searchField.getText().toLowerCase().trim();
        List<Fournisseur> resultats = fournisseursList.stream()
                .filter(f -> f.getNom().toLowerCase().contains(recherche) ||
                        f.getReference().toLowerCase().contains(recherche))
                .collect(Collectors.toList());
        tableFournisseurs.setItems(FXCollections.observableArrayList(resultats));
        afficherStatus("🔍 " + resultats.size() + " résultat(s) trouvé(s)", false);
    }

    @FXML
    private void effacerFiltre() {
        searchField.clear();
        tableFournisseurs.setItems(fournisseursList);
        afficherStatus("✅ Filtre effacé", false);
    }

    private void preparerModification(Fournisseur fournisseur) {
        fournisseurSelectionne = fournisseur;
        fieldId.setText(String.valueOf(fournisseur.getId()));
        fieldNom.setText(fournisseur.getNom());
        fieldTelephone.setText(fournisseur.getTelephone());
        fieldReference.setText(fournisseur.getReference());
        formTitle.setText("Modifier le Fournisseur");
        btnSave.setVisible(false);
        btnUpdate.setVisible(true);
        btnDelete.setVisible(true);
    }

    private void confirmerSuppression(Fournisseur fournisseur) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le fournisseur");
        alert.setContentText("Voulez-vous vraiment supprimer " + fournisseur.getNom() + " ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    fournisseurService.supprimer(fournisseur.getId());
                    chargerDonnees();
                    annulerFormulaire();
                    afficherStatus("✅ Fournisseur supprimé", false);
                } catch (Exception e) {
                    afficherStatus("❌ Erreur: " + e.getMessage(), true);
                }
            }
        });
    }

    private Fournisseur creerFournisseur() {
        int id = Integer.parseInt(fieldId.getText());
        String nom = fieldNom.getText().trim();
        String telephone = fieldTelephone.getText().trim();
        String reference = fieldReference.getText().trim();
        return new Fournisseur(id, nom, telephone, reference);
    }

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();
        
        if (fieldNom.getText().trim().isEmpty()) {
            erreurs.append("- Le nom est obligatoire\n");
        }
        if (fieldTelephone.getText().trim().isEmpty()) {
            erreurs.append("- Le téléphone est obligatoire\n");
        } else {
            String telephone = fieldTelephone.getText().trim();
            if (!telephone.matches("^[0-9+\\s()-]{8,15}$")) {
                erreurs.append("- Format téléphone invalide (8-15 chiffres)\n");
            }
        }
        if (fieldReference.getText().trim().isEmpty()) {
            erreurs.append("- La référence est obligatoire\n");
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
