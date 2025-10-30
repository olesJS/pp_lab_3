package storage;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class BattleReplay {
    public void replayBattleFromFile(String filename) {
        System.out.println("Відтворення бою з файлу");

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
                Thread.sleep(200);
            }
        } catch (IOException e) {
            System.out.println("Помилка читання файлу: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
