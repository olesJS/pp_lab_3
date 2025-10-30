package storage;

public interface Logger {
    void log(String message);
    void saveToFile(String filepath);
}