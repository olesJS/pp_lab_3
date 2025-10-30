package storage;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BattleLogger implements Logger {

    private final StringBuilder log = new StringBuilder();

    @Override
    public void log(String message) {
        log.append(message).append(System.lineSeparator());
    }

    @Override
    public void saveToFile(String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("Перебіг бою:\n");
            writer.write("Дата: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")) + "\n\n");
            writer.write(log.toString());
            System.out.println("Бій збережено у файл: " + filename);
        } catch (IOException e) {
            System.out.println("Помилка запису бою у файл: " + e.getMessage());
        }
    }
}