package ma.emsi.carservicehub.controllers;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import ma.emsi.carservicehub.models.Facture;
import ma.emsi.carservicehub.models.OrdreReparation;
import ma.emsi.carservicehub.services.*;
import ma.emsi.carservicehub.services.impl.*;
import ma.emsi.carservicehub.utils.SceneManager;
import ma.emsi.carservicehub.utils.ExportHelper;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import javafx.stage.Stage;

public class FactureController {

    @FXML private TableView<Facture> tableFactures;
    @FXML private TableColumn<Facture, Integer> colId;
    @FXML private TableColumn<Facture, String> colNumero;
    @FXML private TableColumn<Facture, String> colDate;
    @FXML private TableColumn<Facture, Integer> colOrdre;
    @FXML private TableColumn<Facture, Double> colAmount;
    @FXML private TableColumn<Facture, Boolean> colPaid;
    @FXML private TableColumn<Facture, Void> colActions;

    @FXML private TextField searchField;
    @FXML private TextField fieldId;
    @FXML private TextField fieldNumero;
    @FXML private DatePicker datePicker;
    @FXML private TextField fieldAmount;
    @FXML private ComboBox<OrdreReparation> comboOrdre;
    @FXML private CheckBox checkPaid;

    @FXML private Label formTitle;
    @FXML private Label statusLabel;

    @FXML private Button btnSave;
    @FXML private Button btnUpdate;
    @FXML private Button btnMarkPaid;

    private final FactureService factureService = new FactureServiceImpl();
    private final OrdreReparationService ordreService = new OrdreReparationServiceImpl();

    private ObservableList<Facture> facturesList = FXCollections.observableArrayList();
    private ObservableList<OrdreReparation> ordresList = FXCollections.observableArrayList();
    private Facture factureSelectionne = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerComboBoxes();
        chargerDonnees();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        colId.setSortable(true);
        
