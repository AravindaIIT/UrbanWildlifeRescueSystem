package ui.helper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class DisplayHelper {

    public void displayLogo() {

        System.out.println();

        try {
            Path bannerPath = Paths.get("../banner.txt");

            List<String> lines = Files.readAllLines(bannerPath, StandardCharsets.UTF_8);

            for (String line : lines) {
                System.out.println(line);
            }

        } catch (IOException e) {
            System.out.println("Unable to load the logo.");
        }

        System.out.println();
        System.out.println("            RESCUE | PROTECT | PRESERVE            ");
        System.out.println();
    }

    public void displayHeading(String heading) {

        System.out.println();
        System.out.println("==================================================");
        System.out.println("  " + heading);
        System.out.println("==================================================");
    }

    public void displaySeparator() {
        System.out.println("--------------------------------------------------");
    }

    public void displayMessage(String message) {
        System.out.println(message);
    }

    public void displaySuccess(String message) {
        System.out.println("\n" + message);
    }

    public void displayError(String message) {
        System.out.println("\n" + message);
    }

    public void displayMenu(String heading, String[] options) {

        displayHeading(heading);

        System.out.println();

        for (int i = 0; i < options.length; i++) {
            System.out.println("  [" + (i + 1) + "] " + options[i]);
            System.out.println();
        }

        displaySeparator();

        System.out.print("  Select an option: ");
    }
}
