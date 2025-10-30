package util;

import droids.*;

public class DroidFactory {
    public static Droid createDroid(String type, String name) {
        return switch (type.toLowerCase()) {
            case "1" -> new AssaultDroid(name);
            case "2" -> new TankDroid(name);
            case "3" -> new SniperDroid(name);
            case "4" -> new MedicDroid(name);
            case "5" -> new StrategistDroid(name);
            default -> null;
        };
    }

    public static void listAvailableDroidTypes() {
        System.out.println("Доступні типи дроїдів:");
        System.out.println("1. штурмовик");
        System.out.println("2. танк");
        System.out.println("3. снайпер");
        System.out.println("4. медик");
        System.out.println("5. стратег");
    }
}
