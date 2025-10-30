package battle;

import javafx.animation.PauseTransition;
import javafx.util.Duration;

import arena.Arena;
import droids.*;
import storage.BattleLogger;
import storage.Logger;
import ui.controller.BattleVisualiser;
import ui.controller.TeamBattleCanvasController;

import java.util.*;
import java.util.function.*;
import java.util.stream.*;

public class TeamBattle {
    private final Random random = new Random();

    private final ArrayList<Droid> teamA;
    private final ArrayList<Droid> teamB;

    private Logger logger = new BattleLogger();
    private BattleVisualiser visualiser = null;
    private Arena arena = null;

    public TeamBattle(ArrayList<Droid> teamA, ArrayList<Droid> teamB) {
        this.teamA = teamA;
        this.teamB = teamB;
    }

    public void setVisualiser(BattleVisualiser visualiser) { // For UI
        this.visualiser = visualiser;
    }

    public void setArena(Arena arena) {
        this.arena = arena;
    }

    public void setLogger(Logger logger) {
        this.logger = logger;
    }

    // Бій на вибуття (консольна версія)
    public void fightUntilElimination(String filepath) {
        System.out.println("\u001B[32m-- Командний бій: на вибуття --\u001B[0m");
        logger.log("-- Командний бій: на вибуття --");

        int round = 1;

        while (isTeamAlive(teamA) && isTeamAlive(teamB)) {
            logger.log("Раунд " + round);
            System.out.printf("\u001B[32mРаунд %d\u001B[0m\n\n", round++);

            executeRound(teamA, teamB);
            if (isTeamAlive(teamB)) {
                executeRound(teamB, teamA);
            }

            logTeamStatus();
            printTeamStatus();
            System.out.println("-------------------------");
        }

        String winner = isTeamAlive(teamA) ? "\u001B[31mКоманда A\u001B[0m" : "\u001B[34mКоманда B\u001B[0m";
        System.out.printf("Перемогла %s%n", winner);
        logger.log("Перемогла " + winner);
        logger.saveToFile(filepath);
    }

    private void executeRound(ArrayList<Droid> attackingTeam, ArrayList<Droid> targetTeam) {
        Droid attackerA = getRandomAliveDroid(attackingTeam);

        if (attackerA instanceof MedicDroid medicA) {
            Droid ally = getLowestHealthAlly(attackingTeam, medicA);

            if (ally != null && ally != medicA) {
                medicA.heal(ally);
            }
        } else if (attackerA instanceof StrategistDroid strategistA) {
            Droid ally = getLowestDamageAlly(attackingTeam, strategistA);

            if (ally != null && ally != strategistA) {
                strategistA.buff(ally);
            }
        }

        Droid targetB = getRandomAliveDroid(targetTeam);
        attackerA.attack(targetB);
        logger.log(attackerA.getName() + " атакує " + targetB.getName() + " [" + targetB.getHealth() + " HP]");
    }

    // Бій на вибуття (UI версія)
    public void fightUntilEliminationVisualised(String filepath) {
        logger.log("-- Командний бій: на вибуття --");

        if (visualiser != null) {
            visualiser.setupArena(arena, teamA, teamB);
        }

        runNextRoundVisualised(filepath, 1);
    }

    private void runNextRoundVisualised(String filepath, int round) {
        if (!isTeamAlive(teamA) || !isTeamAlive(teamB)) {
            String winner = isTeamAlive(teamA) ? "Команда A" : "Команда B";
            logger.log("Перемогла " + winner);
            logger.saveToFile(filepath);
            visualiser.showMessage("🏆 Перемогла " + winner);
            return;
        }

        logger.log("Раунд " + round);
        visualiser.showMessage("Раунд " + round);

        executeRoundVisualised(teamA, teamB);

        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(e -> {
            if (isTeamAlive(teamB)) {
                executeRoundVisualised(teamB, teamA);

                PauseTransition pause2 = new PauseTransition(Duration.seconds(3));
                pause2.setOnFinished(ev -> runNextRoundVisualised(filepath, round + 1));
                pause2.play();
            } else {
                runNextRoundVisualised(filepath, round + 1);
            }
        });
        pause.play();
    }

    private void executeRoundVisualised(ArrayList<Droid> attackingTeam, ArrayList<Droid> targetTeam) {
        Droid attacker = getRandomAliveDroid(attackingTeam);

        if (attacker instanceof MedicDroid medic) {
            Droid ally = getLowestHealthAlly(attackingTeam, medic);
            if (ally != null && ally != medic) {
                visualiser.showHeal(medic, ally);

                PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
                pause.setOnFinished(e -> {
                    medic.heal(ally);
                });
                visualiser.updateHP(ally, ally.getHealth(), ally.getMaxHealth());
                pause.play();
                return;
            }
        }

        if (attacker instanceof StrategistDroid strategist) {
            Droid ally = getLowestDamageAlly(attackingTeam, strategist);
            if (ally != null && ally != strategist) {
                visualiser.showBuff(strategist, ally);

                PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
                pause.setOnFinished(e -> strategist.buff(ally));
                pause.play();
                return;
            }
        }

        Droid target = getRandomAliveDroid(targetTeam);

        visualiser.showAttack(attacker, target);

        PauseTransition attackPause = new PauseTransition(Duration.seconds(1.5));
        attackPause.setOnFinished(e -> {
            attacker.attack(target);
            visualiser.updateHP(target, target.getHealth(), target.getMaxHealth());

            if (!target.isAlive()) {
                visualiser.showDeathEffect(target);
            }

            logger.log(attacker.getName() + " атакує " + target.getName() + " [" + target.getHealth() + " HP]");
        });
        attackPause.play();
    }

