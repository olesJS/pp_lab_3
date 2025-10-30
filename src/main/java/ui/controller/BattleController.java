package ui.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.event.ActionEvent;
import ui.util.SceneLoader;
import droids.Droid;
import battle.*;

import java.util.ArrayList;
import java.util.List;

public class BattleController {

    @FXML
    private Label battleStatusLabel;

    @FXML
    private TextArea battleLogArea;

    @FXML
    private ComboBox<String> battleModeCombo;

    @FXML
    public void initialize() {
        battleModeCombo.setItems(FXCollections.observableArrayList("1v1", "Team", "Elimination"));
        battleModeCombo.setValue("1v1"); // за замовчуванням
    }

    @FXML
    private void handleStartBattle(ActionEvent event) {
        battleStatusLabel.setText("Battle in progress...");
        battleLogArea.clear();

        ArrayList<Droid> droids = DroidSelectionController.selectedDroids;
        String mode = battleModeCombo.getValue();
        List<String> log = new ArrayList<>();

        switch (mode) {
            case "1v1" -> {
                OneOnOneBattle battle = new OneOnOneBattle(droids.get(0), droids.get(1));
            }

        }

        for (String line : log) {
            battleLogArea.appendText(line + "\n");
        }

        battleStatusLabel.setText("Battle finished!");
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneLoader.loadScene(event, "/ui/DroidSelection.fxml");
    }
}
