package ma.emsi.carservicehub.controllers;

import javafx.beans.property.SimpleDoubleProperty;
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
import ma.emsi.carservicehub.utils.ExportHelper;

import java.util.List;
import java.util.stream.Collectors;
import javafx.stage.Stage;

/**
 * Contrôleur pour la gestion des ordres de réparation.
 * Implémente les opérations CRUD avec TableView et formulaire.
 */
public class OrdreReparationController {

    // === Composants FXML ===
    @FXML private TableView<OrdreReparation> tableOrdres;
    @FXML private TableColumn<OrdreReparation, Integer> colId;
    @FXML private TableColumn<OrdreReparation, String> colDescription;
    @FXML private TableColumn<OrdreReparation, String> colClient;
    @FXML private TableColumn<OrdreReparation, String> colVehicule;
    @FXML private TableColumn<OrdreReparation, String> colMecanicien;
    @FXML private TableColumn<OrdreReparation, String> colEtat;
    @FXML private TableColumn<OrdreReparation, Double> colCoutTotal;
    @FXML private TableColumn<OrdreReparation, Void> colActions;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> comboEtatFiltre;
    @FXML private TextField fieldId;
    @FXML private TextArea fieldDescription;
    @FXML private ComboBox<Client> comboClient;
    @FXML private ComboBox<Vehicule> comboVehicule;
    @FXML private ComboBox<Mecanicien> comboMecanicien;
    @FXML private ComboBox<String> comboEtat;
    @FXML private TextField fieldHeuresTravail;
    @FXML private ComboBox<Piece> comboPiece;
    @FXML private ListView<Piece> listPieces;

    @FXML private Label formTitle;
    @FXML private Label statusLabel;
    @FXML private Label labelPage;
    @FXML private Label labelCoutMainOeuvre;
    @FXML private Label labelCoutPieces;
    @FXML private Label labelCoutTotal;

    @FXML private Button btnSave;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;
    @FXML private Button btnGenererFacture;

    // === Services et données ===
    private final OrdreReparationService ordreService = new OrdreReparationServiceImpl();
    private final ClientService clientService = new ClientServiceImpl();
    private final VehiculeService vehiculeService = new VehiculeServiceImpl();
    private final MecanicienService mecanicienService = new MecanicienServiceImpl();
    private final PieceService pieceService = new PieceServiceImpl();

    private ObservableList<OrdreReparation> ordresList = FXCollections.observableArrayList();
    private ObservableList<Client> clientsList = FXCollections.observableArrayList();
    private ObservableList<Vehicule> vehiculesList = FXCollections.observableArrayList();
    private ObservableList<Mecanicien> mecaniciensList = FXCollections.observableArrayList();
    private ObservableList<Piece> piecesList = FXCollections.observableArrayList();
    private ObservableList<Piece> piecesOrdre = FXCollections.observableArrayList();

    private OrdreReparation ordreSelectionne = null;

    // Pagination
    private int currentPage = 1;
    private final int pageSize = 10;

