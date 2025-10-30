package ui.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.stage.Stage;

import droids.Droid;
import storage.DroidStorage;
import arena.*;
import ui.util.BattleCanvasLauncher;
import ui.util.SceneLoader;

import java.util.*;

public class BattleSetupController {

    @FXML
    private ListView<String> teamAList;

    @FXML
    private ListView<String> teamBList;

    @FXML
    private ListView<String> availableDroidsList;

    @FXML
    private ComboBox<String> arenaCombo;

    @FXML
    private TextField roundsField;

    @FXML
    private TextArea selectionLogArea;

    @FXML
    private Label roundsLabel;

    private final List<Droid> allDroids = DroidStorage.loadDroids();
    private final List<Droid> availableDroids = new ArrayList<>();
    private final List<Droid> teamA = new ArrayList<>();
    private final List<Droid> teamB = new ArrayList<>();
    private final List<Droid> selectedDroids = new ArrayList<>();

    private final Map<String, Arena> arenaMap = Map.of(
            "Відкрита місцевість", new OpenTerrainArena(),
            "Закрита місцевість", new ClosedTerrainArena(),
            "Лісова місцевість", new ForestArena(),
            "Пустеля", new DesertArena()
    );

    @FXML
    public void initialize() {
        String mode = BattleModeController.selectedMode;
        ObservableList<String> names = FXCollections.observableArrayList();

        for (Droid d : allDroids) {
            if (isAllowedInCurrentMode(d)) {
                availableDroids.add(d);
                names.add(d.getName() + " (" + d.getStringType() + ")");
            }
        }

        availableDroidsList.setItems(names);
        arenaCombo.setItems(FXCollections.observableArrayList(arenaMap.keySet()));
        arenaCombo.setValue("Відкрита місцевість");

        boolean showRounds = "fixed".equals(mode);
        roundsLabel.setVisible(showRounds);
        roundsField.setVisible(showRounds);
    }

    private boolean isAllowedInCurrentMode(Droid droid) {
        String mode = BattleModeController.selectedMode;
        String type = droid.getType();
        return !("1v1".equals(mode) && (type.equals("4") || type.equals("5")));
    }

    @FXML
    private void handleAddToTeamA(ActionEvent event) {
        int index = availableDroidsList.getSelectionModel().getSelectedIndex();

        if (index >= 0) {
            Droid selected = availableDroids.get(index);

            if ("1v1".equals(BattleModeController.selectedMode) && teamA.size() >= 1) {
                return;
            }

            if (!selectedDroids.contains(selected)) {
                Droid clone = cloneDroid(selected);
                teamA.add(clone);
                selectedDroids.add(selected);
                teamAList.getItems().add(clone.getName() + " (" + clone.getStringType() + ")");
                availableDroids.remove(index);
                availableDroidsList.getItems().remove(index);
                selectionLogArea.appendText("> Додано " + clone.getName() + " (" + clone.getStringType() + ") до команди A\n");
            }
        }
    }

    @FXML
    private void handleAddToTeamB(ActionEvent event) {
        int index = availableDroidsList.getSelectionModel().getSelectedIndex();

        if (index >= 0) {
            Droid selected = availableDroids.get(index);

            if ("1v1".equals(BattleModeController.selectedMode) && teamB.size() >= 1) {
                return;
            }

            if (!selectedDroids.contains(selected)) {
                Droid clone = cloneDroid(selected);
                teamB.add(clone);
                selectedDroids.add(selected);
                teamBList.getItems().add(clone.getName() + " (" + clone.getStringType() + ")");
                availableDroids.remove(index);
                availableDroidsList.getItems().remove(index);
                selectionLogArea.appendText("> Додано " + clone.getName() + " (" + clone.getStringType() + ") до команди B\n");
            }
        }
    }

    @FXML
    private void handleRemoveFromTeamA(javafx.scene.input.MouseEvent event) {
        if (event.getClickCount() == 2) {
            int index = teamAList.getSelectionModel().getSelectedIndex();
            if (index >= 0) {
                Droid removed = teamA.remove(index);
                teamAList.getItems().remove(index);
                selectedDroids.removeIf(d -> d.getName().equalsIgnoreCase(removed.getName()));
                availableDroids.add(removed);
                availableDroidsList.getItems().add(removed.getName() + " (" + removed.getStringType() + ")");
                selectionLogArea.appendText("> Видалено " + removed.getName() + " з команди A\n");
            }
        }
    }

    @FXML
    private void handleRemoveFromTeamB(javafx.scene.input.MouseEvent event) {
        if (event.getClickCount() == 2) {
            int index = teamBList.getSelectionModel().getSelectedIndex();
            if (index >= 0) {
                Droid removed = teamB.remove(index);
                teamBList.getItems().remove(index);
                selectedDroids.removeIf(d -> d.getName().equalsIgnoreCase(removed.getName()));
                availableDroids.add(removed);
                availableDroidsList.getItems().add(removed.getName() + " (" + removed.getStringType() + ")");
                selectionLogArea.appendText("> Видалено " + removed.getName() + " з команди B\n");
            }
        }
    }

    @FXML
    private void handleStartBattle(ActionEvent event) throws Exception {
        Arena arena = arenaMap.get(arenaCombo.getValue());

        teamA.forEach(arena::applyArenaEffect);
        teamB.forEach(arena::applyArenaEffect);

        String mode = BattleModeController.selectedMode;

        switch (mode) {
            case "1v1" -> {
                if (!teamA.isEmpty() && !teamB.isEmpty()) {
                    BattleViewController.prepareOneOnOne(teamA.get(0), teamB.get(0), arena);
                    BattleCanvasLauncher.launchOneOnOne(
                            ((Stage) ((Node) event.getSource()).getScene().getWindow()),
                            teamA.get(0),
                            teamB.get(0),
                            arena
                    );
                }
            }
            case "elimination" -> {
                if (!teamA.isEmpty() && !teamB.isEmpty()) {
                    BattleViewController.prepareTeamBattle(0, teamA, teamB, arena);
                    BattleCanvasLauncher.launchTeamBattle((Stage) ((Node) event.getSource()).getScene().getWindow()
                            , new ArrayList<>(teamA), new ArrayList<>(teamB), arena, 0);

                }
            }
            case "fixed" -> {
                if (!teamA.isEmpty() && !teamB.isEmpty()) {
                    int rounds = Integer.parseInt(roundsField.getText().trim());

                    BattleViewController.prepareTeamBattle(rounds, teamA, teamB, arena);
                    BattleCanvasLauncher.launchTeamBattle((Stage) ((Node) event.getSource()).getScene().getWindow()
                            , new ArrayList<>(teamA), new ArrayList<>(teamB), arena, rounds);
                }
            }
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneLoader.loadScene(event, "/ui/BattleModeSelection.fxml");
    }

    private Droid cloneDroid(Droid original) {
        return DroidStorage.create(original.getType(), original.getName());
    }
}
