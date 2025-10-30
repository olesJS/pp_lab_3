package ui.controller;

import arena.Arena;
import droids.Droid;
import java.util.List;

public interface BattleVisualiser {
    // Одиночний режим
    default void setupArena(Arena arena, Droid droidA, Droid droidB) {}
    default void updateHP(Droid droidA, double hpA, double maxA, Droid droidB, double hpB, double maxB) {}

    // Командний режим
    default void setupArena(Arena arena, List<Droid> teamA, List<Droid> teamB) {}
    default void updateHP(Droid droid, double hp, double maxHp) {}

    // Спільні методи
    default void showAttack(Droid attacker, Droid target) {}
    default void showHeal(Droid healer, Droid target) {}
    default void showBuff(Droid strategist, Droid target) {}
    default void showVictory(Droid winner) {}
    default void showMessage(String message) {}
    default void updateDamageStats(int newDamageA, int newDamageB) {}
    default void showDeathEffect(Droid deadDroid) {}
}
