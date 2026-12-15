package ui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class DisplayHelper {

    public void displayLogo() {

        System.out.println();

        try {
            java.nio.file.Path bannerPath = Paths.get("../banner.txt");

            System.out.println("Looking for banner at: "
                    + bannerPath.toAbsolutePath());

            System.out.println("File exists: "
                    + Files.exists(bannerPath));

            List<String> lines = Files.readAllLines(
                    bannerPath,
                    StandardCharsets.UTF_8
            );

            for (String line : lines) {
                System.out.println(line);
            }

        } catch (IOException e) {
            System.out.println("Unable to load the logo.");
            e.printStackTrace();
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
}