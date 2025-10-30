package arena;

import droids.*;

public class ForestArena implements Arena {
    String name = "Forest";

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public void applyArenaEffect(Droid droid) {
        if (droid instanceof AssaultDroid) {
            droid.setDamage(70); // Штурмовики: - демедж =70 (+20)
            return;
        }

        if (droid instanceof StrategistDroid) {
            ((StrategistDroid) droid).setBuffChance(0.6); // Стратеги - шанс бафу збільшується до =60% (+10%)
            return;
        }
    }
}
