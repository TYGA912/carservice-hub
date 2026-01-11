package ma.emsi.carservicehub.utils;

import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Utility class for exporting data to CSV files.
 */
public class ExportHelper {

    /**
     * Export table data to CSV file.
     * @param stage The JavaFX stage for file chooser dialog
     * @param table The TableView to export
     * @param defaultFilename Default filename for the export
     * @param headers Column headers for the CSV file
     * @param dataExtractor Function to extract row data from each item
     * @param <T> Type of items in the table
     * @return true if export was successful, false otherwise
     */
    public static <T> boolean exportToCSV(Stage stage, TableView<T> table, String defaultFilename,
                                          String[] headers, CSVRowExtractor<T> dataExtractor) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter en CSV");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv")
        );
        fileChooser.setInitialFileName(defaultFilename);

        File file = fileChooser.showSaveDialog(stage);
        if (file == null) {
            return false; // User cancelled
        }

        try (FileWriter writer = new FileWriter(file)) {
            // Write headers
            writer.append(String.join(",", headers));
            writer.append("\n");

            // Write data rows
            ObservableList<T> items = table.getItems();
            for (T item : items) {
                String[] rowData = dataExtractor.extractRow(item);
                // Escape commas and quotes in data
                for (int i = 0; i < rowData.length; i++) {
                    if (i > 0) writer.append(",");
                    String value = rowData[i] != null ? rowData[i] : "";
                    if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
                        value = "\"" + value.replace("\"", "\"\"") + "\"";
                    }
                    writer.append(value);
                }
                writer.append("\n");
            }

            writer.flush();
            return true;
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur d'export");
            alert.setHeaderText("Impossible d'exporter le fichier");
            alert.setContentText("Erreur: " + e.getMessage());
            alert.showAndWait();
            return false;
        }
    }

    /**
     * Export a list of data to CSV file (simpler version).
     * @param stage The JavaFX stage for file chooser dialog
     * @param data List of data items to export
     * @param defaultFilename Default filename for the export
     * @param headers Column headers for the CSV file
     * @param dataExtractor Function to extract row data from each item
     * @param <T> Type of items in the list
     * @return true if export was successful, false otherwise
     */
    public static <T> boolean exportListToCSV(Stage stage, List<T> data, String defaultFilename,
                                              String[] headers, CSVRowExtractor<T> dataExtractor) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter en CSV");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv")
        );
        fileChooser.setInitialFileName(defaultFilename);

        File file = fileChooser.showSaveDialog(stage);
        if (file == null) {
            return false; // User cancelled
        }

        try (FileWriter writer = new FileWriter(file)) {
            // Write headers
            writer.append(String.join(",", headers));
            writer.append("\n");

            // Write data rows
            for (T item : data) {
                String[] rowData = dataExtractor.extractRow(item);
                // Escape commas and quotes in data
                for (int i = 0; i < rowData.length; i++) {
                    if (i > 0) writer.append(",");
                    String value = rowData[i] != null ? rowData[i] : "";
                    if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
                        value = "\"" + value.replace("\"", "\"\"") + "\"";
                    }
                    writer.append(value);
                }
                writer.append("\n");
            }

            writer.flush();
            return true;
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur d'export");
            alert.setHeaderText("Impossible d'exporter le fichier");
            alert.setContentText("Erreur: " + e.getMessage());
            alert.showAndWait();
            return false;
        }
    }

    /**
     * Generate default filename with timestamp.
     * @param prefix Filename prefix
     * @return Filename with timestamp
     */
    public static String generateFilename(String prefix) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        return prefix + "_" + LocalDateTime.now().format(formatter) + ".csv";
    }

    /**
     * Functional interface for extracting row data from an item.
     */
    @FunctionalInterface
    public interface CSVRowExtractor<T> {
        String[] extractRow(T item);
    }
}