    // Бій на кільксть раундів (консольна версія)
    public void fightFixedRounds(int roundsNumber, String filepath) {
        System.out.printf("\n\u001B[32m-- Командний бій: %d раундів --\u001B[0m%n", roundsNumber);
        logger.log("-- Командний бій: " + roundsNumber + " раундів --");

        int round = 1;
        int damageA = 0;
        int damageB = 0;

        while (round <= roundsNumber && (isTeamAlive(teamA) || isTeamAlive(teamB))) {
            logger.log("Раунд " + round);
            System.out.printf("\u001B[32mРаунд %d%n\u001B[0m", round++);

            damageA += executeAttack(teamA, teamB);
            damageB += executeAttack(teamB, teamA);

            logTeamStatus();
            printTeamDamageStatus(damageA, damageB);
            System.out.println("-------------------------");
        }

        logger.log("Загальний урон: Команда A — " + damageA + " | Команда B — " + damageB);
        System.out.printf("Загальний урон: \u001B[31mКоманда A — %d \u001B[0m| \u001B[34mКоманда B — %d%n\u001B[0m", damageA, damageB);

        if (damageA > damageB) {
            System.out.println("\u001B[31mПеремогла команда A\u001B[0m");
            logger.log("Перемогла команда A");
        } else if (damageB > damageA) {
            System.out.println("\u001B[34mПеремогла команда B\u001B[0m");
            logger.log("Перемогла команда B");
        } else {
            System.out.println("\u001B[33mНічия!\u001B[0m");
            logger.log("Нічия!");
        }

        logger.saveToFile(filepath);
    }

    private int executeAttack(ArrayList<Droid> attackingTeam, ArrayList<Droid> targetTeam) {
        if (!isTeamAlive(attackingTeam) || !isTeamAlive(targetTeam)) {
            return 0;
        }

        Droid attacker = getRandomAliveDroid(attackingTeam);

        if (attacker instanceof MedicDroid medicA) {
            Droid ally = getLowestHealthAlly(attackingTeam, medicA);

            if (ally != null && ally != medicA) {
                medicA.heal(ally);
            }
        } else if (attacker instanceof StrategistDroid strategistA) {
            Droid ally = getLowestDamageAlly(attackingTeam, strategistA);

            if (ally != null && ally != strategistA) {
                strategistA.buff(ally);
            }
        }

        Droid target = getRandomAliveDroid(targetTeam);

        int before = target.getHealth();
        attacker.attack(target);

        int result = Math.max(0, before - target.getHealth());
        target.resetHP();

        logger.log(attacker.getName() + " атакує " + target.getName() + " [" + result + " урону]");
        return result;
    }


    // Бій на кільксть раундів (UI версія)
    public void fightFixedRoundsVisualised(int roundsNumber, String filepath) {
        logger.log("-- Командний бій: " + roundsNumber + " раундів --");

        if (visualiser != null) {
            visualiser.setupArena(arena, teamA, teamB);
        }

        runFixedRoundVisualised(filepath, roundsNumber, 1, 0, 0);
    }

    private void runFixedRoundVisualised(String filepath, int totalRounds, int currentRound, int damageA, int damageB) {
        if (currentRound > totalRounds || (!isTeamAlive(teamA) && !isTeamAlive(teamB))) {
            logger.log("Загальний урон: Команда A — " + damageA + " | Команда B — " + damageB);

            if (damageA > damageB) {
                logger.log("Перемогла команда A");
                visualiser.showMessage("🏆 Перемогла команда A");
            } else if (damageB > damageA) {
                logger.log("Перемогла команда B");
                visualiser.showMessage("🏆 Перемогла команда B");
            } else {
                logger.log("Нічия!");
                visualiser.showMessage("🤝 Нічия!");
            }

            logger.saveToFile(filepath);
            return;
        }

        logger.log("Раунд " + currentRound);
        visualiser.showMessage("Раунд " + currentRound);

        if (visualiser instanceof TeamBattleCanvasController controller) {
            controller.showRoundNumber(currentRound);
        }

        // команда A атакує
        executeAttackVisualised(teamA, teamB, damageAFromRound -> {

            // пауза перед атакою команди B
            PauseTransition pause1 = new PauseTransition(Duration.seconds(2.5));
            pause1.setOnFinished(e -> {

                // команда B атакує
                executeAttackVisualised(teamB, teamA, damageBFromRound -> {

                    int newDamageA = damageA + damageAFromRound;
                    int newDamageB = damageB + damageBFromRound;

                    visualiser.updateDamageStats(newDamageA, newDamageB);

                    // затримка між раундами
                    PauseTransition nextRoundPause = new PauseTransition(Duration.seconds(2));
                    nextRoundPause.setOnFinished(ev ->
                            runFixedRoundVisualised(filepath, totalRounds, currentRound + 1, newDamageA, newDamageB)
                    );
                    nextRoundPause.play();
                });
            });
            pause1.play();
        });
    }

