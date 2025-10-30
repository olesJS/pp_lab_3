package ui.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.event.ActionEvent;
import storage.DroidStorage;
import droids.*;
import ui.util.SceneLoader;

import java.util.*;

public class DroidSelectionController {

    @FXML
    private ComboBox<String> droidTypeCombo;

    @FXML
    private ListView<String> selectedDroidsList;

    private final ObservableList<String> displayList = FXCollections.observableArrayList();
    public static final ArrayList<Droid> selectedDroids = new ArrayList<>();

    private static final Map<String, String> typeToCode = Map.of(
            "Штурмовик", "1",
            "Танк", "2",
            "Снайпер", "3",
            "Медик", "4",
            "Стратег", "5"
    );

    @FXML
    public void initialize() {
        droidTypeCombo.setItems(FXCollections.observableArrayList(typeToCode.keySet()));
        selectedDroidsList.setItems(displayList);

        List<Droid> loaded = DroidStorage.loadDroids();
        for (Droid d : loaded) {
            selectedDroids.add(d);
            displayList.add(d.getName() + " (" + d.getStringType() + ")");
        }
    }

    @FXML
    private void handleAddDroid(ActionEvent event) {
        String typeName = droidTypeCombo.getValue();
        if (typeName == null) return;

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Назва дроїда");
        dialog.setHeaderText("Введіть назву нового дроїда:");
        dialog.setContentText("Назва:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (name.isBlank() || nameExists(name)) return;

            Droid droid = switch (typeName) {
                case "Штурмовик" -> new AssaultDroid(name);
                case "Танк" -> new TankDroid(name);
                case "Снайпер" -> new SniperDroid(name);
                case "Медик" -> new MedicDroid(name);
                case "Стратег" -> new StrategistDroid(name);
                default -> null;
            };

            if (droid != null) {
                DroidStorage.saveDroid(droid);
                selectedDroids.add(droid);
                displayList.add(name + " (" + typeName + ")");
            }
        });
    }

    @FXML
    private void handleDeleteDroid(ActionEvent event) {
        int index = selectedDroidsList.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            Droid droid = selectedDroids.get(index);
            String name = droid.getName();

            // Видалити з файлу
            DroidStorage.deleteDroidByName(name);

            // Видалити з UI і логіки
            selectedDroids.remove(index);
            displayList.remove(index);
        }
    }

    private boolean nameExists(String name) {
        return selectedDroids.stream().anyMatch(d -> d.getName().equalsIgnoreCase(name));
    }

    @FXML
    private void handleStartBattle(ActionEvent event) {
        SceneLoader.loadScene(event, "/ui/BattleModeSelection.fxml");
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneLoader.loadScene(event, "/ui/MainMenu.fxml");
    }
}
