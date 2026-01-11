package ma.emsi.carservicehub.controllers;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import ma.emsi.carservicehub.models.Mecanicien;
import ma.emsi.carservicehub.services.StatistiqueService;
import ma.emsi.carservicehub.services.impl.StatistiqueServiceImpl;
import ma.emsi.carservicehub.utils.SceneManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class StatistiqueController {

    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;
    @FXML private Label labelTotalReparations;
    @FXML private Label labelCoutTotal;
    @FXML private Label labelRevenus;
    @FXML private PieChart pieChartEtat;
    @FXML private TableView<Map.Entry<Mecanicien, Long>> tableClassement;
    @FXML private TableColumn<Map.Entry<Mecanicien, Long>, Integer> colRang;
    @FXML private TableColumn<Map.Entry<Mecanicien, Long>, String> colMecanicien;
    @FXML private TableColumn<Map.Entry<Mecanicien, Long>, Long> colNbInterventions;

    private final StatistiqueService statistiqueService = new StatistiqueServiceImpl();
    private ObservableList<Map.Entry<Mecanicien, Long>> classementList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        dateDebut.setValue(LocalDate.now().minusMonths(1));
        dateFin.setValue(LocalDate.now());
        configurerTableau();
        actualiserStatistiques();
    }

    private void configurerTableau() {
        colRang.setCellValueFactory(param -> {
            int index = tableClassement.getItems().indexOf(param.getValue());
            return new SimpleIntegerProperty(index + 1).asObject();
        });
        colMecanicien.setCellValueFactory(param -> {
            Mecanicien m = param.getValue().getKey();
            return new SimpleStringProperty(m.getNom() + " " + m.getPrenom() + " - " + m.getSpecialite());
        });
        colNbInterventions.setCellValueFactory(param ->
                new SimpleLongProperty(param.getValue().getValue()).asObject());
    }

    @FXML
    private void retourAccueil() {
        SceneManager.getInstance().navigateTo("accueil");
    }

    @FXML
    private void actualiserStatistiques() {
        LocalDate debut = dateDebut.getValue() != null ? dateDebut.getValue() : LocalDate.now().minusMonths(1);
        LocalDate fin = dateFin.getValue() != null ? dateFin.getValue() : LocalDate.now();

        try {
            // Total réparations
            int totalRep = statistiqueService.getNombreReparationsParPeriode(debut, fin);
            labelTotalReparations.setText(String.valueOf(totalRep));

            // Coût total
            double coutTotal = statistiqueService.getCoutTotalReparations(debut, fin);
            labelCoutTotal.setText(String.format("%.2f DH", coutTotal));

            // Revenus
            double revenus = statistiqueService.getRevenusParPeriode(debut, fin);
            labelRevenus.setText(String.format("%.2f DH", revenus));

            // Graphique par état
            Map<String, Long> reparationsParEtat = statistiqueService.getReparationsParEtat();
            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
            reparationsParEtat.forEach((etat, count) -> {
                pieData.add(new PieChart.Data(etat + " (" + count + ")", count));
            });
            pieChartEtat.setData(pieData);

            // Classement mécaniciens
            List<Map.Entry<Mecanicien, Long>> classement = statistiqueService.getClassementMecaniciens();
            classementList.clear();
            classementList.addAll(classement);
            tableClassement.setItems(classementList);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
