package ui.util;

import javafx.scene.control.TextArea;
import storage.Logger;

public class UILogger implements Logger {

    private final TextArea output;

    public UILogger(TextArea output) {
        this.output = output;
    }

    @Override
    public void log(String message) {
        output.appendText(message + "\n");
    }

    @Override
    public void saveToFile(String filename) {
        // UI-лог не зберігається
    }
}