    private void executeAttackVisualised(ArrayList<Droid> attackingTeam, ArrayList<Droid> targetTeam, Consumer<Integer> onAttackFinished) {

        if (!isTeamAlive(attackingTeam) || !isTeamAlive(targetTeam)) {
            onAttackFinished.accept(0);
            return;
        }

        Droid attacker = getRandomAliveDroid(attackingTeam);

        if (attacker instanceof MedicDroid medic) {
            Droid ally = getLowestHealthAlly(attackingTeam, medic);
            if (ally != null && ally != medic) {
                visualiser.showHeal(medic, ally);
                PauseTransition pause = new PauseTransition(Duration.seconds(2.5));
                pause.setOnFinished(e -> {
                    medic.heal(ally);
                    onAttackFinished.accept(0);
                });
                pause.play();
                return;
            }
        }

        if (attacker instanceof StrategistDroid strategist) {
            Droid ally = getLowestDamageAlly(attackingTeam, strategist);
            if (ally != null && ally != strategist) {
                visualiser.showBuff(strategist, ally);
                PauseTransition pause = new PauseTransition(Duration.seconds(2.5));
                pause.setOnFinished(e -> {
                    strategist.buff(ally);
                    onAttackFinished.accept(0);
                });
                pause.play();
                return;
            }
        }

        Droid target = getRandomAliveDroid(targetTeam);
        int before = target.getHealth();

        visualiser.showAttack(attacker, target);

        PauseTransition pause = new PauseTransition(Duration.seconds(2.5));
        pause.setOnFinished(e -> {
            attacker.attack(target);
            int result = Math.max(0, before - target.getHealth());
            target.resetHP();
            logger.log(attacker.getName() + " атакує " + target.getName() + " [" + result + " урону]");
            onAttackFinished.accept(result);
        });
        pause.play();
    }


    private Droid getRandomAliveDroid(ArrayList<Droid> team) {
        ArrayList<Droid> aliveDroids = team.stream()
                .filter(Droid::isAlive)
                .collect(Collectors.toCollection(ArrayList::new));

        return aliveDroids.get(random.nextInt(aliveDroids.size()));
    }

    private Droid getLowestHealthAlly(ArrayList<Droid> team, Droid exclude) {
        Droid lowest = null;

        for (Droid d : team) {
            if (d.isAlive() && d != exclude) {
                if (lowest == null || d.getHealth() < lowest.getHealth()) {
                    lowest = d;
                }
            }
        }

        return lowest;
    }

    private Droid getLowestDamageAlly(ArrayList<Droid> team, Droid exclude) {
        Droid weakest = null;

        for (Droid d : team) {
            if (d.isAlive() && d != exclude) {
                if (weakest == null || d.getDamage() < weakest.getDamage()) {
                    weakest = d;
                }
            }
        }

        return weakest;
    }

    private boolean isTeamAlive(ArrayList<Droid> team) {
        for (Droid d: team) {
            if (d.isAlive()) return true;
        }

        return false;
    }

    // Для боїв на вибивання
    private void printTeamStatus() {
        System.out.println("\n\u001B[33mСтатус команд:");

        System.out.println("\u001B[31mКоманда A:");
        teamA.forEach(d -> System.out.printf("  %s: %d HP%n", d.getName(), d.getHealth()));

        System.out.println("\u001B[34mКоманда B:");
        teamB.forEach(d -> System.out.printf("  %s: %d HP%n", d.getName(), d.getHealth()));
        System.out.print("\u001B[0m");
    }

    private void logTeamStatus() {
        logger.log("Статус команд:");
        teamA.forEach(d -> logger.log("  A: " + d.getName() + " [" + d.getHealth() + " HP]"));
        teamB.forEach(d -> logger.log("  B: " + d.getName() + " [" + d.getHealth() + " HP]"));
    }

    // Для боїв з фіксованою кількістю раундів
    private void printTeamDamageStatus(int damageA, int damageB) {
        System.out.println("\n\u001B[33mСтатус команд:");

        System.out.printf("\u001B[31mКоманда A завдала сумарно %d урону\n", damageA);
        logger.log("Команда A завдала сумарно" + damageA + " урону");

        System.out.printf("\u001B[34mКоманда B завдала сумарно %d урону\u001B[0m\n", damageB);
        logger.log("Команда B завдала сумарно" + damageB + " урону");
    }
}
