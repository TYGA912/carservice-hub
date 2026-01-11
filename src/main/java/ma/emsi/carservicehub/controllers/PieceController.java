package ma.emsi.carservicehub.controllers;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import ma.emsi.carservicehub.models.Piece;
import ma.emsi.carservicehub.services.PieceService;
import ma.emsi.carservicehub.services.impl.PieceServiceImpl;
import ma.emsi.carservicehub.utils.SceneManager;

import java.util.List;
import java.util.stream.Collectors;

public class PieceController {

    @FXML private TableView<Piece> tablePieces;
    @FXML private TableColumn<Piece, Integer> colId;
    @FXML private TableColumn<Piece, String> colNom;
    @FXML private TableColumn<Piece, Double> colPrix;
    @FXML private TableColumn<Piece, Integer> colStock;
    @FXML private TableColumn<Piece, Void> colActions;

    @FXML private TextField searchField;
    @FXML private TextField fieldId;
    @FXML private TextField fieldNom;
    @FXML private TextField fieldPrix;
    @FXML private TextField fieldStock;

    @FXML private Label formTitle;
    @FXML private Label statusLabel;

    @FXML private Button btnSave;
    @FXML private Button btnUpdate;
    @FXML private Button btnDelete;

    private final PieceService pieceService = new PieceServiceImpl();
    private ObservableList<Piece> piecesList = FXCollections.observableArrayList();
    private Piece pieceSelectionne = null;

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
        
        colPrix.setCellValueFactory(cellData ->
                new SimpleDoubleProperty(cellData.getValue().getPrixUnitaire()).asObject());
        colPrix.setSortable(true);
        // Formater le prix avec "DH"
        colPrix.setCellFactory(column -> new TableCell<Piece, Double>() {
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
        
        colStock.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getQuantiteStock()).asObject());
        colStock.setSortable(true);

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
            List<Piece> pieces = pieceService.lister();
            piecesList.clear();
            piecesList.addAll(pieces);
            tablePieces.setItems(piecesList);
            afficherStatus("✅ " + pieces.size() + " pièce(s) chargée(s)", false);
        } catch (Exception e) {
            afficherStatus("❌ Erreur: " + e.getMessage(), true);
        }
    }

    @FXML
    private void retourAccueil() {
        SceneManager.getInstance().navigateTo("accueil");
    }

    @FXML
    private void nouvellePiece() {
        annulerFormulaire();
        formTitle.setText("Nouvelle Pièce");
        int nouvelId = piecesList.stream().mapToInt(Piece::getId).max().orElse(0) + 1;
        fieldId.setText(String.valueOf(nouvelId));
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
    }

    @FXML
    private void enregistrerPiece() {
        if (!validerFormulaire()) return;
        try {
            Piece nouvelle = creerPiece();
            if (nouvelle != null) {
                pieceService.ajouter(nouvelle);
                chargerDonnees();
                annulerFormulaire();
                afficherStatus("✅ Pièce ajoutée", false);
            }
        } catch (NumberFormatException e) {
            afficherStatus("❌ Erreur de format numérique", true);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de l'ajout: " + e.getMessage(), true);
            System.err.println("Erreur lors de l'ajout de la pièce: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void modifierPiece() {
        if (!validerFormulaire() || pieceSelectionne == null) return;
        try {
            pieceSelectionne.setNom(fieldNom.getText().trim());
            pieceSelectionne.setPrixUnitaire(Double.parseDouble(fieldPrix.getText()));
            pieceSelectionne.setQuantiteStock(Integer.parseInt(fieldStock.getText()));
            pieceService.modifier(pieceSelectionne);
            chargerDonnees();
            afficherStatus("✅ Pièce modifiée", false);
        } catch (NumberFormatException e) {
            afficherStatus("❌ Erreur de format numérique", true);
        } catch (Exception e) {
            afficherStatus("❌ Erreur lors de la modification: " + e.getMessage(), true);
            System.err.println("Erreur lors de la modification de la pièce: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void supprimerPiece() {
        if (pieceSelectionne != null) {
            confirmerSuppression(pieceSelectionne);
        }
    }

    @FXML
    private void annulerFormulaire() {
        pieceSelectionne = null;
        fieldId.clear();
        fieldNom.clear();
        fieldPrix.clear();
        fieldStock.clear();
        formTitle.setText("Détails de la Pièce");
        btnSave.setVisible(true);
        btnUpdate.setVisible(false);
        btnDelete.setVisible(false);
        tablePieces.getSelectionModel().clearSelection();
    }

    @FXML
    private void rechercherPiece() {
        String recherche = searchField.getText().toLowerCase().trim();
        List<Piece> resultats = piecesList.stream()
                .filter(p -> p.getNom().toLowerCase().contains(recherche))
                .collect(Collectors.toList());
        tablePieces.setItems(FXCollections.observableArrayList(resultats));
        afficherStatus("🔍 " + resultats.size() + " résultat(s) trouvé(s)", false);
    }

    @FXML
    private void effacerFiltre() {
        searchField.clear();
        tablePieces.setItems(piecesList);
        afficherStatus("✅ Filtre effacé", false);
    }

    private void preparerModification(Piece piece) {
        pieceSelectionne = piece;
        fieldId.setText(String.valueOf(piece.getId()));
        fieldNom.setText(piece.getNom());
        fieldPrix.setText(String.valueOf(piece.getPrixUnitaire()));
        fieldStock.setText(String.valueOf(piece.getQuantiteStock()));
        formTitle.setText("Modifier la Pièce");
        btnSave.setVisible(false);
        btnUpdate.setVisible(true);
        btnDelete.setVisible(true);
    }

    private void confirmerSuppression(Piece piece) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer la pièce");
        alert.setContentText("Voulez-vous vraiment supprimer " + piece.getNom() + " ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    pieceService.supprimer(piece.getId());
                    chargerDonnees();
                    annulerFormulaire();
                    afficherStatus("✅ Pièce supprimée", false);
                } catch (Exception e) {
                    afficherStatus("❌ Erreur: " + e.getMessage(), true);
                }
            }
        });
    }

    private Piece creerPiece() {
        int id = Integer.parseInt(fieldId.getText());
        String nom = fieldNom.getText().trim();
        double prix = Double.parseDouble(fieldPrix.getText());
        int stock = Integer.parseInt(fieldStock.getText());
        return new Piece(id, nom, prix, stock);
    }

    private boolean validerFormulaire() {
        StringBuilder erreurs = new StringBuilder();
        
        if (fieldNom.getText().trim().isEmpty()) {
            erreurs.append("- Le nom est obligatoire\n");
        }
        if (fieldPrix.getText().trim().isEmpty()) {
            erreurs.append("- Le prix est obligatoire\n");
        } else {
            try {
                double prix = Double.parseDouble(fieldPrix.getText());
                if (prix < 0) {
                    erreurs.append("- Le prix doit être positif\n");
                }
            } catch (NumberFormatException e) {
                erreurs.append("- Le prix doit être un nombre valide\n");
            }
        }
        if (fieldStock.getText().trim().isEmpty()) {
            erreurs.append("- La quantité est obligatoire\n");
        } else {
            try {
                int stock = Integer.parseInt(fieldStock.getText());
                if (stock < 0) {
                    erreurs.append("- La quantité doit être positive\n");
                }
            } catch (NumberFormatException e) {
                erreurs.append("- La quantité doit être un nombre entier valide\n");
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
