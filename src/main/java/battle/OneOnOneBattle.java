package battle;

import arena.Arena;
import droids.Droid;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import storage.BattleLogger;
import storage.Logger;
import ui.controller.BattleVisualiser;

public class OneOnOneBattle {
    private final Droid droid1;
    private final Droid droid2;

    private Logger logger = new BattleLogger();
    private BattleVisualiser visualiser = null;
    private Arena arena = null;

    public OneOnOneBattle(Droid d1, Droid d2) {
        this.droid1 = d1;
        this.droid2 = d2;
    }

    public void setLogger(Logger logger) {
        this.logger = logger;
    }

    public void setVisualiser(BattleVisualiser visualiser) {
        this.visualiser = visualiser;
    }

    public void setArena(Arena arena) {
        this.arena = arena;
    }

    // Консольний режим
    public void fightConsole(String filepath) {
        System.out.println("\u001B[32m-- Бій 1 на 1 --\u001B[0m");
        logger.log("-- Бій 1 на 1 --");

        int round = 1;

        while (droid1.isAlive() && droid2.isAlive()) {
            logger.log("Раунд " + round);
            System.out.printf("\u001B[32mРаунд %d\n\n\u001B[0m", round++);

            droid1.attack(droid2);
            logger.log(droid1.getName() + " атакує " + droid2.getName() + " [" + droid2.getHealth() + " HP залишилось]");

            if (droid2.isAlive()) {
                droid2.attack(droid1);
                logger.log(droid2.getName() + " атакує " + droid1.getName() + " [" + droid1.getHealth() + " HP залишилось]");
            }

            System.out.printf("\n\u001B[31m%s: %d HP\u001B[0m | \u001B[34m%s: %d HP%n\u001B[0m",
                    droid1.getName(), droid1.getHealth(),
                    droid2.getName(), droid2.getHealth());
            logger.log(String.format("Статус: %s [%d HP], %s [%d HP]", droid1.getName(), droid1.getHealth(), droid2.getName(), droid2.getHealth()));
            System.out.println("-------------------------");
        }

        Droid winner;

        if (droid1.isAlive()) {
            winner = droid1;
            System.out.printf("Переможець: \u001B[31m%s \u001B[0m%n", winner.getName());
        } else {
            winner = droid2;
            System.out.printf("Переможець: \u001B[34m%s \u001B[0m%n", winner.getName());
        }

        logger.log("Переможець: " + winner.getName());
        logger.saveToFile(filepath);
    }

    public void fightVisualised(String filepath) {
        logger.log("-- Бій 1 на 1 --");
        if (visualiser != null) {
            visualiser.setupArena(arena, droid1, droid2);
        }
        playRound(1, filepath);
    }

    // For UI-version
    private void playRound(int round, String filepath) {
        if (!droid1.isAlive() || !droid2.isAlive()) {
            visualiser.showDeathEffect(droid1);
            endBattle(filepath);
            return;
        }

        logger.log("Раунд " + round);
        visualiser.showMessage("Раунд " + round);
        visualiser.showAttack(droid1, droid2);

        PauseTransition pause1 = new PauseTransition(Duration.seconds(2.1));
        pause1.setOnFinished(e -> {
            droid1.attack(droid2);
            logger.log(droid1.getName() + " атакує " + droid2.getName() + " [" + droid2.getHealth() + " HP]");

            visualiser.updateHP(droid1, droid1.getHealth(), droid1.getMaxHealth()
                    , droid2, droid2.getHealth(), droid2.getMaxHealth());

            if (!droid2.isAlive()) {
                visualiser.showDeathEffect(droid2);
                endBattle(filepath);
                return;
            }

            visualiser.showAttack(droid2, droid1);
            PauseTransition pause2 = new PauseTransition(Duration.seconds(1.6));
            pause2.setOnFinished(ev -> {
                droid2.attack(droid1);
                logger.log(droid2.getName() + " атакує " + droid1.getName() + " [" + droid1.getHealth() + " HP]");

                visualiser.updateHP(droid1, droid1.getHealth(), droid1.getMaxHealth()
                        , droid2, droid2.getHealth(), droid2.getMaxHealth());

                PauseTransition nextRound = new PauseTransition(Duration.seconds(2));
                nextRound.setOnFinished(evt -> playRound(round + 1, filepath));
                nextRound.play();
            });
            pause2.play();
        });
        pause1.play();
    }

    private void endBattle(String filepath) {
        Droid winner = droid1.isAlive() ? droid1 : droid2;
        logger.log("Переможець: " + winner.getName());
        visualiser.showVictory(winner);
        logger.saveToFile(filepath);
    }
}
