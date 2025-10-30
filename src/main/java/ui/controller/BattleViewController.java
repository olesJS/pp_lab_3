package ui.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.event.ActionEvent;
import ui.util.SceneLoader;
import droids.Droid;
import arena.Arena;
import battle.*;
import ui.util.UILogger;

import java.util.ArrayList;
import java.util.List;

public class BattleViewController {

    @FXML
    private Label battleStatusLabel;

    @FXML
    private TextArea battleLogArea;

    // Дані, передані з BattleSetupController
    private static String mode;
    private static Droid d1, d2;
    private static List<Droid> teamA, teamB;
    private static Arena arena;
    private static int rounds;

    public static void prepareOneOnOne(Droid first, Droid second, Arena selectedArena) {
        mode = "1v1";
        d1 = first;
        d2 = second;
        arena = selectedArena;
    }

    public static void prepareTeamBattle(int roundCount, List<Droid> a, List<Droid> b, Arena selectedArena) {
        mode = (roundCount == 0) ? "elimination" : "fixed";
        rounds = roundCount;
        teamA = a;
        teamB = b;
        arena = selectedArena;
    }

    @FXML
    public void initialize() {
        battleStatusLabel.setText("Бій розпочато: " + mode);
        battleLogArea.clear();

        switch (mode) {
            case "1v1" -> runOneOnOne();
            case "elimination" -> runTeamElimination();
            case "fixed" -> runTeamFixedRounds();
        }

        battleStatusLabel.setText("Бій завершено");
    }

    private void runOneOnOne() {
        OneOnOneBattle battle = new OneOnOneBattle(d1, d2);
        UILogger logger = new UILogger(battleLogArea);
        battle.setLogger(logger);
    }

    private void runTeamElimination() {
        TeamBattle battle = new TeamBattle(new ArrayList<>(teamA), new ArrayList<>(teamB));
        UILogger logger = new UILogger(battleLogArea);
        battle.setLogger(logger);
    }

    private void runTeamFixedRounds() {
        TeamBattle battle = new TeamBattle(new ArrayList<>(teamA), new ArrayList<>(teamB));
        UILogger logger = new UILogger(battleLogArea);
        battle.setLogger(logger);
        battle.fightFixedRounds(rounds, "/Users/oleksii0305/Desktop/course2/PP/lab_3/lab_3/untitled1/src/main/resources/team_battle_log.txt");
    }

    @FXML
    private void handleStartBattle(ActionEvent event) {
        battleLogArea.clear();
        battleStatusLabel.setText("Бій розпочато: " + mode);

        switch (mode) {
            case "1v1" -> runOneOnOne();
            case "elimination" -> runTeamElimination();
            case "fixed" -> runTeamFixedRounds();
        }

        battleStatusLabel.setText("Перебіг бою");
    }

    @FXML
    private void handleBack(ActionEvent event) {
        SceneLoader.loadScene(event, "/ui/DroidSelection.fxml");
    }
}
