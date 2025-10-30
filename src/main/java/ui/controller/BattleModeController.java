package ui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.event.ActionEvent;
import ui.util.SceneLoader;

public class BattleModeController {

    @FXML
    private RadioButton oneOnOneRadio;

    @FXML
    private RadioButton eliminationRadio;

    @FXML
    private RadioButton fixedRoundsRadio;

    private final ToggleGroup modeGroup = new ToggleGroup();

    @FXML
    public void initialize() {
        oneOnOneRadio.setToggleGroup(modeGroup);
        eliminationRadio.setToggleGroup(modeGroup);
        fixedRoundsRadio.setToggleGroup(modeGroup);
        oneOnOneRadio.setSelected(true); // за замовчуванням
    }

    public static String selectedMode = "1v1"; // default

    @FXML
    private void handleNext(ActionEvent event) {
        if (oneOnOneRadio.isSelected()) {
            selectedMode = "1v1";
        } else if (eliminationRadio.isSelected()) {
            selectedMode = "elimination";
        } else if (fixedRoundsRadio.isSelected()) {
            selectedMode = "fixed";
        }

        SceneLoader.loadScene(event, "/ui/BattleSetup.fxml");
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneLoader.loadScene(event, "/ui/DroidSelection.fxml");
    }
}
