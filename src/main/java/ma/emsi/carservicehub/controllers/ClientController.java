package ma.emsi.carservicehub.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import ma.emsi.carservicehub.models.Client;

public class ClientController {

    @FXML
    private TableView<Client> tableClients;

    @FXML
    private TableColumn<Client, Integer> colId;

    @FXML
    private TableColumn<Client, String> colNom;

    @FXML
    private TableColumn<Client, String> colPrenom;

    @FXML
    private TableColumn<Client, String> colTelephone;

    @FXML
    private TableColumn<Client, String> colEmail;

    @FXML
    private void ajouterClient() {
        System.out.println("Bouton Ajouter cliqué");
    }
}
