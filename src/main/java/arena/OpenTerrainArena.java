package arena;

import droids.*;

public class OpenTerrainArena implements Arena {
    String name = "Field";

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void applyArenaEffect(Droid droid) {
        if (droid instanceof SniperDroid) {
            ((SniperDroid) droid).setCriticalChance(0.45); // Снайпери: - шанс критичного пострілу = 45% (+15%)
            return;
        }

        if (droid instanceof TankDroid) {
            ((TankDroid) droid).setArmor(20); // Танки - броня зменшується до =20 (-10)
            return;
        }

        if (droid instanceof MedicDroid) {
            ((MedicDroid) droid).setHealChance(0.2); // Медики - імовірність лікування зменшується до =20% (-20%)
            return;
        }
    }
}
