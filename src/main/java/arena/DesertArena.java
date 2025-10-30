package arena;

import droids.*;

public class DesertArena implements Arena {
    String name = "Desert";

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public void applyArenaEffect(Droid droid) {
        droid.takeDamage(20); // -20 HP через втому

        if (droid instanceof AssaultDroid) {
            droid.setDamage(40); // Штурмовики: - демедж =40 (-10) - через важкість
            return;
        }

        if (droid instanceof SniperDroid) {
            ((SniperDroid) droid).setCriticalChance(0.4); // Снайпери: - шанс критичного пострілу = 40% (+10%)
            return;
        }

        if (droid instanceof MedicDroid) {
            ((MedicDroid) droid).setHealChance(0.3); // Медики - імовірність лікування зменшується до =30% (-10%)
            return;
        }
    }
}
