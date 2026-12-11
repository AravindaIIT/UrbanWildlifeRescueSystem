package ui;

import service.IncidentManager;
import service.IncidentPriorityCalculator;
import service.RescueTeamManager;
import service.TeamMatchingService;
import util.ReportGenerator;

import java.util.Scanner;

import model.Animal;
import model.AquaticAnimal;
import model.User;
import java.util.List;
import java.util.ArrayList;

public class ConsoleUI {

    private final Scanner scanner;

    private final IncidentManager incidentManager;
    private final RescueTeamManager rescueTeamManager;
    private final IncidentPriorityCalculator priorityCalculator;
    private final TeamMatchingService teamMatchingService;
    private final ReportGenerator reportGenerator;

    public ConsoleUI(
            IncidentManager incidentManager,
            RescueTeamManager rescueTeamManager,
            IncidentPriorityCalculator priorityCalculator,
            TeamMatchingService teamMatchingService,
            ReportGenerator reportGenerator) {

        this.scanner = new Scanner(System.in);
        this.incidentManager = incidentManager;
        this.rescueTeamManager = rescueTeamManager;
        this.priorityCalculator = priorityCalculator;
        this.teamMatchingService = teamMatchingService;
        this.reportGenerator = reportGenerator;
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n======================================");
            System.out.println(" URBAN WILDLIFE RESCUE SYSTEM");
            System.out.println("======================================");
            System.out.println("1. Reporter");
            System.out.println("2. Rescue Coordinator");
            System.out.println("3. Rescue Team Member");
            System.out.println("4. Exit");
            System.out.println("======================================");

            System.out.print("Select your role: ");

            int choice = readChoice();

            switch (choice) {
                case 1:
                    displayReporterMenu();
                    break;

                case 2:
                    displayCoordinatorMenu();
                    break;

                case 3:
                    displayRescueTeamMemberMenu();
                    break;

                case 4:
                    running = false;
                    System.out.println("Thank you for using the system.");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // role - reporter
    private void displayReporterMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n========== REPORTER MENU ==========");
            System.out.println("1. Report a Wildlife Incident");
            System.out.println("2. View Reported Incidents");
            System.out.println("3. Back to Main Menu");
            System.out.println("===================================");

            System.out.print("Enter your choice: ");

            int choice = readChoice();

            switch (choice) {

                case 1:
                    reportNewIncident();
                    break;

                case 2:
                    System.out.println("Viewing incidents will be implemented.");
                    break;

                case 3:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // Role - Rescue Coordinator
    private void displayCoordinatorMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n======= RESCUE COORDINATOR MENU =======");
            System.out.println("1. View All Incidents");
            System.out.println("2. Search for an Incident");
            System.out.println("3. Assess Incident Priority");
            System.out.println("4. Register Rescue Team");
            System.out.println("5. Find Suitable Rescue Teams");
            System.out.println("6. Assign Rescue Team");
            System.out.println("7. Update Incident Status");
            System.out.println("8. Generate Rescue Reports");
            System.out.println("9. Back to Main Menu");
            System.out.println("======================================");

            System.out.print("Enter your choice: ");

            int choice = readChoice();

            switch (choice) {

                case 1:
                    System.out.println("Viewing incidents will be implemented.");
                    break;

                case 2:
                    System.out.println("Incident searching will be implemented.");
                    break;

                case 3:
                    System.out.println("Priority assessment will be implemented.");
                    break;

                case 4:
                    System.out.println("Team registration will be implemented.");
                    break;

                case 5:
                    System.out.println("Team matching will be implemented.");
                    break;

                case 6:
                    System.out.println("Team assignment will be implemented.");
                    break;

                case 7:
                    System.out.println("Status updating will be implemented.");
                    break;

                case 8:
                    System.out.println("Report generation will be implemented.");
                    break;

                case 9:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // Role - Rescue Team Member
    private void displayRescueTeamMemberMenu() {

        boolean back = false;

        while (!back) {

            System.out.println("\n======= RESCUE TEAM MEMBER MENU =======");
            System.out.println("1. View Assigned Incidents");
            System.out.println("2. View Incident Details");
            System.out.println("3. Update Rescue Status");
            System.out.println("4. Back to Main Menu");
            System.out.println("=======================================");

            System.out.print("Enter your choice: ");

            int choice = readChoice();

            switch (choice) {

                case 1:
                    System.out.println("Assigned incidents will be displayed here.");
                    break;

                case 2:
                    System.out.println("Incident details will be displayed here.");
                    break;

                case 3:
                    System.out.println("Rescue status updating will be implemented.");
                    break;

                case 4:
                    back = true;
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private void reportNewIncident() {

        System.out.println("\n========== REPORT NEW INCIDENT ==========");

        try {

            // Animal info
            System.out.println("\n--- Animal Information ---");

            System.out.print("Enter animal type (Bird/Mammal/Reptile/Aquatic Animal): ");
            String animalType = scanner.nextLine().trim();

            String animalCategory = "";

            if (animalType.equalsIgnoreCase("Aquatic Animal")
                    || animalType.equalsIgnoreCase("AquaticAnimal")) {

                System.out.print("Enter animal category (e.g. Fish, Amphibia, Unknown): ");
                animalCategory = scanner.nextLine().trim();
            }

            System.out.print("Enter animal condition: ");
            String condition = scanner.nextLine().trim();

            System.out.print("Enter number of animals: ");
            String numberOfAnimals = scanner.nextLine().trim();


            // Incident info
            System.out.println("\n--- Incident Information ---");

            System.out.print("Enter incident location: ");
            String location = scanner.nextLine().trim();

            System.out.print("Is the animal in immediate danger? (Yes/No): ");
            String dangerInput = scanner.nextLine().trim();

            System.out.print("Enter special requirements (separate multiple items with |, or press Enter if none): ");
            String requirementsInput = scanner.nextLine().trim();


            // Reporter info
            System.out.println("\n--- Reporter Information ---");

            System.out.print("Enter your name: ");
            String reporterName = scanner.nextLine().trim();

            System.out.print("Enter your contact number: ");
            String reporterContact = scanner.nextLine().trim();


            // Validate animal info
            parser.Parser parser = new parser.Parser();

            model.Animal animal = parser.parseAnimal(
                    animalType,
                    animalCategory,
                    condition,
                    numberOfAnimals
            );


            // Validate immediate danger
            boolean immediateDanger;

            if (dangerInput.equalsIgnoreCase("Yes")) {
                immediateDanger = true;
            } else if (dangerInput.equalsIgnoreCase("No")) {
                immediateDanger = false;
            } else {
                throw new IllegalArgumentException(
                        "Please enter Yes or No for immediate danger."
                );
            }

            //Create reporter
            model.User reporter = new model.User(
                    reporterName,
                    reporterContact
            );

            // Generate incident ID
            String incidentId = incidentManager.generateIncidentId();

            // Convert special requirements into a list
            List<String> specialRequirements = new ArrayList<>(
                    new parser.Parser().parseList(requirementsInput)
            );

            // Create rescue incident
            model.RescueIncident incident = new model.RescueIncident(
                    incidentId,
                    animal,
                    location,
                    immediateDanger,
                    specialRequirements,
                    reporter,
                    null
            );

            // Save incident
            incidentManager.addIncident(incident);

            System.out.println("\nIncident successfully reported!");
            System.out.println("Incident ID: " + incidentId);
            System.out.println("The rescue coordination team can now review your incident.");

        } catch (IllegalArgumentException e) {

            System.out.println("\nInvalid incident information: " + e.getMessage());

        } catch (java.io.IOException e) {

            System.out.println("\nUnable to save the incident: " + e.getMessage());

        }
    }

    //validates a menu choice
    private int readChoice() {
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            return choice;

        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
