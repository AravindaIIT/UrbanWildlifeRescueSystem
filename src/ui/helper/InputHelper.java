package ui.helper;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InputHelper {

    private final Scanner scanner;

    public InputHelper(Scanner scanner) {

        if (scanner == null) {
            throw new IllegalArgumentException("Scanner cannot be null.");
        }

        this.scanner = scanner;
    }

    //reads string input
    public String readText(String prompt) {

        System.out.print(prompt);

        return scanner.nextLine().trim();
    }

    //reads integer input
    public int readInt(String prompt) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    //reads a menu choice
    public int readChoice(String prompt, int min, int max) {

        while (true) {

            int choice = readInt(prompt);

            if (choice >= min && choice <= max) {
                return choice;
            }

            System.out.println("Please enter a choice between " + min + " and " + max + ".");
        }
    }

    //reads binary input
    public boolean readYesNo(String prompt) {

        while (true) {

            String input = readText(prompt);

            if (input.equalsIgnoreCase("yes") || input.equalsIgnoreCase("y")) {
                return true;
            }

            if (input.equalsIgnoreCase("no") || input.equalsIgnoreCase("n")) {
                return false;
            }

            System.out.println("Please enter yes or no.");
        }
    }

    // Reads comma separated values
    public List<String> readList(String prompt) {

        String input = readText(prompt);

        List<String> values = new ArrayList<>();

        if (input.isBlank()) {
            return values;
        }

        String[] items = input.split(",");

        for (String item : items) {

            String value = item.trim();

            if (!value.isBlank()) {
                values.add(value);
            }
        }

        return values;
    }


    public void waitForEnter() {

        System.out.println();
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }
}
