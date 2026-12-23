package com.creditassistant.cli;

import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Function;

import com.creditassistant.validation.InputValidator;

/**
 * Safe line-based console input helper with retry loops and clear validation prompts.
 * Reusable by future optional modules (e.g., "Can I Afford This Loan?").
 */
public class ConsoleInputReader {

    private final Scanner scanner;

    public ConsoleInputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public double readDouble(String prompt, Function<Double, String> validator) {
        while (true) {
            System.out.print(prompt);
            String raw = readLineOrThrow().trim().replace(",", "");
            try {
                double value = Double.parseDouble(raw);
                String error = validator.apply(value);
                if (error == null) {
                    return value;
                }
                System.out.println("  [Invalid input] " + error);
            } catch (NumberFormatException ex) {
                System.out.println("  [Invalid input] Please enter a valid number (for example: 50000 or 2.5).");
            }
        }
    }

    public int readInt(String prompt, Function<Integer, String> validator) {
        while (true) {
            System.out.print(prompt);
            String raw = readLineOrThrow().trim().replace(",", "");
            try {
                int value = Integer.parseInt(raw);
                String error = validator.apply(value);
                if (error == null) {
                    return value;
                }
                System.out.println("  [Invalid input] " + error);
            } catch (NumberFormatException ex) {
                System.out.println("  [Invalid input] Please enter a whole number (for example: 0, 1, 2).");
            }
        }
    }

    public boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = readLineOrThrow();
            Boolean parsed = InputValidator.parseYesNo(raw);
            if (parsed != null) {
                return parsed;
            }
            System.out.println("  [Invalid input] Please enter 'y' (yes) or 'n' (no).");
        }
    }

    public int readMenuChoice(String prompt, int min, int max) {
        return readInt(prompt, value -> {
            if (value < min || value > max) {
                return "Please choose an option between " + min + " and " + max + ".";
            }
            return null;
        });
    }

    public void pauseForEnter(String prompt) {
        System.out.print(prompt);
        readLineOrThrow();
    }

    private String readLineOrThrow() {
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Input stream ended unexpectedly.");
        }
        return scanner.nextLine();
    }
}
