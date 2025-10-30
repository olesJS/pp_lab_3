package ui.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.stage.Stage;
import ui.util.SceneLoader;

public class MainMenuController {

    @FXML
    private void handleStartBattle(ActionEvent event) {
        System.out.println("Start Battle clicked");
        SceneLoader.loadScene(event, "/ui/DroidSelection.fxml");
    }

    @FXML
    private void handleExit(ActionEvent event) {
        Stage stage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
