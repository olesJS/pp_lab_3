package droids;

import java.util.Random;

public class SniperDroid extends Droid {
    private double criticalChance = 0.3; // 30%
    private final Random random = new Random();

    public SniperDroid(String name) {
        super(name, 180, 60);
        this.type = "3";
    }

    @Override
    public String getStringType() {
        return "Снайпер";
    }

    public String getTypeName() {
        return this.getClass().getSimpleName();
    }

    public void setCriticalChance(double newCriticalChance) {
        this.criticalChance = newCriticalChance;
    }

    @Override
    public void attack(Droid targetDroid) {
        int actualDamage = this.damage;

        if (random.nextDouble() < criticalChance) {
            actualDamage *= 2;
            System.out.printf("%s виконує критичний постріл! %s отримує %d урону%n", name, targetDroid.getName(), actualDamage);
        } else {
            System.out.printf("%s стріляє в %s. Завдано %d урону%n", name, targetDroid.getName(), actualDamage);
        }

        targetDroid.takeDamage(actualDamage);
    }
}
