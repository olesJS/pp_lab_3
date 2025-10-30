package battle;

import arena.Arena;
import droids.Droid;
import java.util.ArrayList;

import storage.BattleLogger;
import ui.controller.BattleVisualiser;
import ui.controller.TeamBattleCanvasController;
import util.InputHelper;

public class BattleManager {
    private BattleVisualiser visualiser = null;

    public void setVisualiser(BattleVisualiser visualiser) {
        this.visualiser = visualiser;  // UI -> visualiser | Console -> null
    }

    public void startOneOnOne(Droid d1, Droid d2, Arena arena) {
        OneOnOneBattle battle = new OneOnOneBattle(d1, d2);
        battle.setLogger(new BattleLogger());
        battle.setArena(arena);

        String filepath;
        if (visualiser != null) {
            filepath = "/Users/oleksii0305/Desktop/course2/PP/lab_3/lab_3/untitled1/src/main/resources/battle_1v1_log.txt";
        } else {
            filepath = InputHelper.readString("Вкажіть шлях до файлу для збереження логу (Enter — для стандартного): ").trim();
            if (filepath.isEmpty()) {
                filepath = "/Users/oleksii0305/Desktop/course2/PP/lab_3/lab_3/untitled1/src/main/resources/battle_1v1_log.txt";
            }
        }

        if (visualiser != null) {
            battle.setVisualiser(visualiser);
            battle.fightVisualised(filepath);
        } else {
            battle.fightConsole(filepath);
        }
    }

    // roundsNumber: 0 - Until elimination. More than 0 - Fixed rounds
    public void startTeamBattle(int roundsNumber, ArrayList<Droid> teamA, ArrayList<Droid> teamB, Arena arena) {
        TeamBattle battle = new TeamBattle(teamA, teamB);
        battle.setArena(arena);

        String filepath;

        if (visualiser != null) {
            filepath = "/Users/oleksii0305/Desktop/course2/PP/lab_3/lab_3/untitled1/src/main/resources/team_battle_log.txt"; // дефолтний файл
        } else {
            filepath = InputHelper.readNonEmptyString("Вкажіть шлях до файлу для збереження логу (\"st\" — для стандартного): ").trim();
            if (filepath.equalsIgnoreCase("st")) {
                filepath = "/Users/oleksii0305/Desktop/course2/PP/lab_3/lab_3/untitled1/src/main/resources/team_battle_log.txt"; // дефолтний файл
            }
        }

        if (roundsNumber == 0) {
            if (visualiser != null) {
                battle.setVisualiser(visualiser);
                battle.fightUntilEliminationVisualised(filepath);
            } else {
                battle.fightUntilElimination(filepath);
            }
        } else {
            if (visualiser != null) {
                battle.setVisualiser(visualiser);
                battle.fightFixedRoundsVisualised(roundsNumber, filepath);

                if (visualiser instanceof TeamBattleCanvasController controller) {
                    controller.setDamageStatsVisible(true); // показати тільки якщо фіксовані раунди
                }
            } else {
                battle.fightFixedRounds(roundsNumber, filepath);
            }
        }
    }
}