    /**
     * Initialisation du contrôleur
     */
    @FXML
    public void initialize() {
        System.out.println("OrdreReparationController initialisé");

        // Charger les données de référence
        chargerDonneesReference();

        // Configuration des colonnes du tableau
        configurerColonnes();

        // Charger les ordres
        chargerDonnees();

        // Configuration des ComboBox
        configurerComboBoxes();

        // Listener pour la sélection dans le tableau
        tableOrdres.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        afficherOrdre(newSelection);
                    }
                }
        );

        // Listener pour le filtre des véhicules par client
        comboClient.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                filtrerVehiculesParClient(newVal);
            }
        });

        // Listener pour le calcul des coûts
        fieldHeuresTravail.textProperty().addListener((obs, oldVal, newVal) -> {
            calculerCouts();
        });

        listPieces.setItems(piecesOrdre);
    }

    /**
     * Charge les données de référence (clients, véhicules, mécaniciens, pièces)
     */
    private void chargerDonneesReference() {
        try {
            clientsList.setAll(clientService.lister());
            vehiculesList.setAll(vehiculeService.lister());
            mecaniciensList.setAll(mecanicienService.lister());
            piecesList.setAll(pieceService.lister());
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors du chargement des données de référence: " + e.getMessage(), true);
        }
    }

    /**
     * Configure les ComboBoxes
     */
    private void configurerComboBoxes() {
        comboClient.setItems(clientsList);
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
                setText(empty || item == null ? null : item.getMarque() + " " + item.getModele() + " (" + item.getImmatriculation() + ")");
            }
        });
        comboVehicule.setButtonCell(new ListCell<Vehicule>() {
            @Override
            protected void updateItem(Vehicule item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getMarque() + " " + item.getModele() + " (" + item.getImmatriculation() + ")");
            }
        });

        comboMecanicien.setItems(mecaniciensList);
        comboMecanicien.setCellFactory(param -> new ListCell<Mecanicien>() {
            @Override
            protected void updateItem(Mecanicien item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNom() + " " + item.getPrenom() + " - " + item.getSpecialite());
            }
        });
        comboMecanicien.setButtonCell(new ListCell<Mecanicien>() {
            @Override
            protected void updateItem(Mecanicien item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNom() + " " + item.getPrenom() + " - " + item.getSpecialite());
            }
        });

        comboEtat.setItems(FXCollections.observableArrayList("En attente", "En cours", "Terminé", "Annulé"));
        comboEtatFiltre.setItems(FXCollections.observableArrayList("Tous", "En attente", "En cours", "Terminé", "Annulé"));
        comboEtatFiltre.setValue("Tous");

        comboPiece.setItems(piecesList);
        comboPiece.setCellFactory(param -> new ListCell<Piece>() {
            @Override
            protected void updateItem(Piece item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNom() + " (" + item.getPrixUnitaire() + " DH)");
            }
        });
        comboPiece.setButtonCell(new ListCell<Piece>() {
            @Override
            protected void updateItem(Piece item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNom() + " (" + item.getPrixUnitaire() + " DH)");
            }
        });

        listPieces.setCellFactory(param -> new ListCell<Piece>() {
            @Override
            protected void updateItem(Piece item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(10);
                    Label label = new Label(item.getNom() + " - " + item.getPrixUnitaire() + " DH");
                    Button btnRemove = new Button("✖");
                    btnRemove.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 2 8;");
                    btnRemove.setOnAction(e -> retirerPiece(item));
                    hbox.getChildren().addAll(label, btnRemove);
                    setGraphic(hbox);
                }
            }
        });
    }

    /**
     * Filtre les véhicules par client sélectionné
     */
    private void filtrerVehiculesParClient(Client client) {
        List<Vehicule> vehiculesClient = vehiculesList.stream()
                .filter(v -> v.getClient() != null && v.getClient().getId() == client.getId())
                .collect(Collectors.toList());
        comboVehicule.setItems(FXCollections.observableArrayList(vehiculesClient));
    }

    /**
     * Configure les colonnes du TableView
     */
    private void configurerColonnes() {
        colId.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getId()).asObject());

        colDescription.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getDescription()));

        colClient.setCellValueFactory(cellData -> {
            Client client = cellData.getValue().getClient();
            return new SimpleStringProperty(client != null ? client.getNom() + " " + client.getPrenom() : "");
        });

        colVehicule.setCellValueFactory(cellData -> {
            Vehicule vehicule = cellData.getValue().getVehicule();
            return new SimpleStringProperty(vehicule != null ? vehicule.getMarque() + " " + vehicule.getModele() : "");
        });

        colMecanicien.setCellValueFactory(cellData -> {
            Mecanicien mecanicien = cellData.getValue().getMecanicien();
            return new SimpleStringProperty(mecanicien != null ? mecanicien.getNom() + " " + mecanicien.getPrenom() : "");
        });

        colEtat.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEtat()));

        colCoutTotal.setCellValueFactory(cellData ->
                new SimpleDoubleProperty(cellData.getValue().getCoutTotal()).asObject());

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
                    OrdreReparation ordre = getTableView().getItems().get(getIndex());
                    afficherOrdre(ordre);
                });

                btnEdit.setOnAction(event -> {
                    OrdreReparation ordre = getTableView().getItems().get(getIndex());
                    preparerModification(ordre);
                });

                btnSuppr.setOnAction(event -> {
                    OrdreReparation ordre = getTableView().getItems().get(getIndex());
                    confirmerSuppression(ordre);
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
            List<OrdreReparation> ordres = ordreService.lister();
            ordresList.clear();
            ordresList.addAll(ordres);
            tableOrdres.setItems(ordresList);
            afficherStatus("✅ " + ordres.size() + " ordre(s) chargé(s)", false);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors du chargement: " + e.getMessage(), true);
        }
    }

    /**
     * Affiche les détails d'un ordre dans le formulaire
     */
    private void afficherOrdre(OrdreReparation ordre) {
        ordreSelectionne = ordre;
        fieldId.setText(String.valueOf(ordre.getId()));
        fieldDescription.setText(ordre.getDescription());
        comboClient.setValue(ordre.getClient());
        comboVehicule.setValue(ordre.getVehicule());
        comboMecanicien.setValue(ordre.getMecanicien());
        comboEtat.setValue(ordre.getEtat());

        // Calculer les heures de travail
        if (ordre.getMecanicien() != null && ordre.getMecanicien().getTarifHoraire() > 0) {
            double heures = ordre.getCoutMainOeuvre() / ordre.getMecanicien().getTarifHoraire();
            fieldHeuresTravail.setText(String.valueOf(heures));
        } else {
            fieldHeuresTravail.clear();
        }

        // Afficher les pièces
        piecesOrdre.clear();
        piecesOrdre.addAll(ordre.getPieces());

        calculerCouts();

        formTitle.setText("Détails de l'Ordre");
        btnSave.setVisible(false);
        btnUpdate.setVisible(true);
        btnDelete.setVisible(true);
        btnGenererFacture.setVisible(true);
    }

    /**
     * Prépare le formulaire pour modification
     */
    private void preparerModification(OrdreReparation ordre) {
        afficherOrdre(ordre);
        formTitle.setText("Modifier l'Ordre");
    }

    /**
     * Confirme et effectue la suppression
     */
    private void confirmerSuppression(OrdreReparation ordre) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer l'ordre");
        alert.setContentText("Voulez-vous vraiment supprimer l'ordre #" + ordre.getId() + " ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    ordreService.supprimer(ordre.getId());
                    chargerDonnees(); // Recharger depuis le service
                    annulerFormulaire();
                    afficherStatus("✅ Ordre supprimé avec succès", false);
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
    private void rechercherOrdre() {
        String recherche = searchField.getText().toLowerCase().trim();
        String etatFiltre = comboEtatFiltre.getValue();

        List<OrdreReparation> resultats = ordresList.stream()
                .filter(o -> {
                    boolean matchEtat = etatFiltre == null || etatFiltre.equals("Tous") || o.getEtat().equals(etatFiltre);
                    boolean matchRecherche = recherche.isEmpty() ||
                            o.getDescription().toLowerCase().contains(recherche) ||
                            (o.getClient() != null && (o.getClient().getNom().toLowerCase().contains(recherche) ||
                                    o.getClient().getPrenom().toLowerCase().contains(recherche)));
                    return matchEtat && matchRecherche;
                })
                .collect(Collectors.toList());

        tableOrdres.setItems(FXCollections.observableArrayList(resultats));
        afficherStatus("🔍 " + resultats.size() + " résultat(s) trouvé(s)", false);
    }

    @FXML
    private void effacerFiltre() {
        searchField.clear();
        comboEtatFiltre.setValue("Tous");
        tableOrdres.setItems(ordresList);
        afficherStatus("✅ Filtre effacé", false);
    }

    @FXML
    private void exporterCSV() {
        Stage stage = (Stage) tableOrdres.getScene().getWindow();
        String[] headers = {"ID", "Description", "Client", "Véhicule", "Mécanicien", "État", "Coût Total"};
        boolean success = ExportHelper.exportToCSV(stage, tableOrdres,
                ExportHelper.generateFilename("ordres"), headers,
                ordre -> new String[]{
                        String.valueOf(ordre.getId()),
                        ordre.getDescription(),
                        ordre.getClient() != null ? ordre.getClient().getNom() + " " + ordre.getClient().getPrenom() : "",
                        ordre.getVehicule() != null ? ordre.getVehicule().getMarque() + " " + ordre.getVehicule().getModele() : "",
                        ordre.getMecanicien() != null ? ordre.getMecanicien().getNom() + " " + ordre.getMecanicien().getPrenom() : "",
                        ordre.getEtat(),
                        String.format("%.2f", ordre.getCoutTotal())
                });
        if (success) {
            afficherStatus("✅ Données exportées avec succès", false);
        }
    }

    @FXML
    private void nouveauOrdre() {
        annulerFormulaire();
        formTitle.setText("Nouveau Ordre");

        // Générer un nouvel ID
        int nouvelId = ordresList.stream()
                .mapToInt(OrdreReparation::getId)
                .max()
                .orElse(0) + 1;
        fieldId.setText(String.valueOf(nouvelId));

        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
    }

    @FXML
    private void enregistrerOrdre() {
        if (!validerFormulaire()) {
            return;
        }

        try {
            OrdreReparation nouvelOrdre = creerOrdre();
            if (nouvelOrdre != null) {
                ordreService.ajouter(nouvelOrdre);
                chargerDonnees(); // Recharger depuis le service
                annulerFormulaire();
                afficherStatus("✅ Ordre ajouté avec succès", false);
            }
        } catch (NumberFormatException e) {
            afficherStatus("❌ Erreur de format numérique", true);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de l'ajout: " + e.getMessage(), true);
            System.err.println("Erreur lors de l'ajout de l'ordre: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void modifierOrdre() {
        if (!validerFormulaire() || ordreSelectionne == null) {
            return;
        }

        try {
            ordreSelectionne.setDescription(fieldDescription.getText().trim());
            ordreSelectionne.setClient(comboClient.getValue());
            ordreSelectionne.setVehicule(comboVehicule.getValue());
            ordreSelectionne.setMecanicien(comboMecanicien.getValue());
            ordreSelectionne.setEtat(comboEtat.getValue());

            // Mettre à jour les heures de travail
            if (!fieldHeuresTravail.getText().trim().isEmpty()) {
                try {
                    double heures = Double.parseDouble(fieldHeuresTravail.getText().trim());
                    ordreSelectionne.setHeuresTravail(heures);
                } catch (NumberFormatException e) {
                    // Ignorer
                }
            }

            // Mettre à jour les pièces
            ordreSelectionne.getPieces().clear();
            ordreSelectionne.getPieces().addAll(piecesOrdre);
            // Recalculer le coût total en réinitialisant le coût main d'œuvre
            double coutMainOeuvre = ordreSelectionne.getCoutMainOeuvre();
            ordreSelectionne.setCoutMainOeuvre(coutMainOeuvre);

            ordreService.modifier(ordreSelectionne);
            chargerDonnees(); // Recharger depuis le service
            afficherStatus("✅ Ordre modifié avec succès", false);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de la modification: " + e.getMessage(), true);
            System.err.println("Erreur lors de la modification de l'ordre: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void supprimerOrdre() {
        if (ordreSelectionne != null) {
            confirmerSuppression(ordreSelectionne);
        }
    }

    @FXML
    private void annulerFormulaire() {
        ordreSelectionne = null;
        fieldId.clear();
        fieldDescription.clear();
        comboClient.setValue(null);
        comboVehicule.setValue(null);
        comboMecanicien.setValue(null);
        comboEtat.setValue(null);
        fieldHeuresTravail.clear();
        piecesOrdre.clear();
        comboPiece.setValue(null);

        formTitle.setText("Détails de l'Ordre");
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
        btnGenererFacture.setVisible(false);

        labelCoutMainOeuvre.setText("0.0 DH");
        labelCoutPieces.setText("0.0 DH");
        labelCoutTotal.setText("0.0 DH");

        tableOrdres.getSelectionModel().clearSelection();
    }

    @FXML
    private void genererFacture() {
        if (ordreSelectionne == null) {
            afficherStatus("❌ Veuillez sélectionner un ordre", true);
            return;
        }
        
        if (ordreSelectionne.getEtat().equals("Terminé")) {
            Object controller = SceneManager.getInstance().navigateToAndGetController("factures");
            if (controller instanceof ma.emsi.carservicehub.controllers.FactureController) {
                ((ma.emsi.carservicehub.controllers.FactureController) controller).genererFactureDepuisOrdre(ordreSelectionne);
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Attention");
            alert.setHeaderText("Ordre non terminé");
            alert.setContentText("Seuls les ordres terminés peuvent générer une facture.");
            alert.showAndWait();
        }
    }

    @FXML
    private void ajouterPiece() {
        Piece piece = comboPiece.getValue();
        if (piece != null && !piecesOrdre.contains(piece)) {
            piecesOrdre.add(piece);
            calculerCouts();
            comboPiece.setValue(null);
        }
    }

    private void retirerPiece(Piece piece) {
        piecesOrdre.remove(piece);
        calculerCouts();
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
        int maxPages = (int) Math.ceil((double) ordresList.size() / pageSize);
        if (currentPage < maxPages) {
            currentPage++;
            labelPage.setText("Page " + currentPage);
        }
    }

    // === Méthodes utilitaires ===

    private OrdreReparation creerOrdre() {
        int id = Integer.parseInt(fieldId.getText());
        String description = fieldDescription.getText().trim();
        String etat = comboEtat.getValue();
        Client client = comboClient.getValue();
        Vehicule vehicule = comboVehicule.getValue();
        Mecanicien mecanicien = comboMecanicien.getValue();

        OrdreReparation ordre = new OrdreReparation(id, description, etat, client, vehicule, mecanicien);

        // Définir les heures de travail
        if (!fieldHeuresTravail.getText().trim().isEmpty()) {
            try {
                double heures = Double.parseDouble(fieldHeuresTravail.getText().trim());
                ordre.setHeuresTravail(heures);
            } catch (NumberFormatException e) {
                // Ignorer
            }
        }

        // Ajouter les pièces
        piecesOrdre.forEach(ordre::ajouterPiece);

        return ordre;
    }

    private void calculerCouts() {
        double coutMainOeuvre = 0.0;
        double coutPieces = 0.0;

        // Calculer le coût de la main d'œuvre
        if (comboMecanicien.getValue() != null && !fieldHeuresTravail.getText().trim().isEmpty()) {
            try {
                double heures = Double.parseDouble(fieldHeuresTravail.getText().trim());
                coutMainOeuvre = heures * comboMecanicien.getValue().getTarifHoraire();
            } catch (NumberFormatException e) {
                // Ignorer
            }
        }

        // Calculer le coût des pièces
        coutPieces = piecesOrdre.stream()
                .mapToDouble(Piece::getPrixUnitaire)
                .sum();

        double coutTotal = coutMainOeuvre + coutPieces;

        labelCoutMainOeuvre.setText(String.format("%.2f DH", coutMainOeuvre));
        labelCoutPieces.setText(String.format("%.2f DH", coutPieces));
        labelCoutTotal.setText(String.format("%.2f DH", coutTotal));
    }

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();

        if (fieldDescription.getText().trim().isEmpty()) {
            erreurs.append("- La description est obligatoire\n");
        }
        if (comboClient.getValue() == null) {
            erreurs.append("- Le client est obligatoire\n");
        }
        if (comboVehicule.getValue() == null) {
            erreurs.append("- Le véhicule est obligatoire\n");
        }
        if (comboMecanicien.getValue() == null) {
            erreurs.append("- Le mécanicien est obligatoire\n");
        }
        if (comboEtat.getValue() == null) {
            erreurs.append("- L'état est obligatoire\n");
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
