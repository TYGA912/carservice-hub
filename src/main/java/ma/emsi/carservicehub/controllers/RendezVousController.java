package ma.emsi.carservicehub.controllers;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import ma.emsi.carservicehub.models.*;
import ma.emsi.carservicehub.services.*;
import ma.emsi.carservicehub.services.impl.*;
import ma.emsi.carservicehub.utils.SceneManager;
import ma.emsi.carservicehub.utils.SessionManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class RendezVousController {

    @FXML private TableView<RendezVous> tableRendezVous;
    @FXML private TableColumn<RendezVous, Integer> colId;
    @FXML private TableColumn<RendezVous, String> colDateTime;
    @FXML private TableColumn<RendezVous, String> colClient;
    @FXML private TableColumn<RendezVous, String> colVehicule;
    @FXML private TableColumn<RendezVous, Integer> colDuration;
    @FXML private TableColumn<RendezVous, String> colStatus;
    @FXML private TableColumn<RendezVous, Void> colActions;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> comboStatusFiltre;
    @FXML private TextField fieldId;
    @FXML private DatePicker datePicker;
    @FXML private Spinner<Integer> spinnerHeure;
    @FXML private Spinner<Integer> spinnerMinute;
    @FXML private TextField fieldDuration;
    @FXML private ComboBox<Client> comboClient;
    @FXML private ComboBox<Vehicule> comboVehicule;
    @FXML private ComboBox<String> comboStatus;
    @FXML private TextArea fieldDescription;

    @FXML private Label formTitle;
    @FXML private Label statusLabel;

    @FXML private Button btnSave;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;

    private final RendezVousService rendezVousService = new RendezVousServiceImpl();
    private final ClientService clientService = new ClientServiceImpl();
    private final VehiculeService vehiculeService = new VehiculeServiceImpl();

    private ObservableList<RendezVous> rendezVousList = FXCollections.observableArrayList();
    private ObservableList<Client> clientsList = FXCollections.observableArrayList();
    private ObservableList<Vehicule> vehiculesList = FXCollections.observableArrayList();
    private RendezVous rendezVousSelectionne = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerComboBoxes();
        chargerDonneesReference();
        chargerDonnees();

        comboClient.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                filtrerVehiculesParClient(newVal);
            }
        });
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        colDateTime.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDateTime().toString()));
        colClient.setCellValueFactory(cellData -> {
            Client client = cellData.getValue().getClient();
            return new SimpleStringProperty(client != null ? client.getNom() + " " + client.getPrenom() : "");
        });
        colVehicule.setCellValueFactory(cellData -> {
            Vehicule vehicule = cellData.getValue().getVehicule();
            return new SimpleStringProperty(vehicule != null ? vehicule.getMarque() + " " + vehicule.getModele() : "");
        });
        colDuration.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getDuration()).asObject());
        colStatus.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus()));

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
        comboStatus.setItems(FXCollections.observableArrayList("Planifié", "Confirmé", "Annulé", "Terminé"));
        comboStatusFiltre.setItems(FXCollections.observableArrayList("Tous", "Planifié", "Confirmé", "Annulé", "Terminé"));
        comboStatusFiltre.setValue("Tous");

        comboClient.setCellFactory(param -> new ListCell<Client>() {
            @Override
            protected void updateItem(Client item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNom() + " " + item.getPrenom());
            }
        });
        comboClient.setButtonCell(new ListCell<Client>() {
            @Override
            protected void updateItem(Client item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNom() + " " + item.getPrenom());
            }
        });

        comboVehicule.setCellFactory(param -> new ListCell<Vehicule>() {
            @Override
            protected void updateItem(Vehicule item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getMarque() + " " + item.getModele());
            }
        });
        comboVehicule.setButtonCell(new ListCell<Vehicule>() {
            @Override
            protected void updateItem(Vehicule item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getMarque() + " " + item.getModele());
            }
        });
    }

    private void filtrerVehiculesParClient(Client client) {
        List<Vehicule> vehiculesClient = vehiculesList.stream()
                .filter(v -> v.getClient() != null && v.getClient().getId() == client.getId())
                .collect(Collectors.toList());
        comboVehicule.setItems(FXCollections.observableArrayList(vehiculesClient));
    }

    private void chargerDonneesReference() {
        try {
            clientsList.setAll(clientService.lister());
            vehiculesList.setAll(vehiculeService.lister());
            comboClient.setItems(clientsList);
        } catch (Exception e) {
            afficherStatus("❌ Erreur: " + e.getMessage(), true);
        }
    }

    private void chargerDonnees() {
        try {
            List<RendezVous> rdv = rendezVousService.lister();
            rendezVousList.clear();
            rendezVousList.addAll(rdv);
            tableRendezVous.setItems(rendezVousList);
            afficherStatus("✅ " + rdv.size() + " rendez-vous chargé(s)", false);
        } catch (Exception e) {
            afficherStatus("❌ Erreur: " + e.getMessage(), true);
        }
    }

    @FXML
    private void retourAccueil() {
        SceneManager.getInstance().navigateTo("accueil");
    }

    @FXML
    private void nouveauRendezVous() {
        annulerFormulaire();
        formTitle.setText("Nouveau Rendez-vous");
        int nouvelId = rendezVousList.stream().mapToInt(RendezVous::getId).max().orElse(0) + 1;
        fieldId.setText(String.valueOf(nouvelId));
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
    }

    @FXML
    private void enregistrerRendezVous() {
        if (!validerFormulaire()) return;
        try {
            RendezVous nouveau = creerRendezVous();
            if (nouveau != null) {
                rendezVousService.ajouter(nouveau);
                chargerDonnees();
                annulerFormulaire();
                afficherStatus("✅ Rendez-vous ajouté", false);
            }
        } catch (NumberFormatException e) {
            afficherStatus("❌ Erreur de format numérique", true);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de l'ajout: " + e.getMessage(), true);
            System.err.println("Erreur lors de l'ajout du rendez-vous: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void modifierRendezVous() {
        if (!validerFormulaire() || rendezVousSelectionne == null) return;
        try {
            rendezVousSelectionne.setDateTime(creerDateTime());
            rendezVousSelectionne.setDuration(Integer.parseInt(fieldDuration.getText()));
            rendezVousSelectionne.setStatus(comboStatus.getValue());
            rendezVousSelectionne.setDescription(fieldDescription.getText());
            rendezVousSelectionne.setVehicule(comboVehicule.getValue());
            rendezVousService.modifier(rendezVousSelectionne);
            chargerDonnees();
            afficherStatus("✅ Rendez-vous modifié", false);
        } catch (NumberFormatException e) {
            afficherStatus("❌ Erreur de format numérique (durée)", true);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de la modification: " + e.getMessage(), true);
            System.err.println("Erreur lors de la modification du rendez-vous: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void supprimerRendezVous() {
        if (rendezVousSelectionne != null) {
            confirmerSuppression(rendezVousSelectionne);
        }
    }

    @FXML
    private void annulerFormulaire() {
        rendezVousSelectionne = null;
        fieldId.clear();
        datePicker.setValue(null);
        spinnerHeure.getValueFactory().setValue(9);
        spinnerMinute.getValueFactory().setValue(0);
        fieldDuration.clear();
        comboClient.setValue(null);
        comboVehicule.setValue(null);
        comboStatus.setValue(null);
        fieldDescription.clear();
        formTitle.setText("Détails du Rendez-vous");
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
        tableRendezVous.getSelectionModel().clearSelection();
    }

    @FXML
    private void rechercherRendezVous() {
        String recherche = searchField.getText().toLowerCase().trim();
        String statusFiltre = comboStatusFiltre.getValue();
        List<RendezVous> resultats = rendezVousList.stream()
                .filter(r -> {
                    boolean matchStatus = statusFiltre == null || statusFiltre.equals("Tous") || r.getStatus().equals(statusFiltre);
                    boolean matchRecherche = recherche.isEmpty() ||
                            r.getDescription().toLowerCase().contains(recherche) ||
                            (r.getClient() != null && (r.getClient().getNom().toLowerCase().contains(recherche) ||
                                    r.getClient().getPrenom().toLowerCase().contains(recherche)));
                    return matchStatus && matchRecherche;
                })
                .collect(Collectors.toList());
        tableRendezVous.setItems(FXCollections.observableArrayList(resultats));
        afficherStatus("🔍 " + resultats.size() + " résultat(s) trouvé(s)", false);
    }

    @FXML
    private void effacerFiltre() {
        searchField.clear();
        comboStatusFiltre.setValue("Tous");
        tableRendezVous.setItems(rendezVousList);
        afficherStatus("✅ Filtre effacé", false);
    }

    @FXML
    private void filtrerAVenir() {
        List<RendezVous> aVenir = rendezVousService.listerRendezVousAVenir();
        tableRendezVous.setItems(FXCollections.observableArrayList(aVenir));
        afficherStatus("🔍 " + aVenir.size() + " rendez-vous à venir", false);
    }

    private void preparerModification(RendezVous rdv) {
        rendezVousSelectionne = rdv;
        fieldId.setText(String.valueOf(rdv.getId()));
        datePicker.setValue(rdv.getDateTime().toLocalDate());
        spinnerHeure.getValueFactory().setValue(rdv.getDateTime().getHour());
        spinnerMinute.getValueFactory().setValue(rdv.getDateTime().getMinute());
        fieldDuration.setText(String.valueOf(rdv.getDuration()));
        comboClient.setValue(rdv.getClient());
        comboVehicule.setValue(rdv.getVehicule());
        comboStatus.setValue(rdv.getStatus());
        fieldDescription.setText(rdv.getDescription());
        formTitle.setText("Modifier le Rendez-vous");
        btnSave.setVisible(false);
        btnUpdate.setVisible(true);
        btnDelete.setVisible(true);
    }

    private void confirmerSuppression(RendezVous rdv) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le rendez-vous");
        alert.setContentText("Voulez-vous vraiment supprimer ce rendez-vous ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    rendezVousService.supprimer(rdv.getId());
                    chargerDonnees();
                    annulerFormulaire();
                    afficherStatus("✅ Rendez-vous supprimé", false);
                } catch (Exception e) {
                    afficherStatus("❌ Erreur: " + e.getMessage(), true);
                }
            }
        });
    }

    private RendezVous creerRendezVous() {
        int id = Integer.parseInt(fieldId.getText());
        LocalDateTime dateTime = creerDateTime();
        int duration = Integer.parseInt(fieldDuration.getText());
        String status = comboStatus.getValue();
        String description = fieldDescription.getText();
        Vehicule vehicule = comboVehicule.getValue();
        String createdBy = SessionManager.getInstance().getCurrentUser() != null 
                ? SessionManager.getInstance().getCurrentUser().getUsername() 
                : "";
        return new RendezVous(id, dateTime, duration, status, description, vehicule, createdBy);
    }

    private LocalDateTime creerDateTime() {
        LocalDate date = datePicker.getValue() != null ? datePicker.getValue() : LocalDate.now();
        int heure = spinnerHeure.getValue();
        int minute = spinnerMinute.getValue();
        return LocalDateTime.of(date, LocalTime.of(heure, minute));
    }

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();
        
        if (datePicker.getValue() == null) {
            erreurs.append("- La date est obligatoire\n");
        }
        if (fieldDuration.getText().trim().isEmpty()) {
            erreurs.append("- La durée est obligatoire\n");
        } else {
            try {
                int duration = Integer.parseInt(fieldDuration.getText().trim());
                if (duration <= 0) {
                    erreurs.append("- La durée doit être positive\n");
                }
            } catch (NumberFormatException e) {
                erreurs.append("- La durée doit être un nombre entier valide\n");
            }
        }
        if (comboClient.getValue() == null) {
            erreurs.append("- Le client est obligatoire\n");
        }
        if (comboVehicule.getValue() == null) {
            erreurs.append("- Le véhicule est obligatoire\n");
        }
        if (comboStatus.getValue() == null) {
            erreurs.append("- Le statut est obligatoire\n");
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
