package storage;

import droids.*;

import java.io.*;
import java.util.*;

public class DroidStorage {
    private static final String FILE_PATH = "/Users/oleksii0305/Desktop/course2/PP/lab_3/lab_3/untitled1/src/main/resources/droids.txt";

    public static ArrayList<Droid> loadDroids() {
        ArrayList<Droid> droids = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length != 2) continue;

                String type = parts[0];
                String name = parts[1];

                Droid droid = switch (type) {
                    case "1" -> new AssaultDroid(name);
                    case "2" -> new TankDroid(name);
                    case "3" -> new SniperDroid(name);
                    case "4" -> new MedicDroid(name);
                    case "5" -> new StrategistDroid(name);
                    default -> null;
                };

                if (droid != null) {
                    droids.add(droid);
                }
            }
        } catch (IOException e) {
            System.out.println("Помилка при зчитуванні дроїдів: " + e.getMessage());
        }

        return droids;
    }

    public static void saveDroid(Droid droid) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
            writer.write(droid.getType() + ";" + droid.getName());
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Помилка при збереженні дроїда: " + e.getMessage());
        }
    }

    public static void deleteDroidByName(String name) {
        ArrayList<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.contains(";" + name)) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Помилка при читанні файлу: " + e.getMessage());
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Помилка при оновленні файлу: " + e.getMessage());
        }
    }

    public static List<String> getAvailableTypeNames() {
        return List.of("AssaultDroid", "TankDroid", "SniperDroid", "MedicDroid", "StrategistDroid");
    }

    public static Droid create(String type, String name) {
        return switch (type) {
            case "1", "AssaultDroid" -> new AssaultDroid(name);
            case "2", "TankDroid" -> new TankDroid(name);
            case "3", "SniperDroid" -> new SniperDroid(name);
            case "4", "MedicDroid" -> new MedicDroid(name);
            case "5", "StrategistDroid" -> new StrategistDroid(name);
            default -> throw new IllegalArgumentException("Невідомий тип дроїда: " + type);
        };
    }
}
