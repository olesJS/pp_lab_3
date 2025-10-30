package droids;

import java.util.Random;
import storage.BattleLogger;

public class MedicDroid extends Droid {
    private int energy = 100;
    private final int healPower = 40;
    private final int healCost = 30;
    private double healChance = 0.4;

    private final Random random = new Random();
    private final BattleLogger logger = new BattleLogger();

    public MedicDroid(String name) {
        super(name, 220, 15);
        this.type = "4";
    }

    @Override
    public String getStringType() {
        return "Медик";
    }

    public String getTypeName() {
        return this.getClass().getSimpleName();
    }

    public void setHealChance(double newHealChance) {
        this.healChance = newHealChance;
    }

    public void heal(Droid friendlyDroid) {

        if (this.energy >= this.healCost && friendlyDroid.isAlive() && random.nextDouble() < healChance) {
            friendlyDroid.health += this.healPower;
            this.energy -= this.healCost;

            System.out.printf("%s лікує %s на %d HP. Залишилось енергії: %d%n", name, friendlyDroid.getName(), healPower, energy);
            logger.log(this.getName() + " лікує " + friendlyDroid.getName() + " [" + friendlyDroid.getHealth() + " HP]");
        }

        logger.log(this.getName() + " не може полікувати " + friendlyDroid.getName() + " [" + friendlyDroid.getHealth() + " HP]");
    }

    @Override
    public void attack(Droid targetDroid) {
        System.out.printf("%s атакує %s. Завдано %d урону%n", name, targetDroid.getName(), damage);
        targetDroid.takeDamage(this.damage);
    }
}
