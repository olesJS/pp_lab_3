package menu;

import battle.BattleManager;
import droids.*;
import arena.*;
import storage.*;
import util.*;

import java.util.*;

public class ConsoleMenu {
    private ArrayList<Droid> allDroids = new ArrayList<>();
    private final BattleManager battleManager = new BattleManager();

    private final Random random = new Random();
    private final BattleLogger logger = new BattleLogger();

    public void start() {
        allDroids = DroidStorage.loadDroids();

        while (true) {
            printMenu();

            int choice = InputHelper.readInt("Ваш вибір: ");
            switch (choice) {
                case 1 -> createDroid();
                case 2 -> deleteDroid();
                case 3 -> showDroids();
                case 4 -> startOneOnOneBattle();
                case 5 -> startTeamBattle();
                case 6 -> replayBattle();
                case 7 -> printDroidDescriptions();
                case 8 -> printArenaDescriptions();
                case 0 -> {
                    System.out.println("Вихід з програми...");
                    return;
                }
                default -> System.out.println("Невірний вибір. Спробуйте ще раз.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n-- МЕНЮ --");
        System.out.println("1. Створити дроїда");
        System.out.println("2. Видалити дроїда");
        System.out.println("3. Показати список дроїдів");
        System.out.println("4. Бій 1 на 1");
        System.out.println("5. Командний бій");
        System.out.println("6. Відтворити бій з файлу");
        System.out.println("7. Опис всіх доступних дроїдів");
        System.out.println("8. Опис всіх доступних арен");
        System.out.println("0. Вийти");
    }

    private void createDroid() {
        DroidFactory.listAvailableDroidTypes();
        String type = InputHelper.readChoice("Оберіть тип дроїда (введіть цифру): ", "1", "2", "3", "4", "5");

        String name;
        boolean nameExists;
        do {
            name = InputHelper.readNonEmptyString("Введіть ім’я дроїда: ");
            nameExists = false;

            for (Droid droid : allDroids) {
                if (droid.getName().equalsIgnoreCase(name)) {
                    nameExists = true;
                    System.out.println("Дроїд з таким ім’ям вже існує. Введіть інше ім’я.");
                    break;
                }
            }
        } while (nameExists);

        Droid droid = DroidFactory.createDroid(type, name);

        if (droid != null) {
            DroidStorage.saveDroid(droid);
            allDroids = DroidStorage.loadDroids();

            System.out.println("Дроїд створений: " + droid);
        } else {
            System.out.println("Помилка створення дроїда.");
        }
    }

    private void deleteDroid() {
        String name = InputHelper.readNonEmptyString("Введіть ім’я дроїда: ");

        for (Droid droid: allDroids) {
            if (droid.getName().equalsIgnoreCase(name)) {
                DroidStorage.deleteDroidByName(name);
                allDroids = DroidStorage.loadDroids();

                System.out.printf("Було видалено дроїд %s\n", name);
                return;
            }
        }
        System.out.println("Не існує дроїда з таким іменем!");
    }

    private void showDroids() {
        if (allDroids.isEmpty()) {
            System.out.println("Список дроїдів порожній.");
            return;
        }

        System.out.println("-- Список дроїдів --");
        for (int i = 0; i < allDroids.size(); i++) {
            System.out.printf("%d. %s (%s)%n", i + 1, allDroids.get(i), allDroids.get(i).getStringType());
        }
    }

    private void startOneOnOneBattle() {
        ArrayList<String> allowedTypes = new ArrayList<>(List.of("1", "2", "3")); // без медика і стратега
        ArrayList<Droid> selected = new ArrayList<>();

        Droid d1 = chooseDroid("\n\u001B[31mОберіть першого дроїда:\u001B[0m", allowedTypes, selected);
        Droid d2 = chooseDroid("\n\u001B[34mОберіть другого дроїда:\u001B[0m", allowedTypes, selected);

        Arena arena = chooseArena();
        System.out.printf("\nВибрано арену - %s\n", arena.getName());
        logger.log("Вибрано арену: " + arena.getName());

        arena.applyArenaEffect(d1);
        arena.applyArenaEffect(d2);

        battleManager.startOneOnOne(d1, d2, arena == null ? new ClosedTerrainArena() : arena);
    }

    private void startTeamBattle() {
        ArrayList<String> allowedTypes = new ArrayList<>(List.of("1", "2", "3", "4", "5"));
        ArrayList<Droid> allSelected = new ArrayList<>();

        int teamASize = 0;
        int teamBSize = 0;
        ArrayList<Droid> teamA = new ArrayList<>();
        ArrayList<Droid> teamB = new ArrayList<>();

        do {
            if ((teamASize + teamBSize) > allDroids.size()) {
                System.out.println("У вас недостатньо дроїдів!");
            }

            teamASize = InputHelper.readInt("Скільки дроїдів у команді A: ");
            teamBSize = InputHelper.readInt("Скільки дроїдів у команді B: ");
        } while (teamASize < 1 || teamBSize < 1 || (teamASize + teamBSize) > allDroids.size());

        System.out.println("\n\u001B[31mФормування команди A:\u001B[0m");
        for (int i = 0; i < teamASize; i++) {
            Droid droid = chooseDroid("\u001B[31mОберіть дроїда #" + (i + 1) + " для команди A:\u001B[0m", allowedTypes, allSelected);
            teamA.add(droid);
        }

        System.out.println("\n\u001B[34mФормування команди B:\u001B[0m");
        for (int i = 0; i < teamBSize; i++) {
            Droid droid = chooseDroid("\u001B[34mОберіть дроїда #" + (i + 1) + " для команди B:\u001B[0m", allowedTypes, allSelected);
            teamB.add(droid);
        }

        Arena arena = chooseArena();
        System.out.printf("\nВибрано арену - %s\n", arena.getName());
        logger.log("Вибрано арену: " + arena.getName());

        teamA.forEach(arena::applyArenaEffect);
        teamB.forEach(arena::applyArenaEffect);

        String mode = InputHelper.readChoice("Оберіть режим бою\n1. На вибуття\n2. Фіксована кількість раундів\nВаш вибір: ", "1", "2");
        if (mode.equals("1")) {
            battleManager.startTeamBattle(0, cloneTeam(teamA), cloneTeam(teamB), arena);
        } else {
            Scanner scanner = new Scanner(System.in);
            int rounds = 0;

            do {
                rounds = InputHelper.readInt("Введіть кількість раундів: ");
            } while (rounds < 1);

            scanner.nextLine(); // <-- problem here
            battleManager.startTeamBattle(rounds, cloneTeam(teamA), cloneTeam(teamB), arena);
        }
    }

    public Droid chooseDroid(String prompt, ArrayList<String> allowedTypes, ArrayList<Droid> alreadyChosen) {
        while (true) {
            System.out.println(prompt);
            System.out.println("Доступні дроїди:");

            for (int i = 0; i < allDroids.size(); i++) {
                Droid d = allDroids.get(i);
                boolean isAllowed = allowedTypes.contains(d.getType());
                boolean isNotChosen = alreadyChosen.stream().noneMatch(chosen -> chosen.getName().equalsIgnoreCase(d.getName()));

                if (isAllowed && isNotChosen) {
                    System.out.printf("%d. %s (%s)%n", i + 1, d.getName(), d.getStringType());
                }
            }

            int index = InputHelper.readInt("Введіть номер дроїда: ") - 1;

            if (index < 0 || index >= allDroids.size()) {
                System.out.println("Невірний номер. Спробуйте ще раз.");
                continue;
            }

            Droid selected = allDroids.get(index);

            if (!allowedTypes.contains(selected.getType())) {
                System.out.println("Цей тип дроїда недоступний у цьому режимі.");
                continue;
            }

            if (alreadyChosen.stream().anyMatch(d -> d.getName().equalsIgnoreCase(selected.getName()))) {
                System.out.println("Цей дроїд вже обраний.");
                continue;
            }

            alreadyChosen.add(selected);
            return cloneDroid(selected); // клонування, щоб не змінювати оригінал
        }
    }

    private void replayBattle() {
        String filename = InputHelper.readNonEmptyString("Введіть назву файлу для відтворення: ");
        BattleReplay replay = new BattleReplay();
        replay.replayBattleFromFile(filename);
    }

    private Arena chooseArena() {
        System.out.println("\nОберіть арену для бою:");
        System.out.println("1. Відкрита місцевість");
        System.out.println("2. Закрита місцевість");
        System.out.println("3. Лісова місцевість");
        System.out.println("4. Пустеля");
        System.out.println("5. Випадкова арена");

        String choice = InputHelper.readChoice("Ваш вибір (1-5): ", "1", "2", "3", "4", "5");

        return switch (choice) {
            case "1" -> new OpenTerrainArena();
            case "2" -> new ClosedTerrainArena();
            case "3" -> new ForestArena();
            case "4" -> new DesertArena();
            case "5" -> getRandomArena();
            default -> new OpenTerrainArena(); // запасний варіант
        };
    }

    private Arena getRandomArena() {
        ArrayList<Arena> arenas = new ArrayList<>();
        arenas.add(new OpenTerrainArena());
        arenas.add(new ClosedTerrainArena());
        arenas.add(new ForestArena());
        arenas.add(new DesertArena());

        return arenas.get(new Random().nextInt(arenas.size()));
    }

    private boolean isValidIndex(int index) {
        return index >= 0 && index < allDroids.size();
    }

    private boolean isValidIndexForOneOnOne(int index) {
        if (index >= 0 && index < allDroids.size()) {
            if (allDroids.get(index) instanceof MedicDroid || allDroids.get(index) instanceof StrategistDroid) {
                return false;
            }
            return true;
        }
        return false;
    }

    private Droid cloneDroid(Droid original) {
        return DroidFactory.createDroid(original.getType(), original.getName());
    }

    private ArrayList<Droid> cloneTeam(ArrayList<Droid> originalTeam) {
        ArrayList<Droid> cloned = new ArrayList<>();
        for (Droid d : originalTeam) {
            cloned.add(cloneDroid(d));
        }
        return cloned;
    }

    public void printDroidDescriptions() {
        System.out.println("\u001B[36m══════════════════════════════════════════════");
        System.out.println("Опис доступних типів дроїдів:");
        System.out.println("══════════════════════════════════════════════\u001B[0m");

        System.out.println("\u001B[32m-- Assault Droid (Штурмовик) --\u001B[0m");
        System.out.println(" Роль: фронтовий боєць з високим уроном.");
        System.out.println(" Статистика: HP = 240, Урон = 50");
        System.out.println(" Особливість: стабільна атака, без додаткових ефектів.");
        System.out.println();

        System.out.println("\u001B[32m-- Tank Droid (Танк) --\u001B[0m");
        System.out.println(" Роль: захисник, поглинає урон завдяки броні.");
        System.out.println("️ Статистика: HP = 300, Урон = 30, Броня = 30%");
        System.out.println(" Особливість: зменшує вхідний урон залежно від броні.");
        System.out.println();

        System.out.println("\u001B[32m-- Sniper Droid (Снайпер) --\u001B[0m");
        System.out.println(" Роль: дальній боєць з шансом критичного пострілу.");
        System.out.println("️ Статистика: HP = 180, Урон = 60, Крит. шанс = 30%");
        System.out.println(" Особливість: може нанести подвійний урон при критичному вистрілі.");
        System.out.println();

        System.out.println("\u001B[34m-- Medic Droid (Медик) --\u001B[0m");
        System.out.println(" Роль: підтримка, лікує союзників. \u001B[34m(Доступний лише в командному режимі!)\u001B[0m");
        System.out.println(" Статистика: HP = 220, Урон = 15, Енергія = 100");
        System.out.println(" Особливість: лікує на 40 HP, витрачає 30 енергії, шанс лікування = 40%");
        System.out.println();

        System.out.println("\u001B[34m-- Strategist Droid (Стратег) --\u001B[0m");
        System.out.println(" Роль: тактична підтримка, підсилює союзників. \u001B[34m(Доступний лише в командному режимі!)\u001B[0m");
        System.out.println(" Статистика: HP = 150, Урон = 20, Шанс бафу = 50%");
        System.out.println(" Особливість: може додати +15 до урону союзнику.");
        System.out.println("══════════════════════════════════════════════");
    }


    public void printArenaDescriptions() {
        System.out.println("\u001B[32m══════════════════════════════════════════════");
        System.out.println("Опис доступних арен:");
        System.out.println("══════════════════════════════════════════════\u001B[0m");

        System.out.println("\u001B[36m-- Відкрита місцевість --\u001B[0m");
        System.out.println("Велика рівнина без укриттів. Ідеальна для снайперів, небезпечна для танків і медиків.");
        System.out.println("Ефекти:");
        System.out.println("  Снайпери: критичний шанс ➜ 45%");
        System.out.println("  Танки: броня ➜ 20");
        System.out.println("  Медики: шанс лікування ➜ 20%");
        System.out.println();

        System.out.println("\u001B[35m-- Закрита місцевість --\u001B[0m");
        System.out.println("Тісні коридори, обмежена видимість. Перевага для стратегів і медиків, складно для снайперів.");
        System.out.println("Ефекти:");
        System.out.println("  Снайпери: критичний шанс ➜ 15%");
        System.out.println("  Медики: шанс лікування ➜ 60%");
        System.out.println("  Стратеги: шанс бафу ➜ 70%");
        System.out.println();

        System.out.println("\u001B[32m-- Лісова місцевість --\u001B[0m");
        System.out.println("Густі дерева, природні укриття. Штурмовики почуваються як вдома, снайпери — не дуже.");
        System.out.println("Ефекти:");
        System.out.println("  Штурмовики: урон ➜ +10%");
        System.out.println("  Снайпери: урон ➜ -15%");
        System.out.println("  Стратеги: шанс бафу ➜ +15%");
        System.out.println();

        System.out.println("\u001B[33m-- Пустеля --\u001B[0m");
        System.out.println("Спека, пил, виснаження. Виживуть лише найстійкіші. Початок бою вже болючий.");
        System.out.println("Ефекти:");
        System.out.println("  Усі дроїди: -20 HP на старті");
        System.out.println("  Штурмовики: урон ➜ 40");
        System.out.println("  Снайпери: критичний шанс ➜ 40%");
        System.out.println("  Медики: шанс лікування ➜ 30%");
        System.out.println("══════════════════════════════════════════════");
    }
}
