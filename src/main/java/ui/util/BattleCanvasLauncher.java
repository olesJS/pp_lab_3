package ui.util;

import battle.BattleManager;
import droids.Droid;
import arena.Arena;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ui.controller.BattleCanvasController;
import ui.controller.TeamBattleCanvasController;

import java.io.IOException;
import java.util.ArrayList;

public class BattleCanvasLauncher {

    public static void launchOneOnOne(Stage stage, Droid d1, Droid d2, Arena arena) {
        try {
            FXMLLoader loader = new FXMLLoader(BattleCanvasLauncher.class.getResource("/ui/BattleCanvas.fxml"));
            Parent root = loader.load();
            BattleCanvasController canvasController = loader.getController();

            canvasController.setupArena(arena, d1, d2);

            BattleManager manager = new BattleManager();
            manager.setVisualiser(canvasController);
            manager.startOneOnOne(d1, d2, arena);

            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void launchTeamBattle(Stage stage, ArrayList<Droid> teamA, ArrayList<Droid> teamB, Arena arena, int roundsNumber) throws Exception {
        FXMLLoader loader = new FXMLLoader(BattleCanvasLauncher.class.getResource("/ui/TeamBattleCanvas.fxml"));
        Parent root = loader.load();

        TeamBattleCanvasController controller = loader.getController();

        BattleManager manager = new BattleManager();
        manager.setVisualiser(controller);
        manager.startTeamBattle(roundsNumber, teamA, teamB, arena);

        stage.setTitle("Командна битва");
        stage.setScene(new Scene(root));
        stage.show();
    }
}
