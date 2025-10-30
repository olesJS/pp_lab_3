package arena;

import droids.*;

public class ClosedTerrainArena implements Arena {
    String name = "City";

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public void applyArenaEffect(Droid droid) {
        if (droid instanceof SniperDroid) {
            ((SniperDroid) droid).setCriticalChance(0.15); // Снайпери: - шанс критичного пострілу = 15% (-15%)
            return;
        }

        if (droid instanceof MedicDroid) {
            ((MedicDroid) droid).setHealChance(0.6); // Медики - імовірність лікування зменшується до =60% (+20%)
            return;
        }

        if (droid instanceof StrategistDroid) {
            ((StrategistDroid) droid).setBuffChance(0.7); // Стратеги - шанс бафу збільшується до =70% (+20%)
            return;
        }
    }
}
