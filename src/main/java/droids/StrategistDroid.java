package droids;

import java.util.Random;
import storage.BattleLogger;

public class StrategistDroid extends Droid {
    private double buffChance = 0.5;

    private final Random random = new Random();
    private final BattleLogger logger = new BattleLogger();

    public StrategistDroid(String name) {
        super(name, 150, 20);
        this.type = "5";
    }

    @Override
    public String getStringType() {
        return "Стратег";
    }

    public String getTypeName() {
        return this.getClass().getSimpleName();
    }

    public void setBuffChance(double newBuffChance) {
        this.buffChance = newBuffChance;
    }

    public void buff(Droid friendlyDroid) {
        if (!friendlyDroid.isAlive()) {
            System.out.printf("%s (Strategist) не підсилює — дружній дроїд мертвий%n", name);
            return;
        }

        if (random.nextDouble() < buffChance) {
            friendlyDroid.damage += 15;

            System.out.printf("%s підсилює %s: +%d до урону%n", name, friendlyDroid.getName(), this.damage);
            logger.log(this.getName() + " підсилює " + friendlyDroid.getName() + " [" + friendlyDroid.getDamage() + " урон]");
        } else {
            System.out.printf("%s не може підсилити дружнього дроїда цього раунду%n", name);
            logger.log(this.getName() + " не може підсилити дружнього дроїда цього раунду");
        }
    }

    @Override
    public void attack(Droid targetDroid) {
        System.out.printf("%s атакує %s. Завдано %d урону%n", name, targetDroid.getName(), damage);
        targetDroid.takeDamage(damage);
    }
}
