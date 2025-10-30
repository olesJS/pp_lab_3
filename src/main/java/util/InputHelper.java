package util;

import java.util.InputMismatchException;
import java.util.Scanner;

public class InputHelper {
    private static final Scanner scanner = new Scanner(System.in);

    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Помилка: введіть ціле число.");
                scanner.nextLine();
            }
        }
    }

    public static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static String readNonEmptyString(String prompt) {
        while (true) {
            String input = readString(prompt);
            if (!input.isEmpty()) return input;
            System.out.println("Помилка: введення не може бути порожнім.");
        }
    }

    public static String readChoice(String prompt, String... options) {
        scanner.nextLine();
        while (true) {
            String input = readString(prompt).toLowerCase();
            for (String option : options) {
                if (input.equals(option.toLowerCase())) return input;
            }
            System.out.println("Невірний вибір. Спробуйте ще раз.");
        }
    }
}