        colNumero.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getNumeroFacture()));
        colNumero.setSortable(true);
        
        colDate.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDate().toString()));
        colDate.setSortable(true);
        
        colOrdre.setCellValueFactory(cellData -> {
            OrdreReparation ordre = cellData.getValue().getOrdreReparation();
            return new SimpleIntegerProperty(ordre != null ? ordre.getId() : 0).asObject();
        });
        colOrdre.setSortable(true);
        
        colAmount.setCellValueFactory(cellData ->
                new SimpleDoubleProperty(cellData.getValue().getAmount()).asObject());
        colAmount.setSortable(true);
        // Formater le montant avec "DH"
        colAmount.setCellFactory(column -> new TableCell<Facture, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%.2f DH", item));
                }
            }
        });
        
        colPaid.setCellValueFactory(cellData ->
                new SimpleBooleanProperty(cellData.getValue().isPaid()));
        colPaid.setSortable(true);
        // Ajouter couleurs pour le statut payé
        colPaid.setCellFactory(column -> new TableCell<Facture, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item ? "Oui" : "Non");
                    setStyle(item ? "-fx-text-fill: #27ae60; -fx-font-weight: bold;" : "-fx-text-fill: #e74c3c;");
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

    private void configurerComboBoxes() {
        comboOrdre.setCellFactory(param -> new ListCell<OrdreReparation>() {
            @Override
            protected void updateItem(OrdreReparation item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "Ordre #" + item.getId() + " - " + item.getCoutTotal() + " DH");
            }
        });
        comboOrdre.setButtonCell(new ListCell<OrdreReparation>() {
            @Override
            protected void updateItem(OrdreReparation item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "Ordre #" + item.getId() + " - " + item.getCoutTotal() + " DH");
            }
        });
    }

    private void chargerDonnees() {
        try {
            facturesList.setAll(factureService.lister());
            ordresList.setAll(ordreService.lister());
            comboOrdre.setItems(ordresList);
            tableFactures.setItems(facturesList);
            afficherStatus("✅ " + facturesList.size() + " facture(s) chargée(s)", false);
        } catch (Exception e) {
            afficherStatus("❌ Erreur: " + e.getMessage(), true);
        }
    }

    @FXML
    private void retourAccueil() {
        SceneManager.getInstance().navigateTo("accueil");
    }

    @FXML
    private void genererDepuisOrdre() {
        // Navigation vers ordres pour sélectionner
        SceneManager.getInstance().navigateTo("ordres");
    }

    @FXML
    private void enregistrerFacture() {
        if (!validerFormulaire()) return;
        try {
            Facture nouvelle = creerFacture();
            if (nouvelle != null) {
                factureService.ajouter(nouvelle);
                chargerDonnees();
                annulerFormulaire();
                afficherStatus("✅ Facture créée", false);
            }
        } catch (NumberFormatException e) {
            afficherStatus("❌ Erreur de format numérique", true);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de la création: " + e.getMessage(), true);
            System.err.println("Erreur lors de la création de la facture: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void modifierFacture() {
        if (!validerFormulaire() || factureSelectionne == null) return;
        try {
            factureSelectionne.setDate(datePicker.getValue());
            factureSelectionne.setAmount(Double.parseDouble(fieldAmount.getText()));
            factureSelectionne.setPaid(checkPaid.isSelected());
            factureSelectionne.setOrdreReparation(comboOrdre.getValue());
            factureService.modifier(factureSelectionne);
            chargerDonnees();
            afficherStatus("✅ Facture modifiée", false);
        } catch (NumberFormatException e) {
            afficherStatus("❌ Erreur de format numérique (montant)", true);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de la modification: " + e.getMessage(), true);
            System.err.println("Erreur lors de la modification de la facture: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void marquerPayee() {
        if (factureSelectionne != null) {
            try {
                factureService.marquerCommePayee(factureSelectionne.getId());
                chargerDonnees();
                afficherStatus("✅ Facture marquée comme payée", false);
            } catch (Exception e) {
                afficherStatus("❌ Erreur lors du marquage: " + e.getMessage(), true);
                System.err.println("Erreur lors du marquage de la facture: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void supprimerFacture() {
        if (factureSelectionne != null) {
            confirmerSuppression(factureSelectionne);
        }
    }

    @FXML
    private void annulerFormulaire() {
        factureSelectionne = null;
        fieldId.clear();
        fieldNumero.clear();
        datePicker.setValue(null);
        fieldAmount.clear();
        comboOrdre.setValue(null);
        checkPaid.setSelected(false);
        formTitle.setText("Détails de la Facture");
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnMarkPaid.setVisible(false);
        tableFactures.getSelectionModel().clearSelection();
    }

    @FXML
    private void rechercherFacture() {
        String recherche = searchField.getText().toLowerCase().trim();
        List<Facture> resultats = facturesList.stream()
                .filter(f -> f.getNumeroFacture().toLowerCase().contains(recherche) ||
                        String.valueOf(f.getId()).contains(recherche))
                .collect(Collectors.toList());
        tableFactures.setItems(FXCollections.observableArrayList(resultats));
        afficherStatus("🔍 " + resultats.size() + " résultat(s) trouvé(s)", false);
    }

    @FXML
    private void effacerFiltre() {
        searchField.clear();
        tableFactures.setItems(facturesList);
        afficherStatus("✅ Filtre effacé", false);
    }

    @FXML
    private void exporterCSV() {
        Stage stage = (Stage) tableFactures.getScene().getWindow();
        String[] headers = {"ID", "Numéro", "Date", "Montant", "Payée", "Ordre ID"};
        boolean success = ExportHelper.exportToCSV(stage, tableFactures,
                ExportHelper.generateFilename("factures"), headers,
                facture -> new String[]{
                        String.valueOf(facture.getId()),
                        facture.getNumeroFacture(),
                        facture.getDate().toString(),
                        String.format("%.2f", facture.getAmount()),
                        facture.isPaid() ? "Oui" : "Non",
                        facture.getOrdreReparation() != null ? String.valueOf(facture.getOrdreReparation().getId()) : ""
                });
        if (success) {
            afficherStatus("✅ Données exportées avec succès", false);
        }
    }

    public void genererFactureDepuisOrdre(OrdreReparation ordre) {
        annulerFormulaire();
        Facture facture = factureService.genererFacture(ordre);
        afficherFacture(facture);
        formTitle.setText("Nouvelle Facture");
        btnSave.setVisible(false);
        btnUpdate.setVisible(true);
        btnMarkPaid.setVisible(true);
    }

    private void afficherFacture(Facture facture) {
        factureSelectionne = facture;
        fieldId.setText(String.valueOf(facture.getId()));
        fieldNumero.setText(facture.getNumeroFacture());
        datePicker.setValue(facture.getDate());
        fieldAmount.setText(String.valueOf(facture.getAmount()));
        comboOrdre.setValue(facture.getOrdreReparation());
        checkPaid.setSelected(facture.isPaid());
    }

    private void preparerModification(Facture facture) {
        afficherFacture(facture);
        formTitle.setText("Modifier la Facture");
        btnSave.setVisible(false);
        btnUpdate.setVisible(true);
        btnMarkPaid.setVisible(true);
    }

    private void confirmerSuppression(Facture facture) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer la facture");
        alert.setContentText("Voulez-vous vraiment supprimer " + facture.getNumeroFacture() + " ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    factureService.supprimer(facture.getId());
                    chargerDonnees();
                    annulerFormulaire();
                    afficherStatus("✅ Facture supprimée", false);
                } catch (Exception e) {
                    afficherStatus("❌ Erreur: " + e.getMessage(), true);
                }
            }
        });
    }

    private Facture creerFacture() {
        int id = Integer.parseInt(fieldId.getText());
        LocalDate date = datePicker.getValue() != null ? datePicker.getValue() : LocalDate.now();
        double amount = Double.parseDouble(fieldAmount.getText());
        boolean paid = checkPaid.isSelected();
        String numero = fieldNumero.getText().isEmpty() ? Facture.genererNumeroFacture(id) : fieldNumero.getText();
        OrdreReparation ordre = comboOrdre.getValue();
        return new Facture(id, date, amount, paid, numero, ordre);
    }

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();
        
        if (datePicker.getValue() == null) {
            erreurs.append("- La date est obligatoire\n");
        }
        if (fieldAmount.getText().trim().isEmpty()) {
            erreurs.append("- Le montant est obligatoire\n");
        } else {
            try {
                double amount = Double.parseDouble(fieldAmount.getText());
                if (amount < 0) {
                    erreurs.append("- Le montant doit être positif\n");
                }
            } catch (NumberFormatException e) {
                erreurs.append("- Le montant doit être un nombre valide\n");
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
